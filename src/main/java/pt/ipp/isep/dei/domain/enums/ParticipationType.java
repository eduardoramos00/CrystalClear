package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the financial instrument or structural type of a business participation.
 */
public enum ParticipationType {
    /**
     * A percentage stake or quota in a limited liability company (Lda).
     */
    QUOTA,

    /**
     * Shares held in a public or joint-stock company (S.A.).
     */
    SHARE,

    /**
     * Corporate debt securities or bonds.
     */
    BOND,

    /**
     * Debt securities issued by a national government.
     */
    GOVERNMENT_BOND
}