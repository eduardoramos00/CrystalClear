package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.RegisterInstitutionController;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.util.List;

/**
 * US04 — Register Institution (Administrator).
 *
 * <p>Walks the Administrator through the steps shown in the US04 SSD:
 * type → identifying data → confirmation → outcome.
 */
public class RegisterInstitutionUI implements Runnable {

    private final RegisterInstitutionController controller;

    public RegisterInstitutionUI(RegisterInstitutionController controller) {
        this.controller = controller;
    }

    @Override
    public void run() {
        System.out.println("\n--- US04: Register Institution ----------------------");

        InstitutionType type = selectType();
        if (type == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        String name = Utils.readLineFromConsole("Name: ");
        String nif = Utils.readLineFromConsole("Tax Registration Number (NIF): ");
        String nature = Utils.readLineFromConsole("Nature (descriptive): ");
        String address = Utils.readLineFromConsole("Address: ");
        String municipalityName = Utils.readLineFromConsole("Municipality: ");
        String parishName = Utils.readLineFromConsole("Parish (optional, leave blank to skip): ");

        Municipality municipality = controller.findOrCreateMunicipality(municipalityName);
        Parish parish = (municipality != null)
                ? controller.findOrCreateParish(parishName, municipality)
                : null;

        System.out.println("\n--- Confirm Institution ----------------------------");
        System.out.println("Name        : " + name);
        System.out.println("Type        : " + type);
        System.out.println("NIF         : " + nif);
        System.out.println("Nature      : " + nature);
        System.out.println("Address     : " + address);
        System.out.println("Municipality: " + municipalityName);
        System.out.println("Parish      : " + (parishName == null || parishName.isBlank() ? "(none)" : parishName));

        if (!Utils.confirm("Confirm registration? (s/n)")) {
            System.out.println("Operation cancelled.");
            return;
        }

        try {
            Institution registered = controller.register(name, type, nif, nature, address, municipality, parish);
            System.out.println("\nInstitution '" + registered.getName() + "' successfully registered.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("\n[ERROR] " + ex.getMessage());
        }
    }

    private InstitutionType selectType() {
        List<InstitutionType> types = controller.getInstitutionTypes();
        Object selected = Utils.showAndSelectOne(types, "\nSelect institution type:");
        return (InstitutionType) selected;
    }
}
