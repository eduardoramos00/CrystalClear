# US05 - Register Functions/Positions

## 1. Requirements Engineering

### 1.1. User Story Description

As an Administrator, I want to register Functions/Positions.

---

### 1.2. Customer Specifications and Clarifications

**From the requirements document:**
- Functions are to be registered by the Administrator and selected from a predefined list when used in a Professional Position.

**From client clarification (Forum):**
- Functions are generic across institutions — examples include director, professor, consultant. (Q2c)
- Functions must be selectable from a predefined list when a Political Agent declares a Professional Position. (Q13)

---

### 1.3. Acceptance Criteria

**AC1:** A Function must have a name that identifies it.

**AC2:** Registered Functions are generic and shared across all institutions.

**AC3:** Registered Functions are available for selection when a Political Agent submits a Declaration of Interests.

---

### 1.5. Input and Output Data

**Input Data:**

* **Typed Data:**
    - Function name (e.g. Director, Professor, Consultant)

**Output Data:**
- Confirmation that the function was successfully registered.

---

### 1.6. System Sequence Diagram (SSD)

![US05-SSD](US05_SSD.svg)
