package pt.ipp.isep.dei.service.email;

import java.time.LocalDate;

/**
 * Strategy interface for sending email notifications.
 * Covers registration approval/rejection (AC1) and complaint assessment outcomes.
 */
public interface EmailNotificationService {

    void sendApprovalNotification(String recipientEmail, String recipientName);

    void sendRejectionNotification(String recipientEmail, String recipientName, String reason);

    /**
     * Notifies a citizen that their complaint was assessed as VALID.
     *
     * @param recipientEmail  citizen's email address
     * @param recipientName   citizen's full name
     * @param complaintCategory complaint category label
     * @param assessedAt      date of assessment
     */
    void sendComplaintValidNotification(String recipientEmail, String recipientName,
                                        String complaintCategory, LocalDate assessedAt);

    /**
     * Notifies a citizen that their complaint was assessed as INVALID.
     */
    void sendComplaintInvalidNotification(String recipientEmail, String recipientName,
                                          String complaintCategory, String reason,
                                          LocalDate assessedAt);

    /**
     * Notifies a political agent that their declaration of interests was validated.
     *
     * @param recipientEmail   agent's email address
     * @param recipientName    agent's full name
     * @param declarationType  declaration type label (e.g. ANNUAL)
     * @param referenceYear    declaration reference year
     * @param validatedAt      date of validation
     */
    void sendDeclarationValidatedNotification(String recipientEmail, String recipientName,
                                              String declarationType, int referenceYear,
                                              LocalDate validatedAt);

    /**
     * Notifies a political agent that their declaration of interests was rejected.
     *
     * @param recipientEmail   agent's email address
     * @param recipientName    agent's full name
     * @param declarationType  declaration type label
     * @param referenceYear    declaration reference year
     * @param commentLines     formatted list of committee comments (target + text)
     * @param rejectedAt       date of rejection
     */
    void sendDeclarationRejectedNotification(String recipientEmail, String recipientName,
                                             String declarationType, int referenceYear,
                                             java.util.List<String> commentLines,
                                             LocalDate rejectedAt);
}
