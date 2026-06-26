package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.Citizen;
import pt.ipp.isep.dei.dto.ComplaintDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Domain service responsible for assembling a {@link Complaint} from a
 * {@link ComplaintDTO} once submission-time invariants are satisfied.
 *
 * <p>Two rules belong here rather than to the Complaint constructor because
 * they are bound to <em>submission time</em>, not to the lifetime of the
 * Complaint itself:</p>
 *
 * <ul>
 *   <li><b>AC1</b> — at least one of the referenced mandates must be active
 *       today (the political agent currently holds office).</li>
 * </ul>
 *
 * <p>BR06 / AC2 (complaint date inside a mandate active period) is enforced
 * by the Complaint constructor itself; this service does not duplicate it.</p>
 */
public class ComplaintSubmissionService {

    /**
     * Builds and returns a validated Complaint from the given DTO.
     *
     * @param dto      complaint input data (mandatory fields validated upstream)
     * @param citizen  authenticated citizen submitting the complaint
     * @return new {@link Complaint} ready to be persisted
     * @throws IllegalArgumentException if {@code dto} or {@code citizen} are null
     * @throws IllegalStateException    if no referenced mandate is currently active (AC1)
     */
    public Complaint submit(ComplaintDTO dto, Citizen citizen) {
        if (dto == null) {
            throw new IllegalArgumentException("ComplaintDTO must not be null.");
        }
        if (citizen == null) {
            throw new IllegalArgumentException("Citizen must not be null.");
        }
        ensureAtLeastOneCurrentlyActiveMandate(dto.getMandates());

        return new Complaint(
                dto.getDescription(),
                dto.getComplaintDate(),
                dto.getCategory(),
                citizen,
                dto.getMandates(),
                dto.getReferenceNote(),
                dto.getAttachmentPath());
    }

    /**
     * AC1: at least one of the referenced mandates must be active on today's date.
     *
     * @param mandates referenced mandates
     */
    private void ensureAtLeastOneCurrentlyActiveMandate(List<Mandate> mandates) {
        LocalDate today = LocalDate.now();
        boolean anyActiveToday = false;
        for (Mandate m : mandates) {
            if (m.isActiveOn(today)) {
                anyActiveToday = true;
                break;
            }
        }
        if (!anyActiveToday) {
            throw new IllegalStateException(
                    "The complaint must reference at least one Political Agent currently holding office. (AC1)");
        }
    }
}
