package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ExportDeclarationDatasetController;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Console UI for US24 — Export Declaration Dataset (CSV).
 * Asks the user for a target path with sensible defaults anchored at the
 * project base (so the same project produces the file in the same place
 * across PCs, regardless of the working directory).
 */
public class ExportDeclarationDatasetUI implements Runnable {

    private static final String DEFAULT_NAME = "data/declarations-dataset.csv";

    private final ExportDeclarationDatasetController controller;

    public ExportDeclarationDatasetUI(ExportDeclarationDatasetController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller cannot be null.");
        }
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  US24 - Export Declaration Dataset (CSV)");
        System.out.println("============================================================");

        Path base = resolveProjectBase();
        Path defaultPath = base.resolve(DEFAULT_NAME);
        System.out.println("Project base: " + base);
        String input = Utils.readLineFromConsole(
                "Target path (Enter for default '" + DEFAULT_NAME + "', 0 to cancel): ");
        if (input == null) {
            System.out.println("Operation cancelled.");
            return;
        }
        String trimmed = input.trim();
        if (trimmed.equals("0")) {
            System.out.println("Operation cancelled.");
            return;
        }
        Path target;
        if (trimmed.isEmpty()) {
            target = defaultPath;
        } else {
            Path typed = Paths.get(trimmed);
            target = typed.isAbsolute() ? typed : base.resolve(typed);
        }

        try {
            int rows = controller.export(target);
            System.out.printf("Exported %d row%s to %s%n",
                    rows, rows == 1 ? "" : "s", target.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("[ERROR] Could not write the CSV file: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    /**
     * Resolves the project base so relative paths land in the same place
     * regardless of where the application is launched from. The logic is
     * the same used by US25 — duplicated here so each US ships independently.
     */
    private static Path resolveProjectBase() {
        try {
            URI sourceUri = ExportDeclarationDatasetUI.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI();
            Path source = Paths.get(sourceUri);
            if (Files.isRegularFile(source)) {
                Path parent = source.getParent();
                return (parent != null ? parent : source).toAbsolutePath();
            }
            Path candidate = source;
            while (candidate != null && !Files.exists(candidate.resolve("pom.xml"))) {
                candidate = candidate.getParent();
            }
            if (candidate != null) return candidate.toAbsolutePath();
            return source.toAbsolutePath();
        } catch (Exception e) {
            return Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        }
    }
}
