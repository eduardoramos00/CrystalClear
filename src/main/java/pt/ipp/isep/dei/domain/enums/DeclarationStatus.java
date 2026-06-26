package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the lifecycle status of a Declaration of Interests.
 */
public enum DeclarationStatus {
    /**
     * The declaration is currently being filled out and can still be edited by the agent.
     */
    DRAFT,

    /**
     * The declaration has been officially submitted and is awaiting validation.
     */
    SUBMITTED,

    /**
     * The declaration has been reviewed and approved by the Ethics Committee.
     */
    VALIDATED,

    /**
     * The declaration has been reviewed and rejected by the Ethics Committee.
     */
    REJECTED
}