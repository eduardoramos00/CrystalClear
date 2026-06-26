package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ConsultDeclarationService} — US07 acceptance criteria.
 */
class ConsultDeclarationServiceTest {

    private DeclarationOfInterestsRepository repo;
    private ConsultDeclarationService service;
    private PoliticalAgent agent;
    private PoliticalAgent otherAgent;
    private Mandate mandate;
    private EthicsCommitteeMember member;

    @BeforeEach
    void setUp() {
        repo = new DeclarationOfInterestsRepository();
        service = new ConsultDeclarationService(repo);
        agent = new PoliticalAgent("Joao", "joao@gov.pt", "JOA123sil", "111");
        otherAgent = new PoliticalAgent("Maria", "maria@gov.pt", "MAR123sil", "222");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XV");
        member = new EthicsCommitteeMember("Ana", "ana@etica.pt", "ANA123eti");
    }

    @Test
    void constructor_nullRepository_throws() {
        assertThrows(IllegalArgumentException.class, () -> new ConsultDeclarationService(null));
    }

    // AC1 — No submitted declarations.
    @Test
    void listSubmittedDeclarations_AC1_noDeclarations_returnsEmpty() {
        assertTrue(service.listSubmittedDeclarations(agent).isEmpty());
    }

    @Test
    void listSubmittedDeclarations_AC1_onlyDraft_returnsEmpty() {
        // A pure draft cannot be considered "submitted". The agent has never
        // sent anything to the Ethics Committee.
        DeclarationOfInterests draft = buildDeclaration(DeclarationType.INITIAL, 2024, "2024-03-15");
        // Notice: do NOT call submit(); status stays DRAFT.
        repo.save(draft);

        assertTrue(service.listSubmittedDeclarations(agent).isEmpty());
    }

    // AC2 — Under assessment → status reflected.
    @Test
    void listSubmittedDeclarations_AC2_submittedUnderReview_isIncludedAndKeepsStatus() {
        DeclarationOfInterests submitted = buildSubmitted(DeclarationType.INITIAL, 2024, "2024-03-15");
        repo.save(submitted);

        List<DeclarationOfInterests> result = service.listSubmittedDeclarations(agent);
        assertEquals(1, result.size());
        assertEquals(DeclarationStatus.SUBMITTED, result.get(0).getStatus());
    }

    @Test
    void listSubmittedDeclarations_includesValidated() {
        DeclarationOfInterests d = buildSubmitted(DeclarationType.INITIAL, 2024, "2024-03-15");
        d.validateBy(member);
        repo.save(d);

        List<DeclarationOfInterests> result = service.listSubmittedDeclarations(agent);
        assertEquals(1, result.size());
        assertEquals(DeclarationStatus.VALIDATED, result.get(0).getStatus());
    }

    @Test
    void listSubmittedDeclarations_includesRejected() {
        DeclarationOfInterests d = buildSubmitted(DeclarationType.INITIAL, 2024, "2024-03-15");
        d.addComment(d.getIncomeSection(), null, "Missing details.", member);
        d.rejectBy(member);
        repo.save(d);

        List<DeclarationOfInterests> result = service.listSubmittedDeclarations(agent);
        assertEquals(1, result.size());
        assertEquals(DeclarationStatus.REJECTED, result.get(0).getStatus());
    }

    @Test
    void listSubmittedDeclarations_filtersOtherAgents() {
        DeclarationOfInterests mine = buildSubmitted(DeclarationType.INITIAL, 2024, "2024-03-15");
        DeclarationOfInterests theirs = new DeclarationOfInterests();
        theirs.setDeclarationType(DeclarationType.INITIAL);
        theirs.setReferenceYear(2024);
        theirs.setSubmissionDate("2024-03-15");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        theirs.submit(otherAgent, new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.MAYOR, parlamento, "M1"));

        repo.save(mine);
        repo.save(theirs);

        List<DeclarationOfInterests> result = service.listSubmittedDeclarations(agent);
        assertEquals(1, result.size());
        assertSame(mine, result.get(0));
    }

    @Test
    void listSubmittedDeclarations_nullAgent_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.listSubmittedDeclarations(null));
    }

    @Test
    void getDeclarationDetail_returnsSummaryWithStatus() {
        DeclarationOfInterests d = buildSubmitted(DeclarationType.INITIAL, 2024, "2024-03-15");
        repo.save(d);

        DeclarationSummaryDTO summary = service.getDeclarationDetail(agent, d);

        assertEquals(DeclarationType.INITIAL, summary.getDeclarationType());
        assertEquals(2024, summary.getReferenceYear());
        assertEquals(LocalDate.of(2024, 3, 15), summary.getSubmissionDate());
        assertEquals(DeclarationStatus.SUBMITTED, summary.getStatus());
    }

    @Test
    void getDeclarationDetail_nullAgent_throws() {
        DeclarationOfInterests d = buildSubmitted(DeclarationType.INITIAL, 2024, "2024-03-15");
        assertThrows(IllegalArgumentException.class, () -> service.getDeclarationDetail(null, d));
    }

    @Test
    void getDeclarationDetail_nullDeclaration_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.getDeclarationDetail(agent, null));
    }

    @Test
    void getDeclarationDetail_draft_throws() {
        DeclarationOfInterests draft = buildDeclaration(DeclarationType.INITIAL, 2024, "2024-03-15");
        assertThrows(IllegalStateException.class, () -> service.getDeclarationDetail(agent, draft));
    }

    @Test
    void getDeclarationDetail_otherAgentsDeclaration_throws() {
        DeclarationOfInterests theirs = new DeclarationOfInterests();
        theirs.setDeclarationType(DeclarationType.INITIAL);
        theirs.setReferenceYear(2024);
        theirs.setSubmissionDate("2024-03-15");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        theirs.submit(otherAgent, new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.MAYOR, parlamento, "M1"));

        assertThrows(IllegalStateException.class, () -> service.getDeclarationDetail(agent, theirs));
    }

    private DeclarationOfInterests buildDeclaration(DeclarationType type, int year, String date) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(year);
        d.setSubmissionDate(date);
        return d;
    }

    private DeclarationOfInterests buildSubmitted(DeclarationType type, int year, String date) {
        DeclarationOfInterests d = buildDeclaration(type, year, date);
        d.submit(agent, mandate);
        return d;
    }
}
