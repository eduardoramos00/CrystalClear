package pt.ipp.isep.dei.domain.declaration.section;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.PositionType;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfessionalPositionSectionTest {

    private ProfessionalPositionSection section;

    @BeforeEach
    void setUp() {
        section = new ProfessionalPositionSection();
    }

    @Test
    void ensureSectionStartsEmpty_BR10() {
        assertTrue(section.isEmpty());
    }

    @Test
    void ensureCannotAddNullItem() {
        assertThrows(IllegalArgumentException.class, () -> section.addItem(null));
    }

    @Test
    void ensureItemIsAddedSuccessfully() {
        Institution inst = new Institution("Instituto", InstitutionType.INSTITUTE);
        ProfessionalPositionItem item = new ProfessionalPositionItem(
                PositionType.PUBLIC, inst, List.of(new Function("Docente")),
                LocalDate.now(), null, new Money(2000, "EUR")
        );

        section.addItem(item);

        assertFalse(section.isEmpty());
        assertEquals(1, section.getItems().size());
        assertEquals(item, section.getItems().get(0));
    }

    @Test
    void ensureGetItemsIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> {
            section.getItems().add(null);
        });
    }
}