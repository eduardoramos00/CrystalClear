package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.registration.RegistrationRequest;
import pt.ipp.isep.dei.dto.RegistrationRequestDTO;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.repository.RegistrationRequestRepository;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.RegisterUserService;

import java.util.List;

/**
 * Controller for US01 — submission of a registration request by a citizen
 * applying to become a political agent, journalist or ethics committee member.
 */
public class RegisterUserController {

    private final RegisterUserService service;

    /**
     * Creates the controller and wires the underlying service.
     *
     * @param institutionRepository repository of registered institutions
     * @param requestRepository     repository where the pending request is stored
     * @param userRepository        repository of registered users (email uniqueness check)
     */
    public RegisterUserController(InstitutionRepository institutionRepository,
                                  RegistrationRequestRepository requestRepository,
                                  UserRepository userRepository) {
        this.service = new RegisterUserService(institutionRepository, requestRepository, userRepository);
    }

    /**
     * @return the list of institutions that the applicant may select.
     */
    public List<Institution> getInstitutions() {
        return service.getInstitutions();
    }

    /**
     * Submits a new registration request.
     *
     * @param dto data transfer object containing the applicant's information
     * @return the persisted {@link RegistrationRequest}
     */
    public RegistrationRequest submitRequest(RegistrationRequestDTO dto) {
        return service.createRequest(dto);
    }
}
