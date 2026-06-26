package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.section.IncomeSection;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationCommentDTO;
import pt.ipp.isep.dei.dto.ValidationResultDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DeclarationValidationService (US08).
 * AC1: validação correcta → status VALIDATED.
 * AC2: rejeição → requer pelo menos um comentário.
 */
public class DeclarationValidationServiceTest {

    private DeclarationValidationService service;
    private EthicsCommitteeMember member;
    private PoliticalAgent agent;
    private Mandate mandate;

    @BeforeEach
    void setUp() {
        service = new DeclarationValidationService();
        member  = new EthicsCommitteeMember("Maria Ética", "maria@etica.pt", "ETHics1A2");
        agent   = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret1A2", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XIV Legislatura");
        agent.addMandate(mandate);
    }

    // ---------------------------------------------------------------
    // validateAsCorrect – AC1
    // ---------------------------------------------------------------

    @Test
    void validarComoCorreta_declaracaoSUBMITTED_ficaVALIDATED() {
        DeclarationOfInterests dec = declaracaoSubmetida();

        ValidationResultDTO resultado = service.validateAsCorrect(dec, member);

        assertEquals(DeclarationStatus.VALIDATED, resultado.getStatus());
        assertEquals(DeclarationStatus.VALIDATED, dec.getStatus());
    }

    @Test
    void validarComoCorreta_devolveMensagemComNomeDoMembro() {
        DeclarationOfInterests dec = declaracaoSubmetida();

        ValidationResultDTO resultado = service.validateAsCorrect(dec, member);

        assertTrue(resultado.getMessage().contains(member.getName()));
    }

    @Test
    void validarComoCorreta_declaracaoNaoSubmetida_lancaExcecao() {
        // Declaração ainda em DRAFT — não pode ser validada
        DeclarationOfInterests dec = declaracaoValida();

        assertThrows(IllegalStateException.class, () ->
                service.validateAsCorrect(dec, member));
    }

    @Test
    void validarComoCorreta_declaracaoNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                service.validateAsCorrect(null, member));
    }

    @Test
    void validarComoCorreta_declaracaoJaVALIDATED_lancaExcecao() {
        DeclarationOfInterests dec = declaracaoSubmetida();
        service.validateAsCorrect(dec, member); // primeira validação OK

        // Tentar validar novamente deve falhar
        assertThrows(IllegalStateException.class, () ->
                service.validateAsCorrect(dec, member));
    }

    // ---------------------------------------------------------------
    // validateAsIncorrect – AC2
    // ---------------------------------------------------------------

    @Test
    void validarComoIncorreta_comComentario_ficaREJECTED() {
        DeclarationOfInterests dec = declaracaoSubmetida();
        List<DeclarationCommentDTO> comentarios = comentariosValidos(dec);

        ValidationResultDTO resultado = service.validateAsIncorrect(dec, comentarios, member);

        assertEquals(DeclarationStatus.REJECTED, resultado.getStatus());
        assertEquals(DeclarationStatus.REJECTED, dec.getStatus());
    }

    @Test
    void validarComoIncorreta_semComentarios_lancaExcecao() {
        DeclarationOfInterests dec = declaracaoSubmetida();

        assertThrows(IllegalArgumentException.class, () ->
                service.validateAsIncorrect(dec, new ArrayList<>(), member));
    }

    @Test
    void validarComoIncorreta_comentariosNull_lancaExcecao() {
        DeclarationOfInterests dec = declaracaoSubmetida();

        assertThrows(IllegalArgumentException.class, () ->
                service.validateAsIncorrect(dec, null, member));
    }

    @Test
    void validarComoIncorreta_declaracaoNaoSubmetida_lancaExcecao() {
        DeclarationOfInterests dec = declaracaoValida(); // DRAFT
        List<DeclarationCommentDTO> comentarios = comentariosValidos(dec);

        assertThrows(IllegalStateException.class, () ->
                service.validateAsIncorrect(dec, comentarios, member));
    }

    @Test
    void validarComoIncorreta_devolveMensagemComNomeDoMembro() {
        DeclarationOfInterests dec = declaracaoSubmetida();

        ValidationResultDTO resultado = service.validateAsIncorrect(dec, comentariosValidos(dec), member);

        assertTrue(resultado.getMessage().contains(member.getName()));
    }

    @Test
    void validarComoIncorreta_contaComentariosCorrectamente() {
        DeclarationOfInterests dec = declaracaoSubmetida();
        List<DeclarationCommentDTO> doisComentarios = new ArrayList<>();
        IncomeSection secao = dec.getIncomeSection();
        doisComentarios.add(new DeclarationCommentDTO(secao, null, "Valor inconsistente"));
        doisComentarios.add(new DeclarationCommentDTO(secao, null, "Falta justificação"));

        ValidationResultDTO resultado = service.validateAsIncorrect(dec, doisComentarios, member);

        assertEquals(2, resultado.getNumberOfComments());
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private DeclarationOfInterests declaracaoValida() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-01-10");
        return d;
    }

    private DeclarationOfInterests declaracaoSubmetida() {
        DeclarationOfInterests d = declaracaoValida();
        d.submit(agent, mandate);
        return d;
    }

    private List<DeclarationCommentDTO> comentariosValidos(DeclarationOfInterests dec) {
        List<DeclarationCommentDTO> lista = new ArrayList<>();
        lista.add(new DeclarationCommentDTO(dec.getIncomeSection(), null, "Valor incorrecto"));
        return lista;
    }
}