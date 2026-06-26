package pt.ipp.isep.dei.domain.declaration.item;

import pt.ipp.isep.dei.domain.enums.IncomeSource;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a source of income declared by a political agent over a specific period.
 */
public class IncomeItem extends Item {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Money amount;
    private final String description;
    private final IncomeSource source;
    private final Institution institution;
    private final LocalDate startDate;
    private LocalDate endDate;

    /**
     * Constructs a new income item.
     *
     * @param amount      The monetary amount received.
     * @param description A brief description of the income.
     * @param source      The nature/source of the income (e.g., SALARY, RENTAL).
     * @param institution The related institution generating the income (if applicable).
     * @param startDate   The date the income stream began.
     * @param endDate     The date the income stream ended (can be null if ongoing).
     * @throws IllegalArgumentException If any mandatory fields are missing or if the end date precedes the start date.
     */
    public IncomeItem(Money amount,
                      String description,
                      IncomeSource source,
                      Institution institution,
                      LocalDate startDate,
                      LocalDate endDate) {
        if (amount == null) {
            throw new IllegalArgumentException("The amount cannot be null.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("The description cannot be blank.");
        }
        if (source == null) {
            throw new IllegalArgumentException("The source of income cannot be null.");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("The start date cannot be null.");
        }

        validateEndDate(startDate, endDate);

        this.amount = amount;
        this.description = description;
        this.source = source;
        this.institution = institution;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Validates that the end date does not logically precede the start date.
     *
     * @param start The start date.
     * @param end   The end date (can be null).
     * @throws IllegalArgumentException If the end date is earlier than the start date.
     */
    private void validateEndDate(LocalDate start, LocalDate end) {
        if (end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("The end date cannot be earlier than the start date.");
        }
    }

    /**
     * Retrieves the monetary amount of the income.
     *
     * @return The income amount.
     */
    public Money getAmount() {
        return amount;
    }

    /**
     * Retrieves the description of the income.
     *
     * @return The description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retrieves the categorical source of the income.
     *
     * @return The income source.
     */
    public IncomeSource getSource() {
        return source;
    }

    /**
     * Retrieves the institution associated with this income.
     *
     * @return The institution, or null if not applicable.
     */
    public Institution getInstitution() {
        return institution;
    }

    /**
     * Retrieves the start date of the income stream.
     *
     * @return The start date.
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Retrieves the end date of the income stream.
     *
     * @return The end date, or null if the income is ongoing.
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Updates the end date of the income stream.
     *
     * @param endDate The new end date.
     * @throws IllegalArgumentException If the new end date precedes the start date.
     */
    public void setEndDate(LocalDate endDate) {
        validateEndDate(this.startDate, endDate);
        this.endDate = endDate;
    }

    /**
     * Returns a formatted textual representation of the income item.
     *
     * @return A string containing key income details and its duration.
     */
    @Override
    public String toString() {
        String fim = (endDate != null) ? endDate.toString() : "present";
        return "Income [" + amount + ", " + source + ", " + description
                + "] from " + startDate + " to " + fim;
    }
}