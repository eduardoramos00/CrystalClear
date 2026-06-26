package pt.ipp.isep.dei.domain.complaint;

import pt.ipp.isep.dei.domain.enums.ComplaintAssessmentResult;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.enums.ComplaintStatus;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a formal report submitted by a Citizen regarding one or more
 * Political Agents in a specific role and on a specific date.
 * <p>
 * Business Rules enforced:
 * - BR06: complaintDate must fall within the active period of at least one of the associated Mandates.
 * - BR13: attachment is optional.
 * - BR14: referenceNote is optional.
 * </p>
 */
public class Complaint implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String description;
    private final LocalDate complaintDate;
    private final LocalDate submittedAt;
    private final ComplaintCategory category;
    private final Citizen submittedBy;
    private final List<Mandate> mandates;
    private String referenceNote;
    private String attachment;
    private ComplaintStatus status;
    private ComplaintAssessmentResult assessmentResult;
    private String assessmentReason;
    private LocalDate assessedAt;
    private EthicsCommitteeMember assessedBy;

    /**
     * Creates a Complaint with the mandatory fields only.
     * Reference note (BR14) and attachment (BR13) can be added afterwards.
     *
     * @param description   the complaint description
     * @param complaintDate the date to which the complaint refers
     * @param category      the complaint category
     * @param submittedBy   the Citizen submitting the complaint
     * @param mandates      the Mandates this complaint refers to (at least one)
     * @throws IllegalArgumentException If any mandatory parameter is null or invalid.
     */
    public Complaint(String description, LocalDate complaintDate, ComplaintCategory category, Citizen submittedBy, List<Mandate> mandates) {
        this(description, complaintDate, category, submittedBy, mandates, null, null);
    }

    /**
     * Creates a Complaint with every field at once. Reference note and
     * attachment are optional (BR13 / BR14): pass {@code null} or blank to
     * leave them unset.
     *
     * @param description   the complaint description
     * @param complaintDate the date to which the complaint refers
     * @param category      the complaint category
     * @param submittedBy   the Citizen submitting the complaint
     * @param mandates      the Mandates this complaint refers to (at least one)
     * @param referenceNote optional administrative reference note
     * @param attachment    optional attachment path
     * @throws IllegalArgumentException If any mandatory field is null/blank, if the mandates list is empty,
     *                                  or if the complaint date violates BR06.
     */
    public Complaint(String description,
                     LocalDate complaintDate,
                     ComplaintCategory category,
                     Citizen submittedBy,
                     List<Mandate> mandates,
                     String referenceNote,
                     String attachment) {
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("Description must not be null or blank.");
        if (complaintDate == null)
            throw new IllegalArgumentException("Complaint date must not be null.");
        if (category == null)
            throw new IllegalArgumentException("Category must not be null.");
        if (submittedBy == null)
            throw new IllegalArgumentException("Citizen must not be null.");
        if (mandates == null || mandates.isEmpty())
            throw new IllegalArgumentException("At least one mandate must be referenced.");

        boolean validDate = mandates.stream()
                .anyMatch(m -> m.isActiveOn(complaintDate));
        if (!validDate) {
            throw new IllegalArgumentException("Complaint date must fall within the active period of at least one referenced Mandate. (BR06)");
        }

        this.description = description;
        this.complaintDate = complaintDate;
        this.category = category;
        this.submittedBy = submittedBy;
        this.mandates = new ArrayList<>(mandates);
        this.submittedAt = LocalDate.now();
        this.referenceNote = (referenceNote == null || referenceNote.isBlank()) ? null : referenceNote;
        this.attachment = (attachment == null || attachment.isBlank()) ? null : attachment;
        this.status = ComplaintStatus.OPEN;
    }

    /**
     * Adds or updates the optional reference note for this complaint (BR14).
     *
     * @param note the reference note to add
     */
    public void addReferenceNote(String note) {
        this.referenceNote = note;
    }

    /**
     * Attaches a document or file path to this complaint (BR13).
     *
     * @param attachmentPath the path or link to the attachment
     */
    public void attachDocument(String attachmentPath) {
        this.attachment = attachmentPath;
    }

    /**
     * Retrieves the detailed description of the complaint.
     *
     * @return the complaint description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retrieves the date the incident or reason for the complaint occurred.
     *
     * @return the relevant complaint date
     */
    public LocalDate getComplaintDate() {
        return complaintDate;
    }

    /**
     * Retrieves the system date when the complaint was officially submitted.
     *
     * @return the submission date
     */
    public LocalDate getSubmittedAt() {
        return submittedAt;
    }

    /**
     * Retrieves the category classifying this complaint.
     *
     * @return the complaint category
     */
    public ComplaintCategory getCategory() {
        return category;
    }

    /**
     * Retrieves the optional reference note associated with this complaint.
     *
     * @return the reference note, or null if none exists
     */
    public String getReferenceNote() {
        return referenceNote;
    }

    /**
     * Retrieves the file path or link to the optional attachment.
     *
     * @return the attachment path, or null if none exists
     */
    public String getAttachment() {
        return attachment;
    }

    /**
     * Retrieves the Citizen who submitted this complaint.
     *
     * @return the submitting Citizen
     */
    public Citizen getSubmittedBy() {
        return submittedBy;
    }

    /**
     * Retrieves the list of Mandates this complaint is filed against.
     *
     * @return an unmodifiable list of associated mandates to protect internal state
     */
    public List<Mandate> getMandates() {
        return Collections.unmodifiableList(mandates);
    }

    /**
     * Retrieves the current processing status of the complaint.
     *
     * @return the complaint status
     */
    public ComplaintStatus getStatus() {
        return status;
    }

    /**
     * Updates the processing status of the complaint.
     *
     * @param status the new status to apply
     */
    private void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    /**
     * Records the Ethics Committee Member's assessment of this complaint (US27).
     *
     * <p>Business rules enforced:</p>
     * <ul>
     *   <li>BR25: The complaint must not already be CLOSED.</li>
     *   <li>BR26: A reason is mandatory when {@code result} is INVALID.</li>
     *   <li>BR27: Status transitions to CLOSED after a successful assessment.</li>
     * </ul>
     *
     * @param result the assessment result (VALID or INVALID)
     * @param reason explanation — mandatory when result is INVALID, ignored otherwise
     * @param member the Ethics Committee Member performing the assessment
     * @throws IllegalStateException    if the complaint is already CLOSED (BR25)
     * @throws IllegalArgumentException if result is INVALID and reason is null/blank (BR26)
     */
    public void assess(ComplaintAssessmentResult result, String reason,
                       EthicsCommitteeMember member) {
        if (this.status == ComplaintStatus.CLOSED)
            throw new IllegalStateException(
                    "Complaint is already CLOSED and cannot be reassessed. (BR25)");
        if (result == null)
            throw new IllegalArgumentException("Assessment result cannot be null.");
        if (result == ComplaintAssessmentResult.INVALID
                && (reason == null || reason.isBlank()))
            throw new IllegalArgumentException(
                    "Assessment reason is mandatory when the result is INVALID. (BR26)");
        if (member == null)
            throw new IllegalArgumentException("Assessor cannot be null.");

        this.assessmentResult = result;
        this.assessmentReason = (result == ComplaintAssessmentResult.INVALID) ? reason : null;
        this.assessedAt = LocalDate.now();
        this.assessedBy = member;
        this.status = ComplaintStatus.CLOSED; // BR27
    }

    /**
     * @return the assessment result, or {@code null} if not yet assessed
     */
    public ComplaintAssessmentResult getAssessmentResult() {
        return assessmentResult;
    }

    /**
     * @return the assessment reason (only set when result is INVALID)
     */
    public String getAssessmentReason() {
        return assessmentReason;
    }

    /**
     * @return the date the assessment was made, or {@code null} if not yet assessed
     */
    public LocalDate getAssessedAt() {
        return assessedAt;
    }

    /**
     * @return the Ethics Committee Member who assessed this complaint, or {@code null}
     */
    public EthicsCommitteeMember getAssessedBy() {
        return assessedBy;
    }

    /**
     * Returns a string representation of the complaint, including category,
     * relevant date, the submitter's name, and the submission date.
     *
     * @return a formatted string representing the complaint
     */
    @Override
    public String toString() {
        return String.format("Complaint{category=%s, date=%s, submittedBy='%s', submittedAt=%s}",
                category, complaintDate, submittedBy.getName(), submittedAt);
    }
}