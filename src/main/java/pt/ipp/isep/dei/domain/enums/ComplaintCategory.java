package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the category or nature of a formal complaint filed against a political agent.
 */
public enum ComplaintCategory {
    /**
     * A situation where the agent's private interests might improperly influence their public duties.
     */
    CONFLICT_OF_INTEREST,

    /**
     * An unexplained or suspicious increase in the agent's wealth.
     */
    ILLICIT_ENRICHMENT,

    /**
     * The intentional or negligent failure to declare mandatory assets, income, or positions.
     */
    OMISSION_OF_INFORMATION,

    /**
     * General unethical behavior or violation of the code of conduct.
     */
    MISCONDUCT,

    /**
     * Any other type of complaint not covered by the standard categories.
     */
    OTHER
}