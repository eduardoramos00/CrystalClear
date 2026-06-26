package pt.ipp.isep.dei.dto;

import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.mandate.Mandate;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Input carrier used by US12 (Submit Complaint) to move complaint data from
 * the UI to the controller and service. Mandatory fields are validated here
 * eagerly so the controller does not have to repeat the checks; optional
 * fields (reference note BR14, attachment path BR13) may be blank or null.
 */
public class ComplaintDTO {

    private final String description;
    private final LocalDate complaintDate;
    private final ComplaintCategory category;
    private final List<Mandate> mandates;
    private final String referenceNote;
    private final String attachmentPath;

    /**
     * Builds the DTO and validates its mandatory fields.
     *
     * @param description    complaint description (mandatory)
     * @param complaintDate  date the alleged behaviour took place (mandatory)
     * @param category       complaint category (mandatory)
     * @param mandates       at least one referenced mandate
     * @param referenceNote  optional reference note (BR14)
     * @param attachmentPath optional attachment path (BR13)
     */
    public ComplaintDTO(String description,
                        LocalDate complaintDate,
                        ComplaintCategory category,
                        List<Mandate> mandates,
                        String referenceNote,
                        String attachmentPath) {
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("Description must not be null or blank.");
        if (complaintDate == null)
            throw new IllegalArgumentException("Complaint date must not be null.");
        if (category == null)
            throw new IllegalArgumentException("Category must not be null.");
        if (mandates == null || mandates.isEmpty())
            throw new IllegalArgumentException("At least one mandate must be referenced.");
        this.description = description;
        this.complaintDate = complaintDate;
        this.category = category;
        this.mandates = Collections.unmodifiableList(new java.util.ArrayList<>(mandates));
        this.referenceNote = referenceNote;
        this.attachmentPath = attachmentPath;
    }

    /**
     * @return complaint description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * @return date the alleged behaviour took place.
     */
    public LocalDate getComplaintDate() {
        return complaintDate;
    }

    /**
     * @return complaint category.
     */
    public ComplaintCategory getCategory() {
        return category;
    }

    /**
     * @return unmodifiable list of mandates referenced by the complaint.
     */
    public List<Mandate> getMandates() {
        return mandates;
    }

    /**
     * @return optional reference note (BR14), or {@code null} when not provided.
     */
    public String getReferenceNote() {
        return referenceNote;
    }

    /**
     * @return optional attachment path (BR13), or {@code null} when not provided.
     */
    public String getAttachmentPath() {
        return attachmentPath;
    }
}
