# US03 - List Institutions

## 1. Requirements Engineering

### 1.1. User Story Description

As a Political Agent, I want to list Institutions (Companies, Political Parties, Foundations, Institutes, Associations).

---

### 1.2. Customer Specifications and Clarifications

**From the requirements document:**
- Institutions are entities of the following types: Company, Political Party, Foundation, Institute, Association.

**From client clarification (Forum):**
- Some test data will be provided, but the system should allow creating new institutions via US04. (Q20)

---

### 1.3. Acceptance Criteria

**AC1:** Institutions must be grouped by type and listed alphabetically by name within each group.

---

### 1.5. Input and Output Data

**Input Data:**
- None — the Political Agent triggers the listing action with no parameters.

**Output Data:**
- List of all registered Institutions, grouped by `institutionType` and sorted alphabetically by `name` within each group.
- If no institutions are registered, the system must inform the user accordingly.

---

### 1.6. System Sequence Diagram (SSD)

![US03-SSD](US03_SSD.svg)
