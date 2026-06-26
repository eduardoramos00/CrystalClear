# US03 — List Institutions

_As a Political Agent, I want to list Institutions (Companies, Political Parties, Foundations, Institutes, Associations)._

## 4. Tests

- `src/test/java/pt/ipp/isep/dei/InstitutionRepositoryTest.java` — covers the grouping/sorting helper used by US03 (and the lookups shared with US04).
- `src/test/java/pt/ipp/isep/dei/ListInstitutionsServiceTest.java` — 6 unit tests on the AC1 behaviour.
- `src/test/java/pt/ipp/isep/dei/ListInstitutionsControllerTest.java` — 3 thin controller↔service integration tests.

### 4.1 Acceptance criteria coverage

| AC | Description | Tests |
|---|---|---|
| **AC1** | Institutions grouped by type and alphabetical within each group | `list_AC1_groupsByTypeAndSortsAlphabeticallyWithinEachGroup`, `list_AC1_caseInsensitiveSort`, `list_AC1_iteratesGroupsInEnumOrder`, `list_AC1_omitsEmptyGroups`, `findAllGroupedByTypeSorted_sortsAlphabeticallyWithinGroup` |
| SSD alt branch (no institutions) | empty repository case | `list_emptyRepo_returnsEmptyMap` (service and controller) |

### 4.2 Sample test

```java
@Test
void list_AC1_groupsByTypeAndSortsAlphabeticallyWithinEachGroup() {
    repo.save(new Institution("Zeta SA", InstitutionType.COMPANY));
    repo.save(new Institution("Alpha SA", InstitutionType.COMPANY));
    repo.save(new Institution("PSD", InstitutionType.POLITICAL_PARTY));
    repo.save(new Institution("Bloco", InstitutionType.POLITICAL_PARTY));

    Map<InstitutionType, List<Institution>> grouped = service.listGroupedByTypeSorted();

    List<Institution> companies = grouped.get(InstitutionType.COMPANY);
    assertEquals("Alpha SA", companies.get(0).getName());
    assertEquals("Zeta SA",  companies.get(1).getName());
}
```

## 5. Construction (Implementation)

### 5.1 New files

| File | Role |
|------|------|
| `service/ListInstitutionsService.java` | Returns institutions grouped by type and alphabetically sorted within each group |
| `controller/ListInstitutionsController.java` | Single read-side endpoint for the UI |
| `ui/console/ListInstitutionsUI.java` | Renders the grouped list; covers the "no institutions" SSD alt branch |

### 5.2 Modified files

| File | Change |
|------|--------|
| `repository/InstitutionRepository.java` | Adds `findAllGroupedByTypeSorted()` — `LinkedHashMap` keyed by `InstitutionType` (enum natural order), each value sorted case-insensitively by name |
| `ui/console/menu/PoliticalAgentUI.java` | Adds the `US03: List Institutions` menu entry |

The grouping helper lives in the repository to keep US03 and any future consumer (e.g. an Admin overview) consistent. The service is a thin pass-through that exists only to satisfy the lightweight Controller→Service layering used by the rest of the project.

## 6. Integration and Demo

US03 reads from data registered through US04. To demo end-to-end:

1. Login as Administrator (`admin@this.app` / `ADM123it`) and register one or more institutions through `US04: Register Institution`.
2. Logout and login as Political Agent (`joao.silva@gov.pt` / `JOA123sil`).
3. Pick `US03: List Institutions`. Out of the box the system also lists the institutions seeded by `Bootstrap` so the screen is not empty on first run.

## 7. Observations

- "Alphabetical" is implemented case-insensitively (`String.CASE_INSENSITIVE_ORDER`). The user story does not specify case sensitivity; a case-insensitive sort matches the natural reading order users expect when scanning the list.
- Empty groups are omitted from the result on purpose — printing a header like `[FOUNDATION]` with no institutions under it would be noise. If a future story needs all five headers always rendered, the omission is contained inside `findAllGroupedByTypeSorted()`.
