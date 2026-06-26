package pt.ipp.isep.dei.domain.declaration.item;

import pt.ipp.isep.dei.domain.enums.VehicleType;
import pt.ipp.isep.dei.domain.utils.Money;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a vehicle asset declared by a political agent.
 * Extends {@link AssetItem} to inherit value and acquisition date handling.
 */
public class Vehicle extends AssetItem {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String description;
    private final VehicleType vehicleType;
    private final String licensePlate;

    /**
     * Constructs a new vehicle item.
     *
     * @param description     A descriptive name for the vehicle (e.g., make, model).
     * @param vehicleType     The classification of the vehicle (e.g., CAR, BOAT).
     * @param licensePlate    The official registration/license plate number.
     * @param estimatedValue  The current estimated value of the vehicle.
     * @param acquisitionDate The date the vehicle was acquired.
     * @throws IllegalArgumentException If any mandatory fields (including those passed to the superclass) are missing or blank.
     */
    public Vehicle(String description, VehicleType vehicleType,
                   String licensePlate, Money estimatedValue, LocalDate acquisitionDate) {
        super(estimatedValue, acquisitionDate);

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("The description cannot be blank.");
        }
        if (vehicleType == null) {
            throw new IllegalArgumentException("The vehicle type cannot be null.");
        }
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("The registration number cannot be blank.");
        }

        this.description = description;
        this.vehicleType = vehicleType;
        this.licensePlate = licensePlate;
    }

    /**
     * Retrieves the descriptive name of the vehicle.
     *
     * @return The description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retrieves the classification type of the vehicle.
     *
     * @return The vehicle type.
     */
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    /**
     * Retrieves the official registration or license plate number.
     *
     * @return The license plate.
     */
    public String getLicensePlate() {
        return licensePlate;
    }

    /**
     * Returns a formatted textual representation of the vehicle asset.
     *
     * @return A string containing key vehicle details including registration and value.
     */
    @Override
    public String toString() {
        return "Vehicle [" + description + ", " + vehicleType + ", "
                + licensePlate + ", " + getEstimatedValue() + "]";
    }
}