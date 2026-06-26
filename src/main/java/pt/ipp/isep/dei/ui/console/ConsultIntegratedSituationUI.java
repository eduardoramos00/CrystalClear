package pt.ipp.isep.dei.ui.console;

import pt.ipp.isep.dei.controller.ConsultIntegratedSituationController;
import pt.ipp.isep.dei.domain.declaration.DeclarationComment;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.Item;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.declaration.item.Vehicle;
import pt.ipp.isep.dei.domain.declaration.section.AssetSection;
import pt.ipp.isep.dei.domain.declaration.section.BusinessParticipationSection;
import pt.ipp.isep.dei.domain.declaration.section.IncomeSection;
import pt.ipp.isep.dei.domain.declaration.section.ProfessionalPositionSection;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.dto.IntegratedSituationDTO;
import pt.ipp.isep.dei.ui.console.utils.Utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;

/**
 * Console UI for US09 — Consult the Integrated Situation of a Political
 * Agent on a given date. Tailored exclusively to the Ethics Committee
 * Member: the report shows the full information that role is entitled to,
 * organised as follows:
 * <ol>
 *   <li>identification block (agent name, NIF, active mandates, validator);</li>
 *   <li>declarations timeline with status, validator and BR04 correction trail;</li>
 *   <li>summary totals;</li>
 *   <li>active items per section, each annotated with its source declaration;</li>
 *   <li>validation comments left during US08 (when any).</li>
 * </ol>
 */
public class ConsultIntegratedSituationUI implements Runnable {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final String DIVIDER =
            "============================================================";
    private static final String SUB_DIVIDER =
            "------------------------------------------------------------";

    private final ConsultIntegratedSituationController controller;

    /**
     * Creates the UI bound to its controller.
     *
     * @param controller US09 controller
     */
    public ConsultIntegratedSituationUI(ConsultIntegratedSituationController controller) {
        if (controller == null) {
            throw new IllegalArgumentException("The controller cannot be null.");
        }
        this.controller = controller;
    }

    @Override
    public void run() {
        printHeader();

        List<PoliticalAgent> agents = controller.getAvailablePoliticalAgents();
        if (agents.isEmpty()) {
            System.out.println("There are no Political Agents registered in the system.");
            return;
        }

        PoliticalAgent agent = selectAgent(agents);
        if (agent == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        LocalDate referenceDate = readReferenceDate();
        if (referenceDate == null) {
            System.out.println("Operation cancelled.");
            return;
        }

        IntegratedSituationDTO snapshot;
        List<DeclarationOfInterests> timeline;
        try {
            snapshot = controller.getIntegratedSituation(agent, referenceDate);
            timeline = controller.getAllDeclarationsByAgent(agent);
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return;
        }

        printReport(agent, snapshot, timeline);
    }

    private void printHeader() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  US09  Integrated Situation of a Political Agent");
        System.out.println("        (Ethics Committee consultation)");
        System.out.println(DIVIDER);
    }

    private PoliticalAgent selectAgent(List<PoliticalAgent> agents) {
        System.out.println();
        return (PoliticalAgent) Utils.showAndSelectOne(agents, "Select the Political Agent:");
    }

    private LocalDate readReferenceDate() {
        for (int attempt = 0; attempt < 3; attempt++) {
            String input = Utils.readLineFromConsole(
                    "Reference date (YYYY-MM-DD), or empty to cancel: ");
            if (input == null || input.trim().isEmpty()) return null;
            try {
                return LocalDate.parse(input.trim(), ISO_DATE);
            } catch (DateTimeParseException e) {
                System.out.println("[ERROR] Invalid date format. Expected YYYY-MM-DD.");
            }
        }
        return null;
    }

    private void printReport(PoliticalAgent agent,
                             IntegratedSituationDTO snapshot,
                             List<DeclarationOfInterests> timeline) {
        IdentityHashMap<Object, DeclarationOfInterests> provenance =
                buildProvenance(timeline);

        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("  INTEGRATED SITUATION REPORT");
        System.out.println(DIVIDER);

        printIdentificationBlock(agent, snapshot, mostRecentValidated(timeline));
        printActiveMandates(agent, snapshot.getReferenceDate());
        printDeclarationsTimeline(timeline);

        if (snapshot.isEmpty()) {
            System.out.println();
            System.out.println(SUB_DIVIDER);
            System.out.println("  No active items on the selected date.");
            System.out.println("  Either no validated declarations exist on or before");
            System.out.println("  this date, or none of their items were active.");
            printValidationComments(timeline);
            System.out.println(DIVIDER);
            return;
        }

        printTotals(snapshot);
        printPositions(snapshot.getActivePositions(), provenance);
        printIncomes(snapshot.getActiveIncomes(), provenance);
        printAssets(snapshot.getActiveAssets(), provenance);
        printParticipations(snapshot.getActiveParticipations(), provenance);
        printValidationComments(timeline);
        System.out.println(DIVIDER);
    }

