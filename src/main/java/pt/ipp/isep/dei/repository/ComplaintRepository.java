package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.user.Citizen;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory repository of {@link Complaint} entities, following the same
 * pattern used by the other repositories of the project.
 */
public class ComplaintRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<Complaint> complaints = new ArrayList<>();

    /**
     * Persists a complaint.
     *
     * @param complaint complaint to save
     * @return the same {@code complaint} for fluent use
     */
    public Complaint save(Complaint complaint) {
        if (complaint == null) {
            throw new IllegalArgumentException("Complaint cannot be null.");
        }
        complaints.add(complaint);
        return complaint;
    }

    /**
     * Returns every complaint stored.
     *
     * @return unmodifiable view of all complaints
     */
    public List<Complaint> findAll() {
        return Collections.unmodifiableList(complaints);
    }

    /**
     * Returns the complaints submitted by a given citizen.
     *
     * @param citizen citizen whose complaints are required
     * @return matching complaints
     */
    public List<Complaint> findBySubmittedBy(Citizen citizen) {
        if (citizen == null) {
            throw new IllegalArgumentException("Citizen cannot be null.");
        }
        List<Complaint> result = new ArrayList<>();
        for (Complaint c : complaints) {
            if (citizen.equals(c.getSubmittedBy())) {
                result.add(c);
            }
        }
        return result;
    }
}
