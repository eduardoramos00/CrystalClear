package pt.ipp.isep.dei;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.controller.ComplaintAssessmentController;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.*;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.repository.ComplaintRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ComplaintAssessmentIntegrationTest {

    private ComplaintRepository complaintRepo;
    private EthicsCommitteeMember member;
    private Citizen citizen;
    private Mandate activeMandate;

    @BeforeEach
    void setUp() {
        complaintRepo = new ComplaintRepository();
        member = new EthicsCommitteeMember("Sofia Ética", "sofia@ethics.pt", "AbcDE12");
        citizen = new Citizen("João Silva", "joao@citizen.pt", "AbcDE12", "12345678");

        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        activeMandate = new Mandate(
                LocalDate.of(2020, 1, 1),
                PoliticalRole.MAYOR, parlamento,
                "Mandate for testing");
    }

    private ComplaintAssessmentController controller() {
        return new ComplaintAssessmentController(complaintRepo, member);
    }

    private Complaint addComplaint() {
        Complaint c = new Complaint(
                "Suspeita de conflito de interesses.",
                LocalDate.of(2024, 6, 15),
                ComplaintCategory.CONFLICT_OF_INTEREST,
                citizen,
                List.of(activeMandate));
        complaintRepo.save(c);
        return c;
    }

    // ── Listagem ──────────────────────────────────────────────────────────────

    @Test
    void semComplaints_listaNaoFechadaVazia() {
        assertTrue(controller().getNonClosedComplaints().isEmpty());
    }

    @Test
    void complaintOpen_apareceNaListaNaoFechada() {
        addComplaint();
        assertEquals(1, controller().getNonClosedComplaints().size());
    }

    @Test
    void complaintClosed_naoApareceNaListaNaoFechada() {
        Complaint c = addComplaint();
        c.assess(ComplaintAssessmentResult.VALID, null, member);
        assertTrue(controller().getNonClosedComplaints().isEmpty());
    }

    // ── Seleção ───────────────────────────────────────────────────────────────

    @Test
    void selecionarIndiceValido_retornaComplaintCorreto() {
        Complaint c = addComplaint();
        Complaint selected = controller().selectComplaint(0);
        assertEquals(c.getDescription(), selected.getDescription());
    }

    @Test
    void selecionarIndiceInvalido_lancaExcecao() {
        addComplaint();
        assertThrows(IndexOutOfBoundsException.class,
                () -> controller().selectComplaint(5));
    }

    // ── Avaliação VALID ───────────────────────────────────────────────────────

    @Test
    void avaliarComoValid_estadoPassaAClosed() {
        addComplaint();
        ComplaintAssessmentController ctrl = controller();
        ctrl.selectComplaint(0);
        ctrl.assess(ComplaintAssessmentResult.VALID, null);

        Complaint assessed = complaintRepo.findAll().get(0);
        assertEquals(ComplaintStatus.CLOSED, assessed.getStatus());
        assertEquals(ComplaintAssessmentResult.VALID, assessed.getAssessmentResult());
        assertNull(assessed.getAssessmentReason());
    }

    @Test
    void avaliarComoValid_assessedByEAssessedAtPreenchidos() {
        addComplaint();
        ComplaintAssessmentController ctrl = controller();
        ctrl.selectComplaint(0);
        ctrl.assess(ComplaintAssessmentResult.VALID, null);

        Complaint assessed = complaintRepo.findAll().get(0);
        assertNotNull(assessed.getAssessedAt());
        assertEquals(member.getName(), assessed.getAssessedBy().getName());
    }

    // ── Avaliação INVALID ─────────────────────────────────────────────────────

    @Test
    void avaliarComoInvalid_comMotivo_estadoPassaAClosed() {
        addComplaint();
        ComplaintAssessmentController ctrl = controller();
        ctrl.selectComplaint(0);
        ctrl.assess(ComplaintAssessmentResult.INVALID, "Sem evidências concretas.");

        Complaint assessed = complaintRepo.findAll().get(0);
        assertEquals(ComplaintStatus.CLOSED, assessed.getStatus());
        assertEquals(ComplaintAssessmentResult.INVALID, assessed.getAssessmentResult());
        assertEquals("Sem evidências concretas.", assessed.getAssessmentReason());
    }

    // ── BR25 — não pode reavalisar complaint já CLOSED ────────────────────────

    @Test
    void avaliarComplaintJaClosed_lancaExcecaoBR25() {
        addComplaint();
        ComplaintAssessmentController ctrl = controller();
        ctrl.selectComplaint(0);
        ctrl.assess(ComplaintAssessmentResult.VALID, null);

        // tentar reavaliar a mesma complaint
        Complaint closed = complaintRepo.findAll().get(0);
        assertThrows(IllegalStateException.class,
                () -> closed.assess(ComplaintAssessmentResult.INVALID, "Motivo", member));
    }

    // ── BR26 — motivo obrigatório quando INVALID ──────────────────────────────

    @Test
    void avaliarComoInvalid_semMotivo_lancaExcecaoBR26() {
        addComplaint();
        ComplaintAssessmentController ctrl = controller();
        ctrl.selectComplaint(0);
        assertThrows(IllegalArgumentException.class,
                () -> ctrl.assess(ComplaintAssessmentResult.INVALID, ""));
    }

    @Test
    void avaliarComoInvalid_motivoNull_lancaExcecaoBR26() {
        addComplaint();
        ComplaintAssessmentController ctrl = controller();
        ctrl.selectComplaint(0);
        assertThrows(IllegalArgumentException.class,
                () -> ctrl.assess(ComplaintAssessmentResult.INVALID, null));
    }

    // ── Guard ─────────────────────────────────────────────────────────────────

    @Test
    void avaliarSemSelecionar_lancaExcecao() {
        assertThrows(IllegalStateException.class,
                () -> controller().assess(ComplaintAssessmentResult.VALID, null));
    }
}
