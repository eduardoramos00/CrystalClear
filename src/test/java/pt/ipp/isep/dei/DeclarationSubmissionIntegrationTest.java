package pt.ipp.isep.dei;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.controller.SubmitDeclarationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.enums.*;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.*;
import pt.ipp.isep.dei.service.LocationService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DeclarationSubmissionIntegrationTest {

    private InstitutionRepository institutionRepo;
    private FunctionRepository functionRepo;
    private DeclarationOfInterestsRepository declarationRepo;
    private PoliticalAgent agent;
    private Mandate mandatoAtivo;
    private SubmitDeclarationController controller;

    private Institution acmeSA;
    private Institution techCorpSA;
    private Institution isep;
    private Institution partidoX;
    private Function docente;
    private Function diretor;

    @BeforeEach
    void setUp() {
        institutionRepo = new InstitutionRepository();
        functionRepo = new FunctionRepository();
        declarationRepo = new DeclarationOfInterestsRepository();

        agent = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandatoAtivo = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "Deputado");
        agent.addMandate(mandatoAtivo);

        acmeSA = new Institution("Acme SA", InstitutionType.COMPANY);
        techCorpSA = new Institution("TechCorp SA", InstitutionType.COMPANY);
        isep = new Institution("ISEP", InstitutionType.INSTITUTE);
        partidoX = new Institution("Partido X", InstitutionType.POLITICAL_PARTY);

        institutionRepo.save(acmeSA);
        institutionRepo.save(techCorpSA);
        institutionRepo.save(isep);
        institutionRepo.save(partidoX);

        docente = new Function("Docente");
        diretor = new Function("Diretor");
        functionRepo.save(docente);
        functionRepo.save(diretor);

        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        controller = new SubmitDeclarationController(institutionRepo, functionRepo, declarationRepo, agent, locationService);
    }

    // ── helper ───────────────────────────────────────────────────────────────

    private DeclarationOfInterests novaDeclaracao(DeclarationType tipo, int ano, String data) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(tipo);
        d.setReferenceYear(ano);
        d.setSubmissionDate(data);
        return d;
    }

    // ── DECLARACOES CORRECTAS ────────────────────────────────────────────────

    // Teste 1 — Declaração vazia (BR10: todas as secções podem ficar vazias)
    @Test
    void declaracaoINITIAL_vazia_submetidaComSucesso() {
        DeclarationSummaryDTO resumo = controller.prepareDeclarationSummary(
                mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-01-10"),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        assertEquals(DeclarationStatus.DRAFT, resumo.getStatus());

        DeclarationSummaryDTO submetida = controller.confirmSubmission();

        assertEquals(DeclarationStatus.SUBMITTED, submetida.getStatus());
        assertEquals(1, declarationRepo.findAll().size());

        DeclarationOfInterests guardada = declarationRepo.findAll().get(0);
        assertEquals(agent, guardada.getSubmittedBy());
        // 5 secções: positions, incomes, assets, participations, household
        assertEquals(5, guardada.getSections().size());
    }

    // Teste 2 — Posição com endDate null (BR05: ainda activa)
    @Test
    void declaracaoComPosicao_endDateNulo_BR05() {
        List<ProfessionalPositionItem> posicoes = new ArrayList<>();
        posicoes.add(new ProfessionalPositionItem(
                PositionType.PUBLIC, isep, List.of(docente),
                LocalDate.of(2020, 1, 1), null, new Money(40000, "EUR")));

        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-02-01"),
                null,
                posicoes, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        DeclarationSummaryDTO submetida = controller.confirmSubmission();

        assertEquals(1, submetida.getPositions().size());
        assertEquals(PositionType.PUBLIC, submetida.getPositions().get(0).getPositionType());
        assertNull(submetida.getPositions().get(0).getEndDate());
    }

    // Teste 3 — Rendimento sem instituição (BR17: opcional)
    @Test
    void declaracaoComRendimento_semInstituicao_BR17() {
        List<IncomeItem> rendimentos = new ArrayList<>();
        rendimentos.add(new IncomeItem(
                new Money(3500, "EUR"), "Vencimento base", IncomeSource.OTHER,
                null, LocalDate.of(2024, 1, 1), null));

        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-02-01"),
                null,
                new ArrayList<>(), rendimentos, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        DeclarationSummaryDTO submetida = controller.confirmSubmission();

        assertEquals(1, submetida.getIncomes().size());
        assertEquals(3500.0, submetida.getIncomes().get(0).getAmount().getAmount());
        assertNull(submetida.getIncomes().get(0).getInstitution());
    }

    // Teste 4 — Dois tipos de bens (imóvel e veículo)
    @Test
    void declaracaoComDoisTiposDeBens_todosGuardados() {
        List<AssetItem> bens = new ArrayList<>();
        bens.add(new RealEstate("Apartamento T2", AssetType.URBAN,
                "Rua Álvaro", new Municipality("Porto"), new Parish("Paranhos", new Municipality("Porto")),
                new Money(180000, "EUR"), LocalDate.of(2015, 6, 1)));
        bens.add(new Vehicle("Renault Clio", VehicleType.CAR,
                "AA-00-BB", new Money(12000, "EUR"), LocalDate.of(2021, 3, 1)));

        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-01-20"),
                null,
                new ArrayList<>(), new ArrayList<>(), bens,
                new ArrayList<>(), new ArrayList<>());

        DeclarationSummaryDTO submetida = controller.confirmSubmission();

        assertEquals(2, submetida.getAssets().size());
        assertTrue(submetida.getAssets().get(0) instanceof RealEstate);
        assertTrue(submetida.getAssets().get(1) instanceof Vehicle);
    }

    // Teste 5 — Participação QUOTA com percentagem e SHARE sem (BR11)
    @Test
    void declaracaoComParticipacoes_BR11_respeitado() {
        List<BusinessParticipationItem> parts = new ArrayList<>();
        parts.add(new BusinessParticipationItem(
                acmeSA, ParticipationType.QUOTA, 30.0, new Money(10000, "EUR"), new Money(15000, "EUR")));
        parts.add(new BusinessParticipationItem(
                techCorpSA, ParticipationType.SHARE, null, new Money(5000, "EUR"), new Money(6000, "EUR")));

        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-01-15"),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                parts, new ArrayList<>());

        DeclarationSummaryDTO submetida = controller.confirmSubmission();

        assertEquals(2, submetida.getParticipations().size());
        assertEquals(30.0, submetida.getParticipations().get(0).getPercentageStake());
        assertNull(submetida.getParticipations().get(1).getPercentageStake());
    }

    // Teste 6 — Segunda declaração REGULAR após INITIAL
    @Test
    void agentePodeSubmeterSegundaDeclaracaoREGULAR() {
        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-01-10"),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        controller.confirmSubmission();

        LocationService locationService = new LocationService(new MunicipalityRepository(), new ParishRepository());
        SubmitDeclarationController ctrl2 = new SubmitDeclarationController(
                institutionRepo, functionRepo, declarationRepo, agent, locationService);

        ctrl2.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.REGULAR, 2025, "2026-01-10"),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        DeclarationSummaryDTO segunda = ctrl2.confirmSubmission();

        assertEquals(DeclarationStatus.SUBMITTED, segunda.getStatus());
        assertEquals(2, declarationRepo.findAll().size());
    }

    // Teste 7 — Declaração com membros do agregado familiar (AC1)
    @Test
    void declaracaoComAgregado_familyMembersGuardados() {
        List<FamilyMember> familia = new ArrayList<>();
        familia.add(new FamilyMember("Maria Silva", LocalDate.of(1980, 5, 10), FamilyRelationshipType.SPOUSE));
        familia.add(new FamilyMember("Pedro Silva", LocalDate.of(2010, 3, 20), FamilyRelationshipType.CHILD));

        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-01-10"),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), familia);

        DeclarationSummaryDTO submetida = controller.confirmSubmission();

        assertEquals(2, submetida.getFamilyMembers().size());
        assertEquals(FamilyRelationshipType.SPOUSE,
                submetida.getFamilyMembers().get(0).getFamilyRelationshipType());
        assertEquals(FamilyRelationshipType.CHILD,
                submetida.getFamilyMembers().get(1).getFamilyRelationshipType());
    }

    // Teste 8 — Declaração completa com todas as secções preenchidas
    @Test
    void declaracaoCompleta_verificarTodasAsSeccoes() {
        List<ProfessionalPositionItem> posicoes = new ArrayList<>();
        posicoes.add(new ProfessionalPositionItem(
                PositionType.PRIVATE, isep, List.of(docente, diretor),
                LocalDate.of(2018, 9, 1), null, new Money(45000, "EUR")));

        List<IncomeItem> rend = new ArrayList<>();
        rend.add(new IncomeItem(new Money(4200, "EUR"), "Consultoria", IncomeSource.OTHER,
                isep, LocalDate.of(2024, 1, 1), null));

        List<AssetItem> bens = new ArrayList<>();
        bens.add(new Vehicle("BMW Serie 3", VehicleType.CAR,
                "ZZ-99-ZZ", new Money(35000, "EUR"), LocalDate.of(2023, 5, 1)));

        List<BusinessParticipationItem> parts = new ArrayList<>();
        parts.add(new BusinessParticipationItem(
                acmeSA, ParticipationType.QUOTA, 15.0, new Money(20000, "EUR"), new Money(25000, "EUR")));

        List<FamilyMember> familia = new ArrayList<>();
        familia.add(new FamilyMember("Ana Silva", LocalDate.of(1985, 7, 1), FamilyRelationshipType.SPOUSE));

        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-03-01"),
                null,
                posicoes, rend, bens, parts, familia);

        DeclarationSummaryDTO submetida = controller.confirmSubmission();

        assertEquals(DeclarationStatus.SUBMITTED, submetida.getStatus());

        DeclarationOfInterests guardada = declarationRepo.findAll().get(0);
        assertEquals(5, guardada.getSections().size());
        assertEquals(1, guardada.getHouseholdSection().getItems().size());
        assertEquals(15.0,
                guardada.getBusinessParticipationSection().getItems().get(0).getPercentageStake());
    }

    // ── DECLARACOES INCORRECTAS ──────────────────────────────────────────────

    // Teste 9 — Primeira declaração não pode ser REGULAR (BR07)
    @Test
    void primeiraDeclaracaoREGULAR_deveRejeitarNaPrepare_BR07() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> controller.prepareDeclarationSummary(
                        mandatoAtivo,
                        novaDeclaracao(DeclarationType.REGULAR, 2024, "2025-01-10"),
                        null,
                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                        new ArrayList<>(), new ArrayList<>()));

        assertTrue(ex.getMessage().contains("BR07"));
    }

    // Teste 10 — Tipo de declaração nulo
    @Test
    void declaracaoSemTipo_deveRejeitarNaPrepare() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-01-01");

        assertThrows(IllegalArgumentException.class,
                () -> controller.prepareDeclarationSummary(mandatoAtivo, d, null,
                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                        new ArrayList<>(), new ArrayList<>()));
    }

    // Teste 11 — Ano de referência inválido
    @Test
    void anoDeReferenciaInvalido_deveRejeitarAoCriar() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        assertThrows(IllegalArgumentException.class, () -> d.setReferenceYear(1800));
    }

    // Teste 12 — Data com formato errado
    @Test
    void dataDeSubmissaoInvalida_deveRejeitarAoCriar() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        assertThrows(IllegalArgumentException.class, () -> d.setSubmissionDate("32-13-2025"));
    }

    // Teste 13 — Participação em partido (não é empresa) — BR02
    @Test
    void participacaoEmPartido_deveRejeitarNaCriacao_BR02() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new BusinessParticipationItem(
                        partidoX, ParticipationType.SHARE, null,
                        new Money(100, "EUR"), new Money(200, "EUR")));
        assertTrue(ex.getMessage().contains("BR02"));
    }

    // Teste 14 — QUOTA sem percentagem — BR11
    @Test
    void quotaSemPercentagem_deveRejeitarNaCriacao_BR11() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new BusinessParticipationItem(
                        acmeSA, ParticipationType.QUOTA, null,
                        new Money(1000, "EUR"), new Money(1500, "EUR")));
        assertTrue(ex.getMessage().contains("BR11"));
    }

    // Teste 15 — SHARE com percentagem — BR11
    @Test
    void shareComPercentagem_deveRejeitarNaCriacao_BR11() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new BusinessParticipationItem(
                        acmeSA, ParticipationType.SHARE, 25.0,
                        new Money(1000, "EUR"), new Money(1500, "EUR")));
        assertTrue(ex.getMessage().contains("BR11"));
    }

    // Teste 16 — Posição com data de fim antes do início
    @Test
    void posicaoComDataFimAntesInicio_deveRejeitarNaCriacao() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProfessionalPositionItem(
                        PositionType.PUBLIC, isep, List.of(docente),
                        LocalDate.of(2022, 6, 1), LocalDate.of(2022, 1, 1),
                        new Money(30000, "EUR")));
    }

    // Teste 17 — Posição sem funções
    @Test
    void posicaoSemFuncoes_deveRejeitarNaCriacao() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProfessionalPositionItem(
                        PositionType.PUBLIC, isep, new ArrayList<>(),
                        LocalDate.of(2020, 1, 1), null, new Money(25000, "EUR")));
    }

    // Teste 18 — confirmSubmission sem prepareDeclarationSummary
    @Test
    void confirmSubmissionSemPrepare_deveRejeitarComIllegalState() {
        assertThrows(IllegalStateException.class, () -> controller.confirmSubmission());
    }

    // Teste 19 — Double submit
    @Test
    void doubleSubmit_deveRejeitarSegundaConfirmacao() {
        controller.prepareDeclarationSummary(mandatoAtivo,
                novaDeclaracao(DeclarationType.INITIAL, 2024, "2025-01-10"),
                null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());

        controller.confirmSubmission();

        assertThrows(IllegalStateException.class, () -> controller.confirmSubmission());
    }

    // Teste 20 — FamilyMember com nome em branco rejeitado
    @Test
    void familyMember_nomeEmBranco_deveRejeitarNaCriacao() {
        assertThrows(IllegalArgumentException.class,
                () -> new FamilyMember("", LocalDate.of(2000, 1, 1), FamilyRelationshipType.CHILD));
    }

    // Teste 21 — FamilyMember com birthDate null rejeitado
    @Test
    void familyMember_birthDateNull_deveRejeitarNaCriacao() {
        assertThrows(IllegalArgumentException.class,
                () -> new FamilyMember("João", null, FamilyRelationshipType.CHILD));
    }
}