package pt.ipp.isep.dei.domain.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void ensureAmountCannotBeNegative() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Money(-1.0, "EUR");
        }, "Um valor monetário não pode ser negativo.");
    }

    @Test
    void ensureCurrencyCannotBeBlank() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Money(100.0, "   ");
        }, "A moeda não pode ser vazia.");

        assertThrows(IllegalArgumentException.class, () -> {
            new Money(100.0, null);
        }, "A moeda não pode ser nula.");
    }

    @Test
    void ensureValidMoneyIsCreated() {
        Money money = new Money(150.75, "EUR");
        assertEquals(150.75, money.getAmount());
        assertEquals("EUR", money.getCurrency());
    }
}