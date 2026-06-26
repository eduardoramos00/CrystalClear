package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.SubmitComplaintController;
import pt.ipp.isep.dei.domain.complaint.Complaint;
import pt.ipp.isep.dei.domain.enums.ComplaintCategory;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.ComplaintDTO;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Console UI for US12 — Submit a Complaint about a Political Agent.
 * The flow is intentionally short (AC4): the user is only asked for the
 * mandatory data, and the optional reference note / attachment fields are
 * gated behind a {@code yes/no} prompt so they can be skipped quickly.
 */
public class SubmitComplaintUI implements Runnable {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final String DIVIDER =
            "============================================================";

    private final SubmitComplaintController controller;

    public SubmitComplaintUI(SubmitComplaintController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller must not be null.");
        }
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  US12  Submit a Complaint about a Political Agent");
        System.out.println(DIVIDER);

        List<PoliticalAgent> agents = controller.getPoliticalAgents();
        if (agents.isEmpty()) {
            System.out.println("There are no Political Agents registered.");
            return;
        }

        PoliticalAgent agent = selectAgent(agents);
        if (agent == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        List<Mandate> mandates = controller.getMandatesForAgent(agent);
        if (mandates.isEmpty()) {
            System.out.println("This political agent has no registered mandates.");
            return;
        }
        Mandate mandate = selectMandate(mandates);
        if (mandate == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        LocalDate complaintDate = readComplaintDate();
        if (complaintDate == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        ComplaintCategory category = selectCategory();
        if (category == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        String description = Utils.readLineFromConsole("Description (mandatory): ");
        while (description == null || description.trim().isEmpty()) {
            System.out.println("[ERROR] Description cannot be blank.");
            description = Utils.readLineFromConsole("Description (mandatory): ");
        }

        String referenceNote = readOptionalReferenceNote();
        String attachmentPath = readOptionalAttachmentPath();

        List<Mandate> referenced = new ArrayList<>();
        referenced.add(mandate);

        ComplaintDTO dto;
        try {
            dto = new ComplaintDTO(description.trim(), complaintDate, category,
                    referenced, referenceNote, attachmentPath);
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return;
        }

        Complaint complaint;
        try {
            complaint = controller.submitComplaint(dto);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return;
        }

        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  Complaint submitted successfully.");
        System.out.printf("    Category : %s%n", complaint.getCategory());
        System.out.printf("    Date     : %s%n", complaint.getComplaintDate());
        System.out.printf("    Status   : %s%n", complaint.getStatus());
        if (complaint.getReferenceNote() != null) {
            System.out.printf("    Note     : %s%n", complaint.getReferenceNote());
        }
        if (complaint.getAttachment() != null) {
            System.out.printf("    Attached : %s%n", complaint.getAttachment());
        }
        System.out.println(DIVIDER);
    }

    private PoliticalAgent selectAgent(List<PoliticalAgent> agents) {
        System.out.println();
        return (PoliticalAgent) Utils.showAndSelectOne(
                agents, "Select the political agent the complaint is about:");
    }

    private Mandate selectMandate(List<Mandate> mandates) {
        System.out.println();
        return (Mandate) Utils.showAndSelectOne(
                mandates, "Select the mandate (role/period) related to the complaint:");
    }

    private LocalDate readComplaintDate() {
        for (int attempt = 0; attempt < 3; attempt++) {
            String input = Utils.readLineFromConsole(
                    "Complaint date (YYYY-MM-DD), or empty to cancel: ");
            if (input == null || input.trim().isEmpty()) return null;
            try {
                return LocalDate.parse(input.trim(), ISO_DATE);
            } catch (DateTimeParseException e) {
                System.out.println("[ERROR] Invalid date format. Expected YYYY-MM-DD.");
            }
        }
        return null;
    }

    private ComplaintCategory selectCategory() {
        ComplaintCategory[] values = ComplaintCategory.values();
        List<ComplaintCategory> list = new ArrayList<>();
        for (ComplaintCategory c : values) list.add(c);
        System.out.println();
        return (ComplaintCategory) Utils.showAndSelectOne(list, "Select the complaint category:");
    }

    private String readOptionalReferenceNote() {
        String resp = Utils.readLineFromConsole("Add an administrative reference note? (yes/no): ");
        if (resp == null) return null;
        resp = resp.trim().toLowerCase();
        if (!resp.equals("yes") && !resp.equals("y")) return null;
        String note = Utils.readLineFromConsole("Reference note: ");
        return (note == null || note.trim().isEmpty()) ? null : note.trim();
    }

    private String readOptionalAttachmentPath() {
        String resp = Utils.readLineFromConsole("Attach a file? (yes/no): ");
        if (resp == null) return null;
        resp = resp.trim().toLowerCase();
        if (!resp.equals("yes") && !resp.equals("y")) return null;
        String path = Utils.readLineFromConsole("Attachment path: ");
        return (path == null || path.trim().isEmpty()) ? null : path.trim();
    }
}
