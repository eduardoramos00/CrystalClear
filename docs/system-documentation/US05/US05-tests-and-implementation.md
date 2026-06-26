# US05 — Register Functions/Positions

_As an Administrator, I want to register Functions/Positions._

## 4. Tests

- `src/test/java/pt/ipp/isep/dei/FunctionRepositoryTest.java` — 8 unit tests on the lookup helpers added for US05.
- `src/test/java/pt/ipp/isep/dei/RegisterFunctionServiceTest.java` — 8 unit tests against the acceptance criteria.
- `src/test/java/pt/ipp/isep/dei/RegisterFunctionControllerTest.java` — 4 controller↔service integration tests.

### 4.1 Acceptance criteria coverage

| AC | Description | Tests |
|---|---|---|
| **AC1** | Functions are generic across institutions | `register_AC1_isInstitutionAgnostic_persistsSingleFunction` |
| **AC2** | Functions selectable from the predefined list when used in a Professional Position | `register_AC2_availableForLaterSelection`, `findByName_caseInsensitiveAndTrimmed`, `existsByName_true_whenPresent` |
| Duplicate-control (technical) | A function cannot be registered twice | `register_duplicateName_throwsIllegalState`, `register_duplicateName_caseInsensitive_throws` |
| Input validation | Name is required, trimmed | `register_nullName_throws`, `register_blankName_throws`, `register_trimsName` |

### 4.2 Sample test

```java
@Test
void register_AC1_isInstitutionAgnostic_persistsSingleFunction() {
    Function f = service.register("Deputado");
    assertNotNull(f);
    assertEquals("Deputado", f.getName());
    assertEquals(1, repo.findAll().size());
    assertSame(f, repo.findAll().get(0));
}
```

## 5. Construction (Implementation)

### 5.1 New files

| File | Role |
|------|------|
| `service/RegisterFunctionService.java` | Validates input, prevents duplicates, persists the function |
| `controller/RegisterFunctionController.java` | Thin wrapper over the service for the UI |
| `ui/console/RegisterFunctionUI.java` | Mirrors the US05 SSD: name → confirm → outcome |

### 5.2 Modified files

| File | Change |
|------|--------|
| `repository/FunctionRepository.java` | Adds `findByName(String)` and `existsByName(String)` (case-insensitive, trimmed) |
| `ui/console/menu/AdminUI.java` | Adds the `US05: Register Function` menu entry |

## 6. Integration and Demo

1. Login as Administrator and pick `US05: Register Function` to register e.g. `Deputado` or `Ministro`.
2. Login as Political Agent and pick `US06: Submeter Declaração de Interesses`. When adding a Professional Position, the function picker now lists every entry registered through US05 (AC2).

## 7. Observations

- The Function entity is institution-agnostic — that is exactly AC1. The relation with an institution is materialised on `ProfessionalPositionItem` (Domain Model: `ProfessionalPositionItem "0..*" --> "1..*" Function`).
- Duplicate prevention is case-insensitive on the trimmed name. Without it, registering "Deputado" twice would produce two indistinguishable picker entries downstream.
