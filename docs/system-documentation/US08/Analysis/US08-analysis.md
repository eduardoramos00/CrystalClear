## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

The relevant domain concepts for this user story are the `EthicsCommitteeMember`, who validates a submitted declaration, the `PoliticalAgent` associated with that declaration, and the `AssetDeclaration` itself.

Since a declaration may contain inconsistencies, the validation process must also support the creation of `DeclarationComment` instances, identifying the affected section of the declaration (represented by the `DeclarationSection` enum) and describing the issue.

![US08-DM](DM/US08-DM.svg)

---

### 2.2. Other Remarks

The main concept in this user story is `AssetDeclaration`, which represents a declaration submitted by a `PoliticalAgent` and later analysed by an `EthicsCommitteeMember`.

Each `AssetDeclaration` has a status that reflects its validation state, which may change from `SUBMITTED` to either `VALIDATED` or `NEEDS_CORRECTION`.

The validation process is performed manually by an `EthicsCommitteeMember`, who analyses the declaration and decides the appropriate outcome.

If inconsistencies are found, one or more `DeclarationComment` instances must be created, each identifying the affected section of the declaration (via `DeclarationSection`) and providing a descriptive comment.

Each `DeclarationComment` is associated with the `AssetDeclaration` being validated and is written by the `EthicsCommitteeMember` responsible for the validation.

At any given time, only one `EthicsCommitteeMember` is responsible for validating a specific declaration.

Only declarations with status `SUBMITTED` can be validated.

The validation process does not modify the contents of the declaration; it only evaluates it and updates its status and associated comments.