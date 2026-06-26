package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the result of an assessment made by the Ethics Committee
 * regarding a complaint submitted about a political agent.
 */
public enum ComplaintAssessmentResult {
    /**
     * Indicates that the complaint was considered valid after assessment.
     */
    VALID,

    /**
     * Indicates that the complaint was considered invalid after assessment.
     */
    INVALID
}