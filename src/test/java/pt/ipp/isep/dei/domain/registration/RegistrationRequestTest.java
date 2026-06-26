package pt.ipp.isep.dei.domain.registration;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.RegistrationRequestStatus;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests covering US01 — Request Platform Registration.
 *
 * <p>Each concrete {@link RegistrationRequest} subclass is exercised against:
 * <ul>
 *     <li>AC1: role from the {@link UserRole} predefined list (enforced by the
 *     subclass constructor invocation of {@code super(..., UserRole.X)});</li>
 *     <li>password rule (BR15);</li>
 *     <li>role-specific data validation;</li>
 *     <li>state-machine: PENDING → APPROVED (BR03) / REJECTED + reason (BR12).</li>
 * </ul>
 */
class RegistrationRequestTest {

    private static final String VALID_PWD = "ABC123it"; // 8 chars, ≥3 caps, ≥2 digits, alphanumeric

    // ------------------------------------------------------------------
    // CitizenRegistrationRequest
    // ------------------------------------------------------------------

    @Test
    void citizen_happyPath_isCreatedPending() {
        CitizenRegistrationRequest req = new CitizenRegistrationRequest(
                "Maria", "maria@x.pt", VALID_PWD, "111222338");
        assertEquals(UserRole.CITIZEN, req.getRole());
        assertEquals(RegistrationRequestStatus.PENDING, req.getStatus());
        assertEquals(LocalDate.now(), req.getRequestedAt());
        assertNull(req.getProcessedAt());
        assertNull(req.getRejectionReason());
        assertEquals("111222338", req.getNationalIdNumber());
    }

