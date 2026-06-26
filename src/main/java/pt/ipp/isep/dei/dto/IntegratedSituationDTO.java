package pt.ipp.isep.dei.dto;

import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.declaration.item.FamilyMember;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Read model returned by US09 (Consult the Integrated Situation of a
 * Political Agent on a given date). It carries the items considered
 * active on {@code referenceDate}, grouped by section, plus the agent
 * context required by the UI for a self-contained presentation.
 */
public class IntegratedSituationDTO {

    private final String agentName;
    private final String agentNationalIdNumber;
    private final LocalDate referenceDate;
    private final List<ProfessionalPositionItem> activePositions;
    private final List<IncomeItem> activeIncomes;
    private final List<AssetItem> activeAssets;
    private final List<BusinessParticipationItem> activeParticipations;
    private final List<FamilyMember> householdMembers;
    private final int sourceDeclarationCount;

    /**
     * Constructs an integrated situation snapshot.
     *
     * @param agentName agent display name
     * @param agentNationalIdNumber agent national identification number
     * @param referenceDate date the snapshot refers to
     * @param activePositions positions active on {@code referenceDate}
     * @param activeIncomes incomes active on {@code referenceDate}
     * @param activeAssets assets acquired on or before {@code referenceDate}
     * @param activeParticipations business participations active on {@code referenceDate}
     * @param householdMembers family members declared in validated declarations
     * @param sourceDeclarationCount number of validated declarations contributing to the snapshot
     */
    public IntegratedSituationDTO(String agentName,
                                  String agentNationalIdNumber,
                                  LocalDate referenceDate,
                                  List<ProfessionalPositionItem> activePositions,
                                  List<IncomeItem> activeIncomes,
                                  List<AssetItem> activeAssets,
                                  List<BusinessParticipationItem> activeParticipations,
                                  List<FamilyMember> householdMembers,
                                  int sourceDeclarationCount) {
        if (referenceDate == null) {
            throw new IllegalArgumentException("The reference date cannot be null.");
        }
        this.agentName = agentName;
        this.agentNationalIdNumber = agentNationalIdNumber;
        this.referenceDate = referenceDate;
        this.activePositions = activePositions == null
                ? Collections.<ProfessionalPositionItem>emptyList()
                : Collections.unmodifiableList(activePositions);
        this.activeIncomes = activeIncomes == null
                ? Collections.<IncomeItem>emptyList()
                : Collections.unmodifiableList(activeIncomes);
        this.activeAssets = activeAssets == null
                ? Collections.<AssetItem>emptyList()
                : Collections.unmodifiableList(activeAssets);
        this.activeParticipations = activeParticipations == null
                ? Collections.<BusinessParticipationItem>emptyList()
                : Collections.unmodifiableList(activeParticipations);
        this.householdMembers = householdMembers == null
                ? Collections.<FamilyMember>emptyList()
                : Collections.unmodifiableList(householdMembers);
        this.sourceDeclarationCount = sourceDeclarationCount;
    }

    /**
     * @return display name of the political agent.
     */
    public String getAgentName() {
        return agentName;
    }

    /**
     * @return national identification number of the political agent.
     */
    public String getAgentNationalIdNumber() {
        return agentNationalIdNumber;
    }

    /**
     * @return reference date the snapshot was generated for.
     */
    public LocalDate getReferenceDate() {
        return referenceDate;
    }

    /**
     * @return unmodifiable list of positions active on the reference date.
     */
    public List<ProfessionalPositionItem> getActivePositions() {
        return activePositions;
    }

    /**
     * @return unmodifiable list of incomes active on the reference date.
     */
    public List<IncomeItem> getActiveIncomes() {
        return activeIncomes;
    }

    /**
     * @return unmodifiable list of assets acquired on or before the reference date.
     */
    public List<AssetItem> getActiveAssets() {
        return activeAssets;
    }

    /**
     * @return unmodifiable list of business participations active on the reference date.
     */
    public List<BusinessParticipationItem> getActiveParticipations() {
        return activeParticipations;
    }

    /**
     * @return unmodifiable list of family members declared in validated declarations.
     */
    public List<FamilyMember> getHouseholdMembers() {
        return householdMembers;
    }

    /**
     * @return number of validated declarations that contributed to this snapshot.
     */
    public int getSourceDeclarationCount() {
        return sourceDeclarationCount;
    }

    /**
     * Computes the total income amount (EUR) across the active incomes.
     *
     * @return sum of active income amounts
     */
    public double getTotalIncomeAmount() {
        double sum = 0.0;
        for (IncomeItem item : activeIncomes) {
            sum += item.getAmount().getAmount();
        }
        return sum;
    }

    /**
     * Computes the total estimated value (EUR) across active assets.
     *
     * @return sum of asset estimated values
     */
    public double getTotalAssetsEstimatedValue() {
        double sum = 0.0;
        for (AssetItem item : activeAssets) {
            sum += item.getEstimatedValue().getAmount();
        }
        return sum;
    }

    /**
     * Computes the total market value (EUR) across active business participations.
     *
     * @return sum of participations market values
     */
    public double getTotalParticipationsMarketValue() {
        double sum = 0.0;
        for (BusinessParticipationItem item : activeParticipations) {
            sum += item.getMarketValue().getAmount();
        }
        return sum;
    }

    /**
     * Indicates whether the snapshot has any information to show.
     *
     * @return true if all four sections are empty
     */
    public boolean isEmpty() {
        return activePositions.isEmpty()
                && activeIncomes.isEmpty()
                && activeAssets.isEmpty()
                && activeParticipations.isEmpty()
                && householdMembers.isEmpty();
    }
}
