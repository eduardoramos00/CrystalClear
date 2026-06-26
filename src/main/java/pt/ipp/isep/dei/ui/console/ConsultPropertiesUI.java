package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ConsultPropertiesController;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsultPropertiesUI implements Runnable {

    private final ConsultPropertiesController controller;
    private final Scanner scanner;

    public ConsultPropertiesUI(ConsultPropertiesController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run() {
        System.out.println("\n========================================");
        System.out.println("   CONSULT REAL ESTATE PROPERTIES (US11)");
        System.out.println("========================================");

        // 1. Select the Political Agent
        List<PoliticalAgent> agents = controller.getAvailablePoliticalAgents();
        if (agents.isEmpty()) {
            System.out.println("No Political Agents registered in the system.");
            return;
        }

        PoliticalAgent selectedAgent = (PoliticalAgent) Utils.showAndSelectOne(agents, "Select the Political Agent to analyze:");
        if (selectedAgent == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        // 2. Request the specific date (UX Improved with cancel option)
        LocalDate specificDate = readDate("Enter the date (YYYY-MM-DD)");
        if (specificDate == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        // 3. Print the formatted list
        System.out.println("\n--- PROPERTIES OF " + selectedAgent.getName().toUpperCase() + " ON " + specificDate + " ---");
        List<String> properties;
        try {
            properties = controller.getAgentPropertiesOnDate(selectedAgent, specificDate);
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
            return;
        }

        if (properties.isEmpty()) {
            System.out.println("No validated properties found declared on or before this date.");
        } else {
            for (String prop : properties) {
                System.out.println("-> " + prop);
            }
        }
        System.out.println("----------------------------------------");
    }

    // Helper method to ensure good UX and avoid infinite loops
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
                System.out.println("[ERROR] Invalid format. Please use YYYY-MM-DD (e.g., 2024-12-31).");
            }
        }
        return date;
    }
}