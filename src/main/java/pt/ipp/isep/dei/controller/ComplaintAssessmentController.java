package pt.ipp.isep.dei.controller;

import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintAssessmentResult;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.repository.ComplaintRepository;
import pt.ipp.isep.dei.repository.NotificationRepository;
import pt.ipp.isep.dei.service.ComplaintAssessmentService;
import pt.ipp.isep.dei.service.email.EmailNotificationService;

import java.util.List;

/**
 * Controller for US27 — the Ethics Committee Member selects a non-closed
 * complaint and records an assessment (VALID or INVALID + optional reason).
 * Selection state is maintained between the listing step and the decision step.
 */
public class ComplaintAssessmentController {

    private final ComplaintAssessmentService service;
    private final EthicsCommitteeMember currentMember;
    private Complaint selectedComplaint;

    public ComplaintAssessmentController(ComplaintRepository complaintRepository,
                                         EthicsCommitteeMember currentMember) {
        this(complaintRepository, currentMember, null, null);
    }

    public ComplaintAssessmentController(ComplaintRepository complaintRepository,
                                         EthicsCommitteeMember currentMember,
                                         NotificationRepository notificationRepository,
                                         EmailNotificationService emailService) {
        if (complaintRepository == null)
            throw new IllegalArgumentException("Complaint repository cannot be null.");
        if (currentMember == null)
            throw new IllegalArgumentException("Current member cannot be null.");
        this.service = new ComplaintAssessmentService(
                complaintRepository, notificationRepository, emailService);
        this.currentMember = currentMember;
    }

    /**
     * Step 1: list complaints eligible for assessment.
     */
    public List<Complaint> getNonClosedComplaints() {
        return service.getNonClosedComplaints();
    }

    /**
     * Step 2: select a complaint by its position in the list.
     */
    public Complaint selectComplaint(int index) {
        List<Complaint> list = service.getNonClosedComplaints();
        if (index < 0 || index >= list.size())
            throw new IndexOutOfBoundsException("Invalid complaint index: " + index);
        selectedComplaint = list.get(index);
        return selectedComplaint;
    }

    /**
     * Returns the currently selected complaint (may be null).
     */
    public Complaint getSelectedComplaint() {
        return selectedComplaint;
    }

    /**
     * Step 3: record the assessment on the selected complaint.
     */
    public void assess(ComplaintAssessmentResult result, String reason) {
        ensureSelected();
        service.assess(selectedComplaint, result, reason, currentMember);
        selectedComplaint = null;
    }

    private void ensureSelected() {
        if (selectedComplaint == null)
            throw new IllegalStateException(
                    "No complaint selected. Call selectComplaint() first.");
    }
}
