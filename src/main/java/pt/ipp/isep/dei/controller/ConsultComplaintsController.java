package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.ComplaintRepository;
import pt.ipp.isep.dei.repository.UserRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controller that lets an Ethics Committee Member browse the complaints
 * submitted via US12. Read-only: this controller does not change any
 * complaint's state.
 */
public class ConsultComplaintsController {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    /**
     * Creates the controller bound to the repositories that hold the data.
     *
     * @param complaintRepository repository of complaints
     * @param userRepository      user repository (used to resolve the agent
     *                            behind each referenced mandate)
     */
    public ConsultComplaintsController(ComplaintRepository complaintRepository,
                                       UserRepository userRepository) {
        if (complaintRepository == null) {
            throw new IllegalArgumentException("Complaint repository cannot be null.");
        }
        if (userRepository == null) {
            throw new IllegalArgumentException("User repository cannot be null.");
        }
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }

    /**
     * Returns every complaint registered in the system, most recent submissions first.
     *
     * @return ordered list of complaints
     */
    public List<Complaint> getAllComplaints() {
        List<Complaint> all = new ArrayList<>(complaintRepository.findAll());
        all.sort((a, b) -> {
            if (a.getSubmittedAt() == null && b.getSubmittedAt() == null) return 0;
            if (a.getSubmittedAt() == null) return 1;
            if (b.getSubmittedAt() == null) return -1;
            return b.getSubmittedAt().compareTo(a.getSubmittedAt());
        });
        return Collections.unmodifiableList(all);
    }

    /**
     * Finds the {@link PoliticalAgent} that exercises the given mandate.
     * The relation is stored on the agent side, so this method walks the
     * user repository to recover it.
     *
     * @param mandate mandate referenced by a complaint
     * @return the agent that holds {@code mandate}, or {@code null} when none was found
     */
    public PoliticalAgent findAgentFor(Mandate mandate) {
        if (mandate == null) return null;
        for (User u : userRepository.findAll()) {
            if (u instanceof PoliticalAgent) {
                PoliticalAgent pa = (PoliticalAgent) u;
                for (Mandate m : pa.getMandates()) {
                    if (m == mandate) return pa;
                }
            }
        }
        return null;
    }
}
