package pt.ipp.isep.dei.domain.declaration.item;

import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.ParticipationType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a business participation (e.g., shares, quotas) held by a political agent.
 * Enforces business rules regarding company types (BR02) and percentage stakes (BR11).
 */
public class BusinessParticipationItem extends Item {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Institution institution;
    private final ParticipationType participationType;
    private final Double percentageStake;
    private final Money acquisitionCost;
    private Money marketValue;

    /**
     * Constructs a new business participation item.
     *
     * @param institution       The company related to the participation.
     * @param participationType The specific type of participation (e.g., QUOTA).
     * @param percentageStake   The percentage stake (only required/allowed for QUOTA participations).
     * @param acquisitionCost   The initial cost to acquire the participation.
     * @param marketValue       The current estimated market value of the participation.
     * @throws IllegalArgumentException If any mandatory fields are missing, if the institution is not a COMPANY (BR02),
     * or if the percentage rules for QUOTA types are violated (BR11).
     */
    public BusinessParticipationItem(Institution institution,
                                     ParticipationType participationType,
                                     Double percentageStake,
                                     Money acquisitionCost,
                                     Money marketValue) {
        if (institution == null) {
            throw new IllegalArgumentException("The institution cannot be null.");
        }
        if (institution.getInstitutionType() != InstitutionType.COMPANY) {
            throw new IllegalArgumentException("Participation must be associated with a COMPANY. (BR02)");
        }
        if (participationType == null) {
            throw new IllegalArgumentException("The type of participation cannot be null.");
        }

        // BR11 Validation
        if (participationType == ParticipationType.QUOTA && percentageStake == null) {
            throw new IllegalArgumentException("The percentage is mandatory for the QUOTA type. (BR11)");
        }
        if (participationType != ParticipationType.QUOTA && percentageStake != null) {
            throw new IllegalArgumentException("The percentage is only applicable to the QUOTA type. (BR11)");
        }
        if (percentageStake != null && (percentageStake < 0 || percentageStake > 100)) {
            throw new IllegalArgumentException("The percentage should be between 0 and 100.");
        }
        if (acquisitionCost == null) {
            throw new IllegalArgumentException("The acquisition cost cannot be null.");
        }

        this.institution = institution;
        this.participationType = participationType;
        this.percentageStake = percentageStake;
        this.acquisitionCost = acquisitionCost;

        validateMarketValue(marketValue);
        this.marketValue = marketValue;
    }

    /**
     * Validates the provided market value.
     *
     * @param value The market value to validate.
     * @throws IllegalArgumentException If the value is null.
     */
    private void validateMarketValue(Money value) {
        if (value == null) {
            throw new IllegalArgumentException("The market value cannot be null.");
        }
    }

    /**
     * Retrieves the institution (company) associated with this participation.
     *
     * @return The institution.
     */
    public Institution getInstitution() {
        return institution;
    }

    /**
     * Retrieves the nature of the participation.
     *
     * @return The participation type.
     */
    public ParticipationType getParticipationType() {
        return participationType;
    }

    /**
     * Retrieves the percentage of ownership.
     *
     * @return The percentage stake, or null if not applicable.
     */
    public Double getPercentageStake() {
        return percentageStake;
    }

    /**
     * Retrieves the initial cost paid for this participation.
     *
     * @return The acquisition cost.
     */
    public Money getAcquisitionCost() {
        return acquisitionCost;
    }

    /**
     * Retrieves the current estimated market value.
     *
     * @return The market value.
     */
    public Money getMarketValue() {
        return marketValue;
    }

    /**
     * Updates the current estimated market value.
     *
     * @param marketValue The new market value.
     * @throws IllegalArgumentException If the new value is null.
     */
    public void setMarketValue(Money marketValue) {
        validateMarketValue(marketValue);
        this.marketValue = marketValue;
    }

    /**
     * Returns a formatted textual representation of the business participation.
     *
     * @return A string containing key participation details.
     */
    @Override
    public String toString() {
        String stake = (percentageStake != null) ? ", " + percentageStake + "%" : "";
        return "Participation [" + institution.getName() + ", " + participationType
                + stake + ", cost=" + acquisitionCost + ", market=" + marketValue + "]";
    }
}