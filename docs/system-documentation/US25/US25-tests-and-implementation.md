# US25 — Integration: Export Holdings Dataset to CSV

_As a Product Owner, I want to draw information from Declarations of Interest and export it to a CSV file according to the holdings dataset structure (Table 3 of the Crystal Clear v2.2 PDF, §3.2.1)._

## 4. Tests

- `src/test/java/pt/ipp/isep/dei/ExportHoldingsDatasetServiceTest.java` — 10 unit tests on the CSV builder.
- `src/test/java/pt/ipp/isep/dei/ExportDatasetControllerTest.java` — 4 integration tests writing to a `@TempDir`. (Shared with US24.)

### 4.1 Acceptance criteria coverage

| AC | Description | Tests |
|---|---|---|
| **AC1** | Output follows Table 3 structure (5 columns, exact header) | `buildCsv_headerLineMatchesTable3`, `buildCsv_shareRowMapping_matchesTable3`, `buildCsv_quotaRow_carriesPercentage` |
| **AC2** | Only VALIDATED declarations are considered | `buildCsv_AC2_skipsNonValidated`, `buildCsv_emptyList_returnsHeaderOnly` |

### 4.2 Sample test

```java
@Test
void buildCsv_shareRowMapping_matchesTable3() {
    DeclarationOfInterests d = validated(DeclarationType.INITIAL, "2024-03-15");
    d.getBusinessParticipationSection().addItem(new BusinessParticipationItem(
            acmeWithNif, ParticipationType.SHARE, null,
            new Money(1000, "EUR"), new Money(15000, "EUR")));

    String[] cols = service.buildCsv(Collections.singletonList(d)).split("\n")[1].split(",", -1);
    assertEquals(5, cols.length);
    assertEquals("123456789", cols[0]);
    assertEquals("500111222", cols[1]);
    assertEquals("15000.00", cols[2]);
    assertEquals("", cols[3]); // BR11: SHARE has no percentage stake
    assertEquals("2024-03-15", cols[4]);
}
```

## 5. Construction (Implementation)

### 5.1 New files

| File | Role |
|------|------|
| `service/ExportHoldingsDatasetService.java` | Pure CSV builder + I/O wrapper |
| `src/test/java/.../ExportHoldingsDatasetServiceTest.java` | 10 unit tests on the builder |

### 5.2 Modified files

| File | Change |
|------|--------|
| `domain/institution/Institution.java` | Adds the `taxRegistrationNumber` field (called `NIF` in the PDF). It is optional (nullable) — non-companies typically have none |
| `Bootstrap.java` | Seeds the demo `Câmara Municipal do Porto` with NIF `500111222` so the holdings export has data the moment a Political Agent declares a participation in it |
| `ui/console/menu/AdminUI.java` | New menu item `US25: Export Holdings Dataset (CSV)` (shared infrastructure with US24) |
| `controller/ExportDatasetController.java` | Adds `exportHoldingsDataset(Path)` returning the number of rows written |

### 5.3 Column mapping

| Column | Source |
|---|---|
| `agent_id` | `PoliticalAgent.nationalIdNumber` |
| `company_NIF` | `BusinessParticipationItem.institution.taxRegistrationNumber` (blank if the company was registered without a NIF) |
| `total_value_in_stocks` | `BusinessParticipationItem.marketValue` (EUR amount) |
| `company_percentage` | `BusinessParticipationItem.percentageStake` — blank for non-QUOTA participations (BR11) |
| `declaration_date` | parent `DeclarationOfInterests.submissionDate` |

The output produces one row per `BusinessParticipationItem` found in a VALIDATED declaration. If an agent declares the same company twice (once per declaration), two rows are produced, each with the corresponding `declaration_date`. This preserves the temporal information required by Sprint 2 analyses (US17, US18).

## 6. Integration and Demo

### 6.1 How to demo

1. Build and run: `mvn -DskipTests package && java -jar target/project-template-1.0-SNAPSHOT-jar-with-dependencies.jar`.
2. Login `admin@this.app` / `ADM123it`.
3. From the **Administrator menu**, pick `US25: Export Holdings Dataset (CSV)`.
4. Accept the default path (`data/holdings-dataset.csv`) or type a custom one.

The seed only ships with a single empty-section validated declaration, so the export reports `0 rows` on first run. Submit a declaration with a Business Participation (US06) and validate it (US08) to populate the dataset.

## 7. Observations

- The Crystal Clear domain model lists `taxRegistrationNumber` on Institution; the codebase had not yet implemented it because Sprint 1 did not need it. US25 is the first feature that requires it, so the field is added now with a nullable setter (defensive against existing code that uses the 2-arg constructor).
- The PDF Table 3 phrasing "one row per agent/company" could be read two ways: one row per pair across all declarations, or one row per pair per declaration. The implementation follows the latter so that the temporal column `declaration_date` is preserved. This decision is documented above and explicit in `buildCsv_multipleDeclarations_producesRowsForEach`.
- I/O paths are not unit-tested; the `@TempDir`-backed integration test in `ExportDatasetControllerTest` is enough to verify the write happens correctly.