    // ── Identification block ─────────────────────────────────────────────

    private void printIdentificationBlock(PoliticalAgent agent,
                                          IntegratedSituationDTO snapshot,
                                          DeclarationOfInterests mostRecent) {
        System.out.printf("  Political Agent     : %s%n", snapshot.getAgentName());
        System.out.printf("  National ID         : %s%n", snapshot.getAgentNationalIdNumber());
        System.out.printf("  Reference date      : %s%n", snapshot.getReferenceDate());
        System.out.printf("  Source declarations : %d (VALIDATED)%n",
                snapshot.getSourceDeclarationCount());

        if (mostRecent != null && mostRecent.getValidatedBy() != null) {
            EthicsCommitteeMember v = mostRecent.getValidatedBy();
            System.out.printf("  Validated by        : %s  (declaration of %s)%n",
                    v.getName(), mostRecent.getSubmissionDate());
        }
    }

    private DeclarationOfInterests mostRecentValidated(List<DeclarationOfInterests> timeline) {
        DeclarationOfInterests result = null;
        for (DeclarationOfInterests d : timeline) {
            if (d.getStatus() == DeclarationStatus.VALIDATED && d.getSubmissionDate() != null) {
                if (result == null || d.getSubmissionDate().isAfter(result.getSubmissionDate())) {
                    result = d;
                }
            }
        }
        return result;
    }

    // ── Active mandates ──────────────────────────────────────────────────

    private void printActiveMandates(PoliticalAgent agent, LocalDate referenceDate) {
        System.out.println(SUB_DIVIDER);
        System.out.println("  Active mandates on the reference date:");
        boolean anyActive = false;
        for (Mandate m : agent.getMandates()) {
            if (m.isActiveOn(referenceDate)) {
                anyActive = true;
                String end = m.getEndDate() == null ? "ongoing" : m.getEndDate().toString();
                System.out.printf("    - %s  (%s -> %s)  %s%n",
                        m.getPoliticalRole(), m.getStartDate(), end,
                        m.getDescription() == null ? "" : m.getDescription());
            }
        }
        if (!anyActive) {
            System.out.println("    (no mandate active on this date)");
        }
    }

    // ── Declarations timeline ────────────────────────────────────────────

    private void printDeclarationsTimeline(List<DeclarationOfInterests> timeline) {
        System.out.println(SUB_DIVIDER);
        System.out.println("  DECLARATIONS TIMELINE  (all statuses, BR04 trail)");
        if (timeline.isEmpty()) {
            System.out.println("    (no declarations submitted by this agent)");
            return;
        }
        java.util.IdentityHashMap<DeclarationOfInterests, DeclarationOfInterests> supersededBy =
                new java.util.IdentityHashMap<>();
        for (DeclarationOfInterests d : timeline) {
            if (d.getCorrectsDeclaration() != null) {
                supersededBy.put(d.getCorrectsDeclaration(), d);
            }
        }
        for (DeclarationOfInterests d : timeline) {
            String submission = d.getSubmissionDate() == null ? "----------"
                    : d.getSubmissionDate().toString();
            String validator = d.getValidatedBy() == null ? "-"
                    : d.getValidatedBy().getName();
            System.out.printf("    - %s  %-11s  [%-9s]  ref. year %d%n",
                    submission, d.getDeclarationType(), d.getStatus(), d.getReferenceYear());
            System.out.printf("        validator: %s   comments: %d%n",
                    validator, d.getComments().size());

            if (d.getCorrectsDeclaration() != null) {
                LocalDate target = d.getCorrectsDeclaration().getSubmissionDate();
                System.out.printf("        corrects: declaration submitted %s (BR04)%n", target);
            }
            DeclarationOfInterests by = supersededBy.get(d);
            if (by != null) {
                System.out.printf("        SUPERSEDED by EXCEPTIONAL declaration of %s (BR04)%n",
                        by.getSubmissionDate());
            }
        }
    }

    // ── Totals ───────────────────────────────────────────────────────────

