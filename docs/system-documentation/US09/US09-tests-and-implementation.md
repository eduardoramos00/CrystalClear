# US09 - Consult the Integrated Situation of a Political Agent on a given date

_As a member of the Ethics Committee, I want to consult the Integrated Situation of a Political Agent on a given date._

## 4. Tests

The Integrated Situation snapshot is the read model that consolidates every VALIDATED Declaration of Interests of a Political Agent into a single view valid for a chosen reference date. Tests are therefore organised around the three families of business rules that drive the snapshot:

- **AC2** — only VALIDATED declarations are considered;
- **BR04** — EXCEPTIONAL corrections supersede the declaration they correct;
- **BR05 / BR09** — items with `endDate == null` are still active.

Tests are written in JUnit 5 (no Mockito — the team's existing tests use real in-memory repositories) and live in two files:

- `src/test/java/pt/ipp/isep/dei/IntegratedSituationServiceTest.java` — unit tests covering `IntegratedSituationService` in isolation.
- `src/test/java/pt/ipp/isep/dei/ConsultIntegratedSituationIntegrationTest.java` — controller + repositories wired end-to-end.

### 4.1 Service-level tests (17 tests)

| # | Test | What it guards |
|---|------|----------------|
| 1 | `generateSnapshot_nullAgent_throws` | Defensive contract: null agent rejected |
| 2 | `generateSnapshot_nullReferenceDate_throws` | Defensive contract: null reference date rejected |
| 3 | `generateSnapshot_nullDeclarationsList_returnsEmptySnapshot` | Callers may pass `null` for an empty input |
| 4 | `onlyValidatedDeclarations_areConsidered_AC2` | **AC2** — SUBMITTED declarations are ignored |
| 5 | `declarationsSubmittedAfterReferenceDate_areExcluded` | Future declarations do not leak into a past snapshot |
| 6 | `declarationSubmittedOnReferenceDate_isIncluded` | Boundary is inclusive on the reference date |
| 7 | `positionWithNullEndDate_isActive_BR05` | **BR05** — null end date means still active |
| 8 | `incomeEndedBeforeReferenceDate_isExcluded_BR09` | **BR09** — items that ended before the date are dropped |
| 9 | `positionStartingAfterReferenceDate_isExcluded` | Items not yet started are dropped |
| 10 | `assetAcquiredBeforeReferenceDate_isIncluded` | Acquired assets are part of the snapshot |
| 11 | `assetAcquiredAfterReferenceDate_isExcluded` | Future acquisitions are excluded |
| 12 | `businessParticipations_areCarriedFromEligibleDeclarations` | BPs follow the declaration's eligibility |
| 13 | `exceptionalDeclaration_supersedesCorrectedOne_BR04` | **BR04** — corrected declaration is removed |
| 14 | `aggregatesAcrossSurvivingDeclarations_afterBR04` | Multiple surviving declarations are merged |
| 15 | `emptyInput_yieldsEmptySnapshot` | Agent context preserved even when there is no data |
| 16 | `dtoLists_areUnmodifiable` | DTO collections cannot be mutated by callers |
| 17 | `sameItemAcrossDeclarations_isDeduplicated` | Item identity dedup across surviving declarations |

### 4.2 Integration tests (10 tests)

| # | Test | What it guards |
|---|------|----------------|
| 1 | `getAvailablePoliticalAgents_returnsAllAlphabetically` | Lookup list sorted by name |
| 2 | `getAvailablePoliticalAgents_excludesOtherRoles` | Only `PoliticalAgent` users are returned |
| 3 | `getIntegratedSituation_byNationalId_returnsSnapshot` | National-id lookup happy path |
| 4 | `getIntegratedSituation_unknownNationalId_throws` | Unknown ID is rejected explicitly |
| 5 | `getIntegratedSituation_nullReferenceDate_throws` | Reference date validation |
| 6 | `getIntegratedSituation_doesNotMixAgents` | Tenant isolation: one agent's data never leaks into another's snapshot |
| 7 | `getIntegratedSituation_noDeclarations_returnsEmptySnapshot` | Empty state still presents agent context |
| 8 | `controllerRejectsNullCollaborators` | Controller validates its constructor arguments |
| 9 | `declarationRepository_findValidatedByAgent_filtersCorrectly` | The new repository method honours both status and ownership |
| 10 | `politicalAgentRepository_blankNationalId_throws` | Repository lookup validates its argument |

### 4.3 Sample test

```java
@Test
void exceptionalDeclaration_supersedesCorrectedOne_BR04() {
    DeclarationOfInterests original = newValidatedDeclaration(
            DeclarationType.INITIAL, "2024-02-01");
    original.getIncomeSection().addItem(
            incomeFromTo(3000, LocalDate.of(2024, 1, 1), null));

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

    assertEquals(1, dto.getActiveIncomes().size());
    assertEquals(3500.0, dto.getTotalIncomeAmount());
    assertEquals(1, dto.getSourceDeclarationCount());
}
```

### 4.4 Test results

Running `mvn test` on the branch produces **79 tests passing, 0 failures, 0 errors** — 31 of which belong to US09 (17 service + 14 integration). The four extra integration tests cover the timeline data path:

| # | Test | What it guards |
|---|------|----------------|
| 11 | `findByAgent_returnsAllStatuses` | The repository returns SUBMITTED, VALIDATED, REJECTED and DRAFT declarations of the same agent |
| 12 | `findByAgent_excludesOtherAgents` | Other agents' declarations are not leaked into the timeline |
| 13 | `getAllDeclarationsByAgent_sortedChronologically` | The controller orders the timeline by `submissionDate` |
| 14 | `findByAgent_nullAgent_throws` | Repository and controller reject `null` agents defensively |

## 5. Construction (Implementation)

### 5.1 Layering

US09 follows the team's onion architecture:

```
UI (ConsultIntegratedSituationUI)
  └── Controller (ConsultIntegratedSituationController)
        ├── PoliticalAgentRepository   (typed view over UserRepository)
        ├── DeclarationOfInterestsRepository.findValidatedByAgent(...)
        └── Service (IntegratedSituationService)
              ├── filterEligible(declarations, referenceDate)   // AC2 + date guard
              ├── applyBR04CorrectionLogic(declarations)        // BR04
              └── isActiveOn(start, end, referenceDate)         // BR05 / BR09
```

### 5.2 New files

| File | Role |
|------|------|
| `dto/IntegratedSituationDTO.java` | Immutable read model with the four active-item lists, agent context, source declaration count and computed totals |
| `service/IntegratedSituationService.java` | Snapshot generation pipeline: eligibility, BR04, item-level activity filter |
| `controller/ConsultIntegratedSituationController.java` | Thin coordinator exposing `getIntegratedSituation(...)` for both `PoliticalAgent` and `nationalIdNumber` overloads |
| `repository/PoliticalAgentRepository.java` | Typed adapter over `UserRepository` (`findAll`, `findByNationalId`) — matches the planned CD without duplicating storage |
| `ui/console/ConsultIntegratedSituationUI.java` | Console screen producing a premium-style report tailored to the Ethics Committee role. Five blocks: identification (name, NIF, validator), **Declarations Timeline** (every declaration of the agent with status, validator, comment count and BR04 correction trail), Summary Totals, **per-section breakdown with source provenance** (each item points back to the declaration it came from), and **Validation Comments** (every US08 comment with its target Section/Item) |
| `ui/console/menu/EthicsCommitteeUI.java` | New menu for the Ethics Committee role (US08 + US09) |
| `src/test/java/pt/ipp/isep/dei/IntegratedSituationServiceTest.java` | 17 service unit tests |
| `src/test/java/pt/ipp/isep/dei/ConsultIntegratedSituationIntegrationTest.java` | 10 integration tests |

### 5.3 Modified files

| File | Change |
|------|--------|
| `repository/DeclarationOfInterestsRepository.java` | New methods `findValidatedByAgent(PoliticalAgent)` (filters by status + ownership for the snapshot) and `findByAgent(PoliticalAgent)` (any status, for the timeline) |
| `controller/ConsultIntegratedSituationController.java` | Adds `getAllDeclarationsByAgent(agent)` returning the timeline sorted by `submissionDate` |
| `repository/Repositories.java` | New field and getter for `PoliticalAgentRepository` (wired in the singleton constructor) |
| `ui/console/authorization/AuthenticationUI.java` | Maps `ROLE_ETHICS_COMMITTEE` to `EthicsCommitteeUI`, completing the role routing |
| `Bootstrap.java` | Registers the `EthicsCommitteeMember` domain user (Ana Lima) and seeds one VALIDATED demo declaration for Joao Silva so the screen has data on first run |

### 5.4 UI structure

The Ethics Committee Member is the only role authorised to consult Declarations of Interest, so the screen is designed to give them every relevant fact without redaction:

```
============================================================
  INTEGRATED SITUATION REPORT
============================================================
  Political Agent     : Joao Silva
  National ID         : 123456789
  Reference date      : 2024-06-01
  Source declarations : 1 (VALIDATED, BR04 applied)
  Validated by        : Ana Lima  (declaration of 2024-03-15)
------------------------------------------------------------
  Active mandates on the reference date:
    - DEPUTY  (2024-01-01 -> ongoing)  Deputado na Assembleia
------------------------------------------------------------
  DECLARATIONS TIMELINE  (all statuses, BR04 trail)
    - 2024-03-15  INITIAL      [VALIDATED]  ref. year 2024
        validator: Ana Lima   comments: 0
------------------------------------------------------------
  SUMMARY TOTALS
    Active positions:             1
    Total active income:          4,000.00 EUR
    Total estimated assets:       180,000.00 EUR
    Total participations (market):0.00 EUR

  [1] PROFESSIONAL POSITIONS  (1)
  ...  (each item annotated with `Source: INITIAL submitted on 2024-03-15`)

  [5] VALIDATION COMMENTS (from US08)
    (no comments)
============================================================
```

When a declaration has been superseded by a BR04 correction, the timeline shows `SUPERSEDED by EXCEPTIONAL declaration of …`; correcting declarations show `corrects: declaration submitted …`. When the Ethics Committee left comments during US08, they appear in the bottom block with author, date, target Section/Item and full text.

### 5.5 Design alignment

- The implemented classes match the names and responsibilities of `docs/system-documentation/US09/Design/PUML/US09-CD.puml`.
- Method signatures mirror the Sequence Diagram (`US09-SD.puml`): `findByNationalId`, `findValidatedByAgent`, `generateSnapshot`.
- The two notes on the SD (BR04 correction logic; per-section item activity filter) are encapsulated in private methods `applyBR04CorrectionLogic` and `isActiveOn`, matching the design 1-to-1.

## 6. Integration and Demo

### 6.1 Integration with existing features

- **US01 / US02 (registration)** — no change required; `EthicsCommitteeMember` already had a registration request class but was never persisted as a domain user; that gap is closed in `Bootstrap.addUsers`.
- **US06 (Submit Declaration)** — Joao Silva's bootstrapped declaration uses the existing `DeclarationOfInterests`, `Section` and `Item` types; no contract change.
- **US08 (Validate Declaration)** — US09 reuses the `DeclarationStatus.VALIDATED` flag set by the Ethics Committee in US08 and is co-listed in the new Ethics Committee menu.
- **US10 (Income Evolution)** — both features query the `DeclarationOfInterestsRepository` for the same agent; their queries are independent (`findAll` vs. `findValidatedByAgent`).

### 6.2 How to demo

1. `mvn -DskipTests package && java -jar target/project-template-1.0-SNAPSHOT-jar-with-dependencies.jar`
2. Choose **Do Login** → email `ana@etica.pt`, password `ANA123eti`.
3. Select role `ETHICS_COMMITTEE_MEMBER`.
4. From the **Ethics Committee Menu** choose **US09: Consult Integrated Situation of a Political Agent**.
5. Pick **Joao Silva** and enter `2024-06-01` as reference date.
6. The console prints the integrated report with active mandates, summary totals and per-section details for the seeded VALIDATED declaration.

## 7. Observations

- **Item identity vs. deduplication:** the current codebase does not yet implement BR18 (carry items from previous declarations). When BR18 lands, the service's identity-based dedup (`LinkedHashSet`) will naturally suppress duplicates; until then, items in two distinct declarations are treated as distinct, which is the conservative behaviour for a temporal snapshot.
- **BR20 visibility rules** are not yet applied — sensitive data is shown in full, since the Ethics Committee Member is the actor with the broadest visibility. The infrastructure (typed DTO, dedicated UI) makes it straightforward to introduce per-role projections when US11 ships.
- **Auth role wiring:** the previous `AuthenticationUI` only routed three of the five roles; this US closes that gap for `ETHICS_COMMITTEE_MEMBER`. The remaining `CITIZEN` role can be added with the same one-line registration once it has UI features.
