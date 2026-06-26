package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
import pt.ipp.isep.dei.domain.declaration.item.Vehicle;
import pt.ipp.isep.dei.domain.enums.AssetType;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.IncomeSource;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.ParticipationType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.enums.PositionType;
import pt.ipp.isep.dei.domain.institution.Function;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.institution.Municipality;
import pt.ipp.isep.dei.domain.institution.Parish;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ExportDeclarationDatasetService} — US24 CSV export.
 */
public class ExportDeclarationDatasetServiceTest {

    private ExportDeclarationDatasetService service;
    private PoliticalAgent agent;
    private Mandate mandate;
    private EthicsCommitteeMember validator;
    private Institution assembleia;
    private Function deputado;

    @BeforeEach
    void setUp() {
        service = new ExportDeclarationDatasetService();
        agent = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XV");
        agent.addMandate(mandate);
        validator = new EthicsCommitteeMember("Ana", "a@e.pt", "ANA123eti");
        assembleia = new Institution("Assembleia", InstitutionType.FOUNDATION);
        deputado = new Function("Deputado");
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private DeclarationOfInterests validated(DeclarationType type, int refYear, String date) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(refYear);
        d.setSubmissionDate(date);
        d.submit(agent, mandate);
        d.validateBy(validator);
        return d;
    }

