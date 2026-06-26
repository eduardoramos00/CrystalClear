package pt.ipp.isep.dei.domain.declaration;

import pt.ipp.isep.dei.domain.declaration.item.Item;
import pt.ipp.isep.dei.domain.declaration.section.*;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a Declaration of Interests submitted by a Political Agent.
 * This class acts as the root entity for all five sections:
 * professional positions, income, assets, business participations, and household (AC1).
 * It enforces state transitions (DRAFT -> SUBMITTED -> VALIDATED/REJECTED) and
 * business rules regarding edits and corrections.
 */
public class DeclarationOfInterests implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final ProfessionalPositionSection professionalPositionSection;
    private final IncomeSection incomeSection;
    private final AssetSection assetSection;
    private final BusinessParticipationSection businessParticipationSection;
    private final HouseholdSection householdSection;
    private final List<DeclarationComment> comments;

    private DeclarationType declarationType;
    private LocalDate submissionDate;
    private int referenceYear;
    private DeclarationStatus status;
    private PoliticalAgent submittedBy;
    private Mandate mandate;
    private DeclarationOfInterests correctsDeclaration; // BR04
    private EthicsCommitteeMember validatedBy;

    /**
     * Constructs a new Declaration of Interests.
     * Initialises all five component sections as empty and sets the initial state to DRAFT.
     */
    public DeclarationOfInterests() {
        this.professionalPositionSection = new ProfessionalPositionSection();
        this.incomeSection = new IncomeSection();
        this.assetSection = new AssetSection();
        this.businessParticipationSection = new BusinessParticipationSection();
        this.householdSection = new HouseholdSection();
        this.comments = new ArrayList<>();
        this.status = DeclarationStatus.DRAFT;
    }

    // -----------------------------------------------------------------------
    // State transitions
    // -----------------------------------------------------------------------

    /**
     * Submits the declaration, locking it from further edits.
     *
     * @param agent   the political agent submitting the declaration
     * @param mandate the mandate associated with this declaration
     * @throws IllegalArgumentException if agent or mandate is null
     * @throws IllegalStateException    if the declaration is not in DRAFT state
     */
    public void submit(PoliticalAgent agent, Mandate mandate) {
        if (agent == null) throw new IllegalArgumentException("Agent is required.");
        if (mandate == null) throw new IllegalArgumentException("Mandate is required.");
        ensureIsDraft();
        this.submittedBy = agent;
        this.mandate = mandate;
        this.status = DeclarationStatus.SUBMITTED;
    }

    /**
     * Validates a submitted declaration.
     *
     * @param member the ethics committee member performing the validation
     * @throws IllegalArgumentException if member is null
     * @throws IllegalStateException    if the declaration is not in SUBMITTED state
     */
    public void validateBy(EthicsCommitteeMember member) {
        if (member == null) throw new IllegalArgumentException("The member cannot be null.");
        if (this.status != DeclarationStatus.SUBMITTED) {
            throw new IllegalStateException("Only declarations with status SUBMITTED can be validated.");
        }
        this.status = DeclarationStatus.VALIDATED;
        this.validatedBy = member;
    }

    /**
     * Rejects a submitted declaration.
     * A declaration can only be rejected if at least one explanatory comment is attached.
     *
     * @param member the ethics committee member performing the rejection
     * @throws IllegalArgumentException if member is null
     * @throws IllegalStateException    if the declaration is not SUBMITTED or has no comments
     */
    public void rejectBy(EthicsCommitteeMember member) {
        if (member == null) throw new IllegalArgumentException("The member cannot be null.");
        if (this.status != DeclarationStatus.SUBMITTED) {
            throw new IllegalStateException("Only declarations with status SUBMITTED can be rejected.");
        }
        if (comments.isEmpty()) {
            throw new IllegalStateException("It is not possible to reject a declaration without at least one comment.");
        }
        this.status = DeclarationStatus.REJECTED;
        this.validatedBy = member;
    }

    /**
     * Adds an administrative comment to a specific section or item of the declaration.
     *
     * @param targetSection the section the comment refers to (null for general comments)
     * @param targetItem    the specific item the comment refers to (null if section-level)
     * @param text          the text content of the comment
     * @param author        the ethics committee member making the comment
     */
    public void addComment(Section targetSection, Item targetItem, String text, EthicsCommitteeMember author) {
        comments.add(new DeclarationComment(text, author, targetSection, targetItem));
    }

    // -----------------------------------------------------------------------
    // Section accessors
    // -----------------------------------------------------------------------

    /**
     * Returns the professional position section.
     *
     * @return professional position section
     */
    public ProfessionalPositionSection getProfessionalPositionSection() {
        return professionalPositionSection;
    }

    /**
     * Returns the income section.
     *
     * @return income section
     */
    public IncomeSection getIncomeSection() {
        return incomeSection;
    }

    /**
     * Returns the asset section.
     *
     * @return asset section
     */
    public AssetSection getAssetSection() {
        return assetSection;
    }

    /**
     * Returns the business participation section.
     *
     * @return business participation section
     */
    public BusinessParticipationSection getBusinessParticipationSection() {
        return businessParticipationSection;
    }

    /**
     * Returns the household section (AC1 — Sprint 3).
     *
     * @return household section
     */
    public HouseholdSection getHouseholdSection() {
        return householdSection;
    }

    /**
     * Returns all five structural sections for iteration purposes.
     *
     * @return unmodifiable list of all sections
     */
    public List<Section> getSections() {
        return List.of(
                professionalPositionSection,
                incomeSection,
                assetSection,
                businessParticipationSection,
                householdSection
        );
    }

    // -----------------------------------------------------------------------
    // Header field getters / setters
    // -----------------------------------------------------------------------

    /**
     * Returns the declaration type.
     *
     * @return declaration type
     */
    public DeclarationType getDeclarationType() {
        return declarationType;
    }

    /**
     * Sets the declaration type.
     *
     * @param declarationType type to set
     * @throws IllegalArgumentException if type is null
     * @throws IllegalStateException    if declaration is no longer a draft
     */
    public void setDeclarationType(DeclarationType declarationType) {
        ensureIsDraft();
        if (declarationType == null) throw new IllegalArgumentException("The declaration type cannot be null.");
        this.declarationType = declarationType;
    }

    /**
     * Returns the submission date.
     *
     * @return submission date
     */
    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    /**
     * Sets the submission date.
     *
     * @param submissionDate date in ISO format (YYYY-MM-DD)
     * @throws IllegalArgumentException if format is invalid or blank
     * @throws IllegalStateException    if declaration is no longer a draft
     */
    public void setSubmissionDate(String submissionDate) {
        ensureIsDraft();
        if (submissionDate == null || submissionDate.isBlank())
            throw new IllegalArgumentException("Invalid submission date.");
        try {
            this.submissionDate = LocalDate.parse(submissionDate);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid submission date format.");
        }
    }

    /**
     * Returns the reference year.
     *
     * @return reference year
     */
    public int getReferenceYear() {
        return referenceYear;
    }

    /**
     * Sets the reference year.
     *
     * @param referenceYear 4-digit year (e.g. 2024)
     * @throws IllegalArgumentException if year is outside sensible bounds
     * @throws IllegalStateException    if declaration is no longer a draft
     */
    public void setReferenceYear(int referenceYear) {
        ensureIsDraft();
        if (referenceYear <= 1900 || referenceYear > 2100)
            throw new IllegalArgumentException("Invalid reference year.");
        this.referenceYear = referenceYear;
    }

    /**
     * Returns the current status of the declaration.
     *
     * @return declaration status
     */
    public DeclarationStatus getStatus() {
        return status;
    }

    /**
     * Returns the political agent who submitted this declaration.
     *
     * @return submitting political agent
     */
    public PoliticalAgent getSubmittedBy() {
        return submittedBy;
    }

    /**
     * Returns the mandate this declaration is attached to.
     *
     * @return associated mandate
     */
    public Mandate getMandate() {
        return mandate;
    }

    /**
     * Returns the declaration that this one corrects, if any.
     *
     * @return corrected declaration or null
     */
    public DeclarationOfInterests getCorrectsDeclaration() {
        return correctsDeclaration;
    }

    /**
     * Links this declaration to a previous one as a correction (BR04).
     * Only permitted for EXCEPTIONAL declarations.
     *
     * @param previousDeclaration the declaration being corrected
     * @throws IllegalStateException if this declaration is not EXCEPTIONAL or not a draft
     */
    public void setCorrectsDeclaration(DeclarationOfInterests previousDeclaration) {
        ensureIsDraft();
        if (this.declarationType != DeclarationType.EXCEPTIONAL) {
            throw new IllegalStateException("Only EXCEPTIONAL declarations can correct previous ones (BR04).");
        }
        this.correctsDeclaration = previousDeclaration;
    }

    /**
     * Returns whether the declaration has any comments.
     *
     * @return true if at least one comment exists
     */
    public boolean hasComments() {
        return !comments.isEmpty();
    }

    /**
     * Returns an unmodifiable list of comments.
     *
     * @return list of declaration comments
     */
    public List<DeclarationComment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    /**
     * Returns the ethics committee member who validated or rejected this declaration.
     *
     * @return validating member, or null if still pending
     */
    public EthicsCommitteeMember getValidatedBy() {
        return validatedBy;
    }

    // -----------------------------------------------------------------------
    // Internal guard
    // -----------------------------------------------------------------------

    /**
     * Prevents modification of declarations that are no longer in DRAFT state.
     *
     * @throws IllegalStateException if status is not DRAFT
     */
    private void ensureIsDraft() {
        if (this.status != DeclarationStatus.DRAFT) {
            throw new IllegalStateException("Cannot modify a declaration that is already " + this.status);
        }
    }
}