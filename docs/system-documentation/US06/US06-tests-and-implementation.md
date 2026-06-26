# US06 - Submit a Declaration of Interests

## 4. Tests

The tests were designed to validate the acceptance criteria defined for US06, covering both correct behaviour and invalid inputs.

They are organised as integration tests in `DeclarationSubmissionIntegrationTest`, which exercises the full flow from controller through service to domain and repository.

### 4.1 Happy Path Tests

**Test 1:** Verify that an `INITIAL` declaration with all sections empty is accepted and stored with status `SUBMITTED`.

```java
@Test
void declaracaoINITIAL_vazia_submetidaComSucesso() {
    // ...
    DeclarationSummaryDTO submetida = controller.confirmSubmission();

    assertEquals(DeclarationStatus.SUBMITTED, submetida.getStatus());
    assertEquals(1, declarationRepo.findAll().size());
    assertEquals(agent, declarationRepo.findAll().get(0).getSubmittedBy());
    assertEquals(4, declarationRepo.findAll().get(0).getSections().size());
}
````

**Test 2:** Verify that a professional position with a null `endDate` is accepted, meaning that the position is still active.

**Test 3:** Verify that an income entry with no associated institution is accepted, since the institution is optional.

**Test 4:** Verify that two different asset types, `RealEstate` and `Vehicle`, are both stored correctly.

**Test 5:** Verify BR11 compliance: a `QUOTA` participation with a percentage stake and a `SHARE` participation without one are both accepted.

**Test 6:** Verify that a Political Agent can submit a second `REGULAR` declaration after an `INITIAL` declaration.

**Test 7:** Verify that a complete declaration with all sections filled is stored with the correct data.

### 4.2 Error / Validation Tests

**Test 8:** Verify that a first declaration of type `REGULAR` is rejected with a `BR07` message.

```java
@Test
void primeiraDeclaracaoREGULAR_deveRejeitarNaPrepare_BR07() {
    IllegalStateException ex = assertThrows(IllegalStateException.class,
            () -> controller.prepareDeclarationSummary(
                    mandatoAtivo,
                    novaDeclaracao(DeclarationType.REGULAR, 2024, "2025-01-10"),
                    null,
                    new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));

    assertTrue(ex.getMessage().contains("BR07"));
}
```

**Test 9:** Verify that a declaration with a null type throws `IllegalArgumentException`.

**Test 10:** Verify that an invalid reference year throws `IllegalArgumentException`.

**Test 11:** Verify that an incorrectly formatted submission date throws `IllegalArgumentException`.

**Test 12:** Verify that a `BusinessParticipationItem` linked to a non-company institution is rejected with a `BR02` message.

**Test 13:** Verify that a `QUOTA` participation without a percentage stake throws `IllegalArgumentException` with a `BR11` message.

**Test 14:** Verify that a `SHARE` participation with a percentage stake throws `IllegalArgumentException` with a `BR11` message.

**Test 15:** Verify that a professional position with an end date before its start date throws `IllegalArgumentException`.

**Test 16:** Verify that a professional position with no functions throws `IllegalArgumentException`.

**Test 17:** Verify that calling `confirmSubmission()` without a prior `prepareDeclarationSummary()` throws `IllegalStateException`.

**Test 18:** Verify that calling `confirmSubmission()` twice for the same declaration throws `IllegalStateException`, preventing accidental double submission.

---

## 5. Construction (Implementation)

The implementation follows a layered architecture, with a clear separation between controller, service, domain, DTO, and repository.

### 5.1 Controller

`SubmitDeclarationController` coordinates the declaration submission flow.

The process is divided into two main steps:

* `prepareDeclarationSummary()`, which validates the declaration data and prepares a summary;
* `confirmSubmission()`, which finalises the submission and saves the declaration.

```java
// SubmitDeclarationController.java
public DeclarationSummaryDTO prepareDeclarationSummary(
        Mandate mandate,
        DeclarationOfInterests declaration,
        DeclarationOfInterests correctedDeclaration,
        List<ProfessionalPositionItem> positions,
        List<IncomeItem> incomes,
        List<AssetItem> assets,
        List<BusinessParticipationItem> participations) {
    // delegates preparation to DeclarationSubmissionService
}

