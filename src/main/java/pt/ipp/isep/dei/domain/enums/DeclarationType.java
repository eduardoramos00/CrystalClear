package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the context or timing category of a Declaration of Interests.
 */
public enum DeclarationType {
    /**
     * The initial declaration submitted when a political agent starts a new mandate.
     */
    INITIAL,

    /**
     * The mandatory regular declaration submitted periodically (e.g., annually).
     */
    REGULAR,

    /**
     * A spontaneous declaration submitted when significant changes to wealth or positions occur.
     */
    EXCEPTIONAL
}