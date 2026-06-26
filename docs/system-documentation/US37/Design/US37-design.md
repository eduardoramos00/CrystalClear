# US37 - Export Declaration Data to Entities and Relationships CSV

## 3. Design

### 3.1. Rationale

The design follows the same export architecture established in US24 (`ExportDeclarationDatasetService`) and US25 (`ExportHoldingsDatasetService`). The inference logic is deliberately isolated in a dedicated `FamilyRelationshipInferenceService` to keep it unit-testable without I/O dependencies, following the **Single Responsibility Principle**.

The three inference rules (symmetric, inverse, transitive) are implemented as pure functions that operate on an in-memory set of relationship records, producing a deduplicated output set.

| Interaction ID | Question: Which class is responsible for… | Answer | Justification (with patterns) |
|:--- |:--- |:--- |:--- |
| Step 1 & 2 | … interacting with the Product Owner and requesting output file paths? | `ExportFamilyNetworkUI` | **Pure Fabrication**: Manages all input/output, keeping presentation concerns separate from export logic. |
| Step 3 | … coordinating the export operation? | `ExportFamilyNetworkController` | **Controller**: Thin facade between the UI and the service; receives paths and triggers export. |
| Step 4 | … retrieving all VALIDATED declarations? | `DeclarationOfInterestsRepository` | **Information Expert**: Centralizes access to all declarations; filtered by VALIDATED status in the service. |
| Step 5 | … extracting entity rows from declarations? | `ExportFamilyNetworkService` | **Pure Fabrication / High Cohesion**: Walks declarations, collects unique agents and family members, and builds the entities CSV content. |
| Step 6 | … extracting declared relationship rows? | `ExportFamilyNetworkService` | **Information Expert**: Reads the `HouseholdSection` of each declaration and maps each `FamilyMember` to a `relativeOf` row. |
| Step 7 | … applying the three inference rules (BR28)? | `FamilyRelationshipInferenceService` | **Pure Fabrication / Single Responsibility**: Encapsulates all inference logic independently of I/O. Symmetric, inverse, and transitive rules are applied as pure transformations on a relationship record list. |
| Step 8 | … deduplicating the inferred relationships? | `FamilyRelationshipInferenceService` | **Information Expert**: Operates on the full set of declared + inferred relationships and removes duplicates before returning the final list. |
| Step 9 | … writing both CSV files to disk? | `ExportFamilyNetworkService` | **Creator**: Owns the CSV content and is therefore responsible for writing it to the target paths. |
| Step 10 | … reporting row counts to the UI? | `ExportFamilyNetworkController` | **Controller**: Receives the export result from the service and relays it to the UI. |

### Systematization

Conceptual classes used (already existed):

* **`DeclarationOfInterests`**: Domain entity providing access to the Household Section.
* **`HouseholdSection`**: Container for `FamilyMember` items.
* **`FamilyMember`**: Domain value object with name, birth date, and relationship type.
* **`FamilyRelationshipType`**: Enum — SPOUSE, CHILD, PARENT, SIBLING, GRANDCHILD, GRANDPARENT, OTHER.
* **`PoliticalAgent`**: Source of agent identity (`nationalIdNumber`).

Other software classes (Pure Fabrication):

* **`ExportFamilyNetworkUI`**: Prompts for file paths (with defaults), triggers export, displays row counts.
* **`ExportFamilyNetworkController`**: Thin controller; delegates to the service.
* **`ExportFamilyNetworkService`**: Reads all validated declarations, extracts entities and declared relationships, delegates inference to `FamilyRelationshipInferenceService`, and writes the two CSV files.
* **`FamilyRelationshipInferenceService`**: Pure inference engine. Takes a list of declared relationship records and returns the full set (declared + inferred, deduplicated). No I/O dependencies.

---

## 3.2. Sequence Diagram (SD)

> Source: [US37-SD.puml](PUML/US37-SD.puml)

![US37-SD](SVG/US37-SD.svg)

---

## 3.3. Class Diagram (CD)

> Source: [US37-CD.puml](PUML/US37-CD.puml)

![US37-CD](SVG/US37-CD.svg)
