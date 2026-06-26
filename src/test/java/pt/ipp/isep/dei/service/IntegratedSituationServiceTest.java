package pt.ipp.isep.dei.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ipp.isep.dei.domain.declaration.DeclarationOfInterests;
import pt.ipp.isep.dei.domain.declaration.item.BusinessParticipationItem;
import pt.ipp.isep.dei.domain.declaration.item.IncomeItem;
import pt.ipp.isep.dei.domain.declaration.item.ProfessionalPositionItem;
import pt.ipp.isep.dei.domain.declaration.item.RealEstate;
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
import pt.ipp.isep.dei.dto.IntegratedSituationDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link IntegratedSituationService} (US09).
 * Exercises BR04 correction logic, AC2 (only VALIDATED declarations are
 * considered), BR05/BR09 (null end-date as still-active) and the reference
 * date filter applied at the snapshot boundary.
 */
public class IntegratedSituationServiceTest {

    private IntegratedSituationService service;
    private PoliticalAgent agent;
    private Mandate mandate;
    private EthicsCommitteeMember validator;
    private Institution assembleia;
    private Institution acmeSA;
    private Function deputado;

    @BeforeEach
    void setUp() {
        service = new IntegratedSituationService();
        agent = new PoliticalAgent("Joao Silva", "joao@gov.pt", "SECret123", "123456789");
        Institution parlamento = new Institution("Assembleia da República", InstitutionType.PARLIAMENT);
        mandate = new Mandate(LocalDate.of(2024, 1, 1), PoliticalRole.DEPUTY, parlamento, "XV Legislatura");
        agent.addMandate(mandate);
        validator = new EthicsCommitteeMember("Ana Lima", "ana@etica.pt", "ANA123eti");
        assembleia = new Institution("Assembleia", InstitutionType.FOUNDATION);
        acmeSA = new Institution("Acme SA", InstitutionType.COMPANY);
        deputado = new Function("Deputado");
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private DeclarationOfInterests newValidatedDeclaration(DeclarationType type,
                                                           String submissionDate) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(2024);
        d.setSubmissionDate(submissionDate);
        d.submit(agent, mandate);
        d.validateBy(validator);
        return d;
    }

    private DeclarationOfInterests newSubmittedDeclaration(DeclarationType type,
                                                           String submissionDate) {
        DeclarationOfInterests d = new DeclarationOfInterests();
        d.setDeclarationType(type);
        d.setReferenceYear(2024);
        d.setSubmissionDate(submissionDate);
        d.submit(agent, mandate);
        return d;
    }

    private ProfessionalPositionItem positionFromTo(LocalDate start, LocalDate end) {
        List<Function> functions = new ArrayList<>();
        functions.add(deputado);
        return new ProfessionalPositionItem(
                PositionType.PUBLIC, assembleia, functions,
                start, end, new Money(48000, "EUR"));
    }

    private IncomeItem incomeFromTo(double amount, LocalDate start, LocalDate end) {
        return new IncomeItem(new Money(amount, "EUR"), "Salary",
                IncomeSource.OTHER, assembleia, start, end);
    }

    private RealEstate realEstateAcquiredOn(LocalDate acquisition, double value) {
        return new RealEstate("Apartamento", AssetType.URBAN, "Rua X",
                new Municipality("Porto"), new Parish("Paranhos", new Municipality("Porto")),
                new Money(value, "EUR"), acquisition);
    }

    private BusinessParticipationItem participation(double market) {
        return new BusinessParticipationItem(
                acmeSA, ParticipationType.SHARE, null,
                new Money(1000, "EUR"), new Money(market, "EUR"));
    }

    // ── Validation / argument tests ───────────────────────────────────

