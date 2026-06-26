package pt.ipp.isep.dei;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.controller.SubmitComplaintController;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.Journalist;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.ComplaintDTO;
import pt.ipp.isep.dei.repository.ComplaintRepository;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.ComplaintSubmissionService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end integration test for US12 wired through the real controller,
 * service and in-memory repositories.
 */
public class SubmitComplaintIntegrationTest {

    private UserRepository userRepo;
    private ComplaintRepository complaintRepo;
    private SubmitComplaintController controller;

    private Citizen citizen;
    private PoliticalAgent agent;
    private Mandate activeMandate;

    @BeforeEach
    void setUp() {
        userRepo = new UserRepository();
        complaintRepo = new ComplaintRepository();

        citizen = new Citizen("Carlos Cidadao", "carlos@cidadao.pt", "CAR123car", "111222333");
        agent = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        Institution parlamento = new Institution("Parlamento", InstitutionType.PARLIAMENT);
        activeMandate = new Mandate(LocalDate.now().minusYears(1), PoliticalRole.DEPUTY, parlamento, "current");
        agent.addMandate(activeMandate);

        userRepo.save(citizen);
        userRepo.save(agent);

        controller = new SubmitComplaintController(
                complaintRepo, userRepo, new ComplaintSubmissionService(), citizen);
    }

    // Test 1 — getPoliticalAgents returns only PoliticalAgent users.
    @Test
    void getPoliticalAgents_returnsOnlyPoliticalAgents() {
        userRepo.save(new Journalist("Pedro", "p@m.pt", "PED123jor", "CP-1"));
        List<PoliticalAgent> all = controller.getPoliticalAgents();
        assertEquals(1, all.size());
        assertEquals(agent, all.get(0));
    }

    // Test 2 — getMandatesForAgent returns the agent's mandates.
    @Test
    void getMandatesForAgent_returnsAllMandates() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Mandate second = new Mandate(LocalDate.of(2020, 1, 1), PoliticalRole.MINISTER, parlamento, "old");
        second.terminate(LocalDate.of(2022, 12, 31));
        agent.addMandate(second);
        List<Mandate> mandates = controller.getMandatesForAgent(agent);
        assertEquals(2, mandates.size());
    }

    // Test 3 — happy path: a valid DTO is persisted as a Complaint.
    @Test
    void submitComplaint_happyPath_persistsComplaint() {
        ComplaintDTO dto = new ComplaintDTO("Suspected omission.", LocalDate.now(),
                ComplaintCategory.OMISSION_OF_INFORMATION,
                Arrays.asList(activeMandate), null, null);
        Complaint c = controller.submitComplaint(dto);
        assertNotNull(c);
        assertEquals(1, complaintRepo.findAll().size());
        assertEquals(c, complaintRepo.findAll().get(0));
        assertEquals(citizen, c.getSubmittedBy());
    }

    // Test 4 — controller rejects null collaborators.
    @Test
    void controllerRejectsNullCollaborators() {
        assertThrows(IllegalArgumentException.class,
                () -> new SubmitComplaintController(null, userRepo,
                        new ComplaintSubmissionService(), citizen));
        assertThrows(IllegalArgumentException.class,
                () -> new SubmitComplaintController(complaintRepo, null,
                        new ComplaintSubmissionService(), citizen));
        assertThrows(IllegalArgumentException.class,
                () -> new SubmitComplaintController(complaintRepo, userRepo,
                        null, citizen));
        assertThrows(IllegalArgumentException.class,
                () -> new SubmitComplaintController(complaintRepo, userRepo,
                        new ComplaintSubmissionService(), null));
    }

    // Test 5 — repository can look up complaints by submitting citizen.
    @Test
    void findBySubmittedBy_returnsThatCitizensComplaints() {
        Citizen other = new Citizen("Ana", "a@c.pt", "ANA123ana", "999888777");
        userRepo.save(other);

        ComplaintDTO dto = new ComplaintDTO("desc", LocalDate.now(),
                ComplaintCategory.MISCONDUCT, Arrays.asList(activeMandate), null, null);
        controller.submitComplaint(dto);

        assertEquals(1, complaintRepo.findBySubmittedBy(citizen).size());
        assertEquals(0, complaintRepo.findBySubmittedBy(other).size());
    }

    // Test 6 — AC1 propagates through the controller: an inactive mandate
    //          alone causes the controller to reject the submission.
    @Test
    void submitComplaint_AC1_inactiveOnly_throws() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Mandate past = new Mandate(LocalDate.of(2010, 1, 1), PoliticalRole.DEPUTY, parlamento, "old");
        past.terminate(LocalDate.of(2014, 12, 31));
        ComplaintDTO dto = new ComplaintDTO("desc", LocalDate.of(2012, 6, 1),
                ComplaintCategory.MISCONDUCT, Arrays.asList(past), null, null);
        assertThrows(IllegalStateException.class, () -> controller.submitComplaint(dto));
        assertEquals(0, complaintRepo.findAll().size());
    }

    // Test 7 — AC2 / BR06 propagates: a date outside every mandate is
    //          rejected even when AC1 would pass.
    @Test
    void submitComplaint_AC2_dateOutsideMandate_throws() {
        ComplaintDTO dto = new ComplaintDTO("desc", LocalDate.of(1990, 1, 1),
                ComplaintCategory.MISCONDUCT, Arrays.asList(activeMandate), null, null);
        assertThrows(IllegalArgumentException.class, () -> controller.submitComplaint(dto));
        assertEquals(0, complaintRepo.findAll().size());
    }

    // Test 8 — ComplaintRepository rejects null saves and null lookups.
    @Test
    void repositoryArgumentValidation() {
        assertThrows(IllegalArgumentException.class, () -> complaintRepo.save(null));
        assertThrows(IllegalArgumentException.class,
                () -> complaintRepo.findBySubmittedBy(null));
    }
}
