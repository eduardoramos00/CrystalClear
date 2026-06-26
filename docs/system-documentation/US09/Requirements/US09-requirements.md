# US09 - Consult the Integrated Situation of a Political Agent on a Given Date

## 1. Requirements Engineering

### 1.1. User Story Description

As a member of the Ethics Committee, I want to consult the integrated situation of a Political Agent on a given date.

#### 1.1.1 Use Case Diagram
![US09-UCD](svg/use-case-diagram.svg)

---

### 1.2. Customer Specifications and Clarifications

The Ethics Committee is responsible for managing and supervising the Declarations of Interests of political actors and verifying incompatibilities and impediments. The system must provide tools to analyze information from a temporal perspective to detect omissions, inconsistencies, and incompatibilities across different declaration types (initial, regular, and exceptional).

### 1.3. Acceptance Criteria

* **AC1:** The system must allow the consultation of a Political Agent's situation on a specific date.
* **AC2:** The report must only include data from declarations with a "VALIDATED" status.
* **AC3:** The system must handle sections left blank by the Political Agent, as per business rules (BR10).

### 1.4. Found out Dependencies

* **US01:** As a future user, I want to request to be registered (Political Agents must exist in the system).
* **US06:** As a Political Agent, I want to submit a declaration of interests.
* **US08:** As a member of the Ethics Committee, I want to validate a submitted Declaration of Interests.

### 1.5 Input and Output Data

**Input Data:**

**Typed data:**
* Political Agent identification (nationalIdNumber)
* Reference date

**Output Data:**
* Integrated situation report including:
  * **Professional positions:** Public, private, and social positions held.
  * **Incomes:** Support subsidies, dividends, rentals, or other sources.
  * **Assets:** Urban and rural real estate assets.
  * **Business participations:** Quotas, shares, bonds, and government bonds.

### 1.6 System Sequence Diagram (SSD)

1. **Ethics Committee Member** starts the consultation of the integrated situation.
2. **System** requests the Political Agent identification (nationalIdNumber) and the consultation date.
3. **Ethics Committee Member** selects the Political Agent and enters the requested date.
4. **System** presents the integrated situation (Professional Positions, Incomes, Assets, and Business Participations) of the Political Agent for the specified date.

![US009-SSD](SVG/US009-SSD.svg)

### 1.7 Other Relevant Remarks

* **Temporal Accuracy:** The integrated situation reflects the information considered valid on the specified date based on validated declarations.
* **Data Scope:** Following Domain Model v10.0, all financial supports and subsidies are now categorized under the "Income" class.
* **Correction Priority (BR04):** Exceptional declarations used for corrections take precedence over previous declarations for the overlapping period.