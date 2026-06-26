package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.dto.ComplaintDTO;

import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ComplaintSubmissionService}, the place where AC1
 * (at least one referenced mandate must be active today) is enforced. AC4
 * (optionals not mandatory) and AC5 (attachment optional) are also covered
 * here because the service is what assembles the final {@link Complaint}.
 */
public class ComplaintSubmissionServiceTest {

    private ComplaintSubmissionService service;
    private Citizen citizen;
    private Mandate activeMandate;
    private Mandate pastMandate;
    private LocalDate dateInsideActive;
    private LocalDate dateInsidePast;

    @BeforeEach
    void setUp() {
        service = new ComplaintSubmissionService();
        citizen = new Citizen("Carlos Cidadao", "carlos@cidadao.pt", "CAR123car", "111222333");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Institution governo = new Institution("Governo", InstitutionType.GOVERNMENT);
        activeMandate = new Mandate(LocalDate.now().minusYears(1), PoliticalRole.DEPUTY, parlamento, "current");
        pastMandate = new Mandate(LocalDate.of(2010, 1, 1), PoliticalRole.DEPUTY, governo, "old");
        pastMandate.terminate(LocalDate.of(2014, 12, 31));
        dateInsideActive = LocalDate.now();
        dateInsidePast = LocalDate.of(2012, 5, 1);
    }

    // Test 1 — AC1 happy path: with a currently active mandate, the service
    //          returns a valid Complaint.
    @Test
    void submit_AC1_happyPath_returnsComplaint() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsideActive,
                ComplaintCategory.MISCONDUCT, Arrays.asList(activeMandate), null, null);
        Complaint c = service.submit(dto, citizen);
        assertNotNull(c);
        assertEquals(citizen, c.getSubmittedBy());
        assertEquals(1, c.getMandates().size());
    }

    // Test 2 — AC1: when no referenced mandate is currently active, the
    //          service rejects the submission.
    @Test
    void submit_AC1_noActiveMandateToday_throws() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsidePast,
                ComplaintCategory.MISCONDUCT, Arrays.asList(pastMandate), null, null);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.submit(dto, citizen));
        assertTrue(ex.getMessage().contains("AC1"));
    }

    // Test 3 — AC1: even with multiple mandates, at least one must be active
    //          today; if none is, the service still rejects.
    @Test
    void submit_AC1_mixedButNoneActive_throws() {
        Institution governo = new Institution("Governo", InstitutionType.GOVERNMENT);
        Mandate alsoPast = new Mandate(LocalDate.of(2000, 1, 1), PoliticalRole.MAYOR, governo, "older");
        alsoPast.terminate(LocalDate.of(2003, 1, 1));
        ComplaintDTO dto = new ComplaintDTO("desc", LocalDate.of(2002, 1, 1),
                ComplaintCategory.MISCONDUCT, Arrays.asList(pastMandate, alsoPast), null, null);
        assertThrows(IllegalStateException.class, () -> service.submit(dto, citizen));
    }

    // Test 4 — AC1: a mix of past and active mandates passes the check.
    @Test
    void submit_AC1_mixedWithOneActive_succeeds() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsideActive,
                ComplaintCategory.MISCONDUCT,
                Arrays.asList(pastMandate, activeMandate), null, null);
        Complaint c = service.submit(dto, citizen);
        assertEquals(2, c.getMandates().size());
    }

    // Test 5 — AC4: omitting both optional fields succeeds and they are null.
    @Test
    void submit_AC4_bothOptionalsOmitted_succeeds() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsideActive,
                ComplaintCategory.OTHER, Arrays.asList(activeMandate), null, null);
        Complaint c = service.submit(dto, citizen);
        assertNull(c.getReferenceNote());
        assertNull(c.getAttachment());
    }

    // Test 6 — AC4: reference note is optional but stored when supplied.
    @Test
    void submit_AC4_referenceNoteOptional() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsideActive,
                ComplaintCategory.OTHER, Arrays.asList(activeMandate),
                "Internal ref X42", null);
        Complaint c = service.submit(dto, citizen);
        assertEquals("Internal ref X42", c.getReferenceNote());
        assertNull(c.getAttachment());
    }

    // Test 7 — AC5: attachment is optional but stored when supplied.
    @Test
    void submit_AC5_attachmentOptional() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsideActive,
                ComplaintCategory.OTHER, Arrays.asList(activeMandate),
                null, "/tmp/proof.pdf");
        Complaint c = service.submit(dto, citizen);
        assertNull(c.getReferenceNote());
        assertEquals("/tmp/proof.pdf", c.getAttachment());
    }

    // Test 8 — AC5: a blank attachment path is treated as none provided.
    @Test
    void submit_AC5_attachmentBlankTreatedAsNull() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsideActive,
                ComplaintCategory.OTHER, Arrays.asList(activeMandate),
                null, "   ");
        Complaint c = service.submit(dto, citizen);
        assertNull(c.getAttachment());
    }

    // Test 9 — null DTO is rejected with IllegalArgumentException.
    @Test
    void submit_nullDto_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submit(null, citizen));
    }

    // Test 10 — null citizen is rejected with IllegalArgumentException.
    @Test
    void submit_nullCitizen_throws() {
        ComplaintDTO dto = new ComplaintDTO("desc", dateInsideActive,
                ComplaintCategory.OTHER, Arrays.asList(activeMandate), null, null);
        assertThrows(IllegalArgumentException.class,
                () -> service.submit(dto, null));
    }
}
