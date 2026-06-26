package pt.ipp.isep.dei.service.email;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Gmail SMTP implementation of {@link EmailNotificationService}.
 *
 * <p>Credentials are loaded from the {@code .env} file at the working
 * directory root (keys {@code GMAIL_USERNAME} and {@code GMAIL_APP_PASSWORD}).
 * If the file is absent the notification is simulated via console output.</p>
 *
 * <p>All notifications share the same Crystal Clear branded layout. The common
 * pieces (document shell, header, status banner, footer) are built by the
 * private helpers in the "shared layout" section; each {@code build*Html}
 * method only assembles the body fragments specific to its notification.</p>
 */
public class GmailEmailService implements EmailNotificationService {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int    SMTP_PORT = 587;
    private static final String PREFIX    = "[Gmail]";

    private final String username;
    private final String password;

    public GmailEmailService() {
        Map<String, String> env = EnvLoader.load();
        this.username = env.get("GMAIL_USERNAME");
        this.password = env.get("GMAIL_APP_PASSWORD");
    }

    @Override
    public void sendApprovalNotification(String recipientEmail, String recipientName) {
        String subject = "Crystal Clear — Your registration has been approved";
        send(recipientEmail, subject, buildRegistrationHtml(recipientName, true, null));
    }

    @Override
    public void sendRejectionNotification(String recipientEmail, String recipientName,
                                          String reason) {
        String subject = "Crystal Clear — Your registration request was not approved";
        send(recipientEmail, subject, buildRegistrationHtml(recipientName, false, reason));
    }

    @Override
    public void sendComplaintValidNotification(String recipientEmail, String recipientName,
                                               String complaintCategory, LocalDate assessedAt) {
        String subject = "Crystal Clear — Your complaint has been assessed as valid";
        send(recipientEmail, subject,
                buildComplaintHtml(recipientName, true, complaintCategory, null, assessedAt));
    }

    @Override
    public void sendComplaintInvalidNotification(String recipientEmail, String recipientName,
                                                 String complaintCategory, String reason,
                                                 LocalDate assessedAt) {
        String subject = "Crystal Clear — Your complaint has been assessed as invalid";
        send(recipientEmail, subject,
                buildComplaintHtml(recipientName, false, complaintCategory, reason, assessedAt));
    }

    @Override
    public void sendDeclarationValidatedNotification(String recipientEmail, String recipientName,
                                                     String declarationType, int referenceYear,
                                                     LocalDate validatedAt) {
        String subject = "Crystal Clear — Your declaration of interests has been validated";
        send(recipientEmail, subject, buildDeclarationHtml(recipientName, true, declarationType,
                referenceYear, List.of(), validatedAt));
    }