    // Test 1 — null agent is rejected (defensive contract).
    @Test
    void generateSnapshot_nullAgent_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.generateSnapshot(null, new ArrayList<>(), LocalDate.now()));
    }

    // Test 2 — null reference date is rejected (defensive contract).
    @Test
    void generateSnapshot_nullReferenceDate_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> service.generateSnapshot(agent, new ArrayList<>(), null));
    }

    // Test 3 — null declarations list yields an empty snapshot
    //          (callers must not be forced to pre-allocate empty lists).
    @Test
    void generateSnapshot_nullDeclarationsList_returnsEmptySnapshot() {
        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, null, LocalDate.of(2024, 6, 1));
        assertTrue(dto.isEmpty());
        assertEquals(0, dto.getSourceDeclarationCount());
    }

    // ── AC2 — only VALIDATED declarations are considered ────────────────

    // Test 4 — declarations only SUBMITTED (not validated) must not appear
    //          in the snapshot (AC2).
    @Test
    void onlyValidatedDeclarations_areConsidered_AC2() {
        DeclarationOfInterests notValidated = newSubmittedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        notValidated.getProfessionalPositionSection().addItem(
                positionFromTo(LocalDate.of(2024, 1, 1), null));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent,
                Collections.singletonList(notValidated),
                LocalDate.of(2024, 6, 1));

        assertTrue(dto.getActivePositions().isEmpty());
        assertEquals(0, dto.getSourceDeclarationCount());
    }

    // ── Reference date boundary ──────────────────────────────────────────

    // Test 5 — declarations submitted after the reference date are excluded.
    @Test
    void declarationsSubmittedAfterReferenceDate_areExcluded() {
        DeclarationOfInterests futureDecl = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-09-01");
        futureDecl.getIncomeSection().addItem(
                incomeFromTo(3000, LocalDate.of(2024, 1, 1), null));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent,
                Collections.singletonList(futureDecl),
                LocalDate.of(2024, 6, 1));

        assertTrue(dto.isEmpty());
        assertEquals(0, dto.getSourceDeclarationCount());
    }

    // Test 6 — a declaration submitted exactly on the reference date is included
    //          (boundary inclusive on both ends).
    @Test
    void declarationSubmittedOnReferenceDate_isIncluded() {
        DeclarationOfInterests d = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-06-01");
        d.getIncomeSection().addItem(
                incomeFromTo(2500, LocalDate.of(2024, 1, 1), null));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent,
                Collections.singletonList(d),
                LocalDate.of(2024, 6, 1));

        assertEquals(1, dto.getActiveIncomes().size());
        assertEquals(1, dto.getSourceDeclarationCount());
    }

    // ── BR05 / BR09 — null end date means item is still active ───────────

    // Test 7 — a position with end-date null is active on the reference date
    //          if its start date is on or before that date.
    @Test
    void positionWithNullEndDate_isActive_BR05() {
        DeclarationOfInterests d = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        ProfessionalPositionItem p = positionFromTo(LocalDate.of(2024, 1, 1), null);
        d.getProfessionalPositionSection().addItem(p);

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Collections.singletonList(d), LocalDate.of(2024, 6, 1));

        assertEquals(1, dto.getActivePositions().size());
        assertSame(p, dto.getActivePositions().get(0));
    }

    // Test 8 — an income with an end date before the reference date is dropped.
    @Test
    void incomeEndedBeforeReferenceDate_isExcluded_BR09() {
        DeclarationOfInterests d = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        d.getIncomeSection().addItem(
                incomeFromTo(2500, LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31)));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Collections.singletonList(d), LocalDate.of(2024, 6, 1));

        assertTrue(dto.getActiveIncomes().isEmpty());
    }

    // Test 9 — a position that has not yet started on the reference date is dropped.
    @Test
    void positionStartingAfterReferenceDate_isExcluded() {
        DeclarationOfInterests d = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        d.getProfessionalPositionSection().addItem(
                positionFromTo(LocalDate.of(2025, 1, 1), null));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Collections.singletonList(d), LocalDate.of(2024, 6, 1));

        assertTrue(dto.getActivePositions().isEmpty());
    }

    // ── Assets ────────────────────────────────────────────────────────────

    // Test 10 — an asset acquired before the reference date appears in the snapshot.
    @Test
    void assetAcquiredBeforeReferenceDate_isIncluded() {
        DeclarationOfInterests d = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        d.getAssetSection().addItem(
                realEstateAcquiredOn(LocalDate.of(2015, 6, 1), 180000));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Collections.singletonList(d), LocalDate.of(2024, 6, 1));

        assertEquals(1, dto.getActiveAssets().size());
        assertEquals(180000.0, dto.getTotalAssetsEstimatedValue());
    }

    // Test 11 — an asset acquired strictly after the reference date is dropped.
    @Test
    void assetAcquiredAfterReferenceDate_isExcluded() {
        DeclarationOfInterests d = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        d.getAssetSection().addItem(
                realEstateAcquiredOn(LocalDate.of(2024, 8, 1), 50000));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Collections.singletonList(d), LocalDate.of(2024, 6, 1));

        assertTrue(dto.getActiveAssets().isEmpty());
    }

    // ── Business participations ──────────────────────────────────────────

    // Test 12 — business participations have no own dates: they appear if
    //          their parent declaration is eligible.
    @Test
    void businessParticipations_areCarriedFromEligibleDeclarations() {
        DeclarationOfInterests d = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        BusinessParticipationItem bp = participation(15000);
        d.getBusinessParticipationSection().addItem(bp);

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Collections.singletonList(d), LocalDate.of(2024, 6, 1));

        assertEquals(1, dto.getActiveParticipations().size());
        assertEquals(15000.0, dto.getTotalParticipationsMarketValue());
    }

    // ── BR04 — corrections take precedence ───────────────────────────────

    // Test 13 — an EXCEPTIONAL declaration that corrects a previous one
    //          supersedes it: the corrected declaration must be excluded.
    @Test
    void exceptionalDeclaration_supersedesCorrectedOne_BR04() {
        DeclarationOfInterests original = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        original.getIncomeSection().addItem(
                incomeFromTo(3000, LocalDate.of(2024, 1, 1), null));

        // Exceptional correction submitted later, retains the income
        // but with a corrected amount.
        DeclarationOfInterests correction = new DeclarationOfInterests();
        correction.setDeclarationType(DeclarationType.EXCEPTIONAL);
        correction.setReferenceYear(2024);
        correction.setSubmissionDate("2024-04-15");
        correction.setCorrectsDeclaration(original);
        correction.getIncomeSection().addItem(
                incomeFromTo(3500, LocalDate.of(2024, 1, 1), null));
        correction.submit(agent, mandate);
        correction.validateBy(validator);

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Arrays.asList(original, correction), LocalDate.of(2024, 6, 1));

        // Only the correction's income must remain.
        assertEquals(1, dto.getActiveIncomes().size());
        assertEquals(3500.0, dto.getTotalIncomeAmount());
        assertEquals(1, dto.getSourceDeclarationCount());
    }

    // Test 14 — when several declarations co-exist and only some are
    //          corrected, surviving declarations are aggregated.
    @Test
    void aggregatesAcrossSurvivingDeclarations_afterBR04() {
        DeclarationOfInterests initial = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        initial.getProfessionalPositionSection().addItem(
                positionFromTo(LocalDate.of(2024, 1, 1), null));

        DeclarationOfInterests regular = newValidatedDeclaration(
                DeclarationType.REGULAR, "2025-01-10");
        regular.getAssetSection().addItem(
                realEstateAcquiredOn(LocalDate.of(2024, 9, 1), 220000));

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Arrays.asList(initial, regular), LocalDate.of(2025, 2, 1));

        assertEquals(1, dto.getActivePositions().size());
        assertEquals(1, dto.getActiveAssets().size());
        assertEquals(2, dto.getSourceDeclarationCount());
    }

    // ── Empty input ───────────────────────────────────────────────────────

    // Test 15 — an empty declaration list yields an empty snapshot.
    @Test
    void emptyInput_yieldsEmptySnapshot() {
        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, new ArrayList<>(), LocalDate.of(2024, 6, 1));
        assertTrue(dto.isEmpty());
        assertEquals(agent.getName(), dto.getAgentName());
        assertEquals(agent.getNationalIdNumber(), dto.getAgentNationalIdNumber());
        assertEquals(LocalDate.of(2024, 6, 1), dto.getReferenceDate());
    }

    // ── DTO defensiveness ────────────────────────────────────────────────

    // Test 16 — the returned lists are unmodifiable.
    @Test
    void dtoLists_areUnmodifiable() {
        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, new ArrayList<>(), LocalDate.of(2024, 6, 1));
        ProfessionalPositionItem p = positionFromTo(LocalDate.of(2024, 1, 1), null);
        assertThrows(UnsupportedOperationException.class,
                () -> dto.getActivePositions().add(p));
    }

    // Test 17 — same item appearing in two declarations is deduplicated.
    @Test
    void sameItemAcrossDeclarations_isDeduplicated() {
        ProfessionalPositionItem sharedPosition =
                positionFromTo(LocalDate.of(2024, 1, 1), null);
        DeclarationOfInterests d1 = newValidatedDeclaration(
                DeclarationType.INITIAL, "2024-02-01");
        d1.getProfessionalPositionSection().addItem(sharedPosition);
        DeclarationOfInterests d2 = newValidatedDeclaration(
                DeclarationType.REGULAR, "2025-01-10");
        d2.getProfessionalPositionSection().addItem(sharedPosition);

        IntegratedSituationDTO dto = service.generateSnapshot(
                agent, Arrays.asList(d1, d2), LocalDate.of(2025, 2, 1));

        assertEquals(1, dto.getActivePositions().size());
    }
}
