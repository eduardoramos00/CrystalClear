package pt.ipp.isep.dei;

import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.service.email.GmailEmailService;

/**
 * Manual smoke-test — sends two real emails to evaluate the HTML template.
 * Delete after validation.
 */
public class EmailSendTest {

    @Test
    void sendApprovalEmail() {
        new GmailEmailService().sendApprovalNotification(
                "tiagofsilva04@gmail.com",
                "João Ferreira da Silva");
    }

    @Test
    void sendRejectionEmail() {
        new GmailEmailService().sendRejectionNotification(
                "tiagofsilva04@gmail.com",
                "Ana Beatriz Monteiro",
                "The submitted press card number (CP-00847) could not be verified "
                + "with the Journalists' Union registry. Please resubmit with a valid credential.");
    }
}
