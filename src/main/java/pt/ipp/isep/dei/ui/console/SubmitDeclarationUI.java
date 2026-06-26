package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.SubmitDeclarationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.*;
import pt.ipp.isep.dei.domain.enums.*;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.utils.Money;
import pt.ipp.isep.dei.dto.DeclarationSummaryDTO;
import pt.ipp.isep.dei.service.DeclarationSubmissionService.ImportedItemsData;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console UI for submitting a Declaration of Interests (US06).
 * Flow:
 * 1. Select mandate
 * 2. Choose declaration type (INITIAL hidden when already used)
 * 3. Optionally import data from a previous declaration (AC2):
 * a. Show list of previous declarations
 * b. Show full summary of chosen declaration
 * c. Confirm import
 * d. Optionally remove one or more imported items
 * 4. Fill / edit the five sections (positions, incomes, assets, participations, household)
 * 5. Review summary and confirm
 */
public class SubmitDeclarationUI {

    private final SubmitDeclarationController controller;
    private final Scanner scanner;

    /**
     * Constructs the UI with the given controller.
     *
     * @param controller declaration submission controller
     */
    public SubmitDeclarationUI(SubmitDeclarationController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Entry point called from the menu.
     */
    public void run() {
        System.out.println("\n========================================");
        System.out.println("  Submit Declaration of Interests");
        System.out.println("========================================");

        // ── 1. Select mandate ──────────────────────────────────────────────
        Mandate selectedMandate = selectMandate();
        if (selectedMandate == null) return;

        // ── 2. Declaration header ──────────────────────────────────────────
        DeclarationOfInterests declaration = new DeclarationOfInterests();

        DeclarationType chosenType = selectDeclarationType(selectedMandate);
        if (chosenType == null) return;

        try {
            controller.validateDeclarationType(selectedMandate, chosenType);
        } catch (IllegalStateException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
            System.out.println("Submission aborted.");
            return;
        }

        declaration.setDeclarationType(chosenType);

        DeclarationOfInterests correctedDeclaration = null;
        if (chosenType == DeclarationType.EXCEPTIONAL) {
            correctedDeclaration = selectCorrectedDeclaration(selectedMandate);
        }

        int year = readInt("Reference year (e.g., 2024): ");
        declaration.setReferenceYear(year);

        String today = LocalDate.now().toString();
        System.out.println("Submission date (today): " + today);
        declaration.setSubmissionDate(today);

        // ── 3. Import from previous declaration (AC2) ──────────────────────
        List<ProfessionalPositionItem> positions = new ArrayList<>();
        List<IncomeItem> incomes = new ArrayList<>();
        List<AssetItem> assets = new ArrayList<>();
        List<BusinessParticipationItem> participations = new ArrayList<>();
        List<FamilyMember> familyMembers = new ArrayList<>();

        List<DeclarationOfInterests> previous = controller.getPreviousDeclarations(selectedMandate);
        if (!previous.isEmpty()) {
            System.out.print("\nImport data from a previous declaration? (yes/no): ");
            if (isYes(scanner.nextLine())) {
                runImportFlow(previous, positions, incomes, assets, participations, familyMembers);
            }
        }

        // ── 4. Fill / edit sections ────────────────────────────────────────
        collectPositions(positions);
        collectIncomes(incomes);
        collectAssets(assets);
        collectBusinessParticipations(participations);
        collectFamilyMembers(familyMembers);

        // ── 5. Prepare summary ─────────────────────────────────────────────
        DeclarationSummaryDTO summary;
        try {
            summary = controller.prepareDeclarationSummary(
                    selectedMandate, declaration, correctedDeclaration,
                    positions, incomes, assets, participations, familyMembers);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
            return;
        }

        System.out.println(summary);

        // ── 6. Confirm ─────────────────────────────────────────────────────
        System.out.print("Confirm submission? (yes/no): ");
        if (!isYes(scanner.nextLine())) {
            System.out.println("Submission cancelled.");
            return;
        }

        try {
            DeclarationSummaryDTO submitted = controller.confirmSubmission();
            System.out.println("\nDeclaration successfully submitted! Status: " + submitted.getStatus());
        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    // =======================================================================
    // Import flow (AC2) — extracted to keep run() readable
    // =======================================================================

    /**
     * Runs the full import sub-flow:
     * (a) lists previous declarations,
     * (b) shows a summary of the chosen one,
     * (c) asks for confirmation,
     * (d) optionally removes items the agent does not want to carry over.
     */
    private void runImportFlow(List<DeclarationOfInterests> previous,
                               List<ProfessionalPositionItem> positions,
                               List<IncomeItem> incomes,
                               List<AssetItem> assets,
                               List<BusinessParticipationItem> participations,
                               List<FamilyMember> familyMembers) {

        // (a) Choose which previous declaration to import from
        DeclarationOfInterests chosen = choosePreviousDeclaration(previous);
        if (chosen == null) return;

        // (b) Show its full summary so the agent can review it
        printDeclarationSummary(chosen);

        // (c) Confirm import
        System.out.print("\nImport data from this declaration? (yes/no): ");
        if (!isYes(scanner.nextLine())) {
            System.out.println("Import cancelled.");
            return;
        }

        // Copy items into the working lists
        ImportedItemsData imported = controller.importDeclarationData(chosen);
        positions.addAll(imported.getPositions());
        incomes.addAll(imported.getIncomes());
        assets.addAll(imported.getAssets());
        participations.addAll(imported.getParticipations());
        familyMembers.addAll(imported.getFamilyMembers());

        System.out.println("\n[INFO] Data imported successfully.");

        // (d) Optionally remove items
        System.out.print("Do you want to remove any imported items? (yes/no): ");
        if (isYes(scanner.nextLine())) {
            removeImportedItems(positions, incomes, assets, participations, familyMembers);
        }
    }

    /**
     * Shows the list of previous declarations and returns the one chosen by the agent.
     *
     * @return selected declaration, or null if the agent cancels
     */
    private DeclarationOfInterests choosePreviousDeclaration(List<DeclarationOfInterests> previous) {
        System.out.println("\nPrevious declarations available for import:");
        for (int i = 0; i < previous.size(); i++) {
            DeclarationOfInterests d = previous.get(i);
            System.out.printf("  %d - [%s]  Year: %d  Submitted: %s  Status: %s%n",
                    i + 1,
                    d.getDeclarationType(),
                    d.getReferenceYear(),
                    d.getSubmissionDate(),
                    d.getStatus());
        }

        int idx = readInt("Select declaration number (0 to cancel): ") - 1;
        if (idx == -1) {
            System.out.println("Import cancelled.");
            return null;
        }
        while (idx < 0 || idx >= previous.size()) {
            System.out.println("Invalid selection.");
            idx = readInt("Select declaration number (0 to cancel): ") - 1;
            if (idx == -1) {
                System.out.println("Import cancelled.");
                return null;
            }
        }
        return previous.get(idx);
    }

    /**
     * Prints a full human-readable summary of a declaration so the agent
     * can review its contents before deciding to import.
     *
     * @param d declaration to summarise
     */
    private void printDeclarationSummary(DeclarationOfInterests d) {
        System.out.println("\n──────────────────────────────────────────");
        System.out.println("  Declaration Summary");
        System.out.println("──────────────────────────────────────────");
        System.out.println("Type            : " + d.getDeclarationType());
        System.out.println("Reference Year  : " + d.getReferenceYear());
        System.out.println("Submission Date : " + d.getSubmissionDate());
        System.out.println("Status          : " + d.getStatus());

        // Positions
        List<ProfessionalPositionItem> pos = d.getProfessionalPositionSection().getItems();
        System.out.println("\n  Professional Positions (" + pos.size() + "):");
        for (int i = 0; i < pos.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + pos.get(i));
        }

        // Incomes
        List<IncomeItem> inc = d.getIncomeSection().getItems();
        System.out.println("\n  Incomes (" + inc.size() + "):");
        for (int i = 0; i < inc.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + inc.get(i));
        }

        // Assets
        List<AssetItem> ast = d.getAssetSection().getItems();
        System.out.println("\n  Assets (" + ast.size() + "):");
        for (int i = 0; i < ast.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + ast.get(i));
        }

        // Business Participations
        List<BusinessParticipationItem> bp = d.getBusinessParticipationSection().getItems();
        System.out.println("\n  Business Participations (" + bp.size() + "):");
        for (int i = 0; i < bp.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + bp.get(i));
        }

