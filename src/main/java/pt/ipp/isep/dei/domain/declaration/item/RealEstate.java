package pt.ipp.isep.dei.domain.declaration.item;

import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a physical real estate asset declared by a political agent.
 * Extends {@link AssetItem} to inherit value and acquisition date handling.
 */
public class RealEstate extends AssetItem {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String description;
    private final AssetType assetType;
    private final String address;
    private final Municipality municipality;
    private final Parish parish;

    /**
     * Constructs a new real estate item.
     *
     * @param description     A descriptive name or summary of the property.
     * @param assetType       The classification of the asset (e.g., URBAN, RUSTIC).
     * @param address         The full physical street address of the property.
     * @param municipality    The municipality where the property is located.
     * @param parish          The parish where the property is located (can be null).
     * @param estimatedValue  The current estimated value of the property.
     * @param acquisitionDate The date the property was acquired.
     * @throws IllegalArgumentException If any mandatory fields (including those passed to the superclass) are missing or blank.
     */
    public RealEstate(String description, AssetType assetType,
                      String address, Municipality municipality, Parish parish,
                      Money estimatedValue, LocalDate acquisitionDate) {
        super(estimatedValue, acquisitionDate);

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("The description cannot be blank.");
        }
        if (assetType == null) {
            throw new IllegalArgumentException("The type of real estate cannot be null.");
        }
        if (municipality == null) {
            throw new IllegalArgumentException("The municipality cannot be null.");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("The address cannot be blank.");
        }

        this.description = description;
        this.assetType = assetType;
        this.address = address;
        this.municipality = municipality;
        this.parish = parish;
    }

    /**
     * Retrieves the description of the property.
     *
     * @return The description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retrieves the classification type of the property.
     *
     * @return The asset type.
     */
    public AssetType getAssetType() {
        return assetType;
    }

    /**
     * Retrieves the physical street address of the property.
     *
     * @return The address.
     */
    public String getAddress() {
        return address;
    }

    /**
     * Retrieves the municipality where the property is situated.
     *
     * @return The municipality.
     */
    public Municipality getMunicipality() {
        return municipality;
    }

    /**
     * Retrieves the parish where the property is situated.
     *
     * @return The parish, or null if not applicable/declared.
     */
    public Parish getParish() {
        return parish;
    }

    /**
     * Returns a formatted textual representation of the real estate asset.
     *
     * @return A string containing key property details including location and value.
     */
    @Override
    public String toString() {
        String freg = (parish != null) ? "/" + parish.getName() : "";
        return "Real Estate [" + description + ", " + assetType + ", "
                + municipality.getName() + freg + ", " + getEstimatedValue() + "]";
    }
}