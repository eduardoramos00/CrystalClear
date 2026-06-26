package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.repository.DeclarationOfInterestsRepository;

import java.time.LocalDate;
import java.util.*;

/**
 * Service responsible for calculating and generating the income evolution report
 * of a Political Agent over a specific period of time.
 * This service handles data filtering, aggregation by income source, and
 * the computation of absolute and relative variations between consecutive declarations.
 */
public class IncomeEvolutionService {

    private final DeclarationOfInterestsRepository declarationRepo;

    /**
     * Constructs a new IncomeEvolutionService.
     *
     * @param declarationRepo The repository containing the declarations of interests.
     */
    public IncomeEvolutionService(DeclarationOfInterestsRepository declarationRepo) {
        this.declarationRepo = declarationRepo;
    }

    /**
     * Generates a detailed text report of a Political Agent's income evolution.
     * The report includes a breakdown by income source and calculates the absolute
     * and relative variations between consecutive validated declarations within the given period.
     *
     * @param agent     The Political Agent whose income is being analyzed.
     * @param startDate The start date of the analysis period.
     * @param endDate   The end date of the analysis period.
     * @return A list of formatted strings representing the lines of the evolution report.
     */
    public List<String> generateEvolutionReport(PoliticalAgent agent, LocalDate startDate, LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }

        List<String> report = new ArrayList<>();
        List<DeclarationOfInterests> validDecls = findValidatedInPeriod(agent, startDate, endDate);

        // AC6: If no validated declarations exist
        if (validDecls.isEmpty()) {
            report.add("There are no VALIDATED declarations in this period for this agent.");
            return report;
        }

        // AC5: If there are fewer than 2 validated declarations
        if (validDecls.size() < 2) {
            report.add("WARNING - There is only 1 validated declaration in this period.");
            report.add("Unable to calculate evolution/variation between consecutive declarations.\n");
        }

        double previousTotal = 0.0;

        // 3. Process each declaration and build the report (AC3 and AC4)
        for (int i = 0; i < validDecls.size(); i++) {
            DeclarationOfInterests decl = validDecls.get(i);
            report.add(String.format("========================================"));
            report.add(String.format(" Declaration from %s (Ref. Year: %d)", decl.getSubmissionDate(), decl.getReferenceYear()));
            report.add(String.format("========================================"));

            double currentTotal = 0.0;
            Map<String, Double> breakdown = new HashMap<>(); // To group by Source Type

            if (decl.getIncomeSection() != null) {
                for (IncomeItem item : decl.getIncomeSection().getItems()) {
                    double amt = item.getAmount().getAmount();
                    currentTotal += amt;

                    // AC3: Group by income source
                    String source = item.getSource().toString();
                    breakdown.put(source, breakdown.getOrDefault(source, 0.0) + amt);
                }
            }

            // Add Breakdown (AC3) to the report
            report.add(String.format("Total Income: %,.2f EUR", currentTotal));
            report.add("Breakdown by Source:");
            if (breakdown.isEmpty()) {
                report.add("  -> No income declared.");
            } else {
                for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
                    report.add(String.format("  -> %s: %,.2f EUR", entry.getKey(), entry.getValue()));
                }
            }

            // Calculate Variations (AC4) if it's not the first declaration
            if (i > 0) {
                double absoluteVar = currentTotal - previousTotal;
                double relativeVar = (previousTotal == 0) ? 0.0 : (absoluteVar / previousTotal) * 100.0;

                report.add("\nEvolution Compared to Previous Declaration:");
                report.add(String.format("  -> Absolute Variation: %+,.2f EUR", absoluteVar));
                if (previousTotal != 0) {
                    report.add(String.format("  -> Relative Variation: %+.2f%%", relativeVar));
                } else {
                    report.add("  -> Relative Variation: N/A (Previous value was 0)");
                }
            }

