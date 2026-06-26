# US09 - Consult the Integrated Situation of a Political Agent on a Given Date

## 3. Design

### 3.1. Rationale

The design is grounded on the interactions identified in the System Sequence Diagram (SSD) and follows GRASP and SOLID patterns to ensure a maintainable and testable implementation in Java.

| Interaction ID | Question: Which class is responsible for... | Answer | Justification (with patterns) |
|:--- |:--- |:--- |:--- |
| Step 1 & 2 | ... interacting with the Ethics Committee Member and requesting the Political Agent identification and the reference date? | `ConsultIntegratedSituationUI` | **Pure Fabrication**: Manages all user input/output interactions, keeping presentation concerns separated from domain and business logic. |
| Step 3 | ... coordinating the operations of this use case? | `ConsultIntegratedSituationController` | **Controller**: Orchestrates the flow between the UI and the service/repository layers. Calls both repositories and then delegates computation to the service. |
| Step 4 | ... retrieving the specific Political Agent by their national ID number? | `PoliticalAgentRepository` | **Information Expert / Pure Fabrication**: Centralizes persistence and retrieval of `PoliticalAgent` instances; the only class with knowledge of all stored agents. |
| Step 5 | ... retrieving only the declarations with status VALIDATED for the selected agent (AC2)? | `DeclarationOfInterestsRepository` | **Information Expert**: Centralizes access to `DeclarationOfInterests` instances; responsible for filtering by agent and by status. |
| Step 6 | ... applying the BR04 correction priority logic and building a temporal snapshot of active items? | `IntegratedSituationService` | **Pure Fabrication / High Cohesion**: A dedicated service isolates the complex temporal filtering and correction priority logic, keeping both the controller and the domain classes clean and focused. |
| Step 7 | ... determining which `ProfessionalPositionItem` and `IncomeItem` instances are active on the reference date? | `IntegratedSituationService` | **Information Expert**: Reads the `startDate` and `endDate` attributes of each item (null `endDate` means still active — BR05 / BR09) and applies the date range check. |
| Step 8 | ... determining which `AssetItem` instances (RealEstate, Vehicle, Stock) are active on the reference date? | `IntegratedSituationService` | **Information Expert**: Reads the `acquisitionDate` attribute of each `AssetItem` subclass and includes it if `acquisitionDate <= referenceDate`. |
| Step 9 | ... applying the correction priority defined by BR04? | `IntegratedSituationService` | **Information Expert**: Traverses the `corrects` self-association on `DeclarationOfInterests` — when an EXCEPTIONAL declaration corrects another, the corrected declaration is excluded from the snapshot. |
| Step 10 | ... transporting the aggregated result (active positions, incomes, assets, participations, and family members) to the UI without exposing domain internals? | `IntegratedSituationDTO` | **Data Transfer Object (DTO)**: Encapsulates the five result lists, decoupling the UI from the domain structure. |
| Step 11 | ... presenting the integrated situation report to the Ethics Committee Member? | `ConsultIntegratedSituationUI` | **Pure Fabrication**: Formats and displays the DTO data, organized by the five declaration sections. |

### Systematization

According to the taken rationale, the conceptual classes promoted to software classes are:

* **`PoliticalAgent`**: Domain entity representing the political actor whose integrated situation is being consulted.
* **`DeclarationOfInterests`**: Domain entity containing the declared data, organized into five sections. The `corrects` self-association (BR04) and `status` attribute (AC2) are central to this use case.
* **`Section`**: Abstract domain entity; concrete subtypes (`ProfessionalPositionSection`, `IncomeSection`, `AssetSection`, `BusinessParticipationSection`, `HouseholdSection`) group the declared items.
* **`Item`**: Abstract domain entity; concrete subtypes hold the declared data with temporal attributes used for filtering (`startDate`, `endDate`, `acquisitionDate`).
* **`FamilyMember`**: Concrete subtype of `Item`; represents a household member declared in the household section.
* **`AssetItem`**: Abstract subtype of `Item`; concrete subtypes `RealEstate`, `Vehicle`, and `Stock` carry asset-specific data. `RealEstate` links to `Municipality` and optionally `Parish`.
* **`DeclarationStatus`**: Enum; only VALIDATED declarations are considered (AC2).
* **`AssetDeclarationType`**: Enum; EXCEPTIONAL type is used to identify correcting declarations (BR04).

Other software classes (Pure Fabrication) identified:

* **`ConsultIntegratedSituationUI`**: Collects the nationalIdNumber and reference date, and presents the integrated situation report organized by section.
* **`ConsultIntegratedSituationController`**: Coordinates the use case — retrieves the agent and their validated declarations, then delegates snapshot generation to the service.
* **`IntegratedSituationService`**: Applies BR04 correction priority, filters items by the reference date across all five section types, and produces the result.
* **`PoliticalAgentRepository`**: Retrieves the selected `PoliticalAgent` by national ID.
* **`DeclarationOfInterestsRepository`**: Retrieves all VALIDATED declarations for the selected agent.
* **`IntegratedSituationDTO`**: Transfers the five active-item lists (positions, incomes, assets, participations, family members) from the service to the UI.

---

## 3.2. Sequence Diagram (SD)

> Source: [US09-SD.puml](PUML/US09-SD.puml)

![US09-SD](SVG/US09-SD.svg)

---

## 3.3. Class Diagram (CD)

> Source: [US09-CD.puml](PUML/US09-CD.puml)

![US09-CD](SVG/US09-CD.svg)