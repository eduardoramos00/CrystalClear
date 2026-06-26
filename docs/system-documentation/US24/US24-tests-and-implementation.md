# US24 — Integration: Export Declaration Dataset to CSV

_As a Product Owner, I want to extract information from the Declarations of Interest and export it to a CSV file, according to the declaration dataset structure (Table 2 of the Crystal Clear v2.2 PDF, §3.2.1)._

## 4. Tests

The implementation is split between a pure CSV builder (testable in isolation) and a thin file-writing wrapper. The Maven Surefire / JaCoCo config in `pom.xml` excludes `**/ui/**`, so UI tests are not required.

- `src/test/java/pt/ipp/isep/dei/ExportDeclarationDatasetServiceTest.java` — 9 unit tests on the CSV builder.
- `src/test/java/pt/ipp/isep/dei/ExportDatasetControllerTest.java` — 4 integration tests writing to a `@TempDir`.

### 4.1 Acceptance criteria coverage

| AC | Description | Tests |
|---|---|---|
| **AC1** | Output follows Table 2 structure (11 columns, exact header) | `buildCsv_emptyList_returnsHeaderOnly`, `buildCsv_rowMapping_matchesTable2`, `buildCsv_ministerRole_mappedToGovernment` |
| **AC2** | Only VALIDATED declarations are exported | `buildCsv_AC2_skipsNonValidated`, `buildCsv_rejectedDeclaration_skipped`, `buildCsv_oneValidatedDeclaration_producesOneRow` |

### 4.2 Sample test

```java
@Test
void buildCsv_rowMapping_matchesTable2() {
    DeclarationOfInterests d = validated(DeclarationType.INITIAL, 2024, "2024-03-15");
    addPosition(d, 48000);
    addIncome(d, 4000);
    addRealEstate(d, 180000);
    addVehicle(d, 12000);
    addStock(d, 15000);

    String[] cols = service.buildCsv(Collections.singletonList(d)).split("\n")[1].split(",");
    assertEquals(11, cols.length);
    assertEquals("DEPUTY", cols[2]);
    assertEquals("Parliament", cols[3]);
    assertEquals("48000.00", cols[6]);
    assertEquals("180000.00", cols[8]);
}
```

## 5. Construction (Implementation)

### 5.1 New files

| File | Role |
|------|------|
| `service/ExportDeclarationDatasetService.java` | Pure CSV builder + I/O wrapper. `buildCsv(List<DeclarationOfInterests>)` is the unit-tested method. |
| `controller/ExportDatasetController.java` | Coordinator for US24 and US25 (shared). Exposes `exportDeclarationDataset(Path)` returning the number of rows written. |
| `ui/console/ExportDatasetUI.java` | Console screen with a `Mode` toggle (DECLARATIONS / HOLDINGS). Asks for a target path with sensible defaults. |
| `src/test/java/.../ExportDeclarationDatasetServiceTest.java` | 9 unit tests covering header, AC1 row mapping and AC2 status filter. |

### 5.2 Modified files

| File | Change |
|------|--------|
| `ui/console/menu/AdminUI.java` | New menu items for both US24 and US25 (the platform has no "Product Owner" role; the Administrator role is the closest fit) |

### 5.3 Column mapping

| Column | Source |
|---|---|
| `declaration_id` | Synthetic: `DECL-{agentNif}-{refYear}-{type}-{idxAmongAgent}` (stable, unique within a snapshot) |
| `agent_id` | `PoliticalAgent.nationalIdNumber` |
| `role` | `mandate.politicalRole.name()` (literal enum) |
| `institution` | Categorical mapping: DEPUTY → `Parliament`, MINISTER → `Government`, MAYOR / COUNCILLOR / PARISH_COUNCIL_PRESIDENT → `Local Government` |
| `declaration_type` | INITIAL / REGULAR / EXCEPTIONAL |
| `declaration_date` | `submissionDate` (ISO `yyyy-MM-dd`) |
| `gross_salary` | Sum of `ProfessionalPositionItem.payment` |
| `side_income` | Sum of `IncomeItem.amount` |
| `assets_in_real_estate` | Sum of `RealEstate.estimatedValue` |
| `assets_in_vehicles` | Sum of `Vehicle.estimatedValue` |
| `assets_in_stocks` | Sum of `BusinessParticipationItem.marketValue` |

The `declaration_id` is synthetic because the domain `DeclarationOfInterests` has no id field today. Generating one on export keeps the dataset self-contained and reproducible.

## 6. Integration and Demo

### 6.1 How to demo

1. Build and run: `mvn -DskipTests package && java -jar target/project-template-1.0-SNAPSHOT-jar-with-dependencies.jar`.
2. Login as `admin@this.app` / `ADM123it`.
3. From the **Administrator menu**, pick `US24: Export Declaration Dataset (CSV)`.
4. Accept the default path (`data/declarations-dataset.csv`) or type a custom one.
5. The console reports how many rows were written. Open the file with any spreadsheet or `cat`.

Out of the box the platform seeds one VALIDATED declaration (Joao Silva, 2024-03-15), so the export produces a single data row.

## 7. Observations

- AC1 talks about "the dataset structure" without prescribing the exact wording for the categorical columns (`role`, `institution`). The implementation outputs the `PoliticalRole` enum literally for `role`, and a deterministic mapping for `institution`. Both choices are documented above and covered by tests.
- The PDF's Table 2 column `gross_salary` is interpreted as the sum of every Professional Position payment, while `side_income` is the sum of Income items. This split keeps the two columns mutually exclusive and matches the domain hierarchy of the project (positions vs incomes).
- I/O is intentionally not unit-tested in isolation (the `pom.xml` excludes UI/IO classes from coverage), but a `@TempDir`-backed integration test in `ExportDatasetControllerTest` covers the end-to-end write.