            report.add(""); // Blank line for visual separation
            previousTotal = currentTotal; // Store current total to compare in the next iteration
        }

        return report;
    }

    /**
     * Computes the income evolution as structured data points, one per validated
     * declaration in the period (chronological order). Same filtering rules as
     * {@link #generateEvolutionReport} (AC2/AC7) but suited for graphical UIs.
     *
     * @param agent     The Political Agent whose income is being analyzed.
     * @param startDate The start date of the analysis period.
     * @param endDate   The end date of the analysis period.
     * @return one {@link EvolutionPoint} per validated declaration in the period
     */
    public List<EvolutionPoint> computeEvolution(PoliticalAgent agent, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }

        List<EvolutionPoint> points = new ArrayList<>();
        Double previousTotal = null;

        for (DeclarationOfInterests decl : findValidatedInPeriod(agent, startDate, endDate)) {
            double currentTotal = 0.0;
            Map<String, Double> breakdown = new TreeMap<>();

            if (decl.getIncomeSection() != null) {
                for (IncomeItem item : decl.getIncomeSection().getItems()) {
                    double amt = item.getAmount().getAmount();
                    currentTotal += amt;
                    breakdown.merge(item.getSource().toString(), amt, Double::sum);
                }
            }

            Double absoluteVar = previousTotal == null ? null : currentTotal - previousTotal;
            Double relativeVar = (previousTotal == null || previousTotal == 0)
                    ? null : (currentTotal - previousTotal) / previousTotal * 100.0;

            points.add(new EvolutionPoint(decl.getSubmissionDate(), decl.getReferenceYear(),
                    currentTotal, breakdown, absoluteVar, relativeVar));
            previousTotal = currentTotal;
        }

        return points;
    }

    /**
     * Filters the agent's VALIDATED declarations submitted within the period (AC2/AC7),
     * sorted chronologically (oldest to newest).
     */
    private List<DeclarationOfInterests> findValidatedInPeriod(PoliticalAgent agent,
                                                               LocalDate startDate, LocalDate endDate) {
        List<DeclarationOfInterests> validDecls = new ArrayList<>();
        for (DeclarationOfInterests decl : declarationRepo.findAll()) {
            if (decl.getSubmittedBy().equals(agent) && decl.getStatus() == DeclarationStatus.VALIDATED) {
                LocalDate subDate = decl.getSubmissionDate();
                if (subDate != null && !subDate.isBefore(startDate) && !subDate.isAfter(endDate)) {
                    validDecls.add(decl);
                }
            }
        }
        validDecls.sort(Comparator.comparing(DeclarationOfInterests::getSubmissionDate));
        return validDecls;
    }

    /**
     * One point of the income evolution: a validated declaration with its total
     * income, breakdown by source and variation against the previous declaration.
     */
    public static class EvolutionPoint {
        private final LocalDate submissionDate;
        private final int referenceYear;
        private final double total;
        private final Map<String, Double> breakdown;
        private final Double absoluteVariation; // null for the first declaration
        private final Double relativeVariation; // null for the first declaration or when previous total was 0

        EvolutionPoint(LocalDate submissionDate, int referenceYear, double total,
                       Map<String, Double> breakdown, Double absoluteVariation, Double relativeVariation) {
            this.submissionDate = submissionDate;
            this.referenceYear = referenceYear;
            this.total = total;
            this.breakdown = breakdown;
            this.absoluteVariation = absoluteVariation;
            this.relativeVariation = relativeVariation;
        }

        /** @return the declaration's submission date */
        public LocalDate getSubmissionDate() { return submissionDate; }

        /** @return the declaration's reference year */
        public int getReferenceYear() { return referenceYear; }

        /** @return total declared income */
        public double getTotal() { return total; }

        /** @return income grouped by source (alphabetical order) */
        public Map<String, Double> getBreakdown() { return breakdown; }

        /** @return variation vs. previous declaration, or null for the first one */
        public Double getAbsoluteVariation() { return absoluteVariation; }

        /** @return relative variation (%), or null when not computable */
        public Double getRelativeVariation() { return relativeVariation; }
    }
}