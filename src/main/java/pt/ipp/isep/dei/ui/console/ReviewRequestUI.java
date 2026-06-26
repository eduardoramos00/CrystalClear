package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ReviewRequestController;
import pt.ipp.isep.dei.domain.registration.*;
import pt.ipp.isep.dei.repository.Repositories;

import java.util.List;
import java.util.Scanner;

public class ReviewRequestUI implements Runnable {

    private final ReviewRequestController controller;
    private final Scanner scanner;

    public ReviewRequestUI() {
        this.controller = new ReviewRequestController(
                Repositories.getInstance().getRegistrationRequestRepository(),
                Repositories.getInstance().getUserRepository());
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run() {
        System.out.println("\n========================================");
        System.out.println("  Review Registration Requests");
        System.out.println("========================================");

        List<RegistrationRequest> pending = controller.getPendingRequests();

        if (pending.isEmpty()) {
            System.out.println("No pending registration requests.");
            return;
        }

        System.out.println("\nPending requests:");
        for (int i = 0; i < pending.size(); i++) {
            RegistrationRequest r = pending.get(i);
            System.out.printf("  %d - [%s] %s <%s>  (submitted: %s)%n",
                    i + 1, r.getRole(), r.getName(), r.getEmail(), r.getRequestedAt());
        }
        System.out.println("  0 - Back");

        int idx;
        while (true) {
            idx = readInteger("\nSelect request to review: ");
            if (idx == 0) return;
            if (idx >= 1 && idx <= pending.size()) break;
            System.out.println("  Invalid option. Choose a number between 0 and " + pending.size() + ".");
        }

        RegistrationRequest selected = controller.selectRequest(idx - 1);
        printDetails(selected);

        String decision;
        while (true) {
            System.out.print("\nDecision — (A)pprove / (R)eject / (B)ack: ");
            decision = scanner.nextLine().trim().toUpperCase();
            if (decision.equals("A") || decision.equals("R") || decision.equals("B")) break;
            System.out.println("  Enter A, R, or B.");
        }

        if (decision.equals("B")) {
            System.out.println("Review cancelled.");
            return;
        }

        if (decision.equals("A")) {
            try {
                controller.approveSelected();
                System.out.println("\nRequest APPROVED. Account created for " + selected.getName() + ".");
            } catch (Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage());
            }
        } else {
            String reason = readNonBlank("Rejection reason (mandatory): ");
            try {
                controller.rejectSelected(reason);
                System.out.println("\nRequest REJECTED. Reason recorded.");
            } catch (Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage());
            }
        }
    }

    private void printDetails(RegistrationRequest r) {
        System.out.println("\n--- Request Details ---");
        System.out.println("  Name    : " + r.getName());
        System.out.println("  Email   : " + r.getEmail());
        System.out.println("  Role    : " + r.getRole());
        System.out.println("  Submitted: " + r.getRequestedAt());

        if (r instanceof CitizenRegistrationRequest) {
            System.out.println("  National ID: " + ((CitizenRegistrationRequest) r).getNationalIdNumber());
        } else if (r instanceof JournalistRegistrationRequest) {
            System.out.println("  Press Card : " + ((JournalistRegistrationRequest) r).getPressCardNumber());
        } else if (r instanceof PoliticalAgentRegistrationRequest) {
            PoliticalAgentRegistrationRequest par = (PoliticalAgentRegistrationRequest) r;
            System.out.println("  National ID    : " + par.getNationalIdNumber());
            System.out.println("  Political Role : " + par.getPoliticalRole());
            System.out.println("  Institution    : " + par.getElectedAt());
        }
    }

    private int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Enter a valid integer.");
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("  This field cannot be blank.");
        }
    }
}
