package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.RegisterUserController;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.UserRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.user.User;
import pt.ipp.isep.dei.dto.RegistrationRequestDTO;
import pt.ipp.isep.dei.repository.Repositories;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class RegisterUserUI implements Runnable {

    private final RegisterUserController controller;
    private final Scanner scanner;

    public RegisterUserUI() {
        this.controller = new RegisterUserController(
                Repositories.getInstance().getInstitutionRepository(),
                Repositories.getInstance().getRegistrationRequestRepository(),
                Repositories.getInstance().getUserRepository());
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run() {
        System.out.println("\n========================================");
        System.out.println("  Request Platform Registration");
        System.out.println("========================================");

        String name     = readNonBlank("Full name: ");
        String email    = readNonBlank("Email: ");
        String password = readValidPassword();

        UserRole role = selectRole();
        if (role == null) {
            System.out.println("Registration cancelled.");
            return;
        }

        RegistrationRequestDTO dto = new RegistrationRequestDTO();
        dto.setName(name);
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setRole(role);

        switch (role) {
            case CITIZEN:
                dto.setNationalIdNumber(readNonBlank("National ID number: "));
                break;
            case JOURNALIST:
                dto.setPressCardNumber(readNonBlank("Press card number: "));
                break;
            case POLITICAL_AGENT:
                dto.setNationalIdNumber(readNonBlank("National ID number: "));
                dto.setPoliticalRole(selectPoliticalRole());
                Institution inst = selectInstitution();
                if (inst == null) {
                    System.out.println("Registration cancelled.");
                    return;
                }
                dto.setElectedAt(inst);
                dto.setMandateStartDate(readLocalDate("Mandate start date (yyyy-MM-dd): "));
                break;
            default:
                break;
        }

        try {
            controller.submitRequest(dto);
            System.out.println("\nRegistration request submitted. Pending admin approval.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private String readValidPassword() {
        System.out.println("\nPassword rules: at least 7 characters, alphanumeric only,");
        System.out.println("  at least 3 capital letters and at least 2 digits.");
        while (true) {
            System.out.print("Password: ");
            String value = scanner.nextLine().trim();
            try {
                User.validatePassword(value);
                return value;
            } catch (IllegalArgumentException e) {
                System.out.println("  Invalid password — " + e.getMessage());
                System.out.println("  Please try again.");
            }
        }
    }

    private UserRole selectRole() {
        List<UserRole> roles = Arrays.asList(UserRole.values());
        System.out.println("\nAvailable roles:");
        for (int i = 0; i < roles.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + roles.get(i));
        }
        System.out.println("  0 - Cancel");

        while (true) {
            int idx = readInteger("Select role: ");
            if (idx == 0) return null;
            if (idx >= 1 && idx <= roles.size()) return roles.get(idx - 1);
            System.out.println("  Invalid option. Choose a number between 0 and " + roles.size() + ".");
        }
    }

    private PoliticalRole selectPoliticalRole() {
        List<PoliticalRole> roles = Arrays.asList(PoliticalRole.values());
        System.out.println("\nAvailable political roles:");
        for (int i = 0; i < roles.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + roles.get(i));
        }

        int idx;
        do {
            idx = readInteger("Select political role: ");
        } while (idx < 1 || idx > roles.size());
        return roles.get(idx - 1);
    }

    private Institution selectInstitution() {
        List<Institution> institutions = controller.getInstitutions();
        if (institutions.isEmpty()) {
            System.out.println("[ERROR] No institutions available in the system.");
            return null;
        }
        System.out.println("\nAvailable institutions:");
        for (int i = 0; i < institutions.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + institutions.get(i));
        }
        System.out.println("  0 - Cancel");

        while (true) {
            int idx = readInteger("Select institution where elected: ");
            if (idx == 0) return null;
            if (idx >= 1 && idx <= institutions.size()) return institutions.get(idx - 1);
            System.out.println("  Invalid option. Choose a number between 0 and " + institutions.size() + ".");
        }
    }

    private int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be blank.");
        }
    }

    private LocalDate readLocalDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid format. Use yyyy-MM-dd.");
            }
        }
    }
}
