package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsible for preparing and submitting declarations of interests.
 * Handles validation (BR07, BR02, BR11), optional import from a previous
 * declaration (AC2), and the two-phase prepare/submit flow.
 */
public class DeclarationSubmissionService {

    private final DeclarationOfInterestsRepository declarationRepo;
    private DeclarationOfInterests preparedDeclaration;

    /**
     * Constructs a declaration submission service.
     *
     * @param declarationRepo repository of declarations
     * @throws IllegalArgumentException if the repository is null
     */
    public DeclarationSubmissionService(DeclarationOfInterestsRepository declarationRepo) {
        if (declarationRepo == null)
            throw new IllegalArgumentException("The declaration repository cannot be null.");
        this.declarationRepo = declarationRepo;
    }

    // -----------------------------------------------------------------------
    // BR07 validation — called early so the agent does not waste time filling
    // in sections if the declaration type is already invalid for this mandate.
    // -----------------------------------------------------------------------

    /**
     * Validates the declaration type for the given mandate (BR07).
     * INITIAL is only allowed when no declaration exists yet for that mandate.
     * INITIAL is blocked once at least one declaration exists.
     *
     * @param agent   political agent submitting the declaration
     * @param mandate mandate related to the declaration
     * @param type    declaration type chosen by the agent
     * @throws IllegalArgumentException if any argument is null
     * @throws IllegalStateException    if BR07 is violated
     */
    public void validateDeclarationTypeForMandate(PoliticalAgent agent, Mandate mandate, DeclarationType type) {
        if (agent == null) throw new IllegalArgumentException("Political Agent is required.");
        if (mandate == null) throw new IllegalArgumentException("Mandate is required.");
        if (type == null) throw new IllegalArgumentException("The declaration type is mandatory.");

        List<DeclarationOfInterests> mandateDeclarations = declarationRepo.findAll().stream()
                .filter(d -> d.getSubmittedBy().equals(agent))
                .filter(d -> d.getMandate().equals(mandate))
                .collect(Collectors.toList());

        boolean isFirstForThisMandate = mandateDeclarations.isEmpty();

        if (isFirstForThisMandate && type != DeclarationType.INITIAL) {
            throw new IllegalStateException("BR07: The first declaration for a new Mandate must be of type INITIAL.");
        }
        if (!isFirstForThisMandate && type == DeclarationType.INITIAL) {
            throw new IllegalStateException("An INITIAL declaration was already submitted for this specific mandate.");
        }
    }

    // -----------------------------------------------------------------------
    // AC2 — import items from a previously submitted declaration
    // -----------------------------------------------------------------------

    /**
     * Builds lists of items copied from a previously submitted declaration (AC2).
     * The returned lists are independent copies; modifying them does not affect
     * the original declaration.
     *
     * @param source the declaration to import from
     * @return a wrapper holding all copied item lists, ready to pre-fill the form
     * @throws IllegalArgumentException if source is null
     */
    public ImportedItemsData importItems(DeclarationOfInterests source) {
        if (source == null)
            throw new IllegalArgumentException("Source declaration cannot be null.");

        List<ProfessionalPositionItem> positions  = new ArrayList<>(source.getProfessionalPositionSection().getItems());
        List<IncomeItem>               incomes     = new ArrayList<>(source.getIncomeSection().getItems());
        List<AssetItem>                assets      = new ArrayList<>(source.getAssetSection().getItems());
        List<BusinessParticipationItem> parts      = new ArrayList<>(source.getBusinessParticipationSection().getItems());
        List<FamilyMember>             family      = new ArrayList<>(source.getHouseholdSection().getItems());

        return new ImportedItemsData(positions, incomes, assets, parts, family);
    }

    // -----------------------------------------------------------------------
    // Phase 1 — prepare (in memory, not persisted)
    // -----------------------------------------------------------------------

