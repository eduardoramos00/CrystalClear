package pt.ipp.isep.dei.dto;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintDTOTest {

    @Test
    void ensureMandatoryFieldsCannotBeNull() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        List<Mandate> validMandates = List.of(new Mandate(LocalDate.now(), PoliticalRole.DEPUTY, parlamento, ""));

        // Descrição Null
        assertThrows(IllegalArgumentException.class, () -> {
            new ComplaintDTO(null, LocalDate.now(), ComplaintCategory.OTHER, validMandates, null, null);
        });

        // Data Null
        assertThrows(IllegalArgumentException.class, () -> {
            new ComplaintDTO("Desc", null, ComplaintCategory.OTHER, validMandates, null, null);
        });

        // Categoria Null
        assertThrows(IllegalArgumentException.class, () -> {
            new ComplaintDTO("Desc", LocalDate.now(), null, validMandates, null, null);
        });
    }

    @Test
    void ensureMandatesListCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ComplaintDTO("Desc", LocalDate.now(), ComplaintCategory.OTHER, new ArrayList<>(), null, null);
        }, "A lista de mandatos não pode ser vazia.");
    }

    @Test
    void ensureValidDTOIsCreated() {
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        List<Mandate> validMandates = List.of(new Mandate(LocalDate.now(), PoliticalRole.DEPUTY, parlamento, ""));

        ComplaintDTO dto = new ComplaintDTO("Corrupção", LocalDate.now(), ComplaintCategory.OTHER, validMandates, "Nota", "path/to/file.pdf");

        assertEquals("Corrupção", dto.getDescription());
        assertEquals(1, dto.getMandates().size());
        assertEquals("Nota", dto.getReferenceNote());
    }
}