public DeclarationSummaryDTO confirmSubmission() {
    // finalises and saves the prepared declaration
}
```

The controller also provides data needed by the UI, such as the current agent's mandates, institutions, companies, and functions.

### 5.2 Service

`DeclarationSubmissionService` centralises the main business logic for preparing and submitting declarations.

The service validates the declaration type for the selected mandate and fills the declaration sections with the provided items.

Main responsibilities:

* validate BR07, ensuring that the first declaration for a mandate is `INITIAL`;
* prevent a second `INITIAL` declaration for the same mandate;
* prepare the declaration in memory before final confirmation;
* submit the prepared declaration by associating it with the Political Agent and the Mandate.

```java
// DeclarationSubmissionService.java
public void validateDeclarationTypeForMandate(PoliticalAgent agent,
                                              Mandate mandate,
                                              DeclarationType type) {
    // enforces BR07
}

public DeclarationSummaryDTO prepareDeclaration(...) {
    // validates the declaration and fills its sections
}

public DeclarationOfInterests submitPreparedDeclaration(PoliticalAgent agent,
                                                       Mandate mandate) {
    // submits the prepared declaration
}
```

### 5.3 Domain Model

The `DeclarationOfInterests` entity owns and manages its four sections:

* `ProfessionalPositionSection`;
* `IncomeSection`;
* `AssetSection`;
* `BusinessParticipationSection`.

Each section stores its own items and provides methods to add and retrieve them.

The `submit(PoliticalAgent agent, Mandate mandate)` method changes the declaration status from `DRAFT` to `SUBMITTED` and records the submitting agent and mandate.

The item classes also enforce important validation rules:

* `ProfessionalPositionItem` validates dates, institution, functions, position type, and payment;
* `IncomeItem` validates amount, description, source, and dates;
* `AssetItem`, `RealEstate`, and `Vehicle` validate asset data;
* `BusinessParticipationItem` validates BR02 and BR11.

### 5.4 DTO

`DeclarationSummaryDTO` transfers the prepared and submitted declaration data back to the UI.

It contains:

* declaration type;
* reference year;
* submission date;
* declaration status;
* professional position items;
* income items;
* asset items;
* business participation items.

This allows the UI to show a summary before and after the final submission.

### 5.5 Repository

`DeclarationOfInterestsRepository` stores submitted declarations in memory.

After `confirmSubmission()` is executed, the submitted declaration is saved in this repository and can later be accessed by other features, such as declaration validation.

---

## 6. Integration and Demo

US06 uses data from other user stories, namely institutions and functions, which are needed when creating professional positions, income items, assets, and business participations.

The submission process follows this flow:

1. The Political Agent selects a mandate.
2. The Political Agent chooses the declaration type.
3. The declaration type is validated for the selected mandate.
4. The Political Agent fills the declaration sections.
5. The system prepares a summary of the declaration.
6. The Political Agent confirms the submission.
7. The declaration is associated with the Political Agent and the Mandate.
8. The declaration status becomes `SUBMITTED`.
9. The declaration is saved in the repository.

This integration is important because US08 can only validate declarations that were previously submitted through US06.

---

## 7. Observations

The two-phase submission flow, `prepareDeclarationSummary()` followed by `confirmSubmission()`, was adopted to allow the UI to show a confirmation summary before saving the declaration.

A simpler single-step submission could reduce complexity, but it would not provide the same opportunity for the user to review the information before final submission.

Business rules related to item validity are enforced inside the domain classes whenever possible. For example, BR11 is enforced in `BusinessParticipationItem`, making it impossible to create an invalid business participation object.

The `DeclarationSubmissionService` keeps the prepared declaration temporarily in memory until the user confirms the submission. After confirmation, the prepared declaration is cleared to prevent accidental double submissions.

A possible future improvement would be to validate aggregate business rules across all items, such as checking if the total percentage stake in the same company exceeds 100%.

```

Esta versão está mais segura porque não inventa métodos que não existem, não menciona `finaliseSubmission`, não mete `BOND` como se exigisse percentagem, e fica alinhada com o código que me mostraste.
```
