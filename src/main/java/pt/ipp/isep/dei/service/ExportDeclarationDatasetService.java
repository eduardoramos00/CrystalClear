package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.AssetItem;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.declaration.item.Vehicle;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.mandate.Mandate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Builds the Declaration Dataset CSV (US24) according to Table 2 of the
 * PDF (Crystal Clear v2.2 §3.2.1). One row per VALIDATED declaration.
 *
 * <p>Columns: declaration_id, agent_id, role, institution, declaration_type,
 * declaration_date, gross_salary, side_income, assets_in_real_estate,
 * assets_in_vehicles, assets_in_stocks.</p>
 */
public class ExportDeclarationDatasetService {

    /** CSV header — keep aligned with the PDF Table 2 column order. */
    public static final String HEADER =
            "declaration_id,agent_id,role,institution,declaration_type,declaration_date,"
                    + "gross_salary,side_income,assets_in_real_estate,assets_in_vehicles,assets_in_stocks";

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

        Map<String, Integer> counterByAgent = new HashMap<>();
        for (DeclarationOfInterests d : declarations) {
            if (d == null) continue;
            if (d.getStatus() != DeclarationStatus.VALIDATED) continue;
            sb.append(buildRow(d, counterByAgent)).append('\n');
        }
        return sb.toString();
    }

    /**
     * Writes the CSV produced by {@link #buildCsv(List)} to {@code target}
     * using UTF-8. The target's parent directories are created as needed.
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

    private String buildRow(DeclarationOfInterests d, Map<String, Integer> counterByAgent) {
        String agentId = d.getSubmittedBy() == null ? "" : safe(d.getSubmittedBy().getNationalIdNumber());
        int idx = counterByAgent.merge(agentId, 1, Integer::sum);
        String declarationId = "DECL-" + agentId + "-" + d.getReferenceYear() + "-" + d.getDeclarationType() + "-" + idx;
        String role = d.getMandate() == null ? "" : d.getMandate().getPoliticalRole().name();
        String institution = mapInstitution(d.getMandate());
        String type = d.getDeclarationType() == null ? "" : d.getDeclarationType().name();
        String date = d.getSubmissionDate() == null ? "" : d.getSubmissionDate().toString();

        double grossSalary = sumProfessionalPositionPayments(d);
        double sideIncome = sumIncomes(d);
        double realEstate = sumAssets(d, RealEstate.class);
        double vehicles = sumAssets(d, Vehicle.class);
        double stocks = sumStocks(d);

        return String.join(",",
                csv(declarationId),
                csv(agentId),
                csv(role),
                csv(institution),
                csv(type),
                csv(date),
                money(grossSalary),
                money(sideIncome),
                money(realEstate),
                money(vehicles),
                money(stocks));
    }

    private double sumProfessionalPositionPayments(DeclarationOfInterests d) {
        if (d.getProfessionalPositionSection() == null) return 0.0;
        double sum = 0.0;
        for (ProfessionalPositionItem p : d.getProfessionalPositionSection().getItems()) {
            if (p.getPayment() != null) sum += p.getPayment().getAmount();
        }
        return sum;
    }

    private double sumIncomes(DeclarationOfInterests d) {
        if (d.getIncomeSection() == null) return 0.0;
        double sum = 0.0;
        for (IncomeItem i : d.getIncomeSection().getItems()) {
            if (i.getAmount() != null) sum += i.getAmount().getAmount();
        }
        return sum;
    }

    private double sumAssets(DeclarationOfInterests d, Class<? extends AssetItem> kind) {
        if (d.getAssetSection() == null) return 0.0;
        double sum = 0.0;
        for (AssetItem a : d.getAssetSection().getItems()) {
            if (kind.isInstance(a) && a.getEstimatedValue() != null) {
                sum += a.getEstimatedValue().getAmount();
            }
        }
        return sum;
    }

    private double sumStocks(DeclarationOfInterests d) {
        if (d.getBusinessParticipationSection() == null) return 0.0;
        double sum = 0.0;
        for (BusinessParticipationItem bp : d.getBusinessParticipationSection().getItems()) {
            if (bp.getMarketValue() != null) sum += bp.getMarketValue().getAmount();
        }
        return sum;
    }

    /**
     * Maps a {@link Mandate} to the Table 2 "institution" categorical value.
     * The PDF lists Parliament / Government / Courts as examples; our model
     * uses the local Portuguese roles, so the mapping is approximate but
     * deterministic and documented.
     */
    private String mapInstitution(Mandate mandate) {
        if (mandate == null || mandate.getPoliticalRole() == null) return "";
        PoliticalRole role = mandate.getPoliticalRole();
        switch (role) {
            case DEPUTY:
                return "Parliament";
            case MINISTER:
                return "Government";
            case MAYOR:
            case COUNCILLOR:
            case PARISH_COUNCIL_PRESIDENT:
                return "Local Government";
            default:
                return role.name();
        }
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
