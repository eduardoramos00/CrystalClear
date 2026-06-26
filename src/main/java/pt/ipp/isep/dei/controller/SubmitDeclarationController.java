package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;
import pt.ipp.isep.dei.repository.FunctionRepository;
import pt.ipp.isep.dei.repository.InstitutionRepository;
import pt.ipp.isep.dei.service.DeclarationSubmissionService;
import pt.ipp.isep.dei.service.DeclarationSubmissionService.ImportedItemsData;
import pt.ipp.isep.dei.service.LocationService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller responsible for coordinating the declaration submission use case (US06).
 * Connects the UI to repositories and the submission service.
 */
public class SubmitDeclarationController {

    private final InstitutionRepository institutionRepo;
    private final FunctionRepository functionRepo;
    private final DeclarationOfInterestsRepository declarationRepo;
    private final DeclarationSubmissionService service;
    private final PoliticalAgent currentAgent;
    private final LocationService locationService;

    private Mandate selectedMandate;

    /**
     * Constructs the controller for declaration submission.
     *
     * @param institutionRepo repository of institutions
     * @param functionRepo    repository of functions
     * @param declarationRepo repository of declarations
     * @param currentAgent    authenticated political agent submitting the declaration
     * @throws IllegalArgumentException if any argument is null
     */
    public SubmitDeclarationController(InstitutionRepository institutionRepo,
                                       FunctionRepository functionRepo,
                                       DeclarationOfInterestsRepository declarationRepo,
                                       PoliticalAgent currentAgent,
                                       LocationService locationService) {
        if (institutionRepo == null) throw new IllegalArgumentException("institutionRepo cannot be null");
        if (functionRepo == null) throw new IllegalArgumentException("functionRepo cannot be null");
        if (declarationRepo == null) throw new IllegalArgumentException("declarationRepo cannot be null");
        if (currentAgent == null) throw new IllegalArgumentException("The agent cannot be null");
        if (locationService == null) throw new IllegalArgumentException("locationService cannot be null");

        this.institutionRepo = institutionRepo;
        this.functionRepo = functionRepo;
        this.declarationRepo = declarationRepo;
        this.currentAgent = currentAgent;
        this.locationService = locationService;
        this.service = new DeclarationSubmissionService(declarationRepo);
    }

    // -----------------------------------------------------------------------
    // Mandate helpers
    // -----------------------------------------------------------------------

    /**
     * Returns the mandates belonging to the authenticated agent.
     *
     * @return list of mandates
     */
    public List<Mandate> getAgentMandates() {
        return currentAgent.getMandates();
    }

    /**
     * Returns the available declaration types for the given mandate.
     * INITIAL is excluded once the agent already has a declaration for that mandate,
     * so the UI never shows an option the agent cannot legally choose.
     *
     * @param mandate the mandate to check
     * @return list of valid declaration types
     */
    public List<DeclarationType> getAvailableDeclarationTypes(Mandate mandate) {
        boolean hasDeclarations = declarationRepo.findAll().stream()
                .anyMatch(d -> d.getSubmittedBy().equals(currentAgent)
                        && d.getMandate().equals(mandate));

        return List.of(DeclarationType.values()).stream()
                .filter(t -> !(hasDeclarations && t == DeclarationType.INITIAL))
                .collect(Collectors.toList());
    }

    /**
     * Validates the declaration type for a mandate (delegates to service / BR07).
     *
     * @param mandate selected mandate
     * @param type    declaration type chosen by the agent
     * @throws IllegalStateException if BR07 is violated
     */
    public void validateDeclarationType(Mandate mandate, DeclarationType type) {
        service.validateDeclarationTypeForMandate(currentAgent, mandate, type);
    }

    /**
     * Finds an existing municipality by name or creates and saves a new one.
     *
     * @param name the municipality name
     * @return the resolved Municipality, or null if name is blank
     */
    public Municipality findOrCreateMunicipality(String name) {
        return locationService.findOrCreateMunicipality(name);
    }

    /**
     * Finds an existing parish by name within a municipality, or creates and saves a new one.
     *
     * @param name         the parish name
     * @param municipality the municipality it belongs to
     * @return the resolved Parish, or null if name is blank
     */
    public Parish findOrCreateParish(String name, Municipality municipality) {
        return locationService.findOrCreateParish(name, municipality);
    }

