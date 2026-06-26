package pt.ipp.isep.dei.domain.declaration.section;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.enums.IncomeSource;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class IncomeSectionTest {

    private IncomeSection section;

    @BeforeEach
    void setUp() {
        section = new IncomeSection();
    }

    @Test
    void ensureSectionStartsEmpty_BR10() {
        assertTrue(section.isEmpty());
        assertEquals(0.0, section.getTotalAmount().getAmount());
    }

    @Test
    void ensureCannotAddNullItem() {
        assertThrows(IllegalArgumentException.class, () -> section.addItem(null));
    }

    @Test
    void ensureTotalAmountIsCorrectlyCalculated() {
        section.addItem(new IncomeItem(new Money(1500, "EUR"), "Salário", IncomeSource.OTHER, null, LocalDate.now(), null));
        section.addItem(new IncomeItem(new Money(500, "EUR"), "Renda", IncomeSource.RENTAL, null, LocalDate.now(), null));

        assertEquals(2000.0, section.getTotalAmount().getAmount(), "A soma dos rendimentos está incorreta.");
        assertEquals(2, section.getItems().size());
    }
}