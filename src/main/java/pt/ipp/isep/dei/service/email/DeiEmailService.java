package pt.ipp.isep.dei.service.email;

import java.time.LocalDate;

public class DeiEmailService implements EmailNotificationService {

    private static final String PREFIX = "[DEI Service]";

    @Override
    public void sendApprovalNotification(String recipientEmail, String recipientName) {
        System.out.println(PREFIX + " To      : " + recipientEmail);
        System.out.println(PREFIX + " Subject : Crystal Clear — Registration Approved");
        System.out.println(PREFIX + " Body    : Dear " + recipientName
                + ", your registration request has been approved."
                + " You may now log in to the Crystal Clear platform.");
    }

    @Override
    public void sendRejectionNotification(String recipientEmail, String recipientName,
                                          String reason) {
        System.out.println(PREFIX + " To      : " + recipientEmail);
        System.out.println(PREFIX + " Subject : Crystal Clear — Registration Rejected");
        System.out.println(PREFIX + " Body    : Dear " + recipientName
                + ", your registration request has been rejected. Reason: " + reason);
    }

    @Override
    public void sendComplaintValidNotification(String recipientEmail, String recipientName,
                                               String complaintCategory, LocalDate assessedAt) {
        System.out.println(PREFIX + " To      : " + recipientEmail);
        System.out.println(PREFIX + " Subject : Crystal Clear — Your complaint has been assessed as valid");
        System.out.println(PREFIX + " Body    : Dear " + recipientName
                + ", your complaint [" + complaintCategory + "] was assessed as VALID on " + assessedAt + ".");
    }

    @Override
    public void sendComplaintInvalidNotification(String recipientEmail, String recipientName,
                                                 String complaintCategory, String reason,
                                                 LocalDate assessedAt) {
        System.out.println(PREFIX + " To      : " + recipientEmail);
        System.out.println(PREFIX + " Subject : Crystal Clear — Your complaint has been assessed as invalid");
        System.out.println(PREFIX + " Body    : Dear " + recipientName
                + ", your complaint [" + complaintCategory + "] was assessed as INVALID on " + assessedAt
                + ". Reason: " + reason);
    }

    @Override
    public void sendDeclarationValidatedNotification(String recipientEmail, String recipientName,
                                                     String declarationType, int referenceYear,
                                                     LocalDate validatedAt) {
        System.out.println(PREFIX + " To      : " + recipientEmail);
        System.out.println(PREFIX + " Subject : Crystal Clear — Your declaration has been validated");
        System.out.println(PREFIX + " Body    : Dear " + recipientName
                + ", your declaration of interests (" + declarationType + " " + referenceYear
                + ") was validated on " + validatedAt + ".");
    }

    @Override
    public void sendDeclarationRejectedNotification(String recipientEmail, String recipientName,
                                                    String declarationType, int referenceYear,
                                                    java.util.List<String> commentLines,
                                                    LocalDate rejectedAt) {
        System.out.println(PREFIX + " To      : " + recipientEmail);
        System.out.println(PREFIX + " Subject : Crystal Clear — Your declaration has been rejected");
        System.out.println(PREFIX + " Body    : Dear " + recipientName
                + ", your declaration of interests (" + declarationType + " " + referenceYear
                + ") was rejected on " + rejectedAt + ".");
        if (commentLines != null) {
            commentLines.forEach(c -> System.out.println(PREFIX + "           • " + c));
        }
    }
}
