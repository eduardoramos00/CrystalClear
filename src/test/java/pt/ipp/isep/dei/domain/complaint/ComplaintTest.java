package pt.ipp.isep.dei.domain.complaint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.enums.ComplaintStatus;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Complaint} domain entity.
 * Covers AC2 (BR06), AC3 (category from enum), and BR13/BR14 (optionals).
 * AC1 is enforced at the service level and tested separately.
 */
public class ComplaintTest {

    private Citizen citizen;
    private Mandate activeMandate;
    private Mandate pastMandate;
    private List<Mandate> activeOnly;

    @BeforeEach
    void setUp() {
        citizen = new Citizen("Carlos Cidadao", "carlos@cidadao.pt", "CAR123car", "111222333");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        activeMandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XV");
        Institution governo = new Institution("Governo", InstitutionType.GOVERNMENT);
        pastMandate = new Mandate(LocalDate.of(2010, 1, 1), PoliticalRole.DEPUTY, governo, "XII");
        pastMandate.terminate(LocalDate.of(2014, 12, 31));
        activeOnly = Arrays.asList(activeMandate);
    }

    // Test 1 — happy path: all mandatory fields set produce a valid Complaint
    @Test
    void complaint_happyPath_createdWithOpenStatus() {
        Complaint c = new Complaint("Suspected misconduct.", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly);
        assertEquals(ComplaintStatus.OPEN, c.getStatus());
        assertEquals(citizen, c.getSubmittedBy());
        assertEquals(1, c.getMandates().size());
        assertEquals(LocalDate.now(), c.getSubmittedAt());
    }

    // Test 2 — null description is rejected.
    @Test
    void complaint_nullDescription_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Complaint(
                null, LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly));
    }

    // Test 3 — blank description is rejected.
    @Test
    void complaint_blankDescription_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Complaint(
                "   ", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly));
    }

    // Test 4 — null complaintDate is rejected.
    @Test
    void complaint_nullDate_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Complaint(
                "Some description", null,
                ComplaintCategory.MISCONDUCT, citizen, activeOnly));
    }

    // Test 5 — AC3: null category is rejected (category is mandatory).
    @Test
    void complaint_AC3_nullCategory_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Complaint(
                "Some description", LocalDate.of(2024, 6, 1),
                null, citizen, activeOnly));
    }

    // Test 6 — AC3: every category from the enum is accepted.
    @Test
    void complaint_AC3_categoryFromEnum_succeeds() {
        for (ComplaintCategory cat : ComplaintCategory.values()) {
            Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                    cat, citizen, activeOnly);
            assertEquals(cat, c.getCategory());
        }
    }

    // Test 7 — null citizen is rejected.
    @Test
    void complaint_nullCitizen_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Complaint(
                "Some description", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, null, activeOnly));
    }

    // Test 8 — null mandate list is rejected.
    @Test
    void complaint_nullMandates_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Complaint(
                "Some description", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, null));
    }

    // Test 9 — empty mandate list is rejected.
    @Test
    void complaint_emptyMandates_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Complaint(
                "Some description", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, new ArrayList<>()));
    }

    // Test 10 — AC2 / BR06: date outside all referenced mandates throws.
    @Test
    void complaint_AC2_dateOutsideAllMandates_throws_BR06() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Complaint("desc", LocalDate.of(2000, 1, 1),
                        ComplaintCategory.MISCONDUCT, citizen, activeOnly));
        assertTrue(ex.getMessage().contains("BR06"));
    }

    // Test 11 — AC2 / BR06: date on a past mandate that includes it is accepted.
    @Test
    void complaint_AC2_dateInsidePastMandate_isAccepted() {
        Complaint c = new Complaint("desc", LocalDate.of(2012, 5, 1),
                ComplaintCategory.MISCONDUCT, citizen, Arrays.asList(pastMandate));
        assertNotNull(c);
    }

    // Test 12 — BR14: reference note defaults to null when not provided.
    @Test
    void complaint_BR14_referenceNoteDefaultsToNull() {
        Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly);
        assertNull(c.getReferenceNote());
    }

    // Test 13 — BR13: attachment defaults to null when not provided.
    @Test
    void complaint_BR13_attachmentDefaultsToNull() {
        Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly);
        assertNull(c.getAttachment());
    }

    // Test 14 — BR14/BR13 via 7-arg constructor: blank optionals become null.
    @Test
    void complaint_sevenArg_blankOptionalsBecomeNull() {
        Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly, "   ", "  ");
        assertNull(c.getReferenceNote());
        assertNull(c.getAttachment());
    }

    // Test 15 — BR14/BR13 via 7-arg constructor: non-blank values are stored.
    @Test
    void complaint_sevenArg_nonBlankOptionalsAreStored() {
        Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly,
                "EC ref #42", "/tmp/file.pdf");
        assertEquals("EC ref #42", c.getReferenceNote());
        assertEquals("/tmp/file.pdf", c.getAttachment());
    }

    // Test 16 — addReferenceNote setter works for legacy callers.
    @Test
    void complaint_addReferenceNote_setsValue() {
        Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly);
        c.addReferenceNote("note");
        assertEquals("note", c.getReferenceNote());
    }

    // Test 17 — attachDocument setter works for legacy callers.
    @Test
    void complaint_attachDocument_setsValue() {
        Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly);
        c.attachDocument("/tmp/x.pdf");
        assertEquals("/tmp/x.pdf", c.getAttachment());
    }

    // Test 18 — mandates list is unmodifiable to outsiders.
    @Test
    void complaint_mandates_returnedAsUnmodifiable() {
        Complaint c = new Complaint("desc", LocalDate.of(2024, 6, 1),
                ComplaintCategory.MISCONDUCT, citizen, activeOnly);
        assertThrows(UnsupportedOperationException.class,
                () -> c.getMandates().add(activeMandate));
    }
}