    @Override
    public void sendDeclarationRejectedNotification(String recipientEmail, String recipientName,
                                                    String declarationType, int referenceYear,
                                                    List<String> commentLines,
                                                    LocalDate rejectedAt) {
        String subject = "Crystal Clear — Your declaration of interests has been rejected";
        send(recipientEmail, subject, buildDeclarationHtml(recipientName, false, declarationType,
                referenceYear, commentLines, rejectedAt));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Notification bodies — Registration approval / rejection
    // ──────────────────────────────────────────────────────────────────────────

    private static String buildRegistrationHtml(String name, boolean approved, String reason) {
        String statusLabel = approved ? "Registration Approved" : "Registration Rejected";

        String mainMessage = approved
                ? "Your registration request on the <strong>Crystal Clear</strong> platform "
                  + "has been reviewed and <strong>approved</strong>.<br><br>"
                  + "Your account is now active. You may log in at any time using your "
                  + "registered email address and the password you created during registration."
                : "Your registration request on the <strong>Crystal Clear</strong> platform "
                  + "has been reviewed and was <strong>not approved</strong> at this time.<br><br>"
                  + "If you believe this decision was made in error, please contact the "
                  + "system administrator for further assistance.";

        String reasonBlock = (!approved && isPresent(reason))
                ? reasonCallout("Reason for rejection", reason) : "";

        String ctaBlock = approved ? ctaButton() : "";

        String whatNext = approved
                ? "Log in to the platform using your registered credentials. "
                  + "If you have any questions, contact the system administrator."
                : "You are welcome to submit a new registration request at any time. "
                  + "Ensure all required information is complete and accurate.";

        return docStart("en")
                + header("Account Notification")
                + statusBanner(approved, statusLabel)
                + cardOpen()
                + greeting(name)
                + mainText(mainMessage, "28px")
                + reasonBlock
                + divider()
                + whatNext(whatNext, approved ? "28px" : "36px")
                + ctaBlock
                + footer();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Notification bodies — Declaration validation / rejection
    // ──────────────────────────────────────────────────────────────────────────

    private static String buildDeclarationHtml(String name, boolean validated,
                                               String declarationType, int referenceYear,
                                               List<String> commentLines, LocalDate decidedAt) {
        String statusLabel = validated ? "Declaration Validated" : "Declaration Rejected";

        String mainMessage = validated
                ? "Your declaration of interests submitted on the <strong>Crystal Clear</strong> platform "
                  + "has been reviewed by the Ethics Committee and <strong>validated</strong> as correct.<br><br>"
                  + "No further action is required at this time. Your declaration is now on record."
                : "Your declaration of interests submitted on the <strong>Crystal Clear</strong> platform "
                  + "has been reviewed by the Ethics Committee and <strong>rejected</strong> due to "
                  + "inconsistencies or missing information.<br><br>"
                  + "Please review the committee's comments below and submit a corrected declaration.";

        String metaBlock = declarationMetaBlock(declarationType, referenceYear, validated, decidedAt);
        String commentsBlock = (!validated && commentLines != null && !commentLines.isEmpty())
                ? committeeCommentsBlock(commentLines) : "";

        String whatNext = validated
                ? "Your declaration is now on record. No further action is required. "
                  + "You can view the validated declaration in the Crystal Clear portal."
                : "Please review each comment carefully and submit a corrected declaration "
                  + "addressing all the points raised by the Ethics Committee.";

        return docStart("en")
                + header("Declaration Notification")
                + statusBanner(validated, statusLabel)
                + cardOpen()
                + greeting(name)
                + mainText(mainMessage, "24px")
                + metaBlock
                + commentsBlock
                + divider()
                + whatNext(whatNext, "36px")
                + footer();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Notification bodies — Complaint assessment
    // ──────────────────────────────────────────────────────────────────────────

    private static String buildComplaintHtml(String name, boolean valid, String category,
                                             String reason, LocalDate assessedAt) {
        String statusLabel = valid ? "Complaint Valid" : "Complaint Invalid";

        String mainMessage = valid
                ? "Your complaint submitted on the <strong>Crystal Clear</strong> platform "
                  + "has been reviewed by the Ethics Committee and deemed <strong>valid</strong>.<br><br>"
                  + "The case will be handled in accordance with the applicable legal procedures. "
                  + "You can check the updated status of your complaint at any time on the portal."
                : "Your complaint submitted on the <strong>Crystal Clear</strong> platform "
                  + "has been reviewed by the Ethics Committee and deemed <strong>invalid</strong>.<br><br>"
                  + "If you believe this decision was made in error, you may contact the Ethics Committee "
                  + "for further clarification.";

        String metaBlock = complaintMetaBlock(category, assessedAt);
        String reasonBlock = (!valid && isPresent(reason))
                ? reasonCallout("Reason for invalidity", reason) : "";

        String whatNext = valid
                ? "You can follow the progress of the case on the Crystal Clear portal. "
                  + "Check the \"My Complaints\" section for the latest status updates."
                : "You may submit a new complaint at any time if you have additional information. "
                  + "Please ensure all details are complete and accurate.";

        return docStart("pt")
                + header("Complaint Notification")
                + statusBanner(valid, statusLabel)
                + cardOpen()
                + greeting(name)
                + mainText(mainMessage, "24px")
                + metaBlock
                + reasonBlock
                + divider()
                + whatNext(whatNext, "36px")
                + footer();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Shared layout — branded shell reused by every notification
    // Crystal Clear brand: #1E40AF · #f8fafc · #1e293b
    // ──────────────────────────────────────────────────────────────────────────

    /** Document head plus the outer wrapper and the 600px container opening tags. */
    private static String docStart(String lang) {
        return "<!DOCTYPE html>"
                + "<html lang='" + lang + "'><head><meta charset='UTF-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<title>Crystal Clear</title></head>"
                + "<body style='margin:0;padding:0;background:#f8fafc;"
                +              "font-family:Arial,Helvetica,sans-serif;'>"
                + "<table width='100%' cellpadding='0' cellspacing='0' border='0'"
                +        " style='background:#f8fafc;padding:40px 16px;'>"
                + "<tr><td align='center'>"
                + "<table width='600' cellpadding='0' cellspacing='0' border='0'"
                +        " style='max-width:600px;width:100%;'>";
    }

    /** Gradient header with the CC logo and a notification-type label on the right. */
    private static String header(String notificationLabel) {
        return "<tr><td style='background:linear-gradient(135deg,#1e3a8a,#1e293b);"
                +                "border-radius:12px 12px 0 0;padding:32px 40px;'>"
                + "  <table width='100%' cellpadding='0' cellspacing='0' border='0'><tr>"
                + "    <td>"
                + "      <table cellpadding='0' cellspacing='0' border='0'><tr>"
                + "        <td style='background:#1E40AF;border-radius:8px;padding:7px 12px;vertical-align:middle;'>"
                + "          <span style='font-size:15px;font-weight:700;color:#ffffff;letter-spacing:.5px;'>CC</span>"
                + "        </td>"
                + "        <td style='padding-left:12px;vertical-align:middle;'>"
                + "          <p style='margin:0;font-size:17px;font-weight:700;color:#f1f5f9;line-height:1.2;'>Crystal Clear</p>"
                + "          <p style='margin:0;font-size:11px;color:#64748b;letter-spacing:.4px;'>Portal de Transparência</p>"
                + "        </td>"
                + "      </tr></table>"
                + "    </td>"
                + "    <td align='right' style='vertical-align:middle;'>"
                + "      <p style='margin:0;font-size:11px;color:#475569;letter-spacing:.5px;text-transform:uppercase;'>"
                +            notificationLabel + "</p>"
                + "    </td>"
                + "  </tr></table>"
                + "</td></tr>";
    }

    /** Coloured status banner; green when {@code positive}, red otherwise. */
    private static String statusBanner(boolean positive, String statusLabel) {
        String accentBg     = positive ? "#f0fdf4" : "#fef2f2";
        String accentBorder = positive ? "#86efac" : "#fca5a5";
        String badgeBg      = positive ? "#dcfce7" : "#fee2e2";
        String badgeText    = positive ? "#15803d" : "#b91c1c";
        String statusIcon   = positive ? "&#10003;" : "&#10007;";

        return "<tr><td style='background:" + accentBg + ";border-left:1px solid " + accentBorder
                +   ";border-right:1px solid " + accentBorder + ";padding:20px 40px;'>"
                + "  <table cellpadding='0' cellspacing='0' border='0'><tr>"
                + "    <td style='background:" + badgeBg + ";border-radius:20px;padding:6px 14px;vertical-align:middle;'>"
                + "      <span style='font-size:13px;font-weight:700;color:" + badgeText + ";'>"
                +          statusIcon + "&nbsp;&nbsp;" + statusLabel
                + "      </span>"
                + "    </td>"
                + "  </tr></table>"
                + "</td></tr>";
    }

    /** Opening tags for the white card body and its inner table. */
    private static String cardOpen() {
        return "<tr><td style='background:#ffffff;border:1px solid #e2e8f0;"
                +                "border-top:none;border-radius:0 0 12px 12px;'>"
                + "  <table width='100%' cellpadding='0' cellspacing='0' border='0'>";
    }

    private static String greeting(String name) {
        return "  <tr><td style='padding:36px 40px 20px;'>"
                + "    <p style='margin:0;font-size:22px;font-weight:700;color:#0f172a;line-height:1.3;'>"
                +        "Hello, " + escapeHtml(name) + "</p>"
                + "  </td></tr>";
    }

    private static String mainText(String message, String bottomPadding) {
        return "  <tr><td style='padding:0 40px " + bottomPadding + ";'>"
                + "    <p style='margin:0;font-size:15px;color:#334155;line-height:1.7;'>"
                +        message
                + "    </p>"
                + "  </td></tr>";
    }

    private static String divider() {
        return "  <tr><td style='padding:0 40px;'>"
                + "    <hr style='border:none;border-top:1px solid #e2e8f0;margin:0;'>"
                + "  </td></tr>";
    }

    private static String whatNext(String text, String bottomPadding) {
        return "  <tr><td style='padding:24px 40px " + bottomPadding + ";'>"
                + "    <p style='margin:0 0 6px;font-size:12px;font-weight:700;text-transform:uppercase;"
                +                "letter-spacing:.6px;color:#64748b;'>What happens next?</p>"
                + "    <p style='margin:0;font-size:14px;color:#475569;line-height:1.6;'>"
                +        text
                + "    </p>"
                + "  </td></tr>";
    }

    /** Call-to-action button (registration approval only). */
    private static String ctaButton() {
        return "  <tr><td align='center' style='padding:4px 40px 36px;'>"
                + "    <a href='#'"
                + "       style='display:inline-block;background:#1E40AF;color:#ffffff;"
                + "              font-family:Arial,sans-serif;font-size:14px;font-weight:700;"
                + "              text-decoration:none;padding:13px 32px;"
                + "              border-radius:6px;letter-spacing:.3px;'>"
                + "      Access the Platform &rarr;"
                + "    </a>"
                + "  </td></tr>";
    }

    /** Left-bordered callout used for rejection / invalidity reasons. */
    private static String reasonCallout(String label, String reason) {
        return "  <tr><td style='padding:0 40px 28px;'>"
                + "    <table width='100%' cellpadding='0' cellspacing='0' border='0'"
                + "           style='background:#fef2f2;border-radius:8px;"
                + "                  border-left:4px solid #dc2626;'>"
                + "      <tr><td style='padding:16px 20px;'>"
                + "        <p style='margin:0 0 4px;font-size:11px;font-weight:700;"
                + "                  text-transform:uppercase;letter-spacing:.6px;"
                + "                  color:#b91c1c;font-family:Arial,sans-serif;'>"
                +            label + "</p>"
                + "        <p style='margin:0;font-size:14px;color:#7f1d1d;"
                + "                  font-family:Arial,sans-serif;line-height:1.6;'>"
                +            escapeHtml(reason)
                + "        </p>"
                + "      </td></tr>"
                + "    </table>"
                + "  </td></tr>";
    }

    /** Three-column meta strip (type · reference year · decision date) for declarations. */
    private static String declarationMetaBlock(String declarationType, int referenceYear,
                                               boolean validated, LocalDate decidedAt) {
        return "  <tr><td style='padding:0 40px 28px;'>"
                + "    <table width='100%' cellpadding='0' cellspacing='0' border='0'"
                + "           style='background:#f8fafc;border-radius:8px;border:1px solid #e2e8f0;'>"
                + "      <tr>"
                +          metaCell("Type", escapeHtml(declarationType != null ? declarationType : "—"), true)
                +          metaCell("Reference year", String.valueOf(referenceYear), true)
                +          metaCell(validated ? "Validated on" : "Rejected on",
                                    decidedAt != null ? decidedAt.toString() : "—", false)
                + "      </tr>"
                + "    </table>"
                + "  </td></tr>";
    }

    /** Two-column meta strip (category · assessment date) for complaints. */
    private static String complaintMetaBlock(String category, LocalDate assessedAt) {
        return "  <tr><td style='padding:0 40px 28px;'>"
                + "    <table width='100%' cellpadding='0' cellspacing='0' border='0'"
                + "           style='background:#f8fafc;border-radius:8px;border:1px solid #e2e8f0;'>"
                + "      <tr>"
                +          metaCell("Category", escapeHtml(category != null ? category : "—"), true)
                +          metaCell("Assessment date", assessedAt != null ? assessedAt.toString() : "—", false)
                + "      </tr>"
                + "    </table>"
                + "  </td></tr>";
    }

    /** Single labelled cell inside a meta strip; {@code rightBorder} adds a divider. */
    private static String metaCell(String label, String value, boolean rightBorder) {
        String border = rightBorder ? "border-right:1px solid #e2e8f0;" : "";
        return "        <td style='padding:12px 16px;" + border + "'>"
                + "          <p style='margin:0 0 2px;font-size:10px;font-weight:700;text-transform:uppercase;"
                + "                    letter-spacing:.5px;color:#94a3b8;font-family:Arial,sans-serif;'>"
                +              label + "</p>"
                + "          <p style='margin:0;font-size:13px;color:#0f172a;font-family:Arial,sans-serif;font-weight:600;'>"
                +              value + "</p>"
                + "        </td>";
    }

    /** Striped table listing the Ethics Committee comments (declaration rejection only). */
    private static String committeeCommentsBlock(List<String> commentLines) {
        StringBuilder rows = new StringBuilder();
        for (int i = 0; i < commentLines.size(); i++) {
            String rowBg = (i % 2 == 0) ? "#ffffff" : "#fef2f2";
            rows.append("      <tr style='background:").append(rowBg).append(";'>")
                .append("        <td style='padding:10px 16px;font-size:12px;color:#7f1d1d;"
                      + "font-family:Arial,sans-serif;border-bottom:1px solid #fee2e2;"
                      + "vertical-align:top;line-height:1.5;'>")
                .append(escapeHtml(commentLines.get(i)))
                .append("        </td>")
                .append("      </tr>");
        }

        return "  <tr><td style='padding:0 40px 28px;'>"
                + "    <table width='100%' cellpadding='0' cellspacing='0' border='0'"
                + "           style='background:#fef2f2;border-radius:8px;"
                + "                  border:1px solid #fca5a5;overflow:hidden;'>"
                + "      <tr><td colspan='1' style='padding:10px 16px 8px;"
                + "                 background:#fee2e2;border-bottom:1px solid #fca5a5;'>"
                + "        <p style='margin:0;font-size:11px;font-weight:700;"
                + "                  text-transform:uppercase;letter-spacing:.6px;"
                + "                  color:#b91c1c;font-family:Arial,sans-serif;'>"
                + "          Committee comments (" + commentLines.size() + ")</p>"
                + "      </td></tr>"
                + rows
                + "    </table>"
                + "  </td></tr>";
    }

    /** Footer plus all closing tags for the card, container and document. */
    private static String footer() {
        return "  <tr><td style='background:#f8fafc;border-top:1px solid #e2e8f0;"
                +                   "border-radius:0 0 12px 12px;padding:20px 40px;'>"
                + "    <table width='100%' cellpadding='0' cellspacing='0' border='0'><tr>"
                + "      <td>"
                + "        <p style='margin:0;font-size:12px;color:#94a3b8;'>"
                + "          &copy; 2026 Crystal Clear &middot; Portal de Transpari&ecirc;ncia"
                + "        </p>"
                + "        <p style='margin:4px 0 0;font-size:11px;color:#cbd5e1;'>"
                + "          This is an automated message &mdash; please do not reply."
                + "        </p>"
                + "      </td>"
                + "      <td align='right' style='vertical-align:top;'>"
                + "        <p style='margin:0;font-size:11px;color:#94a3b8;'>LAPR2 &middot; Group 143</p>"
                + "      </td>"
                + "    </tr></table>"
                + "  </td></tr>"
                + "  </table>"        // card body inner table
                + "</td></tr>"        // card body row
                + "</table>"          // 600px container
                + "</td></tr></table>" // outer wrapper
                + "</body></html>";
    }

    private static boolean isPresent(String s) {
        return s != null && !s.isBlank();
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    // ──────────────────────────────────────────────────────────────────────────
    // SMTP dispatch
    // ──────────────────────────────────────────────────────────────────────────

    private void send(String recipientEmail, String subject, String htmlBody) {
        if (username == null || password == null) {
            System.out.println(PREFIX + " [SIMULATED — .env not found]");
            System.out.println(PREFIX + " To: " + recipientEmail + " | " + subject);
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host",            SMTP_HOST);
        props.put("mail.smtp.port",            String.valueOf(SMTP_PORT));

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username, "Crystal Clear"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);
            message.setContent(htmlBody, "text/html; charset=utf-8");
            Transport.send(message);
            System.out.println(PREFIX + " Email sent to " + recipientEmail);
        } catch (Exception e) {
            System.err.println(PREFIX + " Failed to send to " + recipientEmail + ": " + e.getMessage());
        }
    }
}
