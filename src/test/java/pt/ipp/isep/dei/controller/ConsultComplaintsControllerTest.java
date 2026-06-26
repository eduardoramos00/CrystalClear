package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.repository.ComplaintRepository;
import pt.ipp.isep.dei.repository.UserRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ConsultComplaintsController}, the read-only feature
 * that lets the Ethics Committee browse submitted complaints (US12).
 */
public class ConsultComplaintsControllerTest {

    private ComplaintRepository complaintRepo;
    private UserRepository userRepo;
    private ConsultComplaintsController controller;
    private Citizen citizen;
    private PoliticalAgent joao;
    private PoliticalAgent maria;
    private Mandate joaoMandate;
    private Mandate mariaMandate;

    @BeforeEach
    void setUp() {
        complaintRepo = new ComplaintRepository();
        userRepo = new UserRepository();

        citizen = new Citizen("Carlos", "c@c.pt", "CAR123car", "111222333");
        joao = new PoliticalAgent("Joao Silva", "j@g.pt", "SECret123", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        joaoMandate = new Mandate(LocalDate.now().minusYears(1), PoliticalRole.DEPUTY, parlamento, "XV");
        joao.addMandate(joaoMandate);

        maria = new PoliticalAgent("Maria Santos", "m@g.pt", "SECret123", "987654321");
        Institution governo = new Institution("Governo", InstitutionType.GOVERNMENT);
        mariaMandate = new Mandate(LocalDate.now().minusYears(2), PoliticalRole.MINISTER, governo, "Gov");
        maria.addMandate(mariaMandate);

        userRepo.save(citizen);
        userRepo.save(joao);
        userRepo.save(maria);

        controller = new ConsultComplaintsController(complaintRepo, userRepo);
    }

    private Complaint complaintAgainst(Mandate mandate, ComplaintCategory category) {
        return new Complaint("desc", LocalDate.now(), category, citizen,
                Collections.singletonList(mandate));
    }

    // Test 1 — empty repository returns an empty list.
    @Test
    void getAllComplaints_emptyRepository_returnsEmptyList() {
        assertTrue(controller.getAllComplaints().isEmpty());
    }

    // Test 2 — controller rejects null collaborators.
    @Test
    void controllerRejectsNullCollaborators() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultComplaintsController(null, userRepo));
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultComplaintsController(complaintRepo, null));
    }

    // Test 3 — getAllComplaints returns every saved complaint.
    @Test
    void getAllComplaints_returnsAllSavedComplaints() {
        Complaint c1 = complaintRepo.save(complaintAgainst(joaoMandate, ComplaintCategory.MISCONDUCT));
        Complaint c2 = complaintRepo.save(complaintAgainst(mariaMandate, ComplaintCategory.OMISSION_OF_INFORMATION));
        List<Complaint> all = controller.getAllComplaints();
        assertEquals(2, all.size());
        assertTrue(all.contains(c1));
        assertTrue(all.contains(c2));
    }

    // Test 4 — findAgentFor walks the user repository and returns the
    //          political agent that holds the given mandate.
    @Test
    void findAgentFor_returnsHoldingAgent() {
        assertEquals(joao, controller.findAgentFor(joaoMandate));
        assertEquals(maria, controller.findAgentFor(mariaMandate));
    }

    // Test 5 — findAgentFor returns null when the mandate is not held by
    //          anyone in the repository.
    @Test
    void findAgentFor_unknownMandate_returnsNull() {
        Institution governo = new Institution("Governo", InstitutionType.GOVERNMENT);
        Mandate orphan = new Mandate(LocalDate.now(), PoliticalRole.MAYOR, governo, "orphan");
        assertNull(controller.findAgentFor(orphan));
    }

    // Test 6 — findAgentFor handles a null mandate defensively.
    @Test
    void findAgentFor_nullMandate_returnsNull() {
        assertNull(controller.findAgentFor(null));
    }

    // Test 7 — the returned list is unmodifiable.
    @Test
    void getAllComplaints_returnedListIsUnmodifiable() {
        complaintRepo.save(complaintAgainst(joaoMandate, ComplaintCategory.MISCONDUCT));
        List<Complaint> all = controller.getAllComplaints();
        assertThrows(UnsupportedOperationException.class,
                () -> all.add(complaintAgainst(joaoMandate, ComplaintCategory.OTHER)));
    }
}
