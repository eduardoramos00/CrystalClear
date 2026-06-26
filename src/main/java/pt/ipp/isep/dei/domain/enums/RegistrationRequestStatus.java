package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the current stage of a user's registration request in the system.
 */
public enum RegistrationRequestStatus {
    /**
     * The registration request has been submitted and is awaiting review by an Administrator.
     */
    PENDING,

    /**
     * The registration request has been accepted, and the user account has been successfully created.
     */
    APPROVED,

    /**
     * The registration request has been analyzed and denied by an Administrator.
     */
    REJECTED
}