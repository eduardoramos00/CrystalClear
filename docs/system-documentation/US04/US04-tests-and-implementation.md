# US04 — Register Institution

_As an Administrator, I want to register an Institution of a given type._

## 4. Tests

- `src/test/java/pt/ipp/isep/dei/InstitutionTest.java` — 13 unit tests on the domain entity (legacy constructors + US04 attributes).
- `src/test/java/pt/ipp/isep/dei/InstitutionRepositoryTest.java` — 14 unit tests, including the NIF lookups added for US04 and the grouping helper shared with US03.
- `src/test/java/pt/ipp/isep/dei/RegisterInstitutionServiceTest.java` — 15 unit tests against the acceptance criteria.
- `src/test/java/pt/ipp/isep/dei/RegisterInstitutionControllerTest.java` — 5 controller↔service integration tests.

### 4.1 Acceptance criteria coverage

| AC | Description | Tests |
|---|---|---|
| **AC1** | Type from predefined list (`InstitutionType`) | `register_AC1_allTypes_succeed`, `register_AC1_nullType_throws`, `getInstitutionTypes_returnsAllEnumValues` |
| **AC2** | Required identifying fields: name, NIF, type, nature, address | `register_AC2_nullName_throws`, `register_AC2_blankName_throws`, `register_AC2_nullNif_throws`, `register_AC2_blankNif_throws`, `register_AC2_nullNature_throws`, `register_AC2_nullAddress_throws`, `register_happyPath_persistsAndReturnsInstitution` |
| Domain rule | Municipality required; parish optional | `register_municipalityRequired_throws`, `register_parishOptional_omittedSucceeds` |
| Q17 clarification | Duplicate handling is a technical concern → reject duplicate NIFs | `register_duplicateNif_throwsIllegalState`, `register_duplicateNif_caseInsensitive_throws` |

### 4.2 Sample test

```java
@Test
void register_happyPath_persistsAndReturnsInstitution() {
    Institution result = service.register("Acme", InstitutionType.COMPANY,
            "500111222", "Tech consulting", "Rua A, 1", porto, paranhos);

    assertEquals("Acme", result.getName());
    assertEquals("500111222", result.getTaxRegistrationNumber());
    assertEquals("Tech consulting", result.getNature());
    assertEquals("Rua A, 1", result.getAddress());
    assertSame(porto, result.getMunicipality());
    assertSame(paranhos, result.getParish());
    assertEquals(1, repo.findAll().size());
}
```

## 5. Construction (Implementation)

### 5.1 New files

| File | Role |
|------|------|
| `service/RegisterInstitutionService.java` | Validates AC1/AC2, rejects duplicate NIFs, persists the institution |
| `controller/RegisterInstitutionController.java` | Exposes the institution-type catalogue and the registration endpoint to the UI |
| `ui/console/RegisterInstitutionUI.java` | Mirrors the US04 SSD: select type → typed data → confirm → outcome |

### 5.2 Modified files

| File | Change |
|------|--------|
| `domain/institution/Institution.java` | Adds `nature`, `address`, `municipality`, `parish` fields with getters/setters; new full constructor. The earlier 2-arg/3-arg constructors are kept to preserve compatibility with US25 and the existing `Bootstrap` |
| `repository/InstitutionRepository.java` | Adds `findByTaxRegistrationNumber(String)` and `existsByTaxRegistrationNumber(String)` (case-insensitive, trimmed) used by the duplicate-check |
| `ui/console/menu/AdminUI.java` | Adds the `US04: Register Institution` menu entry |

### 5.3 Field mapping

| Input | Stored on |
|---|---|
| Name | `Institution.name` (required) |
| Type | `Institution.institutionType` (required, from `InstitutionType` enum) |
| Tax Registration Number | `Institution.taxRegistrationNumber` (required, trimmed) |
| Nature | `Institution.nature` (required, trimmed) |
| Address | `Institution.address` (required, trimmed) |
| Municipality | `Institution.municipality` (required) |
| Parish | `Institution.parish` (optional) |

## 6. Integration and Demo

1. `mvn -DskipTests package && java -jar target/project-template-1.0-SNAPSHOT-jar-with-dependencies.jar`.
2. Login `admin@this.app` / `ADM123it`.
3. From the **Administrator menu**, pick `US04: Register Institution` and follow the prompts.
4. Login as Political Agent and pick `US03: List Institutions` to verify the new entry appears in the right group.
5. The Function/Position prerequisite for US06 is satisfied by registering a Function via `US05: Register Function`.

## 7. Observations

- Q17 marks duplicate handling as a technical concern. The NIF is the natural unique identifier (legally unique in Portugal), so the service rejects duplicate NIFs with an `IllegalStateException`. The legacy 2-arg constructor still permits NIF-less institutions for back-compat with bootstrap data; the duplicate check is harmless in that case because the repository only matches non-blank NIFs.
- `Municipality` is required by the Domain Model (`Institution "0..*" --> "1" Municipality`) so the service rejects null municipalities. The UI builds the `Municipality`/`Parish` instances from typed names; lookup/reuse of existing municipalities will become relevant when the `Municipality` repository is introduced — out of scope for US04.
