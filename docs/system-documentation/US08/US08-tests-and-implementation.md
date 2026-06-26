# US08 - Validate a Submitted Declaration of Interests

## 4. Tests

The tests were designed to validate the acceptance criteria defined for US08, covering both successful validation outcomes and error/edge cases.

They are organised as integration tests in `DeclarationValidationIntegrationTest`, which exercises the full flow from controller through service to domain and repository.

### 4.1 Happy Path Tests

**Test 1:** Verify that validating a submitted declaration as correct changes its status to `VALIDATED` and produces no comments.

```java
@Test
void validarComoCorreta_estadoPassaAVALIDATED() {
    submeterDeclaracaoVazia(DeclarationType.INITIAL);
    ValidateDeclarationController ctrl =
            new ValidateDeclarationController(declarationRepo, member);

    ctrl.getDeclarationDetails(0);
    ValidationResultDTO resultado = ctrl.validateAsCorrect();

    assertEquals(DeclarationStatus.VALIDATED, resultado.getStatus());
    assertEquals(0, resultado.getNumberOfComments());
}
````

**Test 2:** Verify that validating a declaration as incorrect with a comment targeting a **section** changes its status to `REJECTED`, stores the comment, and sets `targetSection`, with `targetItem` as null, according to BR21.

**Test 3:** Verify that validating a declaration as incorrect with a comment targeting a specific **item** changes its status to `REJECTED`, stores the comment, and sets `targetItem`, with `targetSection` as null, according to BR21.

**Test 4:** Verify that multiple comments provided in a single rejection are all stored correctly on the declaration.

**Test 5:** Verify that after a correct validation the responsible Ethics Committee Member is associated with the declaration.

**Test 6:** Verify that after validation a declaration no longer appears in the list returned by `getSubmittedDeclarations()`.

### 4.2 Error / Validation Tests

**Test 7:** Verify that attempting to reject a declaration without providing any comments throws `IllegalArgumentException`.

```java
@Test
void validarComoIncorreta_semComentarios_lancaErro() {
    // ...
    List<DeclarationCommentDTO> vazio = new ArrayList<>();
    assertThrows(IllegalArgumentException.class,
            () -> ctrl.validateAsIncorrect(vazio));
}
```

**Test 8:** Verify that calling `validateAsCorrect()` without first selecting a declaration with `getDeclarationDetails()` throws `IllegalStateException`.

**Test 9:** Verify that creating a `DeclarationCommentDTO` with both a `targetSection` **and** a `targetItem` simultaneously throws `IllegalArgumentException` with a `BR21` message.

```java
@Test
void comentarioComSeccaoEItem_lancaErroBR21() {
    // ...
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new DeclarationCommentDTO(seccao, item, "Texto"));
    assertTrue(ex.getMessage().contains("BR21"));
}
```

**Test 10:** Verify that creating a `DeclarationCommentDTO` with neither a `targetSection` nor a `targetItem` throws `IllegalArgumentException` with a `BR21` message.

**Test 11:** Verify that calling `validateBy()` on a declaration that is still in `DRAFT` status throws `IllegalStateException`.

**Test 12:** Verify that calling `rejectBy()` on a domain declaration that has no comments yet throws `IllegalStateException`.

---

## 5. Construction (Implementation)

The implementation follows the layered architecture defined in the design, with a clear separation between UI, controller, service, domain, DTO, and repository.

### 5.1 Controller

`ValidateDeclarationController` manages the validation flow. It retrieves the list of submitted declarations, keeps a reference to the selected declaration, and delegates the actual validation decisions to `DeclarationValidationService`.

```java
// ValidateDeclarationController.java
public List<DeclarationOfInterests> getSubmittedDeclarations() {
    // returns all declarations with status SUBMITTED
}

public DeclarationOfInterests getDeclarationDetails(int index) {
    // selects and returns the declaration to be validated
}

public ValidationResultDTO validateAsCorrect() {
    // delegates to DeclarationValidationService
}

