package pt.ipp.isep.dei.domain.declaration.item;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.enums.IncomeSource;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class IncomeItemTest {

    private final Money validAmount = new Money(2000, "EUR");

    @Test
    void ensureMandatoryFieldsAreValidated() {
        assertThrows(IllegalArgumentException.class, () -> {
            new IncomeItem(null, "Salário", IncomeSource.OTHER, null, LocalDate.now(), null);
        }, "Amount cannot be null.");

        assertThrows(IllegalArgumentException.class, () -> {
            new IncomeItem(validAmount, "  ", IncomeSource.OTHER, null, LocalDate.now(), null);
        }, "Description cannot be blank.");
    }

    @Test
    void ensureEndDateCannotBeBeforeStartDate() {
        LocalDate start = LocalDate.of(2021, 5, 1);
        LocalDate invalidEnd = LocalDate.of(2021, 4, 30); // 1 dia antes

        assertThrows(IllegalArgumentException.class, () -> {
            new IncomeItem(validAmount, "Salário", IncomeSource.OTHER, null, start, invalidEnd);
        }, "A data de fim não pode ser anterior à data de início no construtor.");
    }

    @Test
    void ensureSetterValidatesEndDateChronology() {
        LocalDate start = LocalDate.of(2021, 5, 1);
        IncomeItem item = new IncomeItem(validAmount, "Salário", IncomeSource.OTHER, null, start, null);

        assertThrows(IllegalArgumentException.class, () -> {
            item.setEndDate(LocalDate.of(2020, 1, 1));
        }, "O setter deve proteger a cronologia das datas.");
    }
}