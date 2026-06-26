# US08 - Validate a Submitted Declaration of Interests

## 1. Requirements Engineering

### 1.1 User Story Description

US08 - As a member of the Ethics Committee, I want to validate a submitted Declaration of Interests.

---

### 1.2 Customer Specifications and Clarifications

**From the requirements document:**
- Members of the Ethics Committee are responsible for supervising Declarations of Interests submitted by Political Agents.
- A submitted declaration must be analysed in order to verify whether it is correct or whether it contains inconsistencies that require comments.
- When the declaration is correct, it is validated.
- When the declaration is incorrect, the section with inconsistencies must be commented.

---

**From client clarification:**
- Only one member of the Ethics Committee is responsible for assessing a given declaration at any time.
- If a declaration is rejected, it remains permanently in the `REJECTED` status and cannot be reopened; a new EXCEPTIONAL declaration must be submitted instead.

---

**Team interpretation:**
- The purpose of this user story is to support the **review and validation workflow** of submitted declarations.
- The Ethics Committee member must first consult the selected declaration and then decide between two outcomes:
  - the declaration is correct and becomes `VALIDATED`;
  - the declaration contains inconsistencies and becomes `NEEDS_CORRECTION`.
- When the second outcome occurs, the system must create one or more `DeclarationComment` records to document the problems detected.
- Comments are not generic notes; they are part of the validation process and must be linked both to the declaration being analysed and to the Ethics Committee member who wrote them.
- This user story focuses on the validation and correction workflow only. Although the domain model also includes the `REJECTED` status, that status is not considered part of the main operational flow of this user story.

### 1.3 Acceptance Criteria

**AC1:** The Ethics Committee member must be authenticated in the system.

**AC2:** The Ethics Committee member must be able to consult submitted declarations before validating them.

**AC3:** If the declaration is correct, its status must be updated to **VALIDATED**.

**AC4:** If inconsistencies are found, the declaration status must be updated to **NEEDS_CORRECTION**.

**AC5:** When inconsistencies are found, the Ethics Committee member must indicate the affected section and provide a comment describing the issue.

**AC6:** The validation process must be associated with the Ethics Committee member who performed it.

---

### 1.4 Found out Dependencies

- **US06**, since the Declaration of Interests must be submitted by a Political Agent before it can be validated.

---

### 1.5 Input and Output Data

#### Input Data

**Typed data:**
- selected declaration
- validation decision (VALIDATED / NEEDS_CORRECTION)

**If inconsistencies are found:**
- section (INCOME / POSITIONS_HELD / REAL_ESTATE_ASSETS / SHAREHOLDINGS)
- comment text

---

#### Output Data

- display of the selected declaration
- confirmation of validation result
- updated declaration status (VALIDATED / NEEDS_CORRECTION)

---

### 1.6 System Sequence Diagram (SSD)

![US08-SSD](SVG/US008-SSD.svg)

---

### 1.7 Other Relevant Remarks

- Only declarations with status **SUBMITTED** can be validated.
- After validation, the declaration status must be updated to either **VALIDATED** or **NEEDS_CORRECTION**.
- If inconsistencies are found, a `DeclarationComment` must be created, indicating the affected section and the corresponding comment.
- Each `DeclarationComment` is associated with the `AssetDeclaration` being validated and must be written by an `EthicsCommitteeMember`.
- At any given time, only one `EthicsCommitteeMember` is responsible for validating a specific declaration.

---

**Additional considerations:**
- The validation process does not modify the contents of the declaration; it only evaluates and annotates it.
- Multiple comments may be created for the same declaration if inconsistencies are found in different sections.
- Although the domain model includes a `REJECTED` status, this user story focuses only on validation and correction scenarios. A rejected declaration is considered a final state and requires the submission of a new EXCEPTIONAL declaration.At any given time, only one `EthicsCommitteeMember` is responsible for validating a specific declaration.