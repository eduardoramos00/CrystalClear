# US06 - Submit a Declaration of Interests

## 3. Design

### 3.1. Rationale

The design is grounded on the interactions identified in the System Sequence Diagram (SSD) and follows the GRASP and SOLID patterns to ensure a maintainable and testable implementation in Java.

The Political Agent is assumed to be already authenticated before starting this use case. The declaration is structured using **Sections** that contain **Items**, as per the domain model. The five sections are: `ProfessionalPositionSection`, `IncomeSection`, `AssetSection`, `BusinessParticipationSection`, and `HouseholdSection` (new in Sprint 3, per AC1).

The flow now begins with the selection of the **Mandate** to which the declaration pertains, followed by optional **import of data from a previous declaration** (AC2), allowing the agent to reuse existing items and only add or close entries that have changed. Finally, the declaration type is enforced according to AC3: the first declaration for a mandate must be INITIAL; EXCEPTIONAL declarations must reference the declaration being amended or state the reason for the amendment.

| Interaction ID | Question: Which class is responsible for… | Answer | Justification (with patterns) |
|:--- |:--- |:--- |:--- |
| Step 1 | … retrieving the list of mandates for the authenticated political agent? | MandateRepository | **Information Expert / Pure Fabrication**: Centralises persistence and retrieval of Mandate instances filtered by agent. |
| Step 2 | … interacting with the actor and collecting mandate selection, declaration type, reference year, and submission date? | SubmitDeclarationUI | **Pure Fabrication**: Manages all user input/output interactions, keeping presentation concerns separated from domain logic. |
| Step 3 | … retrieving previous declarations for the selected mandate? | DeclarationOfInterestsRepository | **Information Expert / Pure Fabrication**: Provides filtered access to previously submitted declarations by mandate. |
| Step 4 | … importing items from a previously selected declaration? | DeclarationSubmissionService | **Pure Fabrication / High Cohesion**: Encapsulates the import logic, building the `ImportedItemsDTO` from the selected declaration without persisting anything yet. |
| Step 5 | … coordinating the use case operations? | SubmitDeclarationController | **Controller**: Orchestrates the flow between the UI, repositories, service, and domain entities. |
| Step 6 | … retrieving institutions and functions needed for input? | InstitutionRepository / FunctionRepository | **Information Expert / Pure Fabrication**: Centralises persistence and retrieval of Institution and Function instances. |
| Step 7 | … preparing and validating the declaration before confirmation? | DeclarationSubmissionService | **Pure Fabrication / High Cohesion**: Centralises validation logic (dates, business-participation rules, percentage-stake rules, declaration type rules) and builds the in-memory declaration. |
| Step 8 | … creating the DeclarationOfInterests entity? | DeclarationSubmissionService | **Creator / Pure Fabrication**: Has the necessary declaration data and coordinates the creation of the in-memory declaration before confirmation. |
| Step 9 | … creating each Section and adding it to the declaration? | DeclarationOfInterests | **Creator / Information Expert**: Owns and manages its five sections, including the new HouseholdSection. |
| Step 10 | … creating Items and adding them to the correct Section? | Each concrete Section (e.g. HouseholdSection) | **Creator / Information Expert**: Each section owns its items and is responsible for adding them. |
| Step 11 | … presenting the declaration summary before confirmation? | SubmitDeclarationUI | **Pure Fabrication**: Formats and displays the prepared summary via DeclarationSummaryDTO. |
| Step 12 | … finalising submission (setting status to SUBMITTED)? | DeclarationSubmissionService | **Pure Fabrication / High Cohesion**: Finalises the prepared declaration by changing its status to SUBMITTED and returns it to the controller. |
| Step 13 | … associating the saved declaration with the Political Agent? | PoliticalAgent | **Information Expert**: The PoliticalAgent owns its declarations. |
| Step 14 | … persisting the submitted declaration? | DeclarationOfInterestsRepository | **Information Expert / Pure Fabrication**: Centralises persistence of DeclarationOfInterests. |
| Step 15 | … transferring the result back to the UI? | DeclarationSummaryDTO | **Data Transfer Object (DTO)**: Encapsulates the result without exposing domain internals. |

### Systematization

According to the taken rationale, the conceptual classes promoted to software classes are:

* **PoliticalAgent** – Domain entity representing the political actor who submits the declaration.
* **Mandate** – Domain entity representing the mandate to which the declaration pertains; selected by the agent at the start of the flow.
* **DeclarationOfInterests** – Domain entity representing the declaration of interests.
* **ProfessionalPositionSection / ProfessionalPositionItem** – Section and items for public, private, or social positions held.
* **IncomeSection / IncomeItem** – Section and items for declared income entries.
* **AssetSection / AssetItem / RealEstate / Vehicle** – Section and items for declared assets (real estate with URBAN/RURAL type; vehicles with CAR/BOAT/AIRCRAFT/OTHER type).
* **BusinessParticipationSection / BusinessParticipationItem** – Section and items for financial participations.
* **HouseholdSection / FamilyMember** – *(New — AC1)* Section and items for the household declaration, including partner, descendants, and any other family members the agent wishes to declare.
* **Institution** – Used in professional positions, income, and business participations.
* **Function** – Represents the function performed in a professional position.
* **Municipality / Parish** – Represent geographic location of real estate assets.

Other software classes (Pure Fabrication) identified:

* **SubmitDeclarationUI** – Collects declaration data, manages mandate selection, handles the import flow, presents the summary, and shows the final result.
* **SubmitDeclarationController** – Coordinates the use case, including retrieving mandates, previous declarations, and triggering the import.
* **DeclarationSubmissionService** – Creates and prepares the declaration in memory, imports data from a previous declaration, validates business rules, generates the summary, and finalises the submission status.
* **MandateRepository** – Provides access to Mandate data filtered by political agent.
* **InstitutionRepository** – Provides access to Institution data, including company-only filtering.
* **FunctionRepository** – Provides access to Function data.
* **DeclarationOfInterestsRepository** – Stores submitted declarations and provides retrieval by mandate for the import flow.
* **DeclarationSummaryDTO** – Transfers the prepared summary and final submission result to the UI; now includes `familyMembers`.
* **ImportedItemsDTO** – *(New — AC2)* Transfers pre-filled item data from a previously selected declaration to the UI so the agent can review, add, or close items before confirming the new declaration.

---

## 3.2. Sequence Diagram (SD)

![US06-SD](SVG/US06-SD.svg)

---

## 3.3. Class Diagram (CD)

![US06-CD](SVG/US06-CD.svg)
