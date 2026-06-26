# US27 - Assess a Complaint (Ethics Committee)

## 3. Design

### 3.1. Rationale

The design follows the same layered architecture used throughout the project (UI → Controller → Service → Domain → Repository) and applies GRASP and SOLID patterns to ensure correctness and maintainability.

The Ethics Committee Member is assumed to be already authenticated. The authenticated `EthicsCommitteeMember` object is injected into the controller at construction time and forwarded to the service so that the identity of the assessor is recorded on the `Complaint` entity (traceability).

The three business rules (BR25–BR27) are enforced exclusively inside `Complaint.assess()`, keeping the constraint logic in the domain entity that owns the data — consistent with the **Information Expert** pattern and the approach used in `RegistrationRequest.approve()` / `reject()` (US02) and `DeclarationOfInterests.validate()` (US08).

| Interaction ID | Question: Which class is responsible for… | Answer | Justification (with patterns) |
|:--- |:--- |:--- |:--- |
| Step 1 & 2 | … presenting the list of non-closed complaints to the Member? | `AssessComplaintUI` | **Pure Fabrication**: Manages all input/output, keeping presentation separate from domain logic. |
| Step 3 | … coordinating the operations of this use case? | `ComplaintAssessmentController` | **Controller**: Acts as a thin facade between the UI and the service layer; holds the selected `Complaint` as internal state between steps. |
| Step 4 | … retrieving all non-closed complaints? | `ComplaintAssessmentService` | **Information Expert / Pure Fabrication**: Delegates to the repository and filters by status, centralising query logic. |
| Step 5 | … presenting the full details of the selected complaint? | `AssessComplaintUI` | **Pure Fabrication**: Formats and displays complaint data without embedding presentation in the domain. |
| Step 6 | … collecting the assessment result and the optional reason? | `AssessComplaintUI` | **Pure Fabrication**: Handles the conditional input flow — reason is only requested when result is INVALID. |
| Step 7 | … orchestrating the assessment operation? | `ComplaintAssessmentService` | **Pure Fabrication / High Cohesion**: Delegates state transition to the domain entity, passes the assessor identity, and ensures the repository reflects the updated state. |
| Step 8 | … enforcing BR25 (only OPEN/UNDER\_REVIEW), BR26 (reason if INVALID), and BR27 (status → CLOSED)? | `Complaint.assess()` | **Information Expert**: The domain entity owns its own lifecycle state machine and is therefore responsible for enforcing all transitions atomically. |
| Step 9 | … confirming the outcome to the UI? | `ComplaintAssessmentController` | **Controller**: Receives the result from the service and relays it to the UI. |

### Systematization

Conceptual classes promoted to software classes:

* **`Complaint`**: Domain entity. Extended with `assessmentResult`, `assessmentReason`, `assessedBy`, and `assessedAt` fields. The new `assess(result, reason, member)` method enforces BR25–BR27 atomically.
* **`ComplaintAssessmentResult`**: Enum — VALID / INVALID.
* **`ComplaintStatus`**: Enum — OPEN / UNDER\_REVIEW / CLOSED (already existed).
* **`EthicsCommitteeMember`**: Domain entity; its reference is stored on the `Complaint` for traceability.

Other software classes (Pure Fabrication):

* **`AssessComplaintUI`**: Lists non-closed complaints, shows details, collects the result and reason, confirms the outcome.
* **`ComplaintAssessmentController`**: Thin controller; keeps the selected `Complaint` as internal state between the selection step and the assessment step.
* **`ComplaintAssessmentService`**: Retrieves non-closed complaints and delegates the assessment to `Complaint.assess()`.
* **`ComplaintRepository`**: Provides `findAll()` (already existed); no structural changes needed since the domain object is stored by reference.

---

## 3.2. Sequence Diagram (SD)

> Source: [US27-SD.puml](PUML/US27-SD.puml)

![US27-SD](SVG/US27-SD.svg)

---

## 3.3. Class Diagram (CD)

> Source: [US27-CD.puml](PUML/US27-CD.puml)

![US27-CD](SVG/US27-CD.svg)
