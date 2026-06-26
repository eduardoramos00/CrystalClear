package pt.ipp.isep.dei.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.*;
import pt.ipp.isep.dei.service.LocationService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SubmitDeclarationController (US06).
 * Cada teste cobre um comportamento concreto do controller.
 */
public class SubmitDeclarationControllerTest {

    private InstitutionRepository institutionRepo;
    private FunctionRepository functionRepo;
    private DeclarationOfInterestsRepository declarationRepo;
    private PoliticalAgent agent;
    private Mandate mandate;
    private SubmitDeclarationController controller;

    @BeforeEach
    void setUp() {
        institutionRepo = new InstitutionRepository();
        functionRepo    = new FunctionRepository();
        declarationRepo = new DeclarationOfInterestsRepository();

        agent   = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret1A2", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XIV Legislatura");
        agent.addMandate(mandate);

        institutionRepo.save(new Institution("Parlamento", InstitutionType.INSTITUTE));
        institutionRepo.save(new Institution("Acme SA",    InstitutionType.COMPANY));
        functionRepo.save(new Function("Deputado"));

        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());

        controller = new SubmitDeclarationController(institutionRepo, functionRepo, declarationRepo, agent, locationService);
    }

    // ---------------------------------------------------------------
    // Construtor – validações de null
    // ---------------------------------------------------------------

    @Test
    void construtor_institutionRepoNull_lancaExcecao() {
        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        assertThrows(IllegalArgumentException.class, () ->
                new SubmitDeclarationController(null, functionRepo, declarationRepo, agent, locationService));
    }

    @Test
    void construtor_functionRepoNull_lancaExcecao() {
        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        assertThrows(IllegalArgumentException.class, () ->
                new SubmitDeclarationController(institutionRepo, null, declarationRepo, agent, locationService));
    }

    @Test
    void construtor_declarationRepoNull_lancaExcecao() {
        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        assertThrows(IllegalArgumentException.class, () ->
                new SubmitDeclarationController(institutionRepo, functionRepo, null, agent, locationService));
    }

    @Test
    void construtor_agentNull_lancaExcecao() {
        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        assertThrows(IllegalArgumentException.class, () ->
                new SubmitDeclarationController(institutionRepo, functionRepo, declarationRepo, null, locationService));
    }

    // ---------------------------------------------------------------
    // getAgentMandates / getInstitutions / getFunctions
    // ---------------------------------------------------------------

    @Test
    void getAgentMandates_devolveMandatosDoAgente() {
        List<Mandate> mandates = controller.getAgentMandates();
        assertEquals(1, mandates.size());
        assertEquals(mandate, mandates.get(0));
    }

    @Test
    void getInstitutions_devolveTodas() {
        assertEquals(2, controller.getInstitutions().size());
    }

    @Test
    void getFunctions_devolveTodas() {
        assertEquals(1, controller.getFunctions().size());
    }

    // ---------------------------------------------------------------
    // validateDeclarationType – BR07
    // ---------------------------------------------------------------

    @Test
    void validarTipo_primeiraDeclaracaoINITIAL_naoPresentaErro() {
        assertDoesNotThrow(() ->
                controller.validateDeclarationType(mandate, DeclarationType.INITIAL));
    }

    @Test
    void validarTipo_primeiraDeclaracaoREGULAR_lancaExcecao() {
        assertThrows(IllegalStateException.class, () ->
                controller.validateDeclarationType(mandate, DeclarationType.REGULAR));
    }

    // ---------------------------------------------------------------
    // prepareDeclarationSummary
    // ---------------------------------------------------------------

    @Test
    void prepararResumo_declaracaoINITIAL_devolveDTOComStatusDRAFT() {
        DeclarationSummaryDTO dto = controller.prepareDeclarationSummary(
                mandate,
                declaracaoValida(DeclarationType.INITIAL),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>());

        assertNotNull(dto);
        assertEquals(DeclarationType.INITIAL, dto.getDeclarationType());
        // A declaração ainda não foi submetida — status é DRAFT
        assertEquals(DeclarationStatus.DRAFT, dto.getStatus());
    }

    @Test
    void prepararResumo_semSeccoes_devolveListasVazias() {
        DeclarationSummaryDTO dto = controller.prepareDeclarationSummary(
                mandate,
                declaracaoValida(DeclarationType.INITIAL),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>());

        assertTrue(dto.getPositions().isEmpty());
        assertTrue(dto.getIncomes().isEmpty());
        assertTrue(dto.getAssets().isEmpty());
        assertTrue(dto.getParticipations().isEmpty());
    }

    // ---------------------------------------------------------------
    // confirmSubmission
    // ---------------------------------------------------------------

    @Test
    void confirmarSubmissao_semPrepararAntes_lancaExcecao() {
        assertThrows(IllegalStateException.class, () ->
                controller.confirmSubmission());
    }

    @Test
    void confirmarSubmissao_aposPreparar_devolveDTOcomStatusSUBMITTED() {
        controller.prepareDeclarationSummary(
                mandate,
                declaracaoValida(DeclarationType.INITIAL),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>());

        DeclarationSummaryDTO resultado = controller.confirmSubmission();

        assertNotNull(resultado);
        assertEquals(DeclarationStatus.SUBMITTED, resultado.getStatus());
    }

    @Test
    void confirmarSubmissao_guardaNoRepositorio() {
        controller.prepareDeclarationSummary(
                mandate,
                declaracaoValida(DeclarationType.INITIAL),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>(), new ArrayList<>());
        controller.confirmSubmission();

        assertEquals(1, declarationRepo.findAll().size());
    }

    @Test
    void confirmarSubmissao_duasVezesSeguidas_segundaLancaExcecao() {
        controller.prepareDeclarationSummary(
                mandate,
                declaracaoValida(DeclarationType.INITIAL),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),new ArrayList<>(), new ArrayList<>());
        controller.confirmSubmission();

        // Estado limpo — segunda confirmação sem novo prepare deve falhar
        assertThrows(IllegalStateException.class, () ->
                controller.confirmSubmission());
    }

    // ---------------------------------------------------------------
    // getDeclarationsToCorrect
    // ---------------------------------------------------------------

    @Test
    void getDeclaracoesParaCorrigir_semDeclaracoes_devolveListaVazia() {
        List<DeclarationOfInterests> lista = controller.getDeclarationsToCorrect(mandate);
        assertTrue(lista.isEmpty());
    }

    @Test
    void getDeclaracoesParaCorrigir_comDeclaracaoSubmetida_devolveUma() {
        // Submete uma declaração directamente no repo para simular histórico
        DeclarationOfInterests existente = declaracaoValida(DeclarationType.INITIAL);
        existente.submit(agent, mandate);
        declarationRepo.save(existente);

        List<DeclarationOfInterests> lista = controller.getDeclarationsToCorrect(mandate);
        assertEquals(1, lista.size());
    }

    // ---------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------

    private DeclarationOfInterests declaracaoValida(DeclarationType tipo) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(tipo);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-01-10");
        return d;
    }
}