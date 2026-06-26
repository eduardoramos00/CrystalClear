package pt.ipp.isep.dei.dto;

import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO used to transfer declaration summary information.
 */
public class DeclarationSummaryDTO {

    private DeclarationType declarationType;
    private int referenceYear;
    private LocalDate submissionDate;
    private DeclarationStatus status;
    private List<ProfessionalPositionItem> positions;
    private List<IncomeItem> incomes;
    private List<AssetItem> assets;
    private List<BusinessParticipationItem> participations;
    private List<FamilyMember> familyMembers;

    /**
     * Constructs a declaration summary DTO.
     *
     * @param declarationType declaration type
     * @param referenceYear reference year
     * @param submissionDate submission date
     * @param status declaration status
     * @param positions professional position items
     * @param incomes income items
     * @param assets asset items
     * @param participations business participation items
     * @param familyMembers    household family member items (AC1)
     */
    public DeclarationSummaryDTO(DeclarationType declarationType,
                                 int referenceYear,
                                 LocalDate submissionDate,
                                 DeclarationStatus status,
                                 List<ProfessionalPositionItem> positions,
                                 List<IncomeItem> incomes,
                                 List<AssetItem> assets,
                                 List<BusinessParticipationItem> participations,
                                 List<FamilyMember> familyMembers) {
        this.declarationType = declarationType;
        this.referenceYear = referenceYear;
        this.submissionDate = submissionDate;
        this.status = status;
        this.positions = positions;
        this.incomes = incomes;
        this.assets = assets;
        this.participations = participations;
        this.familyMembers = familyMembers;
    }

    /**
     * Sets the declaration status.
     *
     * @param status declaration status
     */
    public void setStatus(DeclarationStatus status)      { this.status = status; }

    /**
     * Gets the declaration type.
     *
     * @return declaration type
     */
    public DeclarationType getDeclarationType()     { return declarationType; }

    /**
     * Gets the reference year.
     *
     * @return reference year
     */
    public int getReferenceYear()                        { return referenceYear; }

    /**
     * Gets the submission date.
     *
     * @return submission date
     */
    public LocalDate getSubmissionDate()                 { return submissionDate; }

    /**
     * Gets the declaration status.
     *
     * @return declaration status
     */
    public DeclarationStatus getStatus()                 { return status; }

    /**
     * Gets the professional position items.
     *
     * @return professional position items
     */
    public List<ProfessionalPositionItem> getPositions() { return positions; }

    /**
     * Gets the income items.
     *
     * @return income items
     */
    public List<IncomeItem> getIncomes()                 { return incomes; }

    /**
     * Gets the asset items.
     *
     * @return asset items
     */
    public List<AssetItem> getAssets()                   { return assets; }

    /**
     * Gets the business participation items.
     *
     * @return business participation items
     */
    public List<BusinessParticipationItem> getParticipations() { return participations; }

    /** Returns the household family member items (AC1). */
    public List<FamilyMember> getFamilyMembers()                   { return familyMembers; }

    /**
     * Returns a textual representation of the declaration summary.
     *
     * @return declaration summary information
     */
    @Override
    public String toString() {
        String result = "";

        result = result + "========================================\n";
        result = result + "         DECLARATION SUMMARY\n";
        result = result + "========================================\n";
        result = result + "Type        : " + declarationType + "\n";
        result = result + "Reference Year    : " + referenceYear + "\n";
        result = result + "Submission Date  : " + submissionDate + "\n";
        result = result + "Status      : " + status + "\n";

        result = result + "\n-- Professional Positions (" + positions.size() + ") --\n";
        for (ProfessionalPositionItem position : positions) {
            result = result + "  " + position + "\n";
        }

        result = result + "\n-- Incomes (" + incomes.size() + ") --\n";
        for (IncomeItem income : incomes) {
            result = result + "  " + income + "\n";
        }

        result = result + "\n-- Assets (" + assets.size() + ") --\n";
        for (AssetItem asset : assets) {
            result = result + "  " + asset + "\n";
        }

        result = result + "\n-- Business Participations (" + participations.size() + ") --\n";
        for (BusinessParticipationItem participation : participations) {
            result = result + "  " + participation + "\n";
        }

        result = result + "\n--  Household / Family Members (" + familyMembers.size() + ") --\n";
        for (FamilyMember fm : familyMembers) {
            result = result + "  " + fm + "\n";
        }

        result = result + "========================================\n";
        return result;
    }
}