package pt.ipp.isep.dei;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.controller.ConsultIntegratedSituationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.IncomeSource;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.Journalist;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.dto.IntegratedSituationDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.repository.PoliticalAgentRepository;
import pt.ipp.isep.dei.repository.UserRepository;
import pt.ipp.isep.dei.service.IntegratedSituationService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end integration test for US09 wired through the real controller
 * and repositories — mirrors the team's existing integration test style.
 */
public class ConsultIntegratedSituationIntegrationTest {

    private UserRepository userRepo;
    private PoliticalAgentRepository agentRepo;
    private DeclarationOfInterestsRepository declarationRepo;
    private ConsultIntegratedSituationController controller;

    private PoliticalAgent joao;
    private PoliticalAgent maria;
    private EthicsCommitteeMember validator;
    private Mandate joaoMandate;
    private Mandate mariaMandate;
    private Institution assembleia;

    @BeforeEach
    void setUp() {
        userRepo = new UserRepository();
        agentRepo = new PoliticalAgentRepository(userRepo);
        declarationRepo = new DeclarationOfInterestsRepository();

        joao = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        assembleia = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        joaoMandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, assembleia, "XV");
        joao.addMandate(joaoMandate);

        maria = new PoliticalAgent("Maria Santos", "maria@gov.pt", "SECret123", "987654321");
        Institution governo = new Institution("Governo", InstitutionType.GOVERNMENT);
        mariaMandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.MINISTER, governo, "Government");
        maria.addMandate(mariaMandate);

        validator = new EthicsCommitteeMember("Ana Lima", "ana@etica.pt", "ANA123eti");
        userRepo.save(joao);
        userRepo.save(maria);
        userRepo.save(validator);

        assembleia = new Institution("Assembleia", InstitutionType.FOUNDATION);

        controller = new ConsultIntegratedSituationController(
                agentRepo, declarationRepo, new IntegratedSituationService());
    }

    private DeclarationOfInterests saveValidated(PoliticalAgent agent, Mandate mandate,
                                                 DeclarationType type, String submissionDate) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(2024);
        d.setSubmissionDate(submissionDate);
        d.submit(agent, mandate);
        d.validateBy(validator);
        declarationRepo.save(d);
        return d;
    }

    // Test 1 — registered agents are listed in alphabetical order.
    @Test
    void getAvailablePoliticalAgents_returnsAllAlphabetically() {
        List<PoliticalAgent> all = controller.getAvailablePoliticalAgents();
        assertEquals(2, all.size());
        assertEquals("Joao Silva", all.get(0).getName());
        assertEquals("Maria Santos", all.get(1).getName());
    }

    // Test 2 — non political-agent users (e.g. journalists) are not returned.
    @Test
    void getAvailablePoliticalAgents_excludesOtherRoles() {
        userRepo.save(new Journalist("Pedro", "pedro@media.pt", "PED123jor", "CP-1"));
        List<PoliticalAgent> all = controller.getAvailablePoliticalAgents();
        assertEquals(2, all.size());
    }

    // Test 3 — looking up by national identification number returns the snapshot.
    @Test
    void getIntegratedSituation_byNationalId_returnsSnapshot() {
        DeclarationOfInterests d = saveValidated(
                joao, joaoMandate, DeclarationType.INITIAL, "2024-03-15");
        d.getIncomeSection().addItem(new IncomeItem(
                new Money(4000, "EUR"), "Salary", IncomeSource.OTHER,
                assembleia, LocalDate.of(2024, 1, 1), null));

        IntegratedSituationDTO dto = controller.getIntegratedSituation(
                "123456789", LocalDate.of(2024, 6, 1));

        assertEquals("Joao Silva", dto.getAgentName());
        assertEquals(1, dto.getActiveIncomes().size());
        assertEquals(4000.0, dto.getTotalIncomeAmount());
    }

    // Test 4 — unknown national identification number raises IllegalArgumentException.
    @Test
    void getIntegratedSituation_unknownNationalId_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.getIntegratedSituation("0000",
                        LocalDate.of(2024, 6, 1)));
    }

    // Test 5 — null reference date is rejected.
    @Test
    void getIntegratedSituation_nullReferenceDate_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.getIntegratedSituation(joao, null));
    }

    // Test 6 — declarations belonging to other agents do not contaminate the snapshot.
    @Test
    void getIntegratedSituation_doesNotMixAgents() {
        DeclarationOfInterests mariaDecl = saveValidated(
                maria, mariaMandate, DeclarationType.INITIAL, "2024-03-15");
        mariaDecl.getAssetSection().addItem(new RealEstate(
                "Penthouse", AssetType.URBAN, "Av. Berna",
                new Municipality("Lisboa"), new Parish("Avenidas Novas", new Municipality("Lisboa")),
                new Money(500000, "EUR"), LocalDate.of(2020, 1, 1)));

        IntegratedSituationDTO dto = controller.getIntegratedSituation(
                joao, LocalDate.of(2024, 6, 1));

        assertTrue(dto.isEmpty());
        assertEquals(0, dto.getSourceDeclarationCount());
    }

    // Test 7 — an agent without validated declarations produces an empty snapshot.
    @Test
    void getIntegratedSituation_noDeclarations_returnsEmptySnapshot() {
        IntegratedSituationDTO dto = controller.getIntegratedSituation(
                joao, LocalDate.of(2024, 6, 1));
        assertTrue(dto.isEmpty());
        assertEquals("Joao Silva", dto.getAgentName());
        assertEquals(LocalDate.of(2024, 6, 1), dto.getReferenceDate());
    }

    // Test 8 — controller arguments are validated.
    @Test
    void controllerRejectsNullCollaborators() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultIntegratedSituationController(
                        null, declarationRepo, new IntegratedSituationService()));
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultIntegratedSituationController(
                        agentRepo, null, new IntegratedSituationService()));
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultIntegratedSituationController(
                        agentRepo, declarationRepo, null));
    }

    // Test 9 — the declaration repository correctly filters validated declarations
    //          for the requested agent.
    @Test
    void declarationRepository_findValidatedByAgent_filtersCorrectly() {
        DeclarationOfInterests joaoDecl = saveValidated(
                joao, joaoMandate, DeclarationType.INITIAL, "2024-03-15");
        saveValidated(maria, mariaMandate, DeclarationType.INITIAL, "2024-03-15");

        // a submitted-but-not-validated declaration for Joao
        DeclarationOfInterests pending = new DeclarationOfInterests();
        pending.setDeclarationType(DeclarationType.REGULAR);
        pending.setReferenceYear(2025);
        pending.setSubmissionDate("2025-01-15");
        pending.submit(joao, joaoMandate);
        declarationRepo.save(pending);

        List<DeclarationOfInterests> joaoValidated =
                declarationRepo.findValidatedByAgent(joao);
        assertEquals(1, joaoValidated.size());
        assertSame(joaoDecl, joaoValidated.get(0));
    }

    // Test 10 — PoliticalAgentRepository rejects a blank national id.
    @Test
    void politicalAgentRepository_blankNationalId_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> agentRepo.findByNationalId(""));
        assertThrows(IllegalArgumentException.class,
                () -> agentRepo.findByNationalId(null));
    }

    // Test 11 — findByAgent returns declarations of every status for the
    //          target agent (used by the Ethics Committee timeline view).
    @Test
    void findByAgent_returnsAllStatuses() {
        DeclarationOfInterests validated = saveValidated(
                joao, joaoMandate, DeclarationType.INITIAL, "2024-03-15");

        DeclarationOfInterests submittedOnly = new DeclarationOfInterests();
        submittedOnly.setDeclarationType(DeclarationType.REGULAR);
        submittedOnly.setReferenceYear(2025);
        submittedOnly.setSubmissionDate("2025-01-15");
        submittedOnly.submit(joao, joaoMandate);
        declarationRepo.save(submittedOnly);

        DeclarationOfInterests rejected = new DeclarationOfInterests();
        rejected.setDeclarationType(DeclarationType.EXCEPTIONAL);
        rejected.setReferenceYear(2025);
        rejected.setSubmissionDate("2025-05-10");
        rejected.setCorrectsDeclaration(validated);
        rejected.submit(joao, joaoMandate);
        rejected.addComment(rejected.getIncomeSection(), null,
                "Inconsistent income.", validator);
        rejected.rejectBy(validator);
        declarationRepo.save(rejected);

        List<DeclarationOfInterests> all = declarationRepo.findByAgent(joao);
        assertEquals(3, all.size());
        assertTrue(all.contains(validated));
        assertTrue(all.contains(submittedOnly));
        assertTrue(all.contains(rejected));
    }

    // Test 12 — findByAgent does not return declarations submitted by
    //          other political agents.
    @Test
    void findByAgent_excludesOtherAgents() {
        saveValidated(joao, joaoMandate, DeclarationType.INITIAL, "2024-03-15");
        saveValidated(maria, mariaMandate, DeclarationType.INITIAL, "2024-03-15");

        List<DeclarationOfInterests> joaoDecls = declarationRepo.findByAgent(joao);
        assertEquals(1, joaoDecls.size());
        assertSame(joao, joaoDecls.get(0).getSubmittedBy());
    }

    // Test 13 — getAllDeclarationsByAgent returns the timeline sorted
    //          chronologically by submissionDate.
    @Test
    void getAllDeclarationsByAgent_sortedChronologically() {
        // Save deliberately out of order.
        saveValidated(joao, joaoMandate, DeclarationType.REGULAR, "2025-01-10");
        saveValidated(joao, joaoMandate, DeclarationType.INITIAL, "2024-03-15");
        saveValidated(joao, joaoMandate, DeclarationType.EXCEPTIONAL, "2024-09-01");

        List<DeclarationOfInterests> timeline =
                controller.getAllDeclarationsByAgent(joao);
        assertEquals(3, timeline.size());
        assertEquals(LocalDate.of(2024, 3, 15), timeline.get(0).getSubmissionDate());
        assertEquals(LocalDate.of(2024, 9, 1), timeline.get(1).getSubmissionDate());
        assertEquals(LocalDate.of(2025, 1, 10), timeline.get(2).getSubmissionDate());
    }

    // Test 14 — findByAgent and getAllDeclarationsByAgent reject a null
    //          agent argument.
    @Test
    void findByAgent_nullAgent_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> declarationRepo.findByAgent(null));
        assertThrows(IllegalArgumentException.class,
                () -> controller.getAllDeclarationsByAgent(null));
    }
}
