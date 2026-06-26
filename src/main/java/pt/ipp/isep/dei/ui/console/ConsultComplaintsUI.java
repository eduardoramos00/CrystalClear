package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ConsultComplaintsController;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.List;

/**
 * Console UI for the Ethics Committee to consult the complaints submitted
 * via US12. Read-only: lists every complaint with one-line summary and
 * lets the user open a single complaint to see the full record.
 */
public class ConsultComplaintsUI implements Runnable {

    private static final String DIVIDER =
            "============================================================";
    private static final String SUB_DIVIDER =
            "------------------------------------------------------------";

    private final ConsultComplaintsController controller;

    public ConsultComplaintsUI(ConsultComplaintsController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller cannot be null.");
        }
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  Citizen Complaints (Ethics Committee view)");
        System.out.println(DIVIDER);

        List<Complaint> complaints = controller.getAllComplaints();
        if (complaints.isEmpty()) {
            System.out.println("No complaints have been submitted yet.");
            return;
        }

        System.out.println();
        System.out.println("Submitted complaints (most recent first):");
        for (int i = 0; i < complaints.size(); i++) {
            Complaint c = complaints.get(i);
            System.out.printf("  %d - %s | %s | by %s | status %s%n",
                    i + 1,
                    c.getSubmittedAt(),
                    c.getCategory(),
                    c.getSubmittedBy() == null ? "?" : c.getSubmittedBy().getName(),
                    c.getStatus());
        }
        System.out.println("  0 - Back");

        int idx = readSelection(complaints.size());
        if (idx == -1) return;

        printDetails(complaints.get(idx));
    }

    private int readSelection(int size) {
        while (true) {
            String input = Utils.readLineFromConsole("\nSelect a complaint to view its details: ");
            if (input == null) return -1;
            try {
                int v = Integer.parseInt(input.trim());
                if (v == 0) return -1;
                if (v >= 1 && v <= size) return v - 1;
            } catch (NumberFormatException ignored) {
                // fall through
            }
            System.out.println("  Invalid option. Choose a number between 0 and " + size + ".");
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
            PoliticalAgent agent = controller.findAgentFor(m);
            String agentName = agent == null ? "?" : agent.getName();
            String end = m.getEndDate() == null ? "ongoing" : m.getEndDate().toString();
            System.out.printf("    - %s | %s (%s -> %s)%n",
                    agentName, m.getPoliticalRole(), m.getStartDate(), end);
        }

        System.out.printf("  Description   : %s%n", c.getDescription());
        if (c.getReferenceNote() != null) {
            System.out.printf("  Ref. note     : %s%n", c.getReferenceNote());
        }
        if (c.getAttachment() != null) {
            System.out.printf("  Attachment    : %s%n", c.getAttachment());
        }
        System.out.println(SUB_DIVIDER);
    }
}
