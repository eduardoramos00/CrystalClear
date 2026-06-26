package pt.ipp.isep.dei.domain.user;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserHierarchyTest {

    private final String validPass = "PASS123abc"; // 7+ chars, 3+ caps, 2+ digits

    // --- Testes da Superclasse (User e BR15) ---

    @Test
    void ensurePasswordValidatesBR15_Success() {
        assertDoesNotThrow(() -> {
            new Administrator("Admin", "admin@gov.pt", validPass);
        }, "Password válida deve ser aceite.");
    }

    @Test
    void ensurePasswordFailsWhenTooShort_BR15() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Administrator("Admin", "admin@gov.pt", "AA12bb");
        }, "Password com menos de 7 caracteres deve ser rejeitada.");
    }

    @Test
    void ensurePasswordFailsWithoutEnoughCapitals_BR15() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Administrator("Admin", "admin@gov.pt", "PAs123abc");
        }, "Password sem 3 maiúsculas deve ser rejeitada.");
    }

    @Test
    void ensurePasswordFailsWithoutEnoughDigits_BR15() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Administrator("Admin", "admin@gov.pt", "PASS1abc");
        }, "Password sem 2 números deve ser rejeitada.");
    }

    @Test
    void ensurePasswordFailsWithSpecialCharacters_BR15() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Administrator("Admin", "admin@gov.pt", "PASS123@bc");
        }, "Password deve conter apenas caracteres alfanuméricos.");
    }

    @Test
    void ensureUserSettersValidateInput() {
        User admin = new Administrator("Admin", "admin@gov.pt", validPass);

        assertThrows(IllegalArgumentException.class, () -> admin.setName("   "), "Nome não pode ser vazio.");
        assertThrows(IllegalArgumentException.class, () -> admin.setEmail(null), "Email não pode ser nulo.");

        admin.setName("Novo Nome");
        assertEquals("Novo Nome", admin.getName());
    }

    // --- Testes das Subclasses Específicas ---

    @Test
    void ensureCitizenValidatesNationalId() {
        // Teste do Construtor
        assertThrows(IllegalArgumentException.class, () -> {
            new Citizen("Cid", "cid@gov.pt", validPass, "   ");
        }, "O ID Nacional do Cidadão não pode ser vazio no construtor.");

        // Teste do Setter
        Citizen citizen = new Citizen("Cid", "cid@gov.pt", validPass, "12345");
        assertThrows(IllegalArgumentException.class, () -> {
            citizen.setNationalIdNumber(null);
        }, "O setter do ID Nacional não pode aceitar null.");
    }

    @Test
    void ensureJournalistValidatesPressCard() {
        // Teste do Construtor
        assertThrows(IllegalArgumentException.class, () -> {
            new Journalist("Jornalista", "jor@news.pt", validPass, null);
        }, "O número da carteira profissional não pode ser nulo.");

        // Teste do Setter
        Journalist journalist = new Journalist("Jorn", "jor@news.pt", validPass, "CART123");
        assertThrows(IllegalArgumentException.class, () -> {
            journalist.setPressCardNumber("   ");
        }, "O setter da carteira profissional não pode aceitar strings vazias.");
    }

    @Test
    void ensurePoliticalAgentValidatesNationalId() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PoliticalAgent("Político", "pol@gov.pt", validPass, null);
        }, "O ID Nacional do Agente Político não pode ser nulo.");
    }

    @Test
    void ensurePoliticalAgentManagesMandatesCorrectly() {
        PoliticalAgent agent = new PoliticalAgent("Politico", "pol@gov.pt", validPass, "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Mandate mandate = new Mandate(LocalDate.now(), PoliticalRole.DEPUTY, parlamento, "Mandato 1");

        // Testar adição de Mandato nulo
        assertThrows(IllegalArgumentException.class, () -> {
            agent.addMandate(null);
        }, "Não deve ser possível adicionar um mandato nulo.");

        // Caminho feliz
        agent.addMandate(mandate);
        assertEquals(1, agent.getMandates().size());
        assertTrue(agent.getMandates().contains(mandate));

        // Testar encapsulamento
        assertThrows(UnsupportedOperationException.class, () -> {
            agent.getMandates().add(mandate);
        }, "A lista de mandatos devolvida deve ser inalterável (unmodifiableList).");
    }

    @Test
    void ensureEthicsCommitteeMemberInstantiatesCorrectly() {
        // Apenas para garantir coverage na classe EthicsCommitteeMember
        EthicsCommitteeMember member = new EthicsCommitteeMember("Membro", "etica@gov.pt", validPass);
        assertNotNull(member);
        assertEquals("Membro", member.getName());
    }
}