    @Test
    void citizen_nullNif_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest("Maria", "maria@x.pt", VALID_PWD, null));
    }

    @Test
    void citizen_blankNif_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest("Maria", "maria@x.pt", VALID_PWD, "  "));
    }

    // ------------------------------------------------------------------
    // JournalistRegistrationRequest
    // ------------------------------------------------------------------

    @Test
    void journalist_happyPath_setsRole() {
        JournalistRegistrationRequest req = new JournalistRegistrationRequest(
                "Pedro", "pedro@x.pt", VALID_PWD, "CP-1234");
        assertEquals(UserRole.JOURNALIST, req.getRole());
        assertEquals("CP-1234", req.getPressCardNumber());
    }

    @Test
    void journalist_blankPressCard_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new JournalistRegistrationRequest("Pedro", "pedro@x.pt", VALID_PWD, " "));
    }

    // ------------------------------------------------------------------
    // PoliticalAgentRegistrationRequest
    // ------------------------------------------------------------------

    @Test
    void politicalAgent_happyPath_setsAllFields() {
        Institution acme = new Institution("Acme", InstitutionType.COMPANY);
        PoliticalAgentRegistrationRequest req = new PoliticalAgentRegistrationRequest(
                "Ana", "ana@x.pt", VALID_PWD, "987654322", PoliticalRole.DEPUTY, acme, LocalDate.of(2024, 1, 1));

        assertEquals(UserRole.POLITICAL_AGENT, req.getRole());
        assertEquals("987654322", req.getNationalIdNumber());
        assertEquals(PoliticalRole.DEPUTY, req.getPoliticalRole());
        assertSame(acme, req.getElectedAt());
    }

    @Test
    void politicalAgent_nullNif_throws() {
        Institution acme = new Institution("Acme", InstitutionType.COMPANY);
        assertThrows(IllegalArgumentException.class,
                () -> new PoliticalAgentRegistrationRequest("Ana", "ana@x.pt", VALID_PWD,
                        null, PoliticalRole.DEPUTY, acme, LocalDate.of(2024, 1, 1)));
    }

    @Test
    void politicalAgent_nullRole_throws() {
        Institution acme = new Institution("Acme", InstitutionType.COMPANY);
        assertThrows(IllegalArgumentException.class,
                () -> new PoliticalAgentRegistrationRequest("Ana", "ana@x.pt", VALID_PWD,
                        "987654322", null, acme, LocalDate.of(2024, 1, 1)));
    }

    @Test
    void politicalAgent_nullInstitution_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new PoliticalAgentRegistrationRequest("Ana", "ana@x.pt", VALID_PWD,
                        "987654322", PoliticalRole.DEPUTY, null, LocalDate.of(2024, 1, 1)));
    }

    // ------------------------------------------------------------------
    // Administrator / EthicsCommittee — basic happy paths
    // ------------------------------------------------------------------

    @Test
    void administrator_happyPath_setsRole() {
        AdministratorRegistrationRequest req = new AdministratorRegistrationRequest(
                "Boss", "boss@x.pt", VALID_PWD);
        assertEquals(UserRole.ADMINISTRATOR, req.getRole());
    }

    @Test
    void ethicsCommittee_happyPath_setsRole() {
        EthicsCommitteeRegistrationRequest req = new EthicsCommitteeRegistrationRequest(
                "Ana", "ana@etica.pt", VALID_PWD);
        assertEquals(UserRole.ETHICS_COMMITTEE_MEMBER, req.getRole());
    }

    // ------------------------------------------------------------------
    // Base class validation (delegated through subclasses)
    // ------------------------------------------------------------------

    @Test
    void name_null_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest(null, "x@x.pt", VALID_PWD, "111"));
    }

    @Test
    void email_null_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest("Maria", null, VALID_PWD, "111"));
    }

    @Test
    void password_BR15_tooShort_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest("Maria", "x@x.pt", "Ab1", "111"));
    }

    @Test
    void password_BR15_notAlphanumeric_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest("Maria", "x@x.pt", "ABC123!", "111"));
    }

    @Test
    void password_BR15_lessThanThreeCapitals_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest("Maria", "x@x.pt", "AB1234x", "111"));
    }

    @Test
    void password_BR15_lessThanTwoDigits_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new CitizenRegistrationRequest("Maria", "x@x.pt", "ABCDEF1", "111"));
    }

    // ------------------------------------------------------------------
    // State machine (BR03 / BR12)
    // ------------------------------------------------------------------

    @Test
    void approve_changesStatusAndStampsProcessedAt() {
        CitizenRegistrationRequest req = newCitizen();
        req.approve();
        assertEquals(RegistrationRequestStatus.APPROVED, req.getStatus());
        assertEquals(LocalDate.now(), req.getProcessedAt());
        assertNull(req.getRejectionReason());
    }

    @Test
    void approve_twice_throws() {
        CitizenRegistrationRequest req = newCitizen();
        req.approve();
        assertThrows(IllegalStateException.class, req::approve);
    }

    @Test
    void reject_withReason_changesStatusAndStoresReason() {
        CitizenRegistrationRequest req = newCitizen();
        req.reject("NIF inválido");
        assertEquals(RegistrationRequestStatus.REJECTED, req.getStatus());
        assertEquals("NIF inválido", req.getRejectionReason());
        assertEquals(LocalDate.now(), req.getProcessedAt());
    }

    @Test
    void reject_BR12_nullReason_throws() {
        CitizenRegistrationRequest req = newCitizen();
        assertThrows(IllegalArgumentException.class, () -> req.reject(null));
    }

    @Test
    void reject_BR12_blankReason_throws() {
        CitizenRegistrationRequest req = newCitizen();
        assertThrows(IllegalArgumentException.class, () -> req.reject("   "));
    }

    @Test
    void reject_alreadyProcessed_throws() {
        CitizenRegistrationRequest req = newCitizen();
        req.approve();
        assertThrows(IllegalStateException.class, () -> req.reject("late"));
    }

    @Test
    void isPending_true_initially() {
        assertTrue(newCitizen().isPending());
    }

    @Test
    void isPending_false_afterApprove() {
        CitizenRegistrationRequest req = newCitizen();
        req.approve();
        assertFalse(req.isPending());
    }

    private CitizenRegistrationRequest newCitizen() {
        return new CitizenRegistrationRequest("Maria", "maria@x.pt", VALID_PWD, "111222338");
    }
}
