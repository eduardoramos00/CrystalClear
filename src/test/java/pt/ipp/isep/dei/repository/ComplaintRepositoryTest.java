package pt.ipp.isep.dei.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintRepositoryTest {

    private ComplaintRepository repository;
    private Citizen citizen;

    @BeforeEach
    void setUp() {
        repository = new ComplaintRepository();
        citizen = new Citizen("Cid Teste", "cid@teste.com", "CID123abc", "123456789");
    }

    @Test
    void ensureFindBySubmittedByFiltersCorrectRecords() {
        // Arrange
        LocalDate today = LocalDate.now();
        // Criar mandato válido para a data da queixa (BR06)
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Mandate mandate = new Mandate(today.minusDays(10), PoliticalRole.DEPUTY, parlamento, "Mandato Ativo");
        List<Mandate> mandates = List.of(mandate);

        Complaint complaint = new Complaint("Descricao", today, ComplaintCategory.OTHER, citizen, mandates);
        repository.save(complaint);

        // Act
        List<Complaint> result = repository.findBySubmittedBy(citizen);

        // Assert
        assertEquals(1, result.size());
        assertEquals(complaint, result.get(0));
    }

    @Test
    void ensureSaveThrowsExceptionForNull() {
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
    }
}