public ValidationResultDTO validateAsIncorrect(List<DeclarationCommentDTO> comments) {
    // delegates to DeclarationValidationService
}
```

The controller also ensures that a declaration must be selected before the validation action is performed.

### 5.2 Service

`DeclarationValidationService` enforces the business rules for the validation process:

* only declarations with status `SUBMITTED` can be validated or rejected;
* at least one comment is required when rejecting, according to AC2;
* the responsible `EthicsCommitteeMember` is associated with the declaration on both outcomes.

```java
// DeclarationValidationService.java
public ValidationResultDTO validateAsCorrect(DeclarationOfInterests declaration,
                                             EthicsCommitteeMember member) {
    ensureSubmitted(declaration);
    declaration.validateBy(member);
    return new ValidationResultDTO(DeclarationStatus.VALIDATED, "...", 0);
}

public ValidationResultDTO validateAsIncorrect(DeclarationOfInterests declaration,
                                               List<DeclarationCommentDTO> comments,
                                               EthicsCommitteeMember member) {
    ensureSubmitted(declaration);
    if (comments == null || comments.isEmpty())
        throw new IllegalArgumentException("At least one comment is required to reject the declaration. (AC2)");

    // adds each comment, then rejects
    declaration.rejectBy(member);
    return new ValidationResultDTO(DeclarationStatus.REJECTED, "...", comments.size());
}
```

### 5.3 Domain Model

The `DeclarationOfInterests` entity handles its own state transitions:

* `validateBy(EthicsCommitteeMember member)` transitions the status from `SUBMITTED` to `VALIDATED` and records the validator;
* `addComment(Section, Item, String, EthicsCommitteeMember)` creates and stores a `DeclarationComment`;
* `rejectBy(EthicsCommitteeMember member)` transitions the status from `SUBMITTED` to `REJECTED` and throws `IllegalStateException` if no comments exist.

The `DeclarationComment` domain class enforces BR21 by ensuring that a comment must target either a section or an item, but never both and never neither.

### 5.4 DTOs

`DeclarationCommentDTO` temporarily holds comment data collected by the UI before `DeclarationComment` domain objects are created by the domain model. Its constructor also enforces BR21, so invalid comment targets are detected early.

`ValidationResultDTO` transfers the validation outcome back to the UI, including:

* the resulting declaration status;
* a validation message;
* the number of comments added.

### 5.5 Repository

`DeclarationOfInterestsRepository` stores declarations and allows the controller to retrieve only declarations with status `SUBMITTED`.

This is used by `ValidateDeclarationController.getSubmittedDeclarations()` to show only declarations waiting for validation.

---

## 6. Integration and Demo

US08 depends directly on US06, since a Declaration of Interests must first be submitted by a Political Agent before it can be validated by an Ethics Committee Member.

The validation process follows this flow:

1. A Political Agent submits a declaration.
2. The declaration is stored with status `SUBMITTED`.
3. An Ethics Committee Member lists the submitted declarations.
4. The Ethics Committee Member selects one declaration.
5. The declaration is validated as correct or incorrect.
6. If correct, the declaration status becomes `VALIDATED`.
7. If incorrect, at least one comment is added and the declaration status becomes `REJECTED`.

The integration tests confirm that the submission and validation workflows work together correctly using the same repository.

This validation status can later be used by other features that depend on validated declarations.

---

## 7. Observations

The implemented solution follows the separation of responsibilities between controller, service, domain, DTO, and repository.

A relevant design decision was to place the declaration state change rules inside the domain class `DeclarationOfInterests`. This ensures that invalid transitions are not allowed, for example, validating a declaration that is still in `DRAFT` status.

BR21 is enforced in the `DeclarationCommentDTO` constructor and again in the `DeclarationComment` domain constructor, which is used by `DeclarationOfInterests.addComment()`. This prevents invalid comments from being created either through the UI flow or directly through the domain model.

The decision to keep the `REJECTED` status as a final validation outcome is consistent with the idea that corrections should be submitted through a new exceptional declaration.

A possible future improvement would be to add a notification mechanism to inform the Political Agent when their declaration is rejected.