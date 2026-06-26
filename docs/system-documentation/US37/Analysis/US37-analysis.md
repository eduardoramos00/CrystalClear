# US37 - Export Declaration Data to Entities and Relationships CSV

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

This User Story focuses on extracting family relationship data from VALIDATED Declarations of Interests and exporting it to two CSV files — one for entities, one for relationships — following the formats required by US19 and US20 for the heterogeneous network graph.

![US37-DM](SVG/US37-DM.svg)

### 2.2. Other Remarks

#### 2.2.1. Data Source

Only declarations with status **VALIDATED** are used as the export source. This guarantees data integrity — only Ethics Committee-approved declarations contribute to the network graph. The full collection of validated declarations across all political agents in the system is processed, enabling transitive inference chains that span multiple agents.

#### 2.2.2. Entity Extraction

Each export run produces two types of person entities:

* **Political Agents** — identified by their `nationalIdNumber`. One entity row per unique agent found across all validated declarations.
* **Family Members** — identified by a generated ID based on the agent's ID and the member's name. One row per declared family member.

The entity CSV format follows US19:
```
id, type, startDate, endDate, name, birthDate, nationality
```

#### 2.2.3. Relationship Extraction and Inference (AC1 — BR28)

Three categories of relationships are produced:

1. **Declared relationships** — directly from the `HouseholdSection` of each declaration. Each `FamilyMember` contributes one `relativeOf` row.

2. **Inferred relationships** — derived by applying three inference rules:

   | Rule | Description | Example |
   |:--- |:--- |:--- |
   | **Symmetric** | SPOUSE(A, B) ⟹ SPOUSE(B, A); SIBLING(A, B) ⟹ SIBLING(B, A) | If Agent A has SPOUSE B, then B has SPOUSE A |
   | **Inverse** | CHILD(A, B) ⟹ PARENT(B, A); GRANDCHILD(A, B) ⟹ GRANDPARENT(B, A) | If Agent A declares CHILD B, then B is PARENT of A |
   | **Transitive** | CHILD(A, B) ∧ CHILD(B, C) ⟹ GRANDPARENT(A, C) | If A→CHILD→B and B→CHILD→C, then A→GRANDPARENT→C |

3. **Deduplication** — inferred relationships that coincide with already-declared ones are suppressed.

The relationship CSV format follows US20:
```
id, type, startDate, endDate, entity1, entity2, weight
```

#### 2.2.4. Impact on Existing Architecture

This use case is a **read-only export** — no domain state is modified. The service reads from `DeclarationOfInterestsRepository`, applies the inference algorithm in memory, and writes two CSV files to disk. The pattern follows the existing `ExportDeclarationDatasetService` (US24) and `ExportHoldingsDatasetService` (US25).

The inference logic is encapsulated in a dedicated `FamilyRelationshipInferenceService` to keep it testable and separate from I/O concerns.
