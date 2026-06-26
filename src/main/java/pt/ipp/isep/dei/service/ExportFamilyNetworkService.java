package pt.ipp.isep.dei.service;

import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.FamilyMember;
import pt.ipp.isep.dei.domain.enums.DeclarationStatus;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * US37 — Export family entity and relationship data to CSV.
 *
 * <p>Reads all VALIDATED declarations, extracts person entities (political agents
 * and their declared family members) and declared {@link RelationshipRecord}s, then
 * delegates inference (BR28 / AC1) to {@link FamilyRelationshipInferenceService}
 * before writing two CSV files.</p>
 *
 * <p>Entities CSV format (US19): {@code id,type,startDate,endDate,name,birthDate,nationality}</p>
 * <p>Relationships CSV format (US20): {@code id,type,startDate,endDate,entity1,entity2,weight}</p>
 */
public class ExportFamilyNetworkService {

    public static final String ENTITIES_HEADER =
            "id,type,startDate,endDate,name,birthDate,nationality";
    public static final String RELATIONSHIPS_HEADER =
            "id,type,startDate,endDate,entity1,entity2,weight";

    private final FamilyRelationshipInferenceService inferenceService;

    public ExportFamilyNetworkService() {
        this.inferenceService = new FamilyRelationshipInferenceService();
    }

    /**
     * Processes all VALIDATED declarations, builds entities and relationships
     * (with inference), and writes both CSV files.
     *
     * @param entitiesPath      target path for the entities CSV
     * @param relationshipsPath target path for the relationships CSV
     * @param declarations      all declarations in the system (any status)
     * @return int[]{entityRows, relationshipRows}
     * @throws IOException if any I/O error occurs
     */
    public int[] export(Path entitiesPath, Path relationshipsPath,
                        List<DeclarationOfInterests> declarations) throws IOException {
        if (entitiesPath == null || relationshipsPath == null)
            throw new IllegalArgumentException("Output paths cannot be null.");
        if (declarations == null)
            throw new IllegalArgumentException("Declarations list cannot be null.");

        // ── 1. Collect validated declarations ───────────────────────────────
        List<DeclarationOfInterests> validated = new ArrayList<>();
        for (DeclarationOfInterests d : declarations) {
            if (d != null && d.getStatus() == DeclarationStatus.VALIDATED)
                validated.add(d);
        }

        // ── 2. Collect unique agent entities (id → agent) ───────────────────
        Map<String, PoliticalAgent> agentById = new LinkedHashMap<>();
        for (DeclarationOfInterests d : validated) {
            PoliticalAgent pa = d.getSubmittedBy();
            if (pa != null && pa.getNationalIdNumber() != null)
                agentById.putIfAbsent(pa.getNationalIdNumber(), pa);
        }

        // ── 3. Collect family member entities (id → FamilyMember) ───────────
        // Key: "<agentId>-FM-<name-normalised>"
        Map<String, FamilyMember> memberById = new LinkedHashMap<>();
        Map<String, String> memberAgentId    = new LinkedHashMap<>(); // memberKey → agentId
        for (DeclarationOfInterests d : validated) {
            PoliticalAgent pa = d.getSubmittedBy();
            if (pa == null || pa.getNationalIdNumber() == null) continue;
            String agentId = pa.getNationalIdNumber();
            if (d.getHouseholdSection() == null) continue;
            for (FamilyMember fm : d.getHouseholdSection().getItems()) {
                String key = agentId + "-FM-" + normalise(fm.getName());
                memberById.putIfAbsent(key, fm);
                memberAgentId.putIfAbsent(key, agentId);
            }
        }

        // ── 4. Build declared relationship records ───────────────────────────
        List<RelationshipRecord> declared = new ArrayList<>();
        for (Map.Entry<String, FamilyMember> entry : memberById.entrySet()) {
            String memberId = entry.getKey();
            FamilyMember fm = entry.getValue();
            String agentId  = memberAgentId.get(memberId);
            if (fm.getFamilyRelationshipType() == null) continue;
            // agent has family member with given type (agent is the "owner" of the relationship)
            declared.add(new RelationshipRecord(agentId, memberId,
                    fm.getFamilyRelationshipType()));
        }

        // ── 5. Infer relationships (BR28 / AC1) ──────────────────────────────
        List<RelationshipRecord> allRelationships = inferenceService.infer(declared);

        // ── 6. Build CSV content ─────────────────────────────────────────────
        String entitiesCsv    = buildEntitiesCsv(agentById, memberById);
        String relationshipsCsv = buildRelationshipsCsv(allRelationships);

        // ── 7. Write files ───────────────────────────────────────────────────
        writeFile(entitiesPath, entitiesCsv);
        writeFile(relationshipsPath, relationshipsCsv);

        int entityRows       = agentById.size() + memberById.size();
        int relationshipRows = allRelationships.size();
        return new int[]{entityRows, relationshipRows};
    }

    // ── CSV builders ──────────────────────────────────────────────────────────

    private String buildEntitiesCsv(Map<String, PoliticalAgent> agents,
                                    Map<String, FamilyMember> members) {
        StringBuilder sb = new StringBuilder();
        sb.append(ENTITIES_HEADER).append('\n');

        for (Map.Entry<String, PoliticalAgent> e : agents.entrySet()) {
            PoliticalAgent pa = e.getValue();
            sb.append(String.join(",",
                            csv(e.getKey()),
                            "politician",
                            "", "",
                            csv(pa.getName()),
                            "", ""))
                    .append('\n');
        }

        int idx = 1;
        for (Map.Entry<String, FamilyMember> e : members.entrySet()) {
            FamilyMember fm = e.getValue();
            sb.append(String.join(",",
                            csv(e.getKey()),
                            "family_member",
                            "", "",
                            csv(fm.getName()),
                            fm.getBirthDate() == null ? "" : fm.getBirthDate().toString(),
                            ""))
                    .append('\n');
            idx++;
        }
        return sb.toString();
    }

    private String buildRelationshipsCsv(List<RelationshipRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append(RELATIONSHIPS_HEADER).append('\n');
        int idx = 1;
        for (RelationshipRecord r : records) {
            String id = String.format(Locale.ROOT, "REL-%04d", idx++);
            sb.append(String.join(",",
                            csv(id),
                            "relativeOf",
                            "", "",
                            csv(r.entity1),
                            csv(r.entity2),
                            r.type.name()))
                    .append('\n');
        }
        return sb.toString();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String normalise(String s) {
        if (s == null) return "unknown";
        return s.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
    }

    private static String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private static void writeFile(Path path, String content) throws IOException {
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }
}
