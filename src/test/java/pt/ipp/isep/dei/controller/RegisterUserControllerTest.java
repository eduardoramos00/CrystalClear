package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.registration.CitizenRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.RegistrationRequest;
import pt.ipp.isep.dei.dto.RegistrationRequestDTO;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.repository.RegistrationRequestRepository;
import pt.ipp.isep.dei.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Thin integration test between the US01 controller and its service.
 */
class RegisterUserControllerTest {

    private InstitutionRepository institutionRepo;
    private RegistrationRequestRepository requestRepo;
    private UserRepository userRepo;
    private RegisterUserController controller;

    @BeforeEach
    void setUp() {
        institutionRepo = new InstitutionRepository();
        requestRepo = new RegistrationRequestRepository();
        userRepo = new UserRepository();
        controller = new RegisterUserController(institutionRepo, requestRepo, userRepo);
        institutionRepo.save(new Institution("Acme", InstitutionType.COMPANY));
    }

    @Test
    void getInstitutions_returnsRepositoryContent() {
        assertEquals(1, controller.getInstitutions().size());
    }

    @Test
    void submitRequest_persistsAndReturnsConcreteSubclass() {
        RegistrationRequestDTO dto = new RegistrationRequestDTO();
        dto.setName("Maria");
        dto.setEmail("maria@x.pt");
        dto.setPassword("ABC123it");
        dto.setRole(UserRole.CITIZEN);
        dto.setNationalIdNumber("111222338");

        RegistrationRequest req = controller.submitRequest(dto);

        assertTrue(req instanceof CitizenRegistrationRequest);
        assertEquals(1, requestRepo.findAll().size());
    }

    @Test
    void submitRequest_nullDto_throws() {
        assertThrows(IllegalArgumentException.class, () -> controller.submitRequest(null));
    }

    @Test
    void submitRequest_invalidPassword_BR15_propagates() {
        RegistrationRequestDTO dto = new RegistrationRequestDTO();
        dto.setName("Maria");
        dto.setEmail("maria@x.pt");
        dto.setPassword("Ab1");
        dto.setRole(UserRole.CITIZEN);
        dto.setNationalIdNumber("111222338");
        assertThrows(IllegalArgumentException.class, () -> controller.submitRequest(dto));
    }
}
