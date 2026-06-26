package pt.ipp.isep.dei.domain.utils;

import java.io.Serial;
import java.io.Serializable;

/**
 * A Value Object representing a monetary amount and its associated currency.
 * Centralizes the business rules for financial values within the platform.
 */
public class Money implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final double amount;
    private final String currency;

    /**
     * Constructs a new Money instance.
     *
     * @param amount   The numerical value of the money. Must be non-negative.
     * @param currency The currency code (e.g., "EUR", "USD").
     * @throws IllegalArgumentException If the amount is negative or the currency is null/blank.
     */
    public Money(double amount, String currency) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency must not be null or blank.");
        }
        this.amount = amount;
        this.currency = currency;
    }

    /**
     * Retrieves the numerical amount.
     *
     * @return The amount as a double.
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Retrieves the currency associated with this amount.
     *
     * @return The currency string.
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Returns a formatted string representation of the money amount,
     * showing two decimal places followed by the currency code.
     *
     * @return A formatted string (e.g., "1250.50 EUR").
     */
    @Override
    public String toString() {
        return String.format("%.2f %s", amount, currency);
    }
}