package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the access level and permissions role of a platform user.
 */
public enum UserRole {
    /**
     * A standard user with access to public data and the ability to submit complaints.
     */
    CITIZEN,

    /**
     * A verified media professional with extended access to data (e.g., full property addresses).
     */
    JOURNALIST,

    /**
     * A public official required by law to submit declarations of interests.
     */
    POLITICAL_AGENT,

    /**
     * A system manager responsible for reviewing registrations and managing core platform data.
     */
    ADMINISTRATOR,

    /**
     * A specialized entity responsible for validating or rejecting declarations of interests.
     */
    ETHICS_COMMITTEE_MEMBER
}