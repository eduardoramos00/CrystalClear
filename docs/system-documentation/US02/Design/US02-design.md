# US02 - Accept or Reject Registration Requests

## 3. Design

### 3.1. Rationale

The design is grounded on the interactions identified in the System Sequence Diagram (SSD) and follows GRASP and SOLID patterns to ensure a maintainable and testable implementation in Java.

The Administrator is assumed to be already authenticated before starting this use case. Therefore, authentication is not represented in this design. The authenticated `Administrator` object is injected into the controller at construction time and propagated to the service, enabling traceability of who processed each request (domain model association `RegistrationRequest --> Administrator : processed by >`).

The acceptance criteria introduced in v3.0 of the enunciado (AC1 and AC2) require that after every decision the system sends an email notification to the registrant, using a provider that is selected from a configuration file. To accommodate this without coupling the service layer to a specific provider, the **Strategy** pattern is applied: an `EmailNotificationService` interface abstracts the sending behaviour, and an `EmailServiceFactory` reads the configuration file and returns the correct concrete implementation. This design satisfies the Open/Closed and Dependency Inversion principles — adding a new provider requires only a new implementing class and an entry in the factory, with no changes to the service.

| Interaction ID | Question: Which class is responsible for... | Answer | Justification (with patterns) |
|:--- |:--- |:--- |:--- |
| Step 1 & 2 | ... interacting with the Administrator and presenting all pending registration requests? | `ReviewRequestUI` | **Pure Fabrication**: Manages all user input/output, keeping presentation concerns separated from domain and business logic. |
| Step 3 | ... coordinating the operations of this use case? | `ReviewRequestController` | **Controller**: Acts as a thin facade between the UI and the service layer. Keeps the selected `RegistrationRequest` as internal state between the selection and decision steps. |
| Step 4 | ... retrieving only the registration requests with PENDING status? | `RegistrationRequestRepository` | **Information Expert**: Centralizes persistence and retrieval of `RegistrationRequest` instances; the only class with knowledge of all stored requests. |
| Step 5 | ... presenting the details of the selected request to the Administrator? | `ReviewRequestUI` | **Pure Fabrication**: Formats and displays the request data without embedding presentation logic in the domain. |
| Step 6 | ... collecting the Administrator's decision (approve/reject) and the optional rejection reason? | `ReviewRequestUI` | **Pure Fabrication**: Handles the conditional data-gathering flow — rejection reason is only requested when the decision is REJECT. |
| Step 7 | ... coordinating the approval and rejection business rules? | `ReviewRequestService` | **Pure Fabrication / High Cohesion**: Centralizes orchestration — transitioning request state, enforcing BR03 and BR12, creating the User, persisting the result, and triggering the email notification. Keeps the controller thin. |
| Step 8 | ... transitioning the request status to APPROVED and recording the processing date (BR03)? | `RegistrationRequest.approve()` | **Information Expert**: The domain entity owns its own lifecycle state and is therefore responsible for enforcing its transitions. `processedAt` is set automatically upon approval. |
| Step 9 | ... transitioning the request status to REJECTED, storing the rejection reason, and recording the date (BR12)? | `RegistrationRequest.reject(reason)` | **Information Expert**: `RegistrationRequest` enforces BR12 — it throws `IllegalArgumentException` if the reason is null or blank, preventing an invalid REJECTED state from ever being persisted. |
| Step 10 | ... deciding which `User` subclass to instantiate from the approved request's data (BR03)? | `ReviewRequestService` | **Creator**: The service has the data (the `RegistrationRequest` subclass) and the context to fulfil the creation. It switches on `UserRole` to instantiate the correct subclass (`Citizen`, `Journalist`, `PoliticalAgent`, `Administrator`, `EthicsCommitteeMember`). |
| Step 11 | ... persisting the newly created `User` account? | `UserRepository` | **Information Expert / Pure Fabrication**: Centralizes storage of all active platform users. The service calls it immediately after the User object is built. |
| Step 12 | ... selecting the correct email service provider at runtime (AC2)? | `EmailServiceFactory` | **Factory Method / Protected Variations**: Reads the `email.provider` key from the configuration file and returns the matching `EmailNotificationService` implementation. The service layer is shielded from knowing which concrete provider is active, fulfilling the Dependency Inversion Principle. |
| Step 13 | ... sending the approval notification email to the registrant (AC1)? | `GmailEmailService` or `DeiEmailService` (via `EmailNotificationService`) | **Strategy**: The email-sending behaviour is encapsulated behind the `EmailNotificationService` interface. Swapping providers requires only a change to the configuration file, with no impact on the service. |
| Step 14 | ... sending the rejection notification email with the rejection reason (AC1)? | `GmailEmailService` or `DeiEmailService` (via `EmailNotificationService`) | **Strategy**: Same as above. The rejection notification additionally includes the reason provided by the Administrator, consistent with BR12. |
| Step 15 | ... confirming the outcome of the operation to the UI? | `ReviewRequestController` | **Controller**: Receives the result from the service and relays it to the UI, completing the request/response cycle. |

