package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ComplaintAssessmentController;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintAssessmentResult;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.List;

/**
 * Console UI for US27 — Ethics Committee Member assesses a complaint.
 */
public class AssessComplaintUI implements Runnable {

    private static final String DIVIDER =
            "============================================================";
    private static final String SUB_DIVIDER =
            "------------------------------------------------------------";

    private final ComplaintAssessmentController controller;

    public AssessComplaintUI(ComplaintAssessmentController controller) {
        if (controller == null)
            throw new IllegalArgumentException("Controller cannot be null.");
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  Assess a Complaint");
        System.out.println(DIVIDER);

        List<Complaint> complaints = controller.getNonClosedComplaints();
        if (complaints.isEmpty()) {
            System.out.println("There are no open complaints awaiting assessment.");
            return;
        }

        System.out.println("\nComplaints pending assessment:");
        for (int i = 0; i < complaints.size(); i++) {
            Complaint c = complaints.get(i);
            System.out.printf("  %d - [%s] %s | %s | submitted by %s%n",
                    i + 1,
                    c.getStatus(),
                    c.getSubmittedAt(),
                    c.getCategory(),
                    c.getSubmittedBy() == null ? "?" : c.getSubmittedBy().getName());
        }
        System.out.println("  0 - Back");

        int idx = readInt("\nSelect complaint to assess: ", 0, complaints.size());
        if (idx == 0) return;

        Complaint selected = controller.selectComplaint(idx - 1);
        printDetails(selected);

        String resultInput;
        while (true) {
            resultInput = Utils.readLineFromConsole(
                    "\nAssessment result — (V)alid / (I)nvalid / (B)ack: ");
            if (resultInput == null) return;
            resultInput = resultInput.trim().toUpperCase();
            if (resultInput.equals("V") || resultInput.equals("I")
                    || resultInput.equals("B")) break;
            System.out.println("  Enter V, I, or B.");
        }

        if (resultInput.equals("B")) {
            System.out.println("Assessment cancelled.");
            return;
        }

        ComplaintAssessmentResult result = resultInput.equals("V")
                ? ComplaintAssessmentResult.VALID
                : ComplaintAssessmentResult.INVALID;

        String reason = null;
        if (result == ComplaintAssessmentResult.INVALID) {
            while (true) {
                reason = Utils.readLineFromConsole("Assessment reason (mandatory — BR26): ");
                if (reason != null && !reason.isBlank()) break;
                System.out.println("  Reason cannot be blank when result is INVALID.");
            }
        }

        try {
            controller.assess(result, reason);
            System.out.println();
            System.out.println(SUB_DIVIDER);
            System.out.println("  Complaint assessed as " + result + " and CLOSED.");
            System.out.println(SUB_DIVIDER);
        } catch (Exception e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
    }

    private void printDetails(Complaint c) {
        System.out.println();
        System.out.println(SUB_DIVIDER);
        System.out.println("  COMPLAINT DETAILS");
        System.out.println(SUB_DIVIDER);
        System.out.printf("  Submitted at  : %s%n", c.getSubmittedAt());
        System.out.printf("  Complaint date: %s%n", c.getComplaintDate());
        System.out.printf("  Category      : %s%n", c.getCategory());
        System.out.printf("  Status        : %s%n", c.getStatus());
        System.out.printf("  Submitted by  : %s%n",
                c.getSubmittedBy() == null ? "?" : c.getSubmittedBy().getName());
        System.out.println("  Mandates targeted:");
        for (Mandate m : c.getMandates()) {
            String end = m.getEndDate() == null ? "ongoing" : m.getEndDate().toString();
            System.out.printf("    - %s @ %s (%s → %s)%n",
                    m.getPoliticalRole(), m.getInstitution().getName(), m.getStartDate(), end);
        }
        System.out.printf("  Description   : %s%n", c.getDescription());
        if (c.getReferenceNote() != null)
            System.out.printf("  Ref. note     : %s%n", c.getReferenceNote());
        if (c.getAttachment() != null)
            System.out.printf("  Attachment    : %s%n", c.getAttachment());
        System.out.println(SUB_DIVIDER);
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String input = Utils.readLineFromConsole(prompt);
            if (input == null) return min;
            try {
                int v = Integer.parseInt(input.trim());
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("  Enter a number between " + min + " and " + max + ".");
        }
    }
}