    private void printTotals(IntegratedSituationDTO snapshot) {
        System.out.println(SUB_DIVIDER);
        System.out.println("  SUMMARY TOTALS");
        System.out.printf("    %-30s%s%n", "Active positions:",
                snapshot.getActivePositions().size());
        System.out.printf("    %-30s%s%n", "Total active income:",
                formatMoney(snapshot.getTotalIncomeAmount()));
        System.out.printf("    %-30s%s%n", "Total estimated assets:",
                formatMoney(snapshot.getTotalAssetsEstimatedValue()));
        System.out.printf("    %-30s%s%n", "Total participations (market):",
                formatMoney(snapshot.getTotalParticipationsMarketValue()));
    }

    // ── Sections (with source provenance) ────────────────────────────────

    private void printPositions(List<ProfessionalPositionItem> items,
                                IdentityHashMap<Object, DeclarationOfInterests> provenance) {
        System.out.println();
        System.out.println("  [1] PROFESSIONAL POSITIONS  (" + items.size() + ")");
        System.out.println(SUB_DIVIDER);
        if (items.isEmpty()) {
            System.out.println("    (none active on this date)");
            return;
        }
        int idx = 1;
        for (ProfessionalPositionItem p : items) {
            String end = p.getEndDate() == null ? "ongoing" : p.getEndDate().toString();
            System.out.printf("    %d. [%s] %s%n",
                    idx, p.getPositionType(), p.getInstitution().getName());
            System.out.printf("       Period   : %s -> %s%n", p.getStartDate(), end);
            System.out.printf("       Functions: %s%n", joinFunctions(p.getFunctions()));
            System.out.printf("       Payment  : %s%n", p.getPayment());
            System.out.printf("       Source   : %s%n", describeSource(provenance.get(p)));
            idx++;
        }
    }

    private void printIncomes(List<IncomeItem> items,
                              IdentityHashMap<Object, DeclarationOfInterests> provenance) {
        System.out.println();
        System.out.println("  [2] INCOMES  (" + items.size() + ")");
        System.out.println(SUB_DIVIDER);
        if (items.isEmpty()) {
            System.out.println("    (none active on this date)");
            return;
        }
        int idx = 1;
        for (IncomeItem i : items) {
            String end = i.getEndDate() == null ? "ongoing" : i.getEndDate().toString();
            String inst = i.getInstitution() == null ? "(not granted by an institution)"
                    : i.getInstitution().getName();
            System.out.printf("    %d. %s  -  %s%n", idx, i.getSource(), i.getDescription());
            System.out.printf("       Amount     : %s%n", i.getAmount());
            System.out.printf("       Period     : %s -> %s%n", i.getStartDate(), end);
            System.out.printf("       Institution: %s%n", inst);
            System.out.printf("       Source     : %s%n", describeSource(provenance.get(i)));
            idx++;
        }
    }

    private void printAssets(List<AssetItem> items,
                             IdentityHashMap<Object, DeclarationOfInterests> provenance) {
        System.out.println();
        System.out.println("  [3] ASSETS  (" + items.size() + ")");
        System.out.println(SUB_DIVIDER);
        if (items.isEmpty()) {
            System.out.println("    (none acquired on or before this date)");
            return;
        }
        int idx = 1;
        for (AssetItem a : items) {
            System.out.printf("    %d. %s%n", idx, summariseAsset(a));
            System.out.printf("       Acquired : %s%n", a.getAcquisitionDate());
            System.out.printf("       Estimated: %s%n", a.getEstimatedValue());
            System.out.printf("       Source   : %s%n", describeSource(provenance.get(a)));
            idx++;
        }
    }

    private void printParticipations(List<BusinessParticipationItem> items,
                                     IdentityHashMap<Object, DeclarationOfInterests> provenance) {
        System.out.println();
        System.out.println("  [4] BUSINESS PARTICIPATIONS  (" + items.size() + ")");
        System.out.println(SUB_DIVIDER);
        if (items.isEmpty()) {
            System.out.println("    (none declared in source declarations)");
            return;
        }
        int idx = 1;
        for (BusinessParticipationItem bp : items) {
            String stake = bp.getPercentageStake() == null
                    ? "-" : (bp.getPercentageStake() + " %");
            System.out.printf("    %d. %s  -  %s%n",
                    idx, bp.getInstitution().getName(), bp.getParticipationType());
            System.out.printf("       Stake          : %s%n", stake);
            System.out.printf("       Acquisition    : %s%n", bp.getAcquisitionCost());
            System.out.printf("       Market value   : %s%n", bp.getMarketValue());
            System.out.printf("       Source         : %s%n", describeSource(provenance.get(bp)));
            idx++;
        }
    }

