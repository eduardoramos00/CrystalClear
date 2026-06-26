package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ConsultDeclarationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationComment;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * US07 — Consult a previously submitted Declaration of Interests (Political Agent).
 *
 * <p>Walks the agent through the steps of the US07 SSD: list submitted
 * declarations (AC1/AC2) → select one → show full details + Ethics Committee
 * comments when the status is REJECTED.
 */
public class ConsultDeclarationUI implements Runnable {

    private final ConsultDeclarationController controller;

    public ConsultDeclarationUI(ConsultDeclarationController controller) {
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println("\n--- US07: Consult Submitted Declarations -----------");

        List<DeclarationOfInterests> submitted = controller.listSubmittedDeclarations();
        if (submitted.isEmpty()) {
            System.out.println("No declarations have been submitted yet.");
            return;
        }

        List<String> labels = new ArrayList<>();
        for (DeclarationOfInterests d : submitted) {
            labels.add(formatRow(d));
        }

        int index = Utils.showAndSelectIndex(labels, "\nSelect a declaration to consult:");
        if (index < 0 || index >= submitted.size()) {
            System.out.println("Operation cancelled.");
            return;
        }

        DeclarationOfInterests selected = submitted.get(index);
        DeclarationSummaryDTO summary = controller.getDeclarationDetail(selected);

        System.out.println(summary);
        showCommentsIfRejected(selected);
    }

    private String formatRow(DeclarationOfInterests d) {
        return d.getDeclarationType()
                + " | submitted " + d.getSubmissionDate()
                + " | ref. year " + d.getReferenceYear()
                + " | status: " + d.getStatus();
    }

    private void showCommentsIfRejected(DeclarationOfInterests d) {
        if (d.getStatus() != DeclarationStatus.REJECTED) {
            return;
        }
        if (!d.hasComments()) {
            System.out.println("(No Ethics Committee comments registered.)");
            return;
        }
        System.out.println("\n-- Ethics Committee Comments --");
        for (DeclarationComment c : d.getComments()) {
            System.out.println("  - " + c);
        }
    }
}
