package pt.ipp.isep.dei.domain.declaration.item;

import pt.ipp.isep.dei.domain.enums.PositionType;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a professional position held by a political agent within a specific institution.
 */
public class ProfessionalPositionItem extends Item {

    @Serial
    private static final long serialVersionUID = 1L;

    private final PositionType positionType;
    private final Institution institution;
    private final List<Function> functions;
    private final LocalDate startDate;
    private LocalDate endDate;
    private Money payment;

    /**
     * Constructs a new professional position item.
     *
     * @param positionType The type of position (e.g., PUBLIC, PRIVATE).
     * @param institution  The institution where the position is held.
     * @param functions    The specific functions/roles performed within the institution.
     * @param startDate    The date the position started.
     * @param endDate      The date the position ended (can be null if ongoing).
     * @param payment      The remuneration received for the position.
     * @throws IllegalArgumentException If any mandatory fields are missing, the functions list is empty,
     * or if the end date precedes the start date.
     */
    public ProfessionalPositionItem(PositionType positionType,
                                    Institution institution,
                                    List<Function> functions,
                                    LocalDate startDate,
                                    LocalDate endDate,
                                    Money payment) {
        if (positionType == null) {
            throw new IllegalArgumentException("The position type cannot be null.");
        }
        if (institution == null) {
            throw new IllegalArgumentException("The institution cannot be null.");
        }
        if (functions == null || functions.isEmpty()) {
            throw new IllegalArgumentException("You must indicate at least one function.");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("The start date cannot be null.");
        }
        if (payment == null) {
            throw new IllegalArgumentException("The payment cannot be null.");
        }

        validateEndDate(startDate, endDate);

        this.positionType = positionType;
        this.institution = institution;
        this.functions = new ArrayList<>(functions);
        this.startDate = startDate;
        this.endDate = endDate;
        this.payment = payment;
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
     * Retrieves the nature/type of the position.
     *
     * @return The position type.
     */
    public PositionType getPositionType() {
        return positionType;
    }

    /**
     * Retrieves the institution where the position is held.
     *
     * @return The institution.
     */
    public Institution getInstitution() {
        return institution;
    }

    /**
     * Retrieves the specific functions or roles performed.
     *
     * @return An unmodifiable list of functions to protect internal state.
     */
    public List<Function> getFunctions() {
        return Collections.unmodifiableList(functions);
    }

    /**
     * Retrieves the start date of the position.
     *
     * @return The start date.
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Retrieves the end date of the position.
     *
     * @return The end date, or null if ongoing.
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Updates the end date of the position.
     *
     * @param endDate The new end date.
     * @throws IllegalArgumentException If the new end date precedes the start date.
     */
    public void setEndDate(LocalDate endDate) {
        validateEndDate(this.startDate, endDate);
        this.endDate = endDate;
    }

    /**
     * Retrieves the remuneration for the position.
     *
     * @return The payment.
     */
    public Money getPayment() {
        return payment;
    }

    /**
     * Returns a formatted textual representation of the professional position.
     *
     * @return A string containing key position details and duration.
     */
    @Override
    public String toString() {
        String fim = (endDate != null) ? endDate.toString() : "present";
        return "Position [" + positionType + "] at " + institution.getName()
                + ", functions=" + functions
                + ", from " + startDate + " to " + fim
                + ", payment=" + payment;
    }
}