package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintAssessmentResult;
import pt.ipp.isep.dei.domain.enums.ComplaintStatus;
import pt.ipp.isep.dei.domain.notification.Notification;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.repository.ComplaintRepository;
import pt.ipp.isep.dei.repository.NotificationRepository;
import pt.ipp.isep.dei.service.email.EmailNotificationService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * US27 — Assess a complaint submitted by a citizen.
 * After assessment, creates an in-app notification and sends an email to the citizen.
 */
public class ComplaintAssessmentService {

    private final ComplaintRepository complaintRepository;
    private final NotificationRepository notificationRepository;
    private final EmailNotificationService emailService;

    public ComplaintAssessmentService(ComplaintRepository complaintRepository) {
        this(complaintRepository, null, null);
    }

    public ComplaintAssessmentService(ComplaintRepository complaintRepository,
                                      NotificationRepository notificationRepository,
                                      EmailNotificationService emailService) {
        if (complaintRepository == null)
            throw new IllegalArgumentException("Complaint repository cannot be null.");
        this.complaintRepository = complaintRepository;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    public List<Complaint> getNonClosedComplaints() {
        return complaintRepository.findAll().stream()
                .filter(c -> c.getStatus() != ComplaintStatus.CLOSED)
                .sorted((a, b) -> {
                    if (a.getSubmittedAt() == null) return 1;
                    if (b.getSubmittedAt() == null) return -1;
                    return b.getSubmittedAt().compareTo(a.getSubmittedAt());
                })
                .collect(Collectors.toList());
    }

    public void assess(Complaint complaint, ComplaintAssessmentResult result,
                       String reason, EthicsCommitteeMember member) {
        if (complaint == null)
            throw new IllegalArgumentException("Complaint cannot be null.");
        complaint.assess(result, reason, member);
        notifyAndEmail(complaint, result, reason);
    }

    private void notifyAndEmail(Complaint complaint, ComplaintAssessmentResult result, String reason) {
        User citizen = complaint.getSubmittedBy();
        if (citizen == null) return;

        String category = complaint.getCategory() != null ? complaint.getCategory().name() : "—";
        boolean valid = result == ComplaintAssessmentResult.VALID;

        String title = valid ? "Complaint Assessed: VALID" : "Complaint Assessed: INVALID";
        String message = valid
                ? "Your complaint [" + category + "] submitted on "
                  + complaint.getSubmittedAt() + " was assessed as VALID."
                : "Your complaint [" + category + "] submitted on "
                  + complaint.getSubmittedAt() + " was assessed as INVALID.";

        java.util.List<String> details = valid
                ? java.util.List.of()
                : java.util.List.of("Reason: " + reason);

        if (notificationRepository != null) {
            Notification notif = new Notification(
                    citizen, title, message, details,
                    valid ? Notification.Type.COMPLAINT_VALID : Notification.Type.COMPLAINT_INVALID);
            notificationRepository.save(notif);
        }

        if (emailService != null) {
            try {
                if (valid) {
                    emailService.sendComplaintValidNotification(
                            citizen.getEmail(), citizen.getName(), category, complaint.getAssessedAt());
                } else {
                    emailService.sendComplaintInvalidNotification(
                            citizen.getEmail(), citizen.getName(), category, reason, complaint.getAssessedAt());
                }
            } catch (Exception e) {
                System.err.println("[ComplaintAssessmentService] Email failed: " + e.getMessage());
            }
        }
    }
}
