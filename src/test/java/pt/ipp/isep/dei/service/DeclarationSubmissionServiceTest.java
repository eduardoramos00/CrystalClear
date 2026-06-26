package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.enums.*;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DeclarationSubmissionService (US06).
 * Testa o serviço de forma isolada, sem passar pelo controller.
 */
public class DeclarationSubmissionServiceTest {

    private DeclarationOfInterestsRepository repo;
    private DeclarationSubmissionService service;
    private PoliticalAgent agent;
    private Mandate mandate;

    @BeforeEach
    void setUp() {
        repo    = new DeclarationOfInterestsRepository();
        service = new DeclarationSubmissionService(repo);
        agent   = new PoliticalAgent("Ana Costa", "ana@gov.pt", "SECret1A2", "987654321");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XIV Legislatura");
        agent.addMandate(mandate);
    }

    // ---------------------------------------------------------------
    // Construtor
    // ---------------------------------------------------------------

    @Test
    void construtor_repositorioNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> new DeclarationSubmissionService(null));
    }

    // ---------------------------------------------------------------
    // validateDeclarationTypeForMandate – BR07
    // ---------------------------------------------------------------

    @Test
    void validarTipo_primeiraDeclaracaoNaoINITIAL_lancaExcecao() {
        // Nenhuma declaração existe ainda para este mandato
        assertThrows(IllegalStateException.class, () ->
                service.validateDeclarationTypeForMandate(agent, mandate, DeclarationType.REGULAR));
    }

    @Test
    void validarTipo_primeiraDeclaracaoINITIAL_naoPresentaErro() {
        // Não deve lançar exceção
        assertDoesNotThrow(() ->
                service.validateDeclarationTypeForMandate(agent, mandate, DeclarationType.INITIAL));
    }

    @Test
    void validarTipo_segundaDeclaracaoINITIAL_lancaExcecao() {
        // Simula que já existe uma declaração INITIAL submetida para este mandato
        DeclarationOfInterests existente = declaracaoValida(DeclarationType.INITIAL);
        existente.submit(agent, mandate);
        repo.save(existente);

        assertThrows(IllegalStateException.class, () ->
                service.validateDeclarationTypeForMandate(agent, mandate, DeclarationType.INITIAL));
    }

    @Test
    void validarTipo_segundaDeclaracaoREGULAR_naoPresentaErro() {
        DeclarationOfInterests existente = declaracaoValida(DeclarationType.INITIAL);
        existente.submit(agent, mandate);
        repo.save(existente);

        assertDoesNotThrow(() ->
                service.validateDeclarationTypeForMandate(agent, mandate, DeclarationType.REGULAR));
    }

    @Test
    void validarTipo_agentNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                service.validateDeclarationTypeForMandate(null, mandate, DeclarationType.INITIAL));
    }

    @Test
    void validarTipo_mandatoNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                service.validateDeclarationTypeForMandate(agent, null, DeclarationType.INITIAL));
    }

    @Test
    void validarTipo_tipoNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                service.validateDeclarationTypeForMandate(agent, mandate, null));
    }

    // ---------------------------------------------------------------
    // prepareDeclaration
    // ---------------------------------------------------------------

    @Test
    void prepararDeclaracao_dadosValidos_devolveDTOCorreto() {
        DeclarationOfInterests dec = declaracaoValida(DeclarationType.INITIAL);
        List<IncomeItem> rendimentos = List.of(rendimentoSimples());

        DeclarationSummaryDTO dto = service.prepareDeclaration(
                agent, mandate, dec, null,
                new ArrayList<>(), rendimentos, new ArrayList<>(), new ArrayList<>(),new ArrayList<>());

        assertNotNull(dto);
        assertEquals(DeclarationType.INITIAL, dto.getDeclarationType());
        assertEquals(1, dto.getIncomes().size());
    }

    @Test
    void prepararDeclaracao_declaracaoNull_lancaExcecao() {
        assertThrows(IllegalArgumentException.class, () ->
                service.prepareDeclaration(agent, mandate, null, null,
                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>()));
    }

    @Test
    void prepararDeclaracao_dataNula_lancaExcecao() {
        // Uma declaração sem data de submissão definida
        DeclarationOfInterests decSemData = new DeclarationOfInterests();
        decSemData.setDeclarationType(DeclarationType.INITIAL);
        decSemData.setReferenceYear(2024);
        // submissionDate não é definida propositadamente

        assertThrows(IllegalArgumentException.class, () ->
                service.prepareDeclaration(agent, mandate, decSemData, null,
                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>(), new ArrayList<>()));
    }

    @Test
    void prepararDeclaracao_EXCEPTIONAL_comDeclaracaoACorrigir_ligaAsDeclaracoes() {
        // Precisa primeiro de ter uma INITIAL
        DeclarationOfInterests initial = declaracaoValida(DeclarationType.INITIAL);
        initial.submit(agent, mandate);
        repo.save(initial);

        DeclarationOfInterests exceptional = new DeclarationOfInterests();
        exceptional.setDeclarationType(DeclarationType.EXCEPTIONAL);
        exceptional.setReferenceYear(2024);
        exceptional.setSubmissionDate("2024-06-01");

        service.prepareDeclaration(agent, mandate, exceptional, initial,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>(), new ArrayList<>());

        assertEquals(initial, exceptional.getCorrectsDeclaration());
    }

    // ---------------------------------------------------------------
    // submitPreparedDeclaration
    // ---------------------------------------------------------------

    @Test
    void submeterDeclaracao_semPrepararAntes_lancaExcecao() {
        assertThrows(IllegalStateException.class, () ->
                service.submitPreparedDeclaration(agent, mandate));
    }

    @Test
    void submeterDeclaracao_aposPreparar_ficaSUBMITTED() {
        DeclarationOfInterests dec = declaracaoValida(DeclarationType.INITIAL);
        service.prepareDeclaration(agent, mandate, dec, null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>(), new ArrayList<>());

        DeclarationOfInterests submetida = service.submitPreparedDeclaration(agent, mandate);

        assertEquals(DeclarationStatus.SUBMITTED, submetida.getStatus());
        assertEquals(agent, submetida.getSubmittedBy());
        assertEquals(mandate, submetida.getMandate());
    }

    @Test
    void submeterDeclaracao_duasVezesSeguidas_segundaLancaExcecao() {
        DeclarationOfInterests dec = declaracaoValida(DeclarationType.INITIAL);
        service.prepareDeclaration(agent, mandate, dec, null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>(), new ArrayList<>());
        service.submitPreparedDeclaration(agent, mandate);

        // O estado foi limpo — segunda chamada sem novo prepare deve falhar
        assertThrows(IllegalStateException.class, () ->
                service.submitPreparedDeclaration(agent, mandate));
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private DeclarationOfInterests declaracaoValida(DeclarationType tipo) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(tipo);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-01-10");
        return d;
    }

    private IncomeItem rendimentoSimples() {
        return new IncomeItem(
                new Money(50000.0, "EUR"),
                "Salário base",
                IncomeSource.SUPPORT_SUBSIDY,
                null,
                LocalDate.of(2024, 1, 1),
                null);
    }
}