package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.dto.RegistrationRequestDTO;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.repository.RegistrationRequestRepository;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.domain.registration.*;
import java.util.List;

/**
 * US01 — Submit a registration request.
 *
 * <p>Builds the right {@link RegistrationRequest} subtype based on the role
 * carried by the input {@link RegistrationRequestDTO} and persists it in
 * the request repository so it can later be assessed by an administrator
 * (US02).</p>
 */
public class RegisterUserService {

    private final InstitutionRepository institutionRepository;
    private final RegistrationRequestRepository requestRepository;
    private final UserRepository userRepository;

    /**
     * Creates the service.
     *
     * @param institutionRepository repository of institutions (offered for selection)
     * @param requestRepository     repository where the new request will be stored
     * @param userRepository        repository of registered users (used to enforce email uniqueness)
     */
    public RegisterUserService(InstitutionRepository institutionRepository,
                               RegistrationRequestRepository requestRepository,
                               UserRepository userRepository) {
        if (institutionRepository == null)
            throw new IllegalArgumentException("Institution repository cannot be null.");
        if (requestRepository == null)
            throw new IllegalArgumentException("Request repository cannot be null.");
        if (userRepository == null)
            throw new IllegalArgumentException("User repository cannot be null.");
        this.institutionRepository = institutionRepository;
        this.requestRepository     = requestRepository;
        this.userRepository        = userRepository;
    }

    /**
     * @return all institutions currently registered in the system.
     */
    public List<Institution> getInstitutions() {
        return institutionRepository.findAll();
    }

    /**
     * Builds a role-specific registration request from the DTO and persists it.
     *
     * @param dto the applicant's data
     * @return the persisted {@link RegistrationRequest}
     */
    public RegistrationRequest createRequest(RegistrationRequestDTO dto) {
        if (dto == null)
            throw new IllegalArgumentException("DTO cannot be null.");
        ensureEmailNotInUse(dto.getEmail());
        RegistrationRequest request = buildRequest(dto);
        requestRepository.save(request);
        return request;
    }

    /**
     * Ensures the given email is not already taken by a registered user or
     * by a pending registration request (case-insensitive).
     *
     * @param email the email to check
     * @throws IllegalArgumentException if the email is already in use
     */
    private void ensureEmailNotInUse(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email must not be null or blank.");
        if (userRepository.findByEmail(email) != null)
            throw new IllegalArgumentException(
                    "The email '" + email + "' is already registered.");
        for (RegistrationRequest existing : requestRepository.findPending()) {
            if (existing.getEmail().equalsIgnoreCase(email))
                throw new IllegalArgumentException(
                        "A pending registration request already exists for the email '" + email + "'.");
        }
    }

    private RegistrationRequest buildRequest(RegistrationRequestDTO dto) {
        if (dto.getRole() == null)
            throw new IllegalArgumentException("Role must not be null.");

        switch (dto.getRole()) {
            case CITIZEN:
                return new CitizenRegistrationRequest(
                        dto.getName(), dto.getEmail(), dto.getPassword(),
                        dto.getNationalIdNumber());

            case JOURNALIST:
                return new JournalistRegistrationRequest(
                        dto.getName(), dto.getEmail(), dto.getPassword(),
                        dto.getPressCardNumber());

            case POLITICAL_AGENT:
                return new PoliticalAgentRegistrationRequest(
                        dto.getName(), dto.getEmail(), dto.getPassword(),
                        dto.getNationalIdNumber(), dto.getPoliticalRole(),
                        dto.getElectedAt(), dto.getMandateStartDate());

            case ADMINISTRATOR:
                return new AdministratorRegistrationRequest(
                        dto.getName(), dto.getEmail(), dto.getPassword());

            case ETHICS_COMMITTEE_MEMBER:
                return new EthicsCommitteeRegistrationRequest(
                        dto.getName(), dto.getEmail(), dto.getPassword());

            default:
                throw new IllegalArgumentException("Unsupported role: " + dto.getRole());
        }
    }
}
