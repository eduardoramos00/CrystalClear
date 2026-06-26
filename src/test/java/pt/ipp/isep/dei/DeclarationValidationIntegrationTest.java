package pt.ipp.isep.dei;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.controller.SubmitDeclarationController;
import pt.ipp.isep.dei.controller.ValidateDeclarationController;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.declaration.section.ProfessionalPositionSection;
import pt.ipp.isep.dei.domain.declaration.section.Section;
import pt.ipp.isep.dei.domain.declaration.*;
import pt.ipp.isep.dei.domain.enums.*;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money; // IMPORTANTE: Adicionado para usar no salário
import pt.ipp.isep.dei.dto.DeclarationCommentDTO;
import pt.ipp.isep.dei.dto.ValidationResultDTO;
import pt.ipp.isep.dei.repository.*;
import pt.ipp.isep.dei.service.LocationService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DeclarationValidationIntegrationTest {

    private DeclarationOfInterestsRepository declarationRepo;
    private InstitutionRepository institutionRepo;
    private FunctionRepository functionRepo;

    private PoliticalAgent agent;
    private Mandate mandatoAtivo; // Mandato necessário
    private EthicsCommitteeMember member;

    private Institution acmeSA;
    private Institution isep;
    private pt.ipp.isep.dei.domain.institution.Function docente;

    @BeforeEach
    void setUp() {
        declarationRepo = new DeclarationOfInterestsRepository();
        institutionRepo = new InstitutionRepository();
        functionRepo    = new FunctionRepository();

        // 1. Agente e Membro agora precisam de email e password (User BR15)
        agent  = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        member = new EthicsCommitteeMember("Ana Lima", "ana@etica.pt","SECret123");

        // 2. Criar mandato para associar à declaração
        Institution assembleia = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandatoAtivo = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, assembleia, "Deputado");
        agent.addMandate(mandatoAtivo);

        acmeSA  = new Institution("Acme SA", InstitutionType.COMPANY);
        isep    = new Institution("ISEP",    InstitutionType.INSTITUTE);
        docente = new pt.ipp.isep.dei.domain.institution.Function("Docente");

        institutionRepo.save(acmeSA);
        institutionRepo.save(isep);
        functionRepo.save(docente);
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private DeclarationOfInterests submeterDeclaracaoVazia(DeclarationType tipo) {
        LocationService locationService = new LocationService(
                new MunicipalityRepository(), new ParishRepository());
        SubmitDeclarationController ctrl = new SubmitDeclarationController(
                institutionRepo, functionRepo, declarationRepo, agent, locationService);

        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(tipo);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-03-01");

        // CORREÇÃO: Adicionado o `null` como 3º argumento para a correctedDeclaration
        ctrl.prepareDeclarationSummary(mandatoAtivo, d, null,
                new ArrayList<ProfessionalPositionItem>(),
                new ArrayList<IncomeItem>(),
                new ArrayList<AssetItem>(),
                new ArrayList<BusinessParticipationItem>(),
                new ArrayList<FamilyMember>());
        ctrl.confirmSubmission();

        List<DeclarationOfInterests> all = declarationRepo.findAll();
        return all.get(all.size() - 1);
    }

    private DeclarationOfInterests submeterDeclaracaoComPosicao() {
        LocationService locationService = new LocationService(
                new MunicipalityRepository(), new ParishRepository());
        SubmitDeclarationController ctrl = new SubmitDeclarationController(
                institutionRepo, functionRepo, declarationRepo, agent, locationService);

        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-03-01");

        List<pt.ipp.isep.dei.domain.institution.Function> funcoes =
                new ArrayList<pt.ipp.isep.dei.domain.institution.Function>();
        funcoes.add(docente);

        List<ProfessionalPositionItem> pos = new ArrayList<ProfessionalPositionItem>();

        // CORREÇÃO: Adicionado o `new Money(...)` no final do construtor
        pos.add(new ProfessionalPositionItem(
                PositionType.PUBLIC, isep, funcoes,
                LocalDate.of(2020, 1, 1), null, new Money(35000, "EUR")));

        // CORREÇÃO: Adicionado o `null` como 3º argumento para a correctedDeclaration
        ctrl.prepareDeclarationSummary(mandatoAtivo, d, null, pos,
                new ArrayList<IncomeItem>(),
                new ArrayList<AssetItem>(),
                new ArrayList<BusinessParticipationItem>(),
                new ArrayList<FamilyMember>());
        ctrl.confirmSubmission();

        List<DeclarationOfInterests> all = declarationRepo.findAll();
        return all.get(all.size() - 1);
    }

    // ================================================================
    // CASOS CORRETOS
    // ================================================================

    // Teste 1 — Validar como CORRETA: estado passa a VALIDATED
    @Test
    void validarComoCorreta_estadoPassaAVALIDATED() {
        submeterDeclaracaoVazia(DeclarationType.INITIAL);

        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);

        List<DeclarationOfInterests> submetidas = ctrl.getSubmittedDeclarations();
        assertEquals(1, submetidas.size());

        ctrl.getDeclarationDetails(0);
        ValidationResultDTO resultado = ctrl.validateAsCorrect();

        assertEquals(DeclarationStatus.VALIDATED, resultado.getStatus());
        assertEquals(0, resultado.getNumberOfComments());
    }

    // Teste 2 — Validar como INCORRETA com comentario numa seccao
    @Test
    void validarComoIncorreta_comentarioNaSeccao_estadoPassaAREJECTED() {
        DeclarationOfInterests d = submeterDeclaracaoVazia(DeclarationType.INITIAL);

        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);
        ctrl.getDeclarationDetails(0);

        List<DeclarationCommentDTO> comentarios = new ArrayList<DeclarationCommentDTO>();
        comentarios.add(new DeclarationCommentDTO(
                d.getIncomeSection(), null, "Rendimento incompleto."));

        ValidationResultDTO resultado = ctrl.validateAsIncorrect(comentarios);

        assertEquals(DeclarationStatus.REJECTED, resultado.getStatus());
        assertEquals(1, resultado.getNumberOfComments());
        assertTrue(d.hasComments());
        // BR21: so tem seccao, item e null
        assertNotNull(d.getComments().get(0).getTargetSection());
        assertNull(d.getComments().get(0).getTargetItem());
    }

    // Teste 3 — Validar como INCORRETA com comentario num item especifico
    @Test
    void validarComoIncorreta_comentarioNumItem_estadoPassaAREJECTED() {
        DeclarationOfInterests d = submeterDeclaracaoComPosicao();

        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);
        ctrl.getDeclarationDetails(0);

        ProfessionalPositionSection sec = d.getProfessionalPositionSection();
        Item item = sec.getItems().get(0);

        List<DeclarationCommentDTO> comentarios = new ArrayList<DeclarationCommentDTO>();
        comentarios.add(new DeclarationCommentDTO(null, item, "Datas inconsistentes."));

        ValidationResultDTO resultado = ctrl.validateAsIncorrect(comentarios);

        assertEquals(DeclarationStatus.REJECTED, resultado.getStatus());
        // BR21: so tem item, seccao e null
        assertNull(d.getComments().get(0).getTargetSection());
        assertNotNull(d.getComments().get(0).getTargetItem());
    }

    // Teste 4 — Múltiplos comentarios ficam todos guardados
    @Test
    void validarComoIncorreta_multiplosComentarios_todosGuardados() {
        DeclarationOfInterests d = submeterDeclaracaoVazia(DeclarationType.INITIAL);

        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);
        ctrl.getDeclarationDetails(0);

        List<DeclarationCommentDTO> comentarios = new ArrayList<DeclarationCommentDTO>();
        comentarios.add(new DeclarationCommentDTO(
                d.getProfessionalPositionSection(), null, "Seccao incompleta."));
        comentarios.add(new DeclarationCommentDTO(
                d.getAssetSection(), null, "Bens subavaliados."));

        ValidationResultDTO resultado = ctrl.validateAsIncorrect(comentarios);

        assertEquals(2, resultado.getNumberOfComments());
        assertEquals(2, d.getComments().size());
    }

    // Teste 5 — Membro fica associado após validação
    @Test
    void validarComoCorreta_membroFicaAssociadoNaDeclaracao() {
        DeclarationOfInterests d = submeterDeclaracaoVazia(DeclarationType.INITIAL);

        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);
        ctrl.getDeclarationDetails(0);
        ctrl.validateAsCorrect();

        assertEquals(member, d.getValidatedBy());
    }

    // Teste 6 — Após validação não aparece mais em getSubmittedDeclarations
    @Test
    void aposValidacao_declaracaoNaoAparece_emGetSubmittedDeclarations() {
        submeterDeclaracaoVazia(DeclarationType.INITIAL);

        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);
        ctrl.getDeclarationDetails(0);
        ctrl.validateAsCorrect();

        List<DeclarationOfInterests> submetidas = ctrl.getSubmittedDeclarations();
        assertEquals(0, submetidas.size());
    }

    // ================================================================
    // CASOS ERRADOS
    // ================================================================

    // Teste 7 — Rejeitar sem comentarios lança erro
    @Test
    void validarComoIncorreta_semComentarios_lancaErro() {
        submeterDeclaracaoVazia(DeclarationType.INITIAL);

        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);
        ctrl.getDeclarationDetails(0);

        List<DeclarationCommentDTO> vazio = new ArrayList<DeclarationCommentDTO>();
        assertThrows(IllegalArgumentException.class,
                () -> ctrl.validateAsIncorrect(vazio));
    }

    // Teste 8 — Confirmar sem selecionar declaração lança erro
    @Test
    void confirmarSemSelecionarDeclaracao_lancaErro() {
        ValidateDeclarationController ctrl =
                new ValidateDeclarationController(declarationRepo, member);
        assertThrows(IllegalStateException.class, () -> ctrl.validateAsCorrect());
    }

    // Teste 9 — BR21: comentario com seccao E item ao mesmo tempo
    @Test
    void comentarioComSeccaoEItem_lancaErroBR21() {
        DeclarationOfInterests d = submeterDeclaracaoComPosicao();
        Section seccao = d.getProfessionalPositionSection();
        Item item = d.getProfessionalPositionSection().getItems().get(0);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new DeclarationCommentDTO(seccao, item, "Texto"));
        assertTrue(ex.getMessage().contains("BR21"));
    }

    // Teste 10 — BR21: comentario sem seccao nem item
    @Test
    void comentarioSemAlvo_lancaErroBR21() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new DeclarationCommentDTO(null, null, "Texto"));
        assertTrue(ex.getMessage().contains("BR21"));
    }

    // Teste 11 — Validar declaração em estado DRAFT lança erro
    @Test
    void validarDeclaracaoEmEstadoDRAFT_lancaErro() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-01-01");

        assertThrows(IllegalStateException.class, () -> d.validateBy(member));
    }

    // Teste 12 — Rejeitar no domínio sem comentarios lança erro
    @Test
    void rejeitarNoDominio_semComentarios_lancaErro() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2025-01-01");

        // 5. Exigir o mandatoAtivo na submissão direta
        d.submit(agent, mandatoAtivo);

        // Como não adicionámos comentários, isto tem de falhar
        assertThrows(IllegalStateException.class, () -> d.rejectBy(member));
    }
}