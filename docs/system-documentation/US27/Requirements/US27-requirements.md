# US27 - Assess a Complaint (Ethics Committee)

## 1. Requirements Engineering

### 1.1. User Story Description

As a Member of the Ethics Committee, I want to assess a complaint, which may be classified as valid or invalid; in the latter case, a reason or explanation must be provided.

### 1.2. Customer Specifications and Clarifications

The Ethics Committee is responsible for managing and supervising the Declarations of Interests of political agents, as well as verifying incompatibilities, impediments, and possible violations of the rules of conduct and civility. Complaints submitted by citizens (US12) require a formal assessment by a member of the Ethics Committee. Each assessment must record whether the complaint is valid or invalid, and — if invalid — the reason why.

### 1.3. Acceptance Criteria

* **AC1:** The Ethics Committee Member must be able to classify a complaint as either **VALID** or **INVALID**.
* **AC2:** If the assessment result is **INVALID**, a reason or explanation must be provided (mandatory).

### 1.4. Found out Dependencies

* **US12:** As a citizen, I want to make a complaint about a political agent in a specific role and on a specific date — US27 assesses the complaints submitted via US12.

### 1.5. Input and Output Data

**Input Data:**

* **Selected data:**
  * Complaint to assess (from the list of non-closed complaints)
  * Assessment result (VALID or INVALID)
* **Typed data:**
  * Assessment reason (mandatory if result is INVALID)

**Output Data:**
* Confirmation that the complaint was assessed and closed

### 1.6. System Sequence Diagram (SSD)

1. **Ethics Committee Member** starts the complaint assessment process.
2. **System** presents the list of all non-closed complaints.
3. **Member** selects a complaint.
4. **System** presents the full details of the selected complaint and requests the assessment result.
5. **Member** selects the result (VALID or INVALID).
6. **System** requests the assessment reason if the result is INVALID.
7. **Member** provides the reason (if required).
8. **System** records the assessment, closes the complaint, and confirms the operation.

![US27-SSD](SVG/US27-SSD.svg)

### 1.7. Other Relevant Remarks

* **Business Rule (BR25):** The assessment can only be performed on complaints whose status is OPEN or UNDER\_REVIEW. Complaints already CLOSED cannot be reassessed.
* **Business Rule (BR26):** The assessment reason is mandatory when the result is INVALID. The system must reject a blank or null reason in this case.
* **Business Rule (BR27):** After a successful assessment, the complaint status must transition to CLOSED automatically.
* **Traceability:** The system must record the Ethics Committee Member who performed the assessment and the date on which it was made.
* **Security:** Access to this functionality is restricted to users with the Ethics Committee Member role.
