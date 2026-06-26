package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Builds the Holdings Dataset CSV (US25) according to Table 3 of the PDF
 * (Crystal Clear v2.2 §3.2.1). One row per {@link BusinessParticipationItem}
 * found in a VALIDATED declaration.
 *
 * <p>Columns: agent_id, company_NIF, total_value_in_stocks, company_percentage,
 * declaration_date.</p>
 */
public class ExportHoldingsDatasetService {

    /** CSV header — keep aligned with the PDF Table 3 column order. */
    public static final String HEADER =
            "agent_id,company_NIF,total_value_in_stocks,company_percentage,declaration_date";

    /**
     * Returns the CSV content for the given declarations, including the header.
     * Only declarations whose status is VALIDATED contribute rows (AC2).
     *
     * @param declarations source declarations (any status)
     * @return CSV text terminated by a final newline
     */
    public String buildCsv(List<DeclarationOfInterests> declarations) {
        if (declarations == null) {
            throw new IllegalArgumentException("Declarations list cannot be null.");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER).append('\n');
        for (DeclarationOfInterests d : declarations) {
            if (d == null) continue;
            if (d.getStatus() != DeclarationStatus.VALIDATED) continue;
            PoliticalAgent agent = d.getSubmittedBy();
            String agentId = agent == null ? "" : safe(agent.getNationalIdNumber());
            String date = d.getSubmissionDate() == null ? "" : d.getSubmissionDate().toString();

            if (d.getBusinessParticipationSection() == null) continue;
            for (BusinessParticipationItem bp : d.getBusinessParticipationSection().getItems()) {
                sb.append(buildRow(agentId, date, bp)).append('\n');
            }
        }
        return sb.toString();
    }

    /**
     * Writes the CSV produced by {@link #buildCsv(List)} to {@code target}.
     *
     * @param target file to write
     * @param declarations source declarations
     * @throws IOException if any I/O error occurs
     */
    public void exportToFile(Path target, List<DeclarationOfInterests> declarations) throws IOException {
        if (target == null) {
            throw new IllegalArgumentException("Target path cannot be null.");
        }
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }
        Files.write(target, buildCsv(declarations).getBytes(StandardCharsets.UTF_8));
    }

    private String buildRow(String agentId, String date, BusinessParticipationItem bp) {
        Institution company = bp.getInstitution();
        String nif = (company == null) ? "" : safe(company.getTaxRegistrationNumber());
        String stocks = money(bp.getMarketValue() == null ? 0.0 : bp.getMarketValue().getAmount());
        String pct = bp.getPercentageStake() == null
                ? "" : String.format(Locale.ROOT, "%.2f", bp.getPercentageStake());

        return String.join(",",
                csv(agentId),
                csv(nif),
                stocks,
                pct,
                csv(date));
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String money(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
