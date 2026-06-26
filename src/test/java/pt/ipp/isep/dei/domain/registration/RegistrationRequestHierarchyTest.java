package pt.ipp.isep.dei.domain.registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.RegistrationRequestStatus;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationRequestHierarchyTest {

    private final String validPass = "PASS123abc";
    private CitizenRegistrationRequest citizenReq;

    @BeforeEach
    void setUp() {
        // Arrange comum para a maioria dos testes
        citizenReq = new CitizenRegistrationRequest("João Cidadão", "joao@gov.pt", validPass, "123456789");
    }

    // --- Testes da Máquina de Estados (Superclasse) ---

    @Test
    void ensureRequestStartsAsPending() {
        assertEquals(RegistrationRequestStatus.PENDING, citizenReq.getStatus());
        assertTrue(citizenReq.isPending());
        assertNull(citizenReq.getProcessedAt());
    }

    @Test
    void ensureApproveChangesStatusAndSetsDate() {
        // Act
        citizenReq.approve();

        // Assert
        assertEquals(RegistrationRequestStatus.APPROVED, citizenReq.getStatus());
        assertFalse(citizenReq.isPending());
        assertNotNull(citizenReq.getProcessedAt(), "A data de processamento deve ser preenchida após aprovação.");
    }

    @Test
    void ensureRejectValidatesReason_BR12() {
        // Tentar rejeitar com justificação nula ou vazia (BR12)
        assertThrows(IllegalArgumentException.class, () -> {
            citizenReq.reject("   ");
        }, "A justificação (rejectionReason) é obrigatória ao rejeitar um pedido.");

        // Act - Rejeição válida
        citizenReq.reject("Falta de documentos comprovativos.");

        // Assert
        assertEquals(RegistrationRequestStatus.REJECTED, citizenReq.getStatus());
        assertEquals("Falta de documentos comprovativos.", citizenReq.getRejectionReason());
        assertNotNull(citizenReq.getProcessedAt());
    }

    @Test
    void ensureStateCannotBeChangedAfterProcessed() {
        // Arrange
        citizenReq.approve(); // Estado passa a APPROVED

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            citizenReq.reject("Mudei de ideias");
        }, "Não deve ser possível rejeitar um pedido que já foi processado.");

        assertThrows(IllegalStateException.class, () -> {
            citizenReq.approve();
        }, "Não deve ser possível aprovar um pedido que já foi processado.");
    }

    // --- Testes das Subclasses Específicas ---

    @Test
    void ensureJournalistRequestValidatesPressCard() {
        assertThrows(IllegalArgumentException.class, () -> {
            new JournalistRegistrationRequest("Jornalista", "jor@news.pt", validPass, null);
        }, "A carteira de jornalista não pode ser nula.");
    }

    @Test
    void ensurePoliticalAgentRequestValidatesAllFields() {
        Institution inst = new Institution("Câmara do Porto", InstitutionType.INSTITUTE);

        // Faltando o cargo político
        assertThrows(IllegalArgumentException.class, () -> {
            new PoliticalAgentRegistrationRequest("Político", "pol@gov.pt", validPass, "123", null, inst, LocalDate.of(2024, 1, 1));
        }, "O cargo político não pode ser nulo.");

        // Faltando a instituição
        assertThrows(IllegalArgumentException.class, () -> {
            new PoliticalAgentRegistrationRequest("Político", "pol@gov.pt", validPass, "123", PoliticalRole.MAYOR, null, LocalDate.of(2024, 1, 1));
        }, "A instituição não pode ser nula.");

        // Caminho de Sucesso
        PoliticalAgentRegistrationRequest polReq = new PoliticalAgentRegistrationRequest(
                "Político", "pol@gov.pt", validPass, "123456789", PoliticalRole.MAYOR, inst, LocalDate.of(2024, 1, 1)
        );
        assertEquals(PoliticalRole.MAYOR, polReq.getPoliticalRole());
        assertEquals(inst, polReq.getElectedAt());
    }
}