    // ── Validation comments ──────────────────────────────────────────────

    private void printValidationComments(List<DeclarationOfInterests> timeline) {
        System.out.println();
        System.out.println("  [5] VALIDATION COMMENTS (from US08)");
        System.out.println(SUB_DIVIDER);
        boolean any = false;
        for (DeclarationOfInterests d : timeline) {
            if (d.getComments().isEmpty()) continue;
            any = true;
            System.out.printf("    Declaration %s [%s]%n",
                    d.getSubmissionDate(), d.getStatus());
            for (DeclarationComment c : d.getComments()) {
                String author = c.getAuthor() == null ? "-" : c.getAuthor().getName();
                String target = describeCommentTarget(c);
                System.out.printf("      - [%s] %s -> %s%n",
                        c.getCreatedAt(), author, target);
                System.out.printf("        \"%s\"%n", c.getText());
            }
        }
        if (!any) {
            System.out.println("    (no comments)");
        }
    }

    private String describeCommentTarget(DeclarationComment c) {
        if (c.getTargetSection() != null) {
            return "Section [" + sectionLabel(c.getTargetSection().getClass()) + "]";
        }
        if (c.getTargetItem() != null) {
            return "Item [" + itemLabel(c.getTargetItem().getClass()) + "]";
        }
        return "-";
    }

    private String sectionLabel(Class<?> sectionClass) {
        if (sectionClass == ProfessionalPositionSection.class) return "Professional Positions";
        if (sectionClass == IncomeSection.class) return "Income";
        if (sectionClass == AssetSection.class) return "Assets";
        if (sectionClass == BusinessParticipationSection.class) return "Business Participations";
        return sectionClass.getSimpleName();
    }

    private String itemLabel(Class<?> itemClass) {
        if (itemClass == ProfessionalPositionItem.class) return "Professional Position";
        if (itemClass == IncomeItem.class) return "Income";
        if (itemClass == RealEstate.class) return "Real Estate";
        if (itemClass == Vehicle.class) return "Vehicle";
        if (itemClass == BusinessParticipationItem.class) return "Business Participation";
        return itemClass.getSimpleName();
    }

    // ── Provenance map ───────────────────────────────────────────────────

    private IdentityHashMap<Object, DeclarationOfInterests> buildProvenance(
            List<DeclarationOfInterests> timeline) {
        IdentityHashMap<Object, DeclarationOfInterests> map = new IdentityHashMap<>();
        for (DeclarationOfInterests d : timeline) {
            for (Item item : d.getProfessionalPositionSection().getItems()) map.putIfAbsent(item, d);
            for (Item item : d.getIncomeSection().getItems())               map.putIfAbsent(item, d);
            for (Item item : d.getAssetSection().getItems())                map.putIfAbsent(item, d);
            for (Item item : d.getBusinessParticipationSection().getItems()) map.putIfAbsent(item, d);
        }
        return map;
    }

    private String describeSource(DeclarationOfInterests source) {
        if (source == null) return "(unknown)";
        String suffix = source.getCorrectsDeclaration() == null
                ? "" : "  (BR04 correction)";
        return source.getDeclarationType() + " submitted on "
                + source.getSubmissionDate() + suffix;
    }

    // ── Formatters ───────────────────────────────────────────────────────

    private String summariseAsset(AssetItem asset) {
        if (asset instanceof RealEstate) {
            RealEstate re = (RealEstate) asset;
            String parish = re.getParish() == null ? "" : "/" + re.getParish().getName();
            return "Real Estate [" + re.getAssetType() + "] " + re.getDescription()
                    + " - " + re.getMunicipality().getName() + parish
                    + " (" + re.getAddress() + ")";
        }
        if (asset instanceof Vehicle) {
            Vehicle v = (Vehicle) asset;
            return "Vehicle [" + v.getVehicleType() + "] " + v.getDescription()
                    + " (" + v.getLicensePlate() + ")";
        }
        return asset.toString();
    }

    private String joinFunctions(List<Function> functions) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < functions.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(functions.get(i).getName());
        }
        return sb.toString();
    }

    private String formatMoney(double amount) {
        return String.format(Locale.ROOT, "%,.2f EUR", amount);
    }
}