    // -----------------------------------------------------------------------
    // Import helpers (AC2)
    // -----------------------------------------------------------------------

    /**
     * Returns all previously submitted declarations for the given mandate
     * that can serve as an import source (AC2).
     *
     * @param mandate the selected mandate
     * @return list of previous declarations, in chronological order
     */
    public List<DeclarationOfInterests> getPreviousDeclarations(Mandate mandate) {
        return declarationRepo.findAll().stream()
                .filter(d -> d.getSubmittedBy().equals(currentAgent))
                .filter(d -> d.getMandate().equals(mandate))
                .collect(Collectors.toList());
    }

    /**
     * Imports items from a previously selected declaration (AC2).
     *
     * @param source the declaration to import from
     * @return imported items data object
     */
    public ImportedItemsData importDeclarationData(DeclarationOfInterests source) {
        return service.importItems(source);
    }

    // -----------------------------------------------------------------------
    // Lookup helpers for the UI drop-downs
    // -----------------------------------------------------------------------

    /**
     * Returns all institutions.
     *
     * @return list of institutions
     */
    public List<Institution> getInstitutions() {
        return institutionRepo.findAll();
    }

    /**
     * Returns only institutions of type COMPANY (for business participations).
     *
     * @return list of company institutions
     */
    public List<Institution> getCompanies() {
        return institutionRepo.findByType(InstitutionType.COMPANY);
    }

    /**
     * Returns all registered functions.
     *
     * @return list of functions
     */
    public List<Function> getFunctions() {
        return functionRepo.findAll();
    }

    /**
     * Returns declarations for the given mandate that may be referenced as corrections
     * in an EXCEPTIONAL declaration.
     *
     * @param mandate selected mandate
     * @return list of declarations eligible for correction
     */
    public List<DeclarationOfInterests> getDeclarationsToCorrect(Mandate mandate) {
        return declarationRepo.findAll().stream()
                .filter(d -> d.getSubmittedBy().equals(currentAgent))
                .filter(d -> d.getMandate().equals(mandate))
                .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // Phase 1 — prepare summary
    // -----------------------------------------------------------------------

    /**
     * Prepares the declaration in memory and returns a summary DTO for display.
     * Nothing is persisted at this stage.
     *
     * @param mandate              selected mandate
     * @param declaration          declaration shell with type, date and year set
     * @param correctedDeclaration declaration being corrected (null if not applicable)
     * @param positions            professional position items
     * @param incomes              income items
     * @param assets               asset items
     * @param participations       business participation items
     * @param familyMembers        household family member items (AC1)
     * @return DRAFT summary DTO
     */
    public DeclarationSummaryDTO prepareDeclarationSummary(
            Mandate mandate,
            DeclarationOfInterests declaration,
            DeclarationOfInterests correctedDeclaration,
            List<ProfessionalPositionItem> positions,
            List<IncomeItem> incomes,
            List<AssetItem> assets,
            List<BusinessParticipationItem> participations,
            List<FamilyMember> familyMembers) {

        this.selectedMandate = mandate;

        return service.prepareDeclaration(
                currentAgent, selectedMandate, declaration, correctedDeclaration,
                positions, incomes, assets, participations, familyMembers);
    }

    // -----------------------------------------------------------------------
    // Phase 2 — confirm and persist
    // -----------------------------------------------------------------------

    /**
     * Confirms and persists the previously prepared declaration.
     *
     * @return SUBMITTED summary DTO
     * @throws IllegalStateException if no mandate was selected or no declaration was prepared
     */
    public DeclarationSummaryDTO confirmSubmission() {
        if (selectedMandate == null)
            throw new IllegalStateException("No mandate selected. Please prepare the declaration first.");

        DeclarationOfInterests submitted = service.submitPreparedDeclaration(currentAgent, selectedMandate);
        declarationRepo.save(submitted);

        Mandate mandateCopy = selectedMandate;
        selectedMandate = null; // reset state after successful submission

        return new DeclarationSummaryDTO(
                submitted.getDeclarationType(),
                submitted.getReferenceYear(),
                submitted.getSubmissionDate(),
                submitted.getStatus(),
                submitted.getProfessionalPositionSection().getItems(),
                submitted.getIncomeSection().getItems(),
                submitted.getAssetSection().getItems(),
                submitted.getBusinessParticipationSection().getItems(),
                submitted.getHouseholdSection().getItems());
    }
}