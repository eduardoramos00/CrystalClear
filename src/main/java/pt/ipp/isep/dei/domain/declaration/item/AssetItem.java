package pt.ipp.isep.dei.domain.declaration.item;

import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a generic asset item (e.g., real estate, vehicle) declared by a political agent.
 * Extends {@link Item} to include common asset properties like estimated value and acquisition date.
 */
public abstract class AssetItem extends Item {

    @Serial
    private static final long serialVersionUID = 1L;

    private final LocalDate acquisitionDate;
    private Money estimatedValue;

    /**
     * Constructs an AssetItem.
     *
     * @param estimatedValue  The current estimated value of the asset.
     * @param acquisitionDate The date the asset was acquired.
     * @throws IllegalArgumentException If either the estimated value or acquisition date is null.
     */
    public AssetItem(Money estimatedValue, LocalDate acquisitionDate) {
        validateValue(estimatedValue);
        if (acquisitionDate == null) {
            throw new IllegalArgumentException("The acquisition date cannot be null.");
        }
        this.estimatedValue = estimatedValue;
        this.acquisitionDate = acquisitionDate;
    }

    /**
     * Validates the provided estimated value.
     *
     * @param value The value to validate.
     * @throws IllegalArgumentException If the value is null.
     */
    private void validateValue(Money value) {
        if (value == null) throw new IllegalArgumentException("The estimated value cannot be null.");
    }

    /**
     * Retrieves the current estimated monetary value of the asset.
     *
     * @return The estimated value.
     */
    public Money getEstimatedValue() {
        return estimatedValue;
    }

    /**
     * Updates the estimated monetary value of the asset.
     *
     * @param estimatedValue The new estimated value.
     * @throws IllegalArgumentException If the new value is null.
     */
    public void setEstimatedValue(Money estimatedValue) {
        validateValue(estimatedValue);
        this.estimatedValue = estimatedValue;
    }

    /**
     * Retrieves the date the asset was acquired by the agent.
     *
     * @return The acquisition date.
     */
    public LocalDate getAcquisitionDate() {
        return acquisitionDate;
    }
}