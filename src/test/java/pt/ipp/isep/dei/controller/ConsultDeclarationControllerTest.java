package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test between the US07 controller and its service.
 */
class ConsultDeclarationControllerTest {

    private DeclarationOfInterestsRepository repo;
    private PoliticalAgent agent;
    private Mandate mandate;
    private ConsultDeclarationController controller;

    @BeforeEach
    void setUp() {
        repo = new DeclarationOfInterestsRepository();
        agent = new PoliticalAgent("Joao", "joao@gov.pt", "JOA123sil", "111");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XV");
        controller = new ConsultDeclarationController(repo, agent);
    }

    @Test
    void constructor_nullAgent_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultDeclarationController(repo, null));
    }

    @Test
    void listSubmittedDeclarations_empty_returnsEmpty() {
        assertTrue(controller.listSubmittedDeclarations().isEmpty());
    }

    @Test
    void listSubmittedDeclarations_returnsSubmitted() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2024-03-15");
        d.submit(agent, mandate);
        repo.save(d);

        List<DeclarationOfInterests> result = controller.listSubmittedDeclarations();
        assertEquals(1, result.size());
        assertEquals(DeclarationStatus.SUBMITTED, result.get(0).getStatus());
    }

    @Test
    void getDeclarationDetail_buildsSummary() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2024-03-15");
        d.submit(agent, mandate);
        repo.save(d);

        DeclarationSummaryDTO summary = controller.getDeclarationDetail(d);
        assertEquals(DeclarationStatus.SUBMITTED, summary.getStatus());
        assertEquals(2024, summary.getReferenceYear());
    }
}
