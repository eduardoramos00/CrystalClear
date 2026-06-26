# US37 - Export Declaration Data to Entities and Relationships CSV

## 1. Requirements Engineering

### 1.1. User Story Description

As a Product Owner, I want to extract information from the Declaration of Interests and export it to a .csv file, following the needs implied in US19 and US20.

### 1.2. Customer Specifications and Clarifications

The Transparency Portal must be able to export its data in a machine-readable format suitable for ingestion into the heterogeneous and multi-relational network graph (US19/US20). The export covers two CSV files:

* **Entities CSV** — one row per node in the graph: political agents and their declared family members as person entities.
* **Relationships CSV** — one row per edge: the family relationships declared in the Household Section of each VALIDATED declaration, augmented by automatically inferred relationships.

The inference rules that must be applied are:

* **Symmetric** (e.g., SPOUSE): if A is the SPOUSE of B, then B is also the SPOUSE of A.
* **Inverse** (e.g., CHILD ↔ PARENT, GRANDCHILD ↔ GRANDPARENT, SIBLING ↔ SIBLING): if A declares B as CHILD, then B has a PARENT relationship to A.
* **Transitive** (e.g., GRANDPARENT as parent of parent): if A declares B as CHILD, and B is registered in the system as a Political Agent who declares C as CHILD, then A has a GRANDPARENT relationship to C.

Only VALIDATED declarations are considered as source data.

### 1.3. Acceptance Criteria

* **AC1:** Based on the information in the Declarations of Interest, a family relationship must be inferred for each of the following types:
  * Symmetric relationship (e.g., spouse — if A is spouse of B, then B is spouse of A);
  * Inverse relationship (e.g., childOf vs parentOf — if A declares B as CHILD, B has PARENT to A);
  * Transitive relationship (e.g., grandmother as parent of parent — if A→CHILD→B and B→CHILD→C, then A→GRANDPARENT→C).

### 1.4. Found out Dependencies

* **US06:** Declarations of Interests are submitted by Political Agents including household section with family members — US37 reads this data as its source.
* **US08:** Only VALIDATED declarations are exported — depends on the validation step performed by the Ethics Committee.
* **US19:** Defines the entity CSV format to be followed by the export.
* **US20:** Defines the relationship CSV format and relationship types to be followed by the export.

### 1.5. Input and Output Data

**Input Data:**

* **Typed data:**
  * Target path for the entities CSV file (default: `data/entities.csv`)
  * Target path for the relationships CSV file (default: `data/relationships.csv`)

**Output Data:**
* Entities CSV file with all person entities derived from VALIDATED declarations
* Relationships CSV file with all declared and inferred family relationships
* Row counts reported on screen upon completion

### 1.6. System Sequence Diagram (SSD)

1. **Product Owner** starts the export process.
2. **System** requests the target paths for both output files (or accepts defaults).
3. **Product Owner** confirms or provides custom paths.
4. **System** processes all VALIDATED declarations, extracts entities and relationships, applies inference rules (AC1), and writes both CSV files.
5. **System** reports the number of entity and relationship rows written and confirms success.

![US37-SSD](SVG/US37-SSD.svg)

### 1.7. Other Relevant Remarks

* **Inference scope:** Only family relationships declared in the Household Section of VALIDATED declarations are processed. The inference runs over the full set of declarations in the system (all agents) to enable transitive chains.
* **Entities CSV format** (following US19): `id, type, startDate, endDate, name, birthDate, nationality`
* **Relationships CSV format** (following US20): `id, type, startDate, endDate, entity1, entity2, weight`
* **Deduplication:** Inferred relationships that duplicate a declared one are suppressed.
* **Persistence:** The export is a read-only operation — no domain state is changed.
