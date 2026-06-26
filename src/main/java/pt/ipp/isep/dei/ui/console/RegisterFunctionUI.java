package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.RegisterFunctionController;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.ui.console.utils.Utils;

/**
 * US05 — Register Function/Position (Administrator).
 */
public class RegisterFunctionUI implements Runnable {

    private final RegisterFunctionController controller;

    public RegisterFunctionUI(RegisterFunctionController controller) {
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println("\n--- US05: Register Function -----------------------");

        String name = Utils.readLineFromConsole("Function name: ");

        System.out.println("\n--- Confirm Function ----------------------------");
        System.out.println("Name: " + name);

        if (!Utils.confirm("Confirm registration? (s/n)")) {
            System.out.println("Operation cancelled.");
            return;
        }

        try {
            Function created = controller.register(name);
            System.out.println("\nFunction '" + created.getName() + "' successfully registered.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("\n[ERROR] " + ex.getMessage());
        }
    }
}