    private DeclarationOfInterests submittedOnly(DeclarationType type, int refYear, String date) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(refYear);
        d.setSubmissionDate(date);
        d.submit(agent, mandate);
        return d;
    }

    private void addPosition(DeclarationOfInterests d, double salary) {
        List<Function> fns = new ArrayList<>();
        fns.add(deputado);
        d.getProfessionalPositionSection().addItem(new ProfessionalPositionItem(
                PositionType.PUBLIC, assembleia, fns,
                LocalDate.of(2024, 1, 1), null, new Money(salary, "EUR")));
    }

    private void addIncome(DeclarationOfInterests d, double amount) {
        d.getIncomeSection().addItem(new IncomeItem(
                new Money(amount, "EUR"), "Side", IncomeSource.OTHER, assembleia,
                LocalDate.of(2024, 1, 1), null));
    }

    private void addRealEstate(DeclarationOfInterests d, double value) {
        d.getAssetSection().addItem(new RealEstate(
                "House", AssetType.URBAN, "Rua X", new Municipality("Porto"),
                new Parish("Paranhos", new Municipality("Porto")), new Money(value, "EUR"),
                LocalDate.of(2015, 1, 1)));
    }

    private void addVehicle(DeclarationOfInterests d, double value) {
        d.getAssetSection().addItem(new Vehicle(
                "Clio", pt.ipp.isep.dei.domain.enums.VehicleType.CAR, "AA-00-BB",
                new Money(value, "EUR"), LocalDate.of(2020, 1, 1)));
    }

    private void addStock(DeclarationOfInterests d, double market) {
        Institution acme = new Institution("Acme", InstitutionType.COMPANY);
        d.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                acme, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(market, "EUR")));
    }

    // ── Header ───────────────────────────────────────────────────────

    // Test 1 — AC1: CSV starts with the exact header defined by Table 2.
    @Test
    void buildCsv_emptyList_returnsHeaderOnly() {
        String csv = service.buildCsv(new ArrayList<>());
        assertEquals(ExportDeclarationDatasetService.HEADER + "\n", csv);
    }

    // Test 2 — null input is rejected defensively.
    @Test
    void buildCsv_nullInput_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.buildCsv(null));
    }

    // ── AC2: only VALIDATED contribute ──────────────────────────────

    // Test 3 — SUBMITTED-but-not-validated declarations are skipped.
    @Test
    void buildCsv_AC2_skipsNonValidated() {
        DeclarationOfInterests submitted = submittedOnly(DeclarationType.INITIAL, 2024, "2024-03-15");
        addPosition(submitted, 48000);
        String csv = service.buildCsv(Collections.singletonList(submitted));
        assertEquals(ExportDeclarationDatasetService.HEADER + "\n", csv);
    }

    // Test 4 — VALIDATED declaration produces one row.
    @Test
    void buildCsv_oneValidatedDeclaration_producesOneRow() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, 2024, "2024-03-15");
        String csv = service.buildCsv(Collections.singletonList(d));
        String[] lines = csv.split("\n");
        assertEquals(2, lines.length);
        assertEquals(ExportDeclarationDatasetService.HEADER, lines[0]);
    }

    // ── Row content ──────────────────────────────────────────────────

    // Test 5 — AC1: row carries every Table 2 column in the right position.
    @Test
    void buildCsv_rowMapping_matchesTable2() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, 2024, "2024-03-15");
        addPosition(d, 48000);
        addIncome(d, 4000);
        addRealEstate(d, 180000);
        addVehicle(d, 12000);
        addStock(d, 15000);

        String csv = service.buildCsv(Collections.singletonList(d));
        String row = csv.split("\n")[1];
        String[] cols = row.split(",");

        assertEquals(11, cols.length);
        assertEquals("DECL-123456789-2024-INITIAL-1", cols[0]);
        assertEquals("123456789", cols[1]);
        assertEquals("DEPUTY", cols[2]);
        assertEquals("Parliament", cols[3]);
        assertEquals("INITIAL", cols[4]);
        assertEquals("2024-03-15", cols[5]);
        assertEquals("48000.00", cols[6]);
        assertEquals("4000.00", cols[7]);
        assertEquals("180000.00", cols[8]);
        assertEquals("12000.00", cols[9]);
        assertEquals("15000.00", cols[10]);
    }

    // Test 6 — Section without items renders 0.00.
    @Test
    void buildCsv_emptySections_renderZero() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, 2024, "2024-03-15");
        String row = service.buildCsv(Collections.singletonList(d)).split("\n")[1];
        String[] cols = row.split(",");
        for (int i = 6; i < 11; i++) {
            assertEquals("0.00", cols[i], "column " + i + " expected to be 0.00");
        }
    }

    // Test 7 — Multiple validated declarations from the same agent get unique
    //          declaration_ids via the per-agent counter.
    @Test
    void buildCsv_multipleDeclarations_uniqueDeclarationIds() {
        DeclarationOfInterests d1 = validated(DeclarationType.INITIAL, 2024, "2024-03-15");
        DeclarationOfInterests d2 = validated(DeclarationType.REGULAR, 2025, "2025-01-10");
        String csv = service.buildCsv(Arrays.asList(d1, d2));
        String[] lines = csv.split("\n");
        assertEquals(3, lines.length);
        assertTrue(lines[1].startsWith("DECL-123456789-2024-INITIAL-1,"));
        assertTrue(lines[2].startsWith("DECL-123456789-2025-REGULAR-2,"));
    }

    // Test 8 — MINISTER role maps to "Government".
    @Test
    void buildCsv_ministerRole_mappedToGovernment() {
        PoliticalAgent minister = new PoliticalAgent("X", "x@g.pt", "SECret123", "999111222");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        Mandate m = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.MINISTER, parlamento, "Min");
        minister.addMandate(m);

        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2024-03-15");
        d.submit(minister, m);
        d.validateBy(validator);

        String row = service.buildCsv(Collections.singletonList(d)).split("\n")[1];
        String[] cols = row.split(",");
        assertEquals("MINISTER", cols[2]);
        assertEquals("Government", cols[3]);
    }

    // Test 9 — REJECTED declarations are skipped (AC2 strict).
    @Test
    void buildCsv_rejectedDeclaration_skipped() {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(DeclarationType.INITIAL);
        d.setReferenceYear(2024);
        d.setSubmissionDate("2024-03-15");
        d.submit(agent, mandate);
        d.addComment(d.getIncomeSection(), null, "Inconsistent income", validator);
        d.rejectBy(validator);

        String csv = service.buildCsv(Collections.singletonList(d));
        assertEquals(ExportDeclarationDatasetService.HEADER + "\n", csv);
    }
}
