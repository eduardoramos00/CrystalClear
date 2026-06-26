package pt.ipp.isep.dei.domain.declaration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DeclarationOfInterestsTest {

    private DeclarationOfInterests declaration;
    private PoliticalAgent agent;
    private Mandate mandate;
    private EthicsCommitteeMember validator;

    @BeforeEach
    void setUp() {
        declaration = new DeclarationOfInterests(); // Começa em DRAFT
        agent = new PoliticalAgent("Politico", "pol@gov.pt", "POL123abc", "123");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.now(), PoliticalRole.DEPUTY, parlamento, "Mandato");
        validator = new EthicsCommitteeMember("Ana", "ana@isep.pt", "ANA123abc");
    }

    @Test
    void ensureDeclarationStartsAsDraftAndInitializesSections() {
        assertEquals(DeclarationStatus.DRAFT, declaration.getStatus());
        assertNotNull(declaration.getAssetSection());
        assertNotNull(declaration.getIncomeSection());
    }

    @Test
    void ensureCannotModifyAfterSubmission() {
        declaration.submit(agent, mandate);

        assertThrows(IllegalStateException.class, () -> {
            declaration.setReferenceYear(2024);
        }, "Não pode alterar atributos após a submissão (DRAFT -> SUBMITTED).");
    }

    @Test
    void ensureValidationFlowWorks() {
        declaration.submit(agent, mandate);
        assertEquals(DeclarationStatus.SUBMITTED, declaration.getStatus());

        declaration.validateBy(validator);
        assertEquals(DeclarationStatus.VALIDATED, declaration.getStatus());
        assertEquals(validator, declaration.getValidatedBy());
    }

    @Test
    void ensureCannotRejectWithoutComments() {
        declaration.submit(agent, mandate);

        assertThrows(IllegalStateException.class, () -> {
            declaration.rejectBy(validator);
        }, "É obrigatório ter um comentário para rejeitar a declaração.");
    }

    @Test
    void ensureRejectWithCommentsWorks() {
        declaration.submit(agent, mandate);
        // Adiciona comentário (basta a secção ou item, passamos nulls pois é um comentário geral na secção de ativos)
        declaration.addComment(declaration.getAssetSection(), null, "Faltam recibos.", validator);

        declaration.rejectBy(validator);

        assertEquals(DeclarationStatus.REJECTED, declaration.getStatus());
        assertTrue(declaration.hasComments());
    }

    @Test
    void ensureCorrectsDeclaration_BR04() {
        DeclarationOfInterests prev = new DeclarationOfInterests();

        // Tentar corrigir sendo do tipo INITIAL (Deve falhar)
        declaration.setDeclarationType(DeclarationType.INITIAL);
        assertThrows(IllegalStateException.class, () -> {
            declaration.setCorrectsDeclaration(prev);
        }, "A BR04 dita que só declarações EXCEPTIONAL podem corrigir outras.");

        // Mudar para EXCEPTIONAL (Deve funcionar)
        declaration.setDeclarationType(DeclarationType.EXCEPTIONAL);
        declaration.setCorrectsDeclaration(prev);

        assertEquals(prev, declaration.getCorrectsDeclaration());
    }

    @Test
    void ensureSubmissionDateParsesCorrectly() {
        declaration.setSubmissionDate("2024-05-15");
        assertEquals(LocalDate.of(2024, 5, 15), declaration.getSubmissionDate());

        assertThrows(IllegalArgumentException.class, () -> {
            declaration.setSubmissionDate("data-invalida");
        });
    }
}