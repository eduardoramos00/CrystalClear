package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the current processing state of a complaint within the system.
 */
public enum ComplaintStatus {
    /**
     * The complaint has been submitted but not yet analyzed.
     */
    OPEN,

    /**
     * The complaint is currently being investigated by the Ethics Committee.
     */
    UNDER_REVIEW,

    /**
     * The investigation has concluded, and the complaint is resolved or dismissed.
     */
    CLOSED
}