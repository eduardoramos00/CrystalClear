# US01 — Request Platform Registration

_As a future user, I want to request to be registered in the platform with the appropriate permissions for a specific role._

## 4. Tests

- `src/test/java/pt/ipp/isep/dei/RegistrationRequestTest.java` — 25 unit tests on the request hierarchy (all roles, password rule BR15, state machine BR03/BR12).
- `src/test/java/pt/ipp/isep/dei/RegisterUserServiceTest.java` — 13 unit tests on the registration service.
- `src/test/java/pt/ipp/isep/dei/RegisterUserControllerTest.java` — 4 controller↔service integration tests.

### 4.1 Acceptance criteria coverage

| AC | Description | Tests |
|---|---|---|
| **AC1** | Role from the predefined list (`UserRole`) | `createRequest_AC1_citizen_persistsCitizenRequest`, `createRequest_AC1_journalist_persistsJournalistRequest`, `createRequest_AC1_politicalAgent_persistsPoliticalAgentRequest`, `createRequest_AC1_administrator_persistsAdminRequest`, `createRequest_AC1_ethicsCommittee_persistsEthicsRequest` |
| Role-specific data | Press card (Journalist), NIF (Citizen/PoliticalAgent), PoliticalRole + Institution (PoliticalAgent) | `journalist_blankPressCard_throws`, `citizen_blankNif_throws`, `politicalAgent_nullRole_throws`, `politicalAgent_nullInstitution_throws`, `createRequest_politicalAgent_missingInstitution_throws` |
| BR15 password rule | exactly the rules listed in section 1.7 | `password_BR15_tooShort_throws`, `password_BR15_notAlphanumeric_throws`, `password_BR15_lessThanThreeCapitals_throws`, `password_BR15_lessThanTwoDigits_throws`, `createRequest_password_BR15_propagatesValidationFailure` |
| BR03 lifecycle | Request created PENDING, transitions on approve | `citizen_happyPath_isCreatedPending`, `approve_changesStatusAndStampsProcessedAt`, `approve_twice_throws`, `isPending_*` |
| BR12 rejection | rejectionReason mandatory | `reject_withReason_changesStatusAndStoresReason`, `reject_BR12_nullReason_throws`, `reject_BR12_blankReason_throws`, `reject_alreadyProcessed_throws` |

### 4.2 Sample test

```java
@Test
void password_BR15_lessThanThreeCapitals_throws() {
    // BR15: 7+ alphanumeric, ≥3 capitals, ≥2 digits.
    assertThrows(IllegalArgumentException.class,
            () -> new CitizenRegistrationRequest("Maria", "x@x.pt", "AB1234x", "111"));
}
```

## 5. Construction (Implementation)

US01 was already implemented in Sprint 1; this iteration only adds the unit-test coverage. The relevant production files are:

| Layer | File |
|------|------|
| Domain (abstract) | `domain/registration/RegistrationRequest.java` |
| Domain (per role) | `CitizenRegistrationRequest.java`, `JournalistRegistrationRequest.java`, `PoliticalAgentRegistrationRequest.java`, `AdministratorRegistrationRequest.java`, `EthicsCommitteeRegistrationRequest.java` |
| DTO | `dto/RegistrationRequestDTO.java` |
| Service | `service/RegisterUserService.java` |
| Controller | `controller/RegisterUserController.java` |
| UI | `ui/console/RegisterUserUI.java` |

Existing integration coverage (`ReviewRequestIntegrationTest`) exercises the same request hierarchy through the US02 flow; the new tests close the gap on the US01-side public API (request construction + role-aware service dispatch).

## 6. Integration and Demo

1. From the main menu pick `Request Registration` and follow the prompts. The system creates a request in `RegistrationRequestRepository` with `PENDING` status (BR03).
2. Login as Administrator (`admin@this.app` / `ADM123it`) and pick `Review Registration Requests` to exercise the US02 flow — that's the natural verification that US01 produced a valid request that downstream stories can consume.

## 7. Observations

- AC1 is enforced structurally by `UserRole`: the service's `switch (dto.getRole())` only branches over the predefined enum values; an unknown role throws `IllegalArgumentException`. The new tests cover every branch.
- BR15 validation lives in `User.validatePassword(String)` and is invoked from the abstract `RegistrationRequest` constructor — running it once at request time avoids the request flowing through the system only to fail later when a `User` is materialised after approval. Tests target the rule directly through the request constructors.
- The state-machine tests (BR03/BR12) document the two terminal outcomes and that already-processed requests cannot be re-decided.
