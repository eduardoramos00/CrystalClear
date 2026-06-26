# US07 - Consult a Previously Submitted Declaration of Interests

## 1. Requirements Engineering

### 1.1. User Story Description

As a Political Agent, I want to consult a previously submitted Declaration of Interests.

---

### 1.2. Customer Specifications and Clarifications

**From the requirements document:**
- A Political Agent may have submitted multiple declarations of different types (Initial, Regular, Exceptional).

**From client clarification (Forum):**
- There may be different situations when consulting declarations:
    - No declarations have been submitted yet.
    - A declaration has been submitted but is currently being assessed by the Ethics Committee. (Q11)

---

### 1.3. Acceptance Criteria

**AC1:** The system must display all declarations previously submitted by the authenticated Political Agent.

**AC2:** If no declarations have been submitted, the system must inform the user accordingly.

**AC3:** The current status of each declaration must be visible (SUBMITTED, VALIDATED, REJECTED).

---

### 1.5. Input and Output Data

**Input Data:**

* **Selected Data:**
    - Declaration (selected from the list of previously submitted declarations)

**Output Data:**

- List of all submitted declarations, showing for each:
    - Declaration type (INITIAL, REGULAR, EXCEPTIONAL)
    - Submission date
    - Reference year
    - Status (SUBMITTED, VALIDATED, REJECTED)

- When a specific declaration is selected, the system displays its full content:
    - All sections and their items (Income, Professional Positions, Assets, Business Participations)
    - Any Declaration Comments written by the Ethics Committee (if status is REJECTED)

---

### 1.6. System Sequence Diagram (SSD)

![US07-SSD](US07_SSD.svg)
