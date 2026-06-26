package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.registration.CitizenRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.JournalistRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.PoliticalAgentRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.RegistrationRequest;
import pt.ipp.isep.dei.domain.user.*;
import pt.ipp.isep.dei.repository.RegistrationRequestRepository;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.email.EmailNotificationService;

import java.util.List;

/**
 * US02 — Review pending registration requests.
 *
 * <p>Responsible for retrieving pending {@link RegistrationRequest}s, approving
 * them — which involves creating the matching {@link User} subtype and
 * registering the credentials in the authentication store (BR03) — or
 * rejecting them with a mandatory reason (BR12).</p>
 *
 * <p>After every decision an email notification is dispatched to the registrant
 * via the injected {@link EmailNotificationService} (AC1). The concrete provider
 * is resolved at construction time by {@link pt.ipp.isep.dei.service.email.EmailServiceFactory} (AC2).</p>
 */
public class ReviewRequestService {

    private final RegistrationRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final EmailNotificationService emailService;

    /**
     * Creates the service.
     *
     * @param requestRepository repository of registration requests
     * @param userRepository    repository where approved users are created
     * @param emailService      email notification service (AC1/AC2)
     */
    public ReviewRequestService(RegistrationRequestRepository requestRepository,
                                UserRepository userRepository,
                                EmailNotificationService emailService) {
        if (requestRepository == null)
            throw new IllegalArgumentException("Request repository cannot be null.");
        if (userRepository == null)
            throw new IllegalArgumentException("User repository cannot be null.");
        if (emailService == null)
            throw new IllegalArgumentException("Email notification service cannot be null.");
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /**
     * @return registration requests still pending an administrator decision.
     */
    public List<RegistrationRequest> getPendingRequests() {
        return requestRepository.findPending();
    }

    /**
     * Approves the request and creates the corresponding User or PoliticalAgent (BR03).
     */
    public void approve(RegistrationRequest request) {
        if (request == null)
            throw new IllegalArgumentException("Request cannot be null.");

        request.approve();

        switch (request.getRole()) {
            case CITIZEN:
                CitizenRegistrationRequest cr = (CitizenRegistrationRequest) request;
                userRepository.save(new Citizen(
                        cr.getName(), cr.getEmail(), cr.getPassword(),
                        cr.getNationalIdNumber()));
                break;

            case JOURNALIST:
                JournalistRegistrationRequest jr = (JournalistRegistrationRequest) request;
                userRepository.save(new Journalist(
                        jr.getName(), jr.getEmail(), jr.getPassword(),
                        jr.getPressCardNumber()));
                break;

            case POLITICAL_AGENT:
                PoliticalAgentRegistrationRequest pr = (PoliticalAgentRegistrationRequest) request;
                PoliticalAgent newAgent = new PoliticalAgent(
                        pr.getName(), pr.getEmail(), pr.getPassword(), pr.getNationalIdNumber());

                // BR03b: criar o Mandate inicial com os dados do request
                Mandate mandate = new Mandate(
                        pr.getMandateStartDate(),
                        pr.getPoliticalRole(),
                        pr.getElectedAt(),
                        null); // descrição opcional — pode ser preenchida depois
                newAgent.addMandate(mandate);

                userRepository.save(newAgent);
                break;

            case ADMINISTRATOR:
                userRepository.save(new Administrator(
                        request.getName(), request.getEmail(), request.getPassword()));
                break;

            case ETHICS_COMMITTEE_MEMBER:
                userRepository.save(new EthicsCommitteeMember(
                        request.getName(), request.getEmail(), request.getPassword()));
                break;

            default:
                throw new IllegalArgumentException("Unsupported role: " + request.getRole());
        }

        pt.ipp.isep.dei.repository.AuthenticationRepository authRepo =
                pt.ipp.isep.dei.repository.Repositories.getInstance().getAuthenticationRepository();

        authRepo.addUserWithRole(
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                request.getRole().toString()
        );

        emailService.sendApprovalNotification(request.getEmail(), request.getName());
    }

    /**
     * Rejects the request with a mandatory reason (BR12) and notifies the registrant (AC1).
     */
    public void reject(RegistrationRequest request, String reason) {
        if (request == null)
            throw new IllegalArgumentException("Request cannot be null.");
        request.reject(reason); // domain enforces BR12: reason cannot be null/blank
        emailService.sendRejectionNotification(request.getEmail(), request.getName(), reason);
    }
}