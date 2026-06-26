package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.AnalyseIncomeController;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class AnalyseIncomeUI implements Runnable {

    private final AnalyseIncomeController controller;
    private final Scanner scanner;

    public AnalyseIncomeUI(AnalyseIncomeController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run() {
        System.out.println("\n========================================");
        System.out.println("       ANALYSE INCOME EVOLUTION");
        System.out.println("========================================");

        List<PoliticalAgent> agents = controller.getAvailablePoliticalAgents();
        if (agents.isEmpty()) {
            System.out.println("No Political Agents registered in the system.");
            return;
        }

        PoliticalAgent selectedAgent = (PoliticalAgent) Utils.showAndSelectOne(agents, "Select the Political Agent to analyse:");
        if (selectedAgent == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        // AC2: Request exact Dates
        LocalDate startDate = readDate("Enter the Start Date (YYYY-MM-DD)");
        if (startDate == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        LocalDate endDate = readDate("Enter the End Date (YYYY-MM-DD)");
        if (endDate == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        try {
            System.out.println("\n--- RESULTS FOR: " + selectedAgent.getName().toUpperCase() + " ---");

            // The Controller delivers the complete report!
            List<String> report = controller.getIncomeEvolution(selectedAgent, startDate, endDate);

            for (String line : report) {
                System.out.println(line);
            }

            System.out.println("----------------------------------------");

        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // Helper method to avoid repeating date reading code and allow cancellation
    private LocalDate readDate(String prompt) {
        LocalDate date = null;
        while (date == null) {
            System.out.print(prompt + " (or press Enter to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return null;
            }

            try {
                date = LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("[ERROR] Invalid format. Please use YYYY-MM-DD (e.g., 2024-01-01).");
            }
        }
        return date;
    }
}