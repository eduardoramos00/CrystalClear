package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ListInstitutionsController;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;

import java.util.List;
import java.util.Map;

/**
 * US03 — List Institutions (Political Agent).
 *
 * <p>Renders the grouped/sorted list returned by the controller. When no
 * institutions exist, informs the user, as required by the alt branch of the
 * US03 SSD.
 */
public class ListInstitutionsUI implements Runnable {

    private final ListInstitutionsController controller;

    public ListInstitutionsUI(ListInstitutionsController controller) {
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println("\n--- US03: List Institutions ----------------------");

        Map<InstitutionType, List<Institution>> grouped = controller.listGroupedByTypeSorted();
        if (grouped.isEmpty()) {
            System.out.println("No institutions are registered.");
            return;
        }

        for (Map.Entry<InstitutionType, List<Institution>> entry : grouped.entrySet()) {
            System.out.println("\n[" + entry.getKey() + "]");
            for (Institution institution : entry.getValue()) {
                System.out.println("  - " + institution.getName());
            }
        }
    }
}
