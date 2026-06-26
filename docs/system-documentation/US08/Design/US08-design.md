# US08 - Validate a Submitted Declaration of Interests

## 3. Design

### 3.1. Rationale

The design is grounded on the interactions identified in the System Sequence Diagram (SSD) and follows the GRASP and SOLID patterns to ensure a maintainable and testable implementation in Java.

| Interaction ID | Question: Which class is responsible for... | Answer | Justification (with patterns) |
|:--- |:--- |:--- |:--- |
| Step 1 & 2 | ... interacting with the actor and presenting the submitted declarations available for validation? | ValidateDeclarationUI | **Pure Fabrication**: Manages all user input/output interactions, keeping presentation concerns separated from domain logic. |
| Step 3 | ... coordinating the use case operations? | ValidateDeclarationController | **Controller**: Orchestrates the flow between the UI, repository, service, and domain entities. |
| Step 4 | ... retrieving declarations with status SUBMITTED? | DeclarationOfInterestsRepository | **Information Expert / Pure Fabrication**: Centralizes access to `DeclarationOfInterests` instances pending validation. |
| Step 5 | ... retrieving the selected declaration details, including its sections and items? | DeclarationOfInterestsRepository | **Information Expert**: Finds and returns the selected `DeclarationOfInterests` with all its composed sections and items. |
| Step 6 | ... presenting the declaration details to the actor? | ValidateDeclarationUI | **Pure Fabrication**: Displays the declaration data so the Ethics Committee Member can review each section and its items. |
| Step 7 | ... collecting the validation decision from the actor? | ValidateDeclarationUI | **Pure Fabrication**: Collects the actor’s validation decision without assigning decision-making behaviour to a domain entity. |
| Step 8 | ... validating a correct declaration and associating the responsible Ethics Committee Member? | DeclarationValidationService / DeclarationOfInterests | **Pure Fabrication / Information Expert / High Cohesion**: The service coordinates the validation process, while `DeclarationOfInterests` updates its own status and validator. |
| Step 9 | ... creating a `DeclarationComment` that targets a specific `Section` or `Item`? | DeclarationOfInterests | **Creator / Information Expert**: `DeclarationOfInterests` owns `DeclarationComment` instances by composition and is therefore responsible for adding them. BR21 is enforced: a comment must refer to either a `Section` or a specific `Item`, but not both simultaneously. |
| Step 10 | ... rejecting a declaration with inconsistencies after at least one comment has been added? | DeclarationValidationService / DeclarationOfInterests | **Pure Fabrication / Information Expert / High Cohesion**: The service coordinates the rejection and ensures the declaration is in a valid state to be rejected, while `DeclarationOfInterests` updates its own status and validator. |
| Step 11 | ... associating each comment with the Ethics Committee Member who wrote it? | DeclarationComment | **Information Expert**: `DeclarationComment` stores the author responsible for writing the comment. |
| Step 12 | ... returning the validation result to the UI? | ValidationResultDTO | **Data Transfer Object**: Encapsulates the validation result without exposing unnecessary domain internals to the UI. |
| Step 13 | ... presenting the validation result and the updated declaration with comments to the actor? | ValidateDeclarationUI | **Pure Fabrication**: Formats and displays the final validation result. When the declaration is rejected, it also displays the updated declaration with the inserted comments. |

### Systematization

The Ethics Committee Member is assumed to be already authenticated before starting this use case. Therefore, authentication validation is not represented in this design. The authenticated `EthicsCommitteeMember` is obtained from the current session and used as the responsible validator and comment author.

According to the taken rationale, the conceptual classes promoted to software classes are:

* **EthicsCommitteeMember**: Domain entity representing the actor responsible for validating submitted declarations and writing comments.
* **DeclarationOfInterests**: Domain entity representing the declaration of interests being validated. It is responsible for updating its validation status, storing the validator, and adding comments.
* **DeclarationComment**: Domain entity representing a comment written on a specific `Section` or `Item` with an identified inconsistency.
* **PoliticalAgent**: Domain entity representing the political agent who submitted the declaration.
* **Section**: Abstract domain entity; concrete subtypes (`ProfessionalPositionSection`, `IncomeSection`, `AssetSection`, `BusinessParticipationSection`) group related items inside a declaration.
* **Item**: Abstract domain entity; concrete subtypes hold the actual declared data that may be commented on.

Other software classes, identified as Pure Fabrication, are:

* **ValidateDeclarationUI**: Presents submitted declarations, collects the validation decision and comments, displays the validation result, and displays the updated declaration with comments when the declaration is rejected.
* **ValidateDeclarationController**: Coordinates the use case and keeps the selected declaration during the validation flow.
* **DeclarationValidationService**: Coordinates validation rules, status updates, comment processing, and result creation, delegating domain changes to `DeclarationOfInterests`.
* **DeclarationOfInterestsRepository**: Retrieves submitted declarations and the selected declaration.
* **ValidationResultDTO**: Transfers the validation result to the UI.
* **DeclarationCommentDTO**: Temporarily transfers inconsistency comment data from the UI to the service before domain `DeclarationComment` objects are created.

---

## 3.2. Sequence Diagram (SD)

![US08-SD](SVG/US08-SD.svg)

---

## 3.3. Class Diagram (CD)

![US08-CD](SVG/US08-CD.svg)