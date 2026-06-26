package pt.ipp.isep.dei.domain.enums;

/**
 * Represents the nature or origin of a declared income stream.
 */
public enum IncomeSource {
    /**
     * Subsidies, grants, or financial support provided by public or private entities.
     */
    SUPPORT_SUBSIDY,

    /**
     * Earnings distributed to shareholders from corporate profits.
     */
    DIVIDEND,

    /**
     * Income generated from leasing or renting out real estate or other assets.
     */
    RENTAL,

    /**
     * Any other source of income (e.g., standard salaries, freelance work).
     */
    OTHER
}