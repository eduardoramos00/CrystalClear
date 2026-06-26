package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.enums.DeclarationType;
import pt.ipp.isep.dei.domain.enums.InstitutionType;
import pt.ipp.isep.dei.domain.enums.ParticipationType;
import pt.ipp.isep.dei.domain.enums.PoliticalRole;
import pt.ipp.isep.dei.domain.institution.Institution;
import pt.ipp.isep.dei.domain.mandate.Mandate;
import pt.ipp.isep.dei.domain.user.EthicsCommitteeMember;
import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.utils.Money;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ExportHoldingsDatasetService} — US25 CSV export.
 */
public class ExportHoldingsDatasetServiceTest {

    private ExportHoldingsDatasetService service;
    private PoliticalAgent agent;
    private Mandate mandate;
    private EthicsCommitteeMember validator;
    private Institution acmeWithNif;
    private Institution techNoNif;

    @BeforeEach
    void setUp() {
        service = new ExportHoldingsDatasetService();
        agent = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XV");
        agent.addMandate(mandate);
        validator = new EthicsCommitteeMember("Ana", "a@e.pt", "ANA123eti");
        acmeWithNif = new Institution("Acme", InstitutionType.COMPANY, "500111222");
        techNoNif = new Institution("TechCorp", InstitutionType.COMPANY);
    }

    private DeclarationOfInterests validated(DeclarationType type, String date) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(2024);
        d.setSubmissionDate(date);
        d.submit(agent, mandate);
        d.validateBy(validator);
        return d;
    }

    // Test 1 — empty list yields the header only.
    @Test
    void buildCsv_emptyList_returnsHeaderOnly() {
        assertEquals(ExportHoldingsDatasetService.HEADER + "\n",
                service.buildCsv(new ArrayList<>()));
    }

    // Test 2 — null input is rejected defensively.
    @Test
    void buildCsv_nullInput_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.buildCsv(null));
    }

    // Test 3 — AC2: only VALIDATED declarations contribute rows.
    @Test
    void buildCsv_AC2_skipsNonValidated() {
        DeclarationOfInterests submitted = new DeclarationOfInterests();
        submitted.setDeclarationType(DeclarationType.INITIAL);
        submitted.setReferenceYear(2024);
        submitted.setSubmissionDate("2024-03-15");
        submitted.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                acmeWithNif, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(15000, "EUR")));
        submitted.submit(agent, mandate);

        assertEquals(ExportHoldingsDatasetService.HEADER + "\n",
                service.buildCsv(Collections.singletonList(submitted)));
    }

    // Test 4 — AC1: SHARE row carries the exact Table 3 columns in order.
    @Test
    void buildCsv_shareRowMapping_matchesTable3() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, "2024-03-15");
        d.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                acmeWithNif, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(15000, "EUR")));

        String csv = service.buildCsv(Collections.singletonList(d));
        String row = csv.split("\n")[1];
        String[] cols = row.split(",", -1);
        assertEquals(5, cols.length);
        assertEquals("123456789", cols[0]);
        assertEquals("500111222", cols[1]);
        assertEquals("15000.00", cols[2]);
        assertEquals("", cols[3]); // SHARE has no percentage stake (BR11)
        assertEquals("2024-03-15", cols[4]);
    }

    // Test 5 — QUOTA row carries the percentage stake.
    @Test
    void buildCsv_quotaRow_carriesPercentage() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, "2024-03-15");
        d.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                acmeWithNif, ParticipationType.QUOTA, 30.0,
                new Money(10000, "EUR"), new Money(25000, "EUR")));

        String row = service.buildCsv(Collections.singletonList(d)).split("\n")[1];
        String[] cols = row.split(",", -1);
        assertEquals("30.00", cols[3]);
    }

    // Test 6 — multiple BPs in a single declaration generate one row per BP.
    @Test
    void buildCsv_multipleBPs_oneRowPerBP() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, "2024-03-15");
        d.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                acmeWithNif, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(15000, "EUR")));
        d.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                techNoNif, ParticipationType.QUOTA, 15.0,
                new Money(5000, "EUR"), new Money(6000, "EUR")));

        String[] lines = service.buildCsv(Collections.singletonList(d)).split("\n");
        assertEquals(3, lines.length);
    }

    // Test 7 — company without NIF leaves the column blank.
    @Test
    void buildCsv_companyWithoutNif_blankColumn() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, "2024-03-15");
        d.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                techNoNif, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(6000, "EUR")));

        String row = service.buildCsv(Collections.singletonList(d)).split("\n")[1];
        String[] cols = row.split(",", -1);
        assertEquals("", cols[1]);
    }

    // Test 8 — declarations without participations contribute no rows.
    @Test
    void buildCsv_declarationWithoutParticipations_noRowsBeyondHeader() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, "2024-03-15");
        assertEquals(ExportHoldingsDatasetService.HEADER + "\n",
                service.buildCsv(Collections.singletonList(d)));
    }

    // Test 9 — header is exactly the one defined by Table 3.
    @Test
    void buildCsv_headerLineMatchesTable3() {
        DeclarationOfInterests d = validated(DeclarationType.INITIAL, "2024-03-15");
        String firstLine = service.buildCsv(Collections.singletonList(d)).split("\n")[0];
        assertEquals("agent_id,company_NIF,total_value_in_stocks,company_percentage,declaration_date",
                firstLine);
    }

    // Test 10 — multiple validated declarations each get their own rows.
    @Test
    void buildCsv_multipleDeclarations_producesRowsForEach() {
        DeclarationOfInterests d1 = validated(DeclarationType.INITIAL, "2024-03-15");
        d1.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                acmeWithNif, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(10000, "EUR")));

        DeclarationOfInterests d2 = validated(DeclarationType.REGULAR, "2025-01-10");
        d2.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
                acmeWithNif, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(11000, "EUR")));

        String[] lines = service.buildCsv(Arrays.asList(d1, d2)).split("\n");
        assertEquals(3, lines.length);
        assertTrue(lines[1].endsWith(",2024-03-15"));
        assertTrue(lines[2].endsWith(",2025-01-10"));
    }
}
