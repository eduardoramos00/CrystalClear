package pt.ipp.isep.dei;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.controller.ReviewRequestController;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.RegistrationRequestStatus;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.registration.*;
import pt.ipp.isep.dei.domain.user.*;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.repository.RegistrationRequestRepository;
import pt.ipp.isep.dei.repository.UserRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class ReviewRequestIntegrationTest {

    // Valid password satisfying BR15: 7+ chars, alphanumeric, >=3 capitals, >=2 digits
    private static final String VALID_PWD = "TesteABC123";
    private RegistrationRequestRepository requestRepo;
    private UserRepository userRepo;
    private InstitutionRepository institutionRepo;
    private Institution camara;

    @BeforeEach
    void setUp() {
        requestRepo = new RegistrationRequestRepository();
        userRepo = new UserRepository();
        institutionRepo = new InstitutionRepository();

        camara = new Institution("Câmara Municipal do Porto", InstitutionType.INSTITUTE);
        institutionRepo.save(camara);
    }

    // ── helpers ──────────────────────────────────────────────────────────

    private ReviewRequestController controller() {
        // Atualizado para não usar o agentRepo que foi apagado!
        return new ReviewRequestController(requestRepo, userRepo);
    }

    private CitizenRegistrationRequest addCitizenRequest() {
        CitizenRegistrationRequest r = new CitizenRegistrationRequest(
                "Maria Santos", "maria@test.pt", VALID_PWD, "123456789");
        requestRepo.save(r);
        return r;
    }

    private JournalistRegistrationRequest addJournalistRequest() {
        JournalistRegistrationRequest r = new JournalistRegistrationRequest(
                "Pedro Alves", "pedro@test.pt", VALID_PWD, "CP-001");
        requestRepo.save(r);
        return r;
    }

    private PoliticalAgentRegistrationRequest addPoliticalAgentRequest() {
        PoliticalAgentRegistrationRequest r = new PoliticalAgentRegistrationRequest(
                "Ana Costa", "ana@test.pt", VALID_PWD,
                "987654322", PoliticalRole.MAYOR, camara,
                LocalDate.of(2024, 1, 1));
        ;
        requestRepo.save(r);
        return r;
    }

    private AdministratorRegistrationRequest addAdminRequest() {
        AdministratorRegistrationRequest r = new AdministratorRegistrationRequest(
                "Carlos Admin", "carlos@test.pt", VALID_PWD);
        requestRepo.save(r);
        return r;
    }

    private EthicsCommitteeRegistrationRequest addEthicsRequest() {
        EthicsCommitteeRegistrationRequest r = new EthicsCommitteeRegistrationRequest(
                "Sofia Etica", "sofia@test.pt", VALID_PWD);
        requestRepo.save(r);
        return r;
    }

    // ================================================================
    // LISTAGEM DE PEDIDOS PENDENTES
    // ================================================================

    // Teste 1 — Sem pedidos, lista vazia
    @Test
    void semPedidos_listaPendenteVazia() {
        assertTrue(controller().getPendingRequests().isEmpty());
    }

    // Teste 2 — Pedidos pendentes aparecem na lista
    @Test
    void pedidosPendentes_aparecemNaLista() {
        addCitizenRequest();
        addJournalistRequest();
        assertEquals(2, controller().getPendingRequests().size());
    }

    // Teste 3 — Pedidos ja aprovados nao aparecem como pendentes
    @Test
    void pedidosAprovados_naoAparecemComosPendentes() {
        CitizenRegistrationRequest r = addCitizenRequest();
        r.approve();
        assertTrue(controller().getPendingRequests().isEmpty());
    }

    // ================================================================
    // SELEÇÃO DE PEDIDO
    // ================================================================

    // Teste 4 — Selecionar pedido valido retorna o pedido correto
    @Test
    void selecionarPedidoValido_retornaOPedidoCorreto() {
        CitizenRegistrationRequest r = addCitizenRequest();
        ReviewRequestController ctrl = controller();
        RegistrationRequest selected = ctrl.selectRequest(0);
        assertEquals(r.getName(), selected.getName());
    }

    // Teste 5 — Selecionar indice invalido lanca excecao
    @Test
    void selecionarIndiceInvalido_lancaExcecao() {
        addCitizenRequest();
        ReviewRequestController ctrl = controller();
        assertThrows(IndexOutOfBoundsException.class, () -> ctrl.selectRequest(5));
    }

    // ================================================================
    // APROVAÇÃO (BR03)
    // ================================================================

    // Teste 6 — Aprovar pedido de Cidadao cria Citizen no UserRepository
    @Test
    void aprovarCidadao_criaCitizenNoUserRepository() {
        addCitizenRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.approveSelected();

        assertEquals(1, userRepo.findAll().size());
        assertTrue(userRepo.findAll().get(0) instanceof Citizen);
        assertEquals(RegistrationRequestStatus.APPROVED,
                requestRepo.findAll().get(0).getStatus());
    }

    // Teste 7 — Aprovar pedido de Jornalista cria Journalist no UserRepository
    @Test
    void aprovarJornalista_criaJournalistNoUserRepository() {
        addJournalistRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.approveSelected();

        assertEquals(1, userRepo.findAll().size());
        assertTrue(userRepo.findAll().get(0) instanceof Journalist);
    }

    // Teste 8 — CORRIGIDO: Aprovar Agente cria PoliticalAgent no UserRepository!
    @Test
    void aprovarAgentePolitico_criaPoliticalAgentNoUserRepository() {
        addPoliticalAgentRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.approveSelected();

        assertEquals(1, userRepo.findAll().size());
        assertTrue(userRepo.findAll().get(0) instanceof PoliticalAgent);
        assertEquals("Ana Costa", userRepo.findAll().get(0).getName());
    }

    // Teste 9 — Aprovar pedido de Administrador cria Administrator no UserRepository
    @Test
    void aprovarAdministrador_criaAdministratorNoUserRepository() {
        addAdminRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.approveSelected();

        assertEquals(1, userRepo.findAll().size());
        assertTrue(userRepo.findAll().get(0) instanceof Administrator);
    }

    // Teste 10 — Aprovar pedido de EthicsCommitteeMember cria EthicsCommitteeMember no UserRepository
    @Test
    void aprovarEthicsMember_criaEthicsMemberNoUserRepository() {
        addEthicsRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.approveSelected();

        assertEquals(1, userRepo.findAll().size());
        assertTrue(userRepo.findAll().get(0) instanceof EthicsCommitteeMember);
    }

    // Teste 11 — Apos aprovacao o pedido deixa de aparecer como pendente
    @Test
    void aposAprovacao_pedidoDesapareceDaListaPendente() {
        addCitizenRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.approveSelected();

        assertTrue(ctrl.getPendingRequests().isEmpty());
    }

    // ================================================================
    // REJEIÇÃO (BR12)
    // ================================================================

    // Teste 12 — Rejeitar com motivo valido muda estado para REJECTED
    @Test
    void rejeitarComMotivoValido_estadoPassaAREJECTED() {
        addCitizenRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.rejectSelected("Documentação inválida.");

        RegistrationRequest r = requestRepo.findAll().get(0);
        assertEquals(RegistrationRequestStatus.REJECTED, r.getStatus());
        assertEquals("Documentação inválida.", r.getRejectionReason());
    }

    // Teste 13 — Rejeitar sem motivo lanca excecao (BR12)
    @Test
    void rejeitarSemMotivo_lancaExcecaoBR12() {
        addCitizenRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        assertThrows(IllegalArgumentException.class, () -> ctrl.rejectSelected(""));
    }

    // Teste 14 — Rejeitar com motivo null lanca excecao (BR12)
    @Test
    void rejeitarComMotivoNull_lancaExcecaoBR12() {
        addCitizenRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        assertThrows(IllegalArgumentException.class, () -> ctrl.rejectSelected(null));
    }

    // Teste 15 — Apos rejeicao o pedido deixa de aparecer como pendente
    @Test
    void aposRejeicao_pedidoDesapareceDaListaPendente() {
        addCitizenRequest();
        ReviewRequestController ctrl = controller();
        ctrl.selectRequest(0);
        ctrl.rejectSelected("Dados incompletos.");

        assertTrue(ctrl.getPendingRequests().isEmpty());
    }

    // Teste 16 — Aprovar sem selecionar pedido lanca excecao
    @Test
    void aprovarSemSelecionarPedido_lancaExcecao() {
        ReviewRequestController ctrl = controller();
        assertThrows(IllegalStateException.class, () -> ctrl.approveSelected());
    }

    // Teste 17 — Rejeitar sem selecionar pedido lanca excecao
    @Test
    void rejeitarSemSelecionarPedido_lancaExcecao() {
        ReviewRequestController ctrl = controller();
        assertThrows(IllegalStateException.class,
                () -> ctrl.rejectSelected("Algum motivo."));
    }
}