### Systematization

According to the taken rationale, the conceptual classes promoted to software classes are:

* **`RegistrationRequest`**: Abstract domain entity that owns the lifecycle state machine (PENDING → APPROVED / REJECTED). Enforces BR03 via `approve()` and BR12 via `reject(reason)`.
* **`CitizenRegistrationRequest`**, **`JournalistRegistrationRequest`**, **`PoliticalAgentRegistrationRequest`**, **`AdministratorRegistrationRequest`**, **`EthicsCommitteeRegistrationRequest`**: Concrete subclasses carrying role-specific data used during User creation.
* **`User`**: Abstract domain entity; base for all created platform user accounts.
* **`Citizen`**, **`Journalist`**, **`PoliticalAgent`**, **`Administrator`**, **`EthicsCommitteeMember`**: Concrete User subclasses instantiated upon approval (BR03).
* **`RegistrationRequestStatus`**: Enum defining the three lifecycle states: PENDING, APPROVED, REJECTED.
* **`UserRole`**: Enum used by the service to switch on the correct User subclass to create.

Other software classes (Pure Fabrication) identified:

* **`ReviewRequestUI`**: Presents the pending requests list, collects the Administrator's decision, requests the rejection reason conditionally, and confirms the result.
* **`ReviewRequestController`**: Thin controller; keeps the selected `RegistrationRequest` as internal state between the selection step and the decision step.
* **`ReviewRequestService`**: Orchestrates the full use case — retrieves pending requests, delegates state transitions to the domain, creates the correct User subclass on approval (BR03), persists the result, and dispatches the email notification (AC1) via the injected `EmailNotificationService`.
* **`RegistrationRequestRepository`**: Retrieves pending requests and provides access by index to the selected request.
* **`UserRepository`**: Persists the newly created User account upon approval.

Email notification classes (Pure Fabrication — infrastructure):

* **`EmailNotificationService`** *(interface)*: Defines the contract for sending notifications — `sendApprovalNotification(email, name)` and `sendRejectionNotification(email, name, reason)`. Acts as the **Strategy** interface.
* **`GmailEmailService`**: Concrete Strategy that sends notifications via the Gmail SMTP service.
* **`DeiEmailService`**: Concrete Strategy that sends notifications via the DEI institutional email service.
* **`EmailServiceFactory`**: Reads the `email.provider` key from `config/email.properties` and returns the corresponding `EmailNotificationService` implementation. Instantiated by the controller and injected into `ReviewRequestService`.

---

## 3.2. Sequence Diagram (SD)

> Source: [US02-SD.puml](PUML/US02-SD.puml)

![US02-SD](SVG/US02-SD.svg)

---

## 3.3. Class Diagram (CD)

> Source: [US02-CD.puml](PUML/US02-CD.puml)

![US02-CD](SVG/US02-CD.svg)
