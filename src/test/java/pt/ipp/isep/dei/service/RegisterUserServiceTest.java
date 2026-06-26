package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.registration.AdministratorRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.CitizenRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.EthicsCommitteeRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.JournalistRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.PoliticalAgentRegistrationRequest;
import pt.ipp.isep.dei.domain.registration.RegistrationRequest;
import pt.ipp.isep.dei.dto.RegistrationRequestDTO;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.repository.RegistrationRequestRepository;
import pt.ipp.isep.dei.repository.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RegisterUserService} — US01 acceptance criteria,
 * exercising every role-specific path through the request builder.
 */
class RegisterUserServiceTest {

    private static final String VALID_PWD = "ABC123it";

    private InstitutionRepository institutionRepo;
    private RegistrationRequestRepository requestRepo;
    private UserRepository userRepo;
    private RegisterUserService service;
    private Institution acme;

    @BeforeEach
    void setUp() {
        institutionRepo = new InstitutionRepository();
        requestRepo = new RegistrationRequestRepository();
        userRepo = new UserRepository();
        service = new RegisterUserService(institutionRepo, requestRepo, userRepo);
        acme = new Institution("Acme", InstitutionType.COMPANY);
        institutionRepo.save(acme);
    }

    @Test
    void constructor_nullInstitutionRepo_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new RegisterUserService(null, requestRepo, userRepo));
    }

    @Test
    void constructor_nullRequestRepo_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new RegisterUserService(institutionRepo, null, userRepo));
    }

    @Test
    void constructor_nullUserRepo_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new RegisterUserService(institutionRepo, requestRepo, null));
    }

    @Test
    void getInstitutions_delegatesToRepository() {
        List<Institution> result = service.getInstitutions();
        assertEquals(1, result.size());
        assertSame(acme, result.get(0));
    }

    @Test
    void createRequest_nullDto_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.createRequest(null));
    }

    @Test
    void createRequest_nullRole_throws() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(null);
        assertThrows(IllegalArgumentException.class, () -> service.createRequest(dto));
    }

    // AC1 — Role from predefined list (one happy path per role).

    @Test
    void createRequest_AC1_citizen_persistsCitizenRequest() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.CITIZEN);
        dto.setNationalIdNumber("111222338");

        RegistrationRequest req = service.createRequest(dto);

        assertTrue(req instanceof CitizenRegistrationRequest);
        assertEquals(UserRole.CITIZEN, req.getRole());
        assertEquals(1, requestRepo.findAll().size());
    }

    @Test
    void createRequest_AC1_journalist_persistsJournalistRequest() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.JOURNALIST);
        dto.setPressCardNumber("CP-1234");

        RegistrationRequest req = service.createRequest(dto);

        assertTrue(req instanceof JournalistRegistrationRequest);
        assertEquals(UserRole.JOURNALIST, req.getRole());
        assertEquals("CP-1234", ((JournalistRegistrationRequest) req).getPressCardNumber());
    }

    @Test
    void createRequest_AC1_politicalAgent_persistsPoliticalAgentRequest() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.POLITICAL_AGENT);
        dto.setNationalIdNumber("222333448");
        dto.setPoliticalRole(PoliticalRole.DEPUTY);
        dto.setElectedAt(acme);
        dto.setMandateStartDate(java.time.LocalDate.of(2024, 1, 1));


        RegistrationRequest req = service.createRequest(dto);

        assertTrue(req instanceof PoliticalAgentRegistrationRequest);
        PoliticalAgentRegistrationRequest pa = (PoliticalAgentRegistrationRequest) req;
        assertEquals(PoliticalRole.DEPUTY, pa.getPoliticalRole());
        assertSame(acme, pa.getElectedAt());
    }

    @Test
    void createRequest_AC1_administrator_persistsAdminRequest() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.ADMINISTRATOR);

        RegistrationRequest req = service.createRequest(dto);
        assertTrue(req instanceof AdministratorRegistrationRequest);
    }

    @Test
    void createRequest_AC1_ethicsCommittee_persistsEthicsRequest() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.ETHICS_COMMITTEE_MEMBER);

        RegistrationRequest req = service.createRequest(dto);
        assertTrue(req instanceof EthicsCommitteeRegistrationRequest);
    }

    // Role-specific data validation propagation

    @Test
    void createRequest_citizen_missingNif_throws() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.CITIZEN);
        // intentionally no NIF
        assertThrows(IllegalArgumentException.class, () -> service.createRequest(dto));
    }

    @Test
    void createRequest_politicalAgent_missingInstitution_throws() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.POLITICAL_AGENT);
        dto.setNationalIdNumber("222333448");
        dto.setPoliticalRole(PoliticalRole.DEPUTY);
        assertThrows(IllegalArgumentException.class, () -> service.createRequest(dto));
    }

    // Email uniqueness

    @Test
    void createRequest_emailAlreadyRegisteredUser_throws() {
        userRepo.save(new pt.ipp.isep.dei.domain.user.Citizen(
                "Maria", "maria@x.pt", VALID_PWD, "111222338"));

        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.CITIZEN);
        dto.setNationalIdNumber("111222338");

        assertThrows(IllegalArgumentException.class, () -> service.createRequest(dto));
        assertEquals(0, requestRepo.findAll().size());
    }

    @Test
    void createRequest_emailAlreadyRegisteredUser_caseInsensitive_throws() {
        userRepo.save(new pt.ipp.isep.dei.domain.user.Citizen(
                "Maria", "MARIA@X.PT", VALID_PWD, "111222338"));

        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.CITIZEN);
        dto.setNationalIdNumber("111222338");

        assertThrows(IllegalArgumentException.class, () -> service.createRequest(dto));
    }

    @Test
    void createRequest_emailWithPendingRequest_throws() {
        RegistrationRequestDTO first = dtoBase();
        first.setRole(UserRole.CITIZEN);
        first.setNationalIdNumber("111222338");
        service.createRequest(first);

        RegistrationRequestDTO second = dtoBase();
        second.setRole(UserRole.JOURNALIST);
        second.setPressCardNumber("CP-1234");

        assertThrows(IllegalArgumentException.class, () -> service.createRequest(second));
        assertEquals(1, requestRepo.findAll().size());
    }

    @Test
    void createRequest_emailOfRejectedRequest_isAllowedAgain() {
        RegistrationRequestDTO first = dtoBase();
        first.setRole(UserRole.CITIZEN);
        first.setNationalIdNumber("111222338");
        RegistrationRequest req = service.createRequest(first);
        req.reject("Invalid data");

        RegistrationRequestDTO second = dtoBase();
        second.setRole(UserRole.CITIZEN);
        second.setNationalIdNumber("111222338");

        assertNotNull(service.createRequest(second));
        assertEquals(2, requestRepo.findAll().size());
    }

    @Test
    void createRequest_password_BR15_propagatesValidationFailure() {
        RegistrationRequestDTO dto = dtoBase();
        dto.setRole(UserRole.CITIZEN);
        dto.setNationalIdNumber("111222338");
        dto.setPassword("Ab1"); // too short
        assertThrows(IllegalArgumentException.class, () -> service.createRequest(dto));
    }

    private RegistrationRequestDTO dtoBase() {
        RegistrationRequestDTO dto = new RegistrationRequestDTO();
        dto.setName("Maria");
        dto.setEmail("maria@x.pt");
        dto.setPassword(VALID_PWD);
        return dto;
    }
}