    /**
     * Phase 1: validates business rules and fills the declaration in memory.
     * The declaration is NOT persisted until {@link #submitPreparedDeclaration} is called.
     *
     * @param agent                political agent submitting the declaration
     * @param mandate              mandate related to the declaration
     * @param declaration          declaration shell (type, date, year already set)
     * @param correctedDeclaration declaration being corrected, or null
     * @param positions            professional position items
     * @param incomes              income items
     * @param assets               asset items
     * @param participations       business participation items
     * @param familyMembers        household family members (AC1)
     * @return DTO with a DRAFT-status summary for the UI to display
     * @throws IllegalArgumentException if declaration or its submission date is null
     * @throws IllegalStateException    if any business rule is violated
     */
    public DeclarationSummaryDTO prepareDeclaration(
            PoliticalAgent agent,
            Mandate mandate,
            DeclarationOfInterests declaration,
            DeclarationOfInterests correctedDeclaration,
            List<ProfessionalPositionItem> positions,
            List<IncomeItem> incomes,
            List<AssetItem> assets,
            List<BusinessParticipationItem> participations,
            List<FamilyMember> familyMembers) {

        if (declaration == null)
            throw new IllegalArgumentException("The declaration cannot be null.");
        if (declaration.getSubmissionDate() == null)
            throw new IllegalArgumentException("The submission date is mandatory.");

        if (correctedDeclaration != null) {
            declaration.setCorrectsDeclaration(correctedDeclaration);
        }

        // Reuse the dedicated BR07 method — avoids duplicating logic
        validateDeclarationTypeForMandate(agent, mandate, declaration.getDeclarationType());

        // Fill sections
        for (ProfessionalPositionItem p : positions) {
            declaration.getProfessionalPositionSection().addItem(p);
        }
        for (IncomeItem inc : incomes) {
            declaration.getIncomeSection().addItem(inc);
        }
        for (AssetItem ast : assets) {
            declaration.getAssetSection().addItem(ast);
        }
        for (BusinessParticipationItem bp : participations) {
            declaration.getBusinessParticipationSection().addItem(bp);
        }
        for (FamilyMember fm : familyMembers) {
            declaration.getHouseholdSection().addItem(fm);
        }

        this.preparedDeclaration = declaration;

        return new DeclarationSummaryDTO(
                declaration.getDeclarationType(),
                declaration.getReferenceYear(),
                declaration.getSubmissionDate(),
                declaration.getStatus(),
                positions, incomes, assets, participations, familyMembers);
    }

    // -----------------------------------------------------------------------
    // Phase 2 — submit (persist)
    // -----------------------------------------------------------------------

    /**
     * Phase 2: finalises submission by binding the agent and mandate,
     * transitioning status to SUBMITTED.
     * Clears internal state to prevent accidental double-submit.
     *
     * @param agent   political agent submitting the declaration
     * @param mandate mandate related to the declaration
     * @return the submitted declaration
     * @throws IllegalStateException if {@link #prepareDeclaration} was not called first
     */
    public DeclarationOfInterests submitPreparedDeclaration(PoliticalAgent agent, Mandate mandate) {
        if (preparedDeclaration == null)
            throw new IllegalStateException("No declaration prepared. Call prepareDeclaration() first.");

        preparedDeclaration.submit(agent, mandate);
        DeclarationOfInterests submitted = preparedDeclaration;
        preparedDeclaration = null; // guard against double-submit
        return submitted;
    }

    // -----------------------------------------------------------------------
    // Inner helper — carries imported item lists back to the controller/UI
    // -----------------------------------------------------------------------

    /**
     * Simple value object returned by {@link #importItems}.
     * Holds the copied item lists from a previously submitted declaration.
     */
    public static class ImportedItemsData {

        private final List<ProfessionalPositionItem>  positions;
        private final List<IncomeItem>                incomes;
        private final List<AssetItem>                 assets;
        private final List<BusinessParticipationItem> participations;
        private final List<FamilyMember>              familyMembers;

        /**
         * Constructs an ImportedItemsData container.
         *
         * @param positions      imported professional position items
         * @param incomes        imported income items
         * @param assets         imported asset items
         * @param participations imported business participation items
         * @param familyMembers  imported household family members
         */
        public ImportedItemsData(List<ProfessionalPositionItem> positions,
                                 List<IncomeItem> incomes,
                                 List<AssetItem> assets,
                                 List<BusinessParticipationItem> participations,
                                 List<FamilyMember> familyMembers) {
            this.positions      = positions;
            this.incomes        = incomes;
            this.assets         = assets;
            this.participations = participations;
            this.familyMembers  = familyMembers;
        }

        /** Returns imported professional position items. */
        public List<ProfessionalPositionItem>  getPositions()      { return positions; }
        /** Returns imported income items. */
        public List<IncomeItem>                getIncomes()        { return incomes; }
        /** Returns imported asset items. */
        public List<AssetItem>                 getAssets()         { return assets; }
        /** Returns imported business participation items. */
        public List<BusinessParticipationItem> getParticipations() { return participations; }
        /** Returns imported household family member items. */
        public List<FamilyMember>              getFamilyMembers()  { return familyMembers; }
    }
}