        // Family Members
        List<FamilyMember> fm = d.getHouseholdSection().getItems();
        System.out.println("\n  Family Members (" + fm.size() + "):");
        for (int i = 0; i < fm.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + fm.get(i));
        }

        System.out.println("──────────────────────────────────────────");
    }

    /**
     * Lets the agent remove one or more imported items from any section.
     * Repeats until the agent says no or all items are gone.
     */
    private void removeImportedItems(List<ProfessionalPositionItem> positions,
                                     List<IncomeItem> incomes,
                                     List<AssetItem> assets,
                                     List<BusinessParticipationItem> participations,
                                     List<FamilyMember> familyMembers) {

        boolean keepRemoving = true;
        while (keepRemoving) {
            printCurrentItems(positions, incomes, assets, participations, familyMembers);

            int total = positions.size() + incomes.size() + assets.size()
                    + participations.size() + familyMembers.size();
            if (total == 0) {
                System.out.println("[INFO] No more items to remove.");
                break;
            }

            System.out.println("\nWhich section do you want to remove an item from?");
            System.out.println("  1 - Professional Positions  (" + positions.size() + " items)");
            System.out.println("  2 - Incomes                 (" + incomes.size() + " items)");
            System.out.println("  3 - Assets                  (" + assets.size() + " items)");
            System.out.println("  4 - Business Participations (" + participations.size() + " items)");
            System.out.println("  5 - Family Members          (" + familyMembers.size() + " items)");
            System.out.println("  0 - Done removing");

            int section = readInt("Section: ");
            switch (section) {
                case 1 -> removeItemFromList(positions, "Professional Positions");
                case 2 -> removeItemFromList(incomes, "Incomes");
                case 3 -> removeItemFromList(assets, "Assets");
                case 4 -> removeItemFromList(participations, "Business Participations");
                case 5 -> removeItemFromList(familyMembers, "Family Members");
                case 0 -> keepRemoving = false;
                default -> System.out.println("Invalid option.");
            }

            if (keepRemoving && section != 0) {
                System.out.print("Remove another item? (yes/no): ");
                keepRemoving = isYes(scanner.nextLine());
            }
        }

        System.out.println("[INFO] Item removal complete.");
    }

    /**
     * Prints the current item lists so the agent can see what is still present
     * before deciding what to remove next.
     */
    private void printCurrentItems(List<ProfessionalPositionItem> positions,
                                   List<IncomeItem> incomes,
                                   List<AssetItem> assets,
                                   List<BusinessParticipationItem> participations,
                                   List<FamilyMember> familyMembers) {

        System.out.println("\n── Current imported items ──────────────────");

        System.out.println("Professional Positions (" + positions.size() + "):");
        for (int i = 0; i < positions.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + positions.get(i));
        }

        System.out.println("Incomes (" + incomes.size() + "):");
        for (int i = 0; i < incomes.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + incomes.get(i));
        }

        System.out.println("Assets (" + assets.size() + "):");
        for (int i = 0; i < assets.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + assets.get(i));
        }

        System.out.println("Business Participations (" + participations.size() + "):");
        for (int i = 0; i < participations.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + participations.get(i));
        }

        System.out.println("Family Members (" + familyMembers.size() + "):");
        for (int i = 0; i < familyMembers.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + familyMembers.get(i));
        }

        System.out.println("────────────────────────────────────────────");
    }

    /**
     * Removes one item chosen by the agent from the given list.
     *
     * @param list        list to remove from
     * @param sectionName name shown in prompts
     */
    private <T> void removeItemFromList(List<T> list, String sectionName) {
        if (list.isEmpty()) {
            System.out.println("[INFO] " + sectionName + " is already empty.");
            return;
        }

        System.out.println(sectionName + ":");
        for (int i = 0; i < list.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + list.get(i));
        }

        int idx = readInt("Item number to remove (0 to cancel): ") - 1;
        if (idx == -1) {
            System.out.println("Removal cancelled.");
            return;
        }
        while (idx < 0 || idx >= list.size()) {
            System.out.println("Invalid selection.");
            idx = readInt("Item number to remove (0 to cancel): ") - 1;
            if (idx == -1) {
                System.out.println("Removal cancelled.");
                return;
            }
        }

        T removed = list.remove(idx);
        System.out.println("[INFO] Removed: " + removed);
    }

    // =======================================================================
    // Mandate selection
    // =======================================================================

    private Mandate selectMandate() {
        List<Mandate> mandates = controller.getAgentMandates();
        if (mandates == null || mandates.isEmpty()) {
            System.out.println("\n[ERROR] You do not have any registered mandates.");
            System.out.println("Cannot submit a declaration without an active mandate.");
            return null;
        }

        System.out.println("\nSelect the mandate for this declaration:");
        for (int i = 0; i < mandates.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + mandates.get(i));
        }

        int idx = readInt("Number: ") - 1;
        while (idx < 0 || idx >= mandates.size()) {
            System.out.println("Invalid selection.");
            idx = readInt("Number: ") - 1;
        }
        return mandates.get(idx);
    }

    // =======================================================================
    // Declaration type selection
    // (INITIAL is automatically hidden once already used for this mandate)
    // =======================================================================

    private DeclarationType selectDeclarationType(Mandate mandate) {
        List<DeclarationType> available = controller.getAvailableDeclarationTypes(mandate);

        System.out.println("\nDeclaration type:");
        for (int i = 0; i < available.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + available.get(i));
        }

        int choice = readInt("Number: ") - 1;
        while (choice < 0 || choice >= available.size()) {
            System.out.println("Invalid selection.");
            choice = readInt("Number: ") - 1;
        }
        return available.get(choice);
    }

    // =======================================================================
    // Corrected declaration selection (EXCEPTIONAL only)
    // =======================================================================

    private DeclarationOfInterests selectCorrectedDeclaration(Mandate mandate) {
        List<DeclarationOfInterests> history = controller.getDeclarationsToCorrect(mandate);
        if (history.isEmpty()) return null;

        System.out.println("\n[INFO] You are submitting an EXCEPTIONAL declaration.");
        System.out.print("Are you correcting a previously submitted declaration? (yes/no): ");
        if (!isYes(scanner.nextLine())) {
            System.out.println("Proceeding as a standard exceptional update.");
            return null;
        }

        System.out.println("\nSelect the declaration to correct:");
        for (int i = 0; i < history.size(); i++) {
            DeclarationOfInterests d = history.get(i);
            System.out.printf("  %d - [%s] Submitted: %s  Status: %s%n",
                    i + 1, d.getDeclarationType(), d.getSubmissionDate(), d.getStatus());
        }

        int idx = readInt("Number: ") - 1;
        while (idx < 0 || idx >= history.size()) {
            System.out.println("Invalid selection.");
            idx = readInt("Number: ") - 1;
        }
        System.out.println("Declaration selected for correction.");
        return history.get(idx);
    }

    // =======================================================================
    // Section: Professional Positions
    // =======================================================================

    private void collectPositions(List<ProfessionalPositionItem> list) {
        System.out.println("\n--- Professional Positions (BR10: can leave empty) ---");
        if (!list.isEmpty()) {
            System.out.println("[Imported] " + list.size() + " position(s). You may add more.");
        }

        List<Function> functions = controller.getFunctions();
        if (functions.isEmpty()) {
            System.out.println("[INFO] No functions registered. Register functions first (US05).");
            return;
        }

        System.out.print("Add professional position? (yes/no): ");
        String response = scanner.nextLine().trim().toLowerCase();

        while (response.equals("yes") || response.equals("y")) {
            List<Institution> institutions = controller.getInstitutions();
            System.out.println("Available institutions:");
            for (int i = 0; i < institutions.size(); i++) {
                System.out.println("  " + (i + 1) + " - " + institutions.get(i));
            }
            Institution inst = institutions.get(readInt("Select institution: ") - 1);

            System.out.println("Available functions:");
            for (int i = 0; i < functions.size(); i++) {
                System.out.println("  " + (i + 1) + " - " + functions.get(i));
            }
            System.out.print("Select functions (numbers separated by comma): ");
            List<Function> selected = parseMultiSelect(scanner.nextLine(), functions);

            System.out.println("Position type: 1-PUBLIC  2-PRIVATE  3-SOCIAL");
            PositionType posType = switch (readInt("Number: ")) {
                case 1 -> PositionType.PUBLIC;
                case 2 -> PositionType.PRIVATE;
                default -> PositionType.SOCIAL;
            };

            LocalDate start = readDate("Start date (yyyy-MM-dd): ");
            LocalDate end = readDateOptional("End date (yyyy-MM-dd, Enter if still active): ");
            Money payment = new Money(readDouble("Annual gross payment (EUR): "), "EUR");

            try {
                list.add(new ProfessionalPositionItem(posType, inst, selected, start, end, payment));
                System.out.println("Position added.");
            } catch (IllegalArgumentException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }

            System.out.print("Add another position? (yes/no): ");
            response = scanner.nextLine().trim().toLowerCase();
        }
    }

    // =======================================================================
    // Section: Incomes
    // =======================================================================

    private void collectIncomes(List<IncomeItem> list) {
        System.out.println("\n--- Incomes (BR10: can leave empty) ---");
        if (!list.isEmpty()) {
            System.out.println("[Imported] " + list.size() + " income(s). You may add more.");
        }

        System.out.print("Add income? (yes/no): ");
        String response = scanner.nextLine().trim().toLowerCase();

        while (response.equals("yes") || response.equals("y")) {
            Money amount = new Money(readDouble("Amount (EUR): "), "EUR");
            String desc = readNonEmpty("Description: ");

            System.out.println("Source: 1-SUPPORT_SUBSIDY  2-DIVIDEND  3-RENTAL  4-OTHER");
            IncomeSource source = switch (readInt("Number: ")) {
                case 1 -> IncomeSource.SUPPORT_SUBSIDY;
                case 2 -> IncomeSource.DIVIDEND;
                case 3 -> IncomeSource.RENTAL;
                default -> IncomeSource.OTHER;
            };

            Institution inst = null;
            System.out.print("Associate with institution? (yes/no): ");
            if (isYes(scanner.nextLine())) {
                List<Institution> institutions = controller.getInstitutions();
                System.out.println("Available institutions:");
                for (int i = 0; i < institutions.size(); i++) {
                    System.out.println("  " + (i + 1) + " - " + institutions.get(i));
                }
                inst = institutions.get(readInt("Number: ") - 1);
            }

            LocalDate start = readDate("Start date (yyyy-MM-dd): ");
            LocalDate end = readDateOptional("End date (yyyy-MM-dd, Enter if still active): ");

            try {
                list.add(new IncomeItem(amount, desc, source, inst, start, end));
                System.out.println("Income added.");
            } catch (IllegalArgumentException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }

            System.out.print("Add another income? (yes/no): ");
            response = scanner.nextLine().trim().toLowerCase();
        }
    }

    // =======================================================================
    // Section: Assets
    // =======================================================================

    private void collectAssets(List<AssetItem> list) {
        System.out.println("\n--- Assets (BR10: can leave empty) ---");
        if (!list.isEmpty()) {
            System.out.println("[Imported] " + list.size() + " asset(s). You may add more.");
        }

        System.out.print("Add asset? (yes/no): ");
        String response = scanner.nextLine().trim().toLowerCase();

        while (response.equals("yes") || response.equals("y")) {
            System.out.println("Asset type: 1-REAL ESTATE  2-VEHICLE");
            int choice = readInt("Number: ");
            try {
                if (choice == 1) list.add(collectRealEstate());
                else if (choice == 2) list.add(collectVehicle());
                else System.out.println("[ERROR] Invalid option.");
            } catch (IllegalArgumentException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }

            System.out.print("Add another asset? (yes/no): ");
            response = scanner.nextLine().trim().toLowerCase();
        }
    }

    private RealEstate collectRealEstate() {
        String desc = readNonEmpty("Description: ");
        System.out.println("Type: 1-URBAN  2-RURAL");
        AssetType type = (readInt("Number: ") == 1) ? AssetType.URBAN : AssetType.RURAL;
        String address = readNonEmpty("Address: ");

        Municipality municipality = controller.findOrCreateMunicipality(readNonEmpty("Municipality: "));

        Parish parish = null;
        System.out.print("Add parish? (yes/no): ");
        if (isYes(scanner.nextLine())) {
            parish = controller.findOrCreateParish(readNonEmpty("Parish: "), municipality);
        }

        Money value = new Money(readDouble("Estimated value (EUR): "), "EUR");
        LocalDate acqDate = readDate("Acquisition date (yyyy-MM-dd): ");
        System.out.println("Real estate added.");
        return new RealEstate(desc, type, address, municipality, parish, value, acqDate);
    }

    private Vehicle collectVehicle() {
        String desc = readNonEmpty("Description: ");
        System.out.println("Type: 1-CAR  2-BOAT  3-AIRCRAFT  4-OTHER");
        VehicleType type = switch (readInt("Number: ")) {
            case 1 -> VehicleType.CAR;
            case 2 -> VehicleType.BOAT;
            case 3 -> VehicleType.AIRCRAFT;
            default -> VehicleType.OTHER;
        };
        String plate = readNonEmpty("License plate: ");
        Money value = new Money(readDouble("Estimated value (EUR): "), "EUR");
        LocalDate acqDate = readDate("Acquisition date (yyyy-MM-dd): ");
        System.out.println("Vehicle added.");
        return new Vehicle(desc, type, plate, value, acqDate);
    }

    // =======================================================================
    // Section: Business Participations
    // =======================================================================

    private void collectBusinessParticipations(List<BusinessParticipationItem> list) {
        System.out.println("\n--- Business Participations (BR10: can leave empty) ---");
        if (!list.isEmpty()) {
            System.out.println("[Imported] " + list.size() + " participation(s). You may add more.");
        }

        List<Institution> companies = controller.getCompanies();
        if (companies.isEmpty()) {
            System.out.println("[INFO] No registered companies. Section ignored.");
            return;
        }

        System.out.print("Add business participation? (yes/no): ");
        String response = scanner.nextLine().trim().toLowerCase();

        while (response.equals("yes") || response.equals("y")) {
            System.out.println("Available companies:");
            for (int i = 0; i < companies.size(); i++) {
                System.out.println("  " + (i + 1) + " - " + companies.get(i));
            }
            Institution company = companies.get(readInt("Select company: ") - 1);

            System.out.println("Type: 1-QUOTA  2-SHARE  3-BOND  4-GOVERNMENT_BOND");
            ParticipationType pType = switch (readInt("Number: ")) {
                case 1 -> ParticipationType.QUOTA;
                case 2 -> ParticipationType.SHARE;
                case 3 -> ParticipationType.BOND;
                default -> ParticipationType.GOVERNMENT_BOND;
            };

            Double percentage = null;
            if (pType == ParticipationType.QUOTA) {
                percentage = readDouble("Percentage (%): ");
            }

            Money cost = new Money(readDouble("Acquisition cost (EUR): "), "EUR");
            Money marketValue = new Money(readDouble("Market value (EUR): "), "EUR");

            try {
                list.add(new BusinessParticipationItem(company, pType, percentage, cost, marketValue));
                System.out.println("Participation added.");
            } catch (IllegalArgumentException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }

            System.out.print("Add another participation? (yes/no): ");
            response = scanner.nextLine().trim().toLowerCase();
        }
    }

    // =======================================================================
    // Section: Household / Family Members
    // =======================================================================

    private void collectFamilyMembers(List<FamilyMember> list) {
        System.out.println("\n--- Household / Family Members (BR10: can leave empty) ---");
        if (!list.isEmpty()) {
            System.out.println("[Imported] " + list.size() + " family member(s). You may add more.");
        }

        System.out.print("Add family member? (yes/no): ");
        String response = scanner.nextLine().trim().toLowerCase();

        while (response.equals("yes") || response.equals("y")) {
            String name = readNonEmpty("Full name: ");
            LocalDate birth = readDate("Birth date (yyyy-MM-dd): ");

            System.out.println("Relationship type:");
            FamilyRelationshipType[] types = FamilyRelationshipType.values();
            for (int i = 0; i < types.length; i++) {
                System.out.println("  " + (i + 1) + " - " + types[i]);
            }
            int idx = readInt("Number: ") - 1;
            while (idx < 0 || idx >= types.length) {
                System.out.println("Invalid selection.");
                idx = readInt("Number: ") - 1;
            }

            try {
                list.add(new FamilyMember(name, birth, types[idx]));
                System.out.println("Family member added.");
            } catch (IllegalArgumentException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }

            System.out.print("Add another family member? (yes/no): ");
            response = scanner.nextLine().trim().toLowerCase();
        }
    }

    // =======================================================================
    // Helper utilities
    // =======================================================================

    private boolean isYes(String input) {
        String v = input.trim().toLowerCase();
        return v.equals("yes") || v.equals("y");
    }

    private List<Function> parseMultiSelect(String line, List<Function> functions) {
        List<Function> selected = new ArrayList<>();
        for (String part : line.split(",")) {
            try {
                int idx = Integer.parseInt(part.trim()) - 1;
                if (idx >= 0 && idx < functions.size()) selected.add(functions.get(idx));
            } catch (NumberFormatException ignored) {
                // skip invalid entries
            }
        }
        return selected;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(scanner.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid format. Use yyyy-MM-dd.");
            }
        }
    }

    private LocalDate readDateOptional(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return null;
        try {
            return LocalDate.parse(line);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date — treating as null.");
            return null;
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isBlank()) return value;
            System.out.println("This field cannot be empty.");
        }
    }
}