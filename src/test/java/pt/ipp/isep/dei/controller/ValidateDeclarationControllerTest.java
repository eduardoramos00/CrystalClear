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
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationCommentDTO;
import pt.ipp.isep.dei.dto.ValidationResultDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ValidateDeclarationController (US08).
 * AC1: declaração correcta → validada.
 * AC2: declaração incorrecta → rejeição com comentário obrigatório.
 */
public class ValidateDeclarationControllerTest {

    private DeclarationOfInterestsRepository repo;
    private EthicsCommitteeMember member;
    private PoliticalAgent agent;
    private Mandate mandate;
    private ValidateDeclarationController controller;

    @BeforeEach
    void setUp() {
        repo = new DeclarationOfInterestsRepository();
        member = new EthicsCommitteeMember("Maria Ética", "maria@etica.pt", "ETHics1A2");
        agent = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret1A2", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XIV Legislatura");
        agent.addMandate(mandate);

        controller = new ValidateDeclarationController(repo, member);
    }

    // ---------------------------------------------------------------
    // Construtor
    // ---------------------------------------------------------------

    @Test
    void construtor_repoNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                new ValidateDeclarationController(null, member));
    }

    @Test
    void construtor_memberNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                new ValidateDeclarationController(repo, null));
    }

    // ---------------------------------------------------------------
    // getSubmittedDeclarations
    // ---------------------------------------------------------------

    @Test
    void getSubmittedDeclarations_repositorioVazio_devolveListaVazia() {
        assertTrue(controller.getSubmittedDeclarations().isEmpty());
    }

    @Test
    void getSubmittedDeclarations_comUmaSubmetida_devolveUma() {
        repo.save(declaracaoSubmetida());

        assertEquals(1, controller.getSubmittedDeclarations().size());
    }

    @Test
    void getSubmittedDeclarations_naoDevolveDeclaracoesEmDraft() {
        repo.save(declaracaoValida()); // DRAFT — não deve aparecer

        assertTrue(controller.getSubmittedDeclarations().isEmpty());
    }

    // ---------------------------------------------------------------
    // getDeclarationDetails
    // ---------------------------------------------------------------

    @Test
    void getDeclarationDetails_indiceValido_devolveDec() {
        DeclarationOfInterests dec = declaracaoSubmetida();
        repo.save(dec);

        DeclarationOfInterests resultado = controller.getDeclarationDetails(0);

        assertEquals(dec, resultado);
    }

    @Test
    void getDeclarationDetails_indiceInvalido_lancaExcecao() {
        repo.save(declaracaoSubmetida());

        assertThrows(IllegalArgumentException.class, () ->
                controller.getDeclarationDetails(5));
    }

    @Test
    void getDeclarationDetails_indiceNegativo_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                controller.getDeclarationDetails(-1));
    }

    // ---------------------------------------------------------------
    // validateAsCorrect – AC1
    // ---------------------------------------------------------------

    @Test
    void validarComoCorreta_semSelecionar_lancaExcecao() {
        assertThrows(IllegalStateException.class, () ->
                controller.validateAsCorrect());
    }

    @Test
    void validarComoCorreta_aposSelecionar_ficaVALIDATED() {
        repo.save(declaracaoSubmetida());
        controller.getDeclarationDetails(0);

        ValidationResultDTO resultado = controller.validateAsCorrect();

        assertEquals(DeclarationStatus.VALIDATED, resultado.getStatus());
    }

    @Test
    void validarComoCorreta_limpaSelecaoApos() {
        repo.save(declaracaoSubmetida());
        controller.getDeclarationDetails(0);
        controller.validateAsCorrect();

        // selectedDeclaration foi limpo → segunda chamada deve lançar exceção
        assertThrows(IllegalStateException.class, () ->
                controller.validateAsCorrect());
    }

    // ---------------------------------------------------------------
    // validateAsIncorrect – AC2
    // ---------------------------------------------------------------

    @Test
    void validarComoIncorreta_semSelecionar_lancaExcecao() {
        List<DeclarationCommentDTO> comentarios = new ArrayList<>();
        assertThrows(IllegalStateException.class, () ->
                controller.validateAsIncorrect(comentarios));
    }

    @Test
    void validarComoIncorreta_comComentario_ficaREJECTED() {
        DeclarationOfInterests dec = declaracaoSubmetida();
        repo.save(dec);
        controller.getDeclarationDetails(0);

        List<DeclarationCommentDTO> comentarios = new ArrayList<>();
        comentarios.add(new DeclarationCommentDTO(dec.getIncomeSection(), null, "Valor errado"));

        ValidationResultDTO resultado = controller.validateAsIncorrect(comentarios);

        assertEquals(DeclarationStatus.REJECTED, resultado.getStatus());
    }

    @Test
    void validarComoIncorreta_semComentarios_lancaExcecao() {
        repo.save(declaracaoSubmetida());
        controller.getDeclarationDetails(0);

        assertThrows(IllegalArgumentException.class, () ->
                controller.validateAsIncorrect(new ArrayList<>()));
    }

    @Test
    void validarComoIncorreta_limpaSelecaoApos() {
        DeclarationOfInterests dec = declaracaoSubmetida();
        repo.save(dec);
        controller.getDeclarationDetails(0);

        List<DeclarationCommentDTO> comentarios = new ArrayList<>();
        comentarios.add(new DeclarationCommentDTO(dec.getIncomeSection(), null, "Falha nos dados"));
        controller.validateAsIncorrect(comentarios);

        // selectedDeclaration foi limpo → outra chamada deve lançar exceção
        assertThrows(IllegalStateException.class, () ->
                controller.validateAsIncorrect(comentarios));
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
}