package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ExportFamilyNetworkController;
import pt.ipp.isep.dei.repository.Repositories;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Console UI for US37 — exports family entity and relationship CSVs.
 */
public class ExportFamilyNetworkUI implements Runnable {

    private static final String DEFAULT_ENTITIES       = "data/entities.csv";
    private static final String DEFAULT_RELATIONSHIPS  = "data/relationships.csv";
    private static final String DIVIDER =
            "============================================================";

    @Override
    public void run() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  US37 - Export Family Network (Entities & Relationships CSV)");
        System.out.println(DIVIDER);

        String entitiesInput = Utils.readLineFromConsole(
                "Entities CSV path [" + DEFAULT_ENTITIES + "]: ");
        if (entitiesInput == null) return;
        Path entitiesPath = entitiesInput.isBlank()
                ? Paths.get(DEFAULT_ENTITIES)
                : Paths.get(entitiesInput.trim());

        String relInput = Utils.readLineFromConsole(
                "Relationships CSV path [" + DEFAULT_RELATIONSHIPS + "]: ");
        if (relInput == null) return;
        Path relationshipsPath = relInput.isBlank()
                ? Paths.get(DEFAULT_RELATIONSHIPS)
                : Paths.get(relInput.trim());

        ExportFamilyNetworkController controller = new ExportFamilyNetworkController(
                Repositories.getInstance().getDeclarationOfInterestsRepository());

        try {
            int[] counts = controller.export(entitiesPath, relationshipsPath);
            System.out.println();
            System.out.printf("  Entities written    : %d rows → %s%n",
                    counts[0], entitiesPath);
            System.out.printf("  Relationships written: %d rows → %s%n",
                    counts[1], relationshipsPath);
            System.out.println("  Export complete.");
        } catch (IOException e) {
            System.out.println("  [ERROR] Export failed: " + e.getMessage());
        }
    }
}
