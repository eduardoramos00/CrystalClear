# US04 - Register Institution

## 1. Requirements Engineering

### 1.1. User Story Description

As an Administrator, I want to register an Institution of a given type.

---

### 1.2. Customer Specifications and Clarifications

**From the requirements document:**
- Institution type must be selected from a predefined list of available types.

**From client clarification (Forum):**
- An organisation can be identified by its name, tax registration number, type, nature, and address. (Q17)
- Dealing with duplicate records is a technical concern, not a business one. (Q17)
- The institution type is selected from a predefined list created by the admin. (Q2b)

---

### 1.3. Acceptance Criteria

**AC1:** The institution type must be selected from a predefined list: Company, Political Party, Foundation, Institute, Association.

**AC2:** The following fields are required to identify an institution: name, tax registration number, type, nature, and address.

---

### 1.5. Input and Output Data

**Input Data:**

* **Typed Data:**
    - Name
    - Tax Registration Number
    - Nature (descriptive field)
    - Address

* **Selected Data:**
    - Institution Type (from predefined list: COMPANY, POLITICAL_PARTY, FOUNDATION, INSTITUTE, ASSOCIATION)
    - Municipality
    - Parish (optional)

**Output Data:**
- Confirmation that the institution was successfully registered.

---

### 1.6. System Sequence Diagram (SSD)

![US04-SSD](US04_SSD.svg)
