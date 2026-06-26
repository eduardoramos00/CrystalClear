package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the classification of a declared vehicle asset.
 */
public enum VehicleType {
    /**
     * Land-based motor vehicles (e.g., cars, motorcycles, trucks).
     */
    CAR,

    /**
     * Watercraft and marine vessels (e.g., yachts, sailboats, jet skis).
     */
    BOAT,

    /**
     * Airplanes, helicopters, and other flying vehicles.
     */
    AIRCRAFT,

    /**
     * Any other type of vehicle not covered by the main categories.
     */
    OTHER
}