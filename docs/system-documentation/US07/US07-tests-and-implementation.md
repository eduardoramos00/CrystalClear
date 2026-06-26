# US07 — Consult Submitted Declaration of Interests

_As a Political Agent, I want to consult a previously submitted Declaration of Interests._

## 4. Tests

- `src/test/java/pt/ipp/isep/dei/ConsultDeclarationServiceTest.java` — 13 unit tests against the acceptance criteria.
- `src/test/java/pt/ipp/isep/dei/ConsultDeclarationControllerTest.java` — 4 controller↔service integration tests.

### 4.1 Acceptance criteria coverage

| AC | Description | Tests |
|---|---|---|
| **AC1** | If no declarations submitted, system informs accordingly | `listSubmittedDeclarations_AC1_noDeclarations_returnsEmpty`, `listSubmittedDeclarations_AC1_onlyDraft_returnsEmpty` |
| **AC2** | If declaration is being assessed, status must be reflected | `listSubmittedDeclarations_AC2_submittedUnderReview_isIncludedAndKeepsStatus`, `getDeclarationDetail_returnsSummaryWithStatus` |
| Additional coverage (validated/rejected paths) | other statuses must also be surfaced | `listSubmittedDeclarations_includesValidated`, `listSubmittedDeclarations_includesRejected` |
| Cross-agent isolation | An agent sees only their own declarations | `listSubmittedDeclarations_filtersOtherAgents`, `getDeclarationDetail_otherAgentsDeclaration_throws` |
| Defensive checks | Null/invalid inputs are rejected | `listSubmittedDeclarations_nullAgent_throws`, `getDeclarationDetail_nullAgent_throws`, `getDeclarationDetail_nullDeclaration_throws`, `getDeclarationDetail_draft_throws` |

### 4.2 Sample test

```java
@Test
void listSubmittedDeclarations_AC2_submittedUnderReview_isIncludedAndKeepsStatus() {
    DeclarationOfInterests submitted = buildSubmitted(DeclarationType.INITIAL, 2024, "2024-03-15");
    repo.save(submitted);

    List<DeclarationOfInterests> result = service.listSubmittedDeclarations(agent);
    assertEquals(1, result.size());
    assertEquals(DeclarationStatus.SUBMITTED, result.get(0).getStatus());
}
```

## 5. Construction (Implementation)

### 5.1 New files

| File | Role |
|------|------|
| `service/ConsultDeclarationService.java` | Lists submissions for an agent (status != DRAFT); builds a `DeclarationSummaryDTO` for the chosen declaration |
| `controller/ConsultDeclarationController.java` | Holds the authenticated `PoliticalAgent` (US02 dependency) and exposes the two operations to the UI |
| `ui/console/ConsultDeclarationUI.java` | Mirrors the US07 SSD: list → select → detail (+ Ethics Committee comments when REJECTED) |

### 5.2 Modified files

| File | Change |
|------|--------|
| `ui/console/menu/PoliticalAgentUI.java` | Adds the `US07: Consult Submitted Declarations` menu entry |

The existing `DeclarationOfInterestsRepository.findByAgent(PoliticalAgent)` already filters by submitting agent; US07 only needed to drop the DRAFT entries on top.

### 5.3 What counts as "submitted"

A declaration is considered submitted as soon as the agent calls `DeclarationOfInterests.submit(...)`, i.e. its status becomes `SUBMITTED`. From the Ethics Committee workflow it can then move to `VALIDATED` or `REJECTED`. All three are returned to the agent; only `DRAFT` (never sent) is filtered out — that protects AC1 from being satisfied accidentally by stale drafts.

## 6. Integration and Demo

1. Login as Political Agent (`joao.silva@gov.pt` / `JOA123sil`).
2. The bootstrap data already seeds one validated declaration for this agent (`Bootstrap#addUS09DemoData`), so `US07: Consult Submitted Declarations` lists at least one entry on first run.
3. Submit additional declarations through `US06`, validate/reject them through `US08`, then return to US07 to see the status reflected (AC2 / rejected branch shows the Ethics Committee comments).

## 7. Observations

- The UI shows the Ethics Committee comments only when the status is `REJECTED`. The SSD allows this freedom; showing comments on validated declarations would be noise (validated ones typically carry no comments).
- The summary is presented through the existing `DeclarationSummaryDTO`, sharing the formatting used by US06's submission outcome screen. Reusing it keeps the declaration print layout consistent across the system.
- Cross-agent isolation is enforced both at listing time (`findByAgent(agent)`) and on the detail call (`getDeclarationDetail` re-checks `equals(submittedBy)`), so the controller cannot be used to read another agent's declaration even if a stale reference is held in memory.
