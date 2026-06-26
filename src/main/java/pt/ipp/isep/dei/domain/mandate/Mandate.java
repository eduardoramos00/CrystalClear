package pt.ipp.isep.dei.domain.mandate;

import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents the specific period during which a Political Agent exercises a given political role.
 * <p>
 * Enforces Business Rule 01 (BR01): A Political Agent may hold multiple Mandates
 * simultaneously if legally compatible.
 * </p>
 */
public class Mandate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final PoliticalRole politicalRole;
    private final Institution institution;
    private final LocalDate startDate;
    private LocalDate endDate; // null if still active
    private String description;

    /**
     * Constructs a new Mandate.
     * The end date is null by default, meaning the mandate is currently active.
     *
     * @param startDate     The date the mandate officially started.
     * @param politicalRole The political role exercised (e.g., DEPUTY, MAYOR).
     * @param description   A description of the mandate (e.g., "XIV Legislatura").
     * @throws IllegalArgumentException If the start date or political role are null.
     */
    public Mandate(LocalDate startDate, PoliticalRole politicalRole, Institution institution, String description) {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date must not be null.");
        }
        if (politicalRole == null) {
            throw new IllegalArgumentException("Political role must not be null.");
        }
        if (institution == null) {
            throw new IllegalArgumentException("Institution must not be null.");
        }
        this.startDate = startDate;
        this.politicalRole = politicalRole;
        this.institution = institution;
        this.description = (description == null || description.isBlank()) ? null : description.trim();
        this.endDate = null; // active by default
    }

    /**
     * Terminates the mandate by setting an official end date.
     * The end date must be logically sound (on or after the start date).
     *
     * @param endDate The date the mandate concluded.
     * @throws IllegalArgumentException If the end date is null or logically precedes the start date.
     * @throws IllegalStateException    If the mandate has already been terminated.
     */
    public void terminate(LocalDate endDate) {
        if (!isActive()) {
            throw new IllegalStateException("Cannot terminate a mandate that is already concluded.");
        }
        if (endDate == null) {
            throw new IllegalArgumentException("To terminate a mandate, an end date must be provided.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must not be before the start date.");
        }
        this.endDate = endDate;
    }

    /**
     * Checks if the mandate is currently ongoing.
     * A mandate is considered active if it has no officially recorded end date.
     *
     * @return true if active, false if terminated.
     */
    public boolean isActive() {
        return endDate == null;
    }

    /**
     * Verifies if a specific date falls within this mandate's active time frame.
     * This is crucial for validating Complaint dates (BR06).
     *
     * @param date The specific date to verify.
     * @return true if the date falls between the start and end dates (inclusive), false otherwise.
     */
    public boolean isActiveOn(LocalDate date) {
        if (date == null) return false;

        boolean afterStart = !date.isBefore(startDate);
        boolean beforeEnd = (endDate == null) || !date.isAfter(endDate);

        return afterStart && beforeEnd;
    }

    /**
     * Retrieves the start date of the mandate.
     *
     * @return The start date.
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Retrieves the end date of the mandate, if it has concluded.
     *
     * @return The end date, or null if currently active.
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Retrieves the political role exercised during this mandate.
     *
     * @return The political role.
     */
    public PoliticalRole getPoliticalRole() {
        return politicalRole;
    }

    /**
     * Retrieves the institution where this mandate is held.
     *
     * @return The institution.
     */
    public Institution getInstitution() {
        return institution;
    }

    /**
     * Retrieves the descriptive context of the mandate.
     *
     * @return The description, or null if none was provided.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Updates the descriptive context of the mandate.
     *
     * @param description The new description.
     */
    public void setDescription(String description) {
        this.description = (description == null || description.isBlank()) ? null : description.trim();
    }

    /**
     * Returns a formatted string representation of the mandate's state.
     *
     * @return A string detailing the role, dates, and active status.
     */
    @Override
    public String toString() {
        return String.format("Mandate{role=%s, institution=%s, start=%s, end=%s, active=%s}",
                politicalRole, institution.getName(),
                startDate, endDate == null ? "ongoing" : endDate, isActive());
    }
}