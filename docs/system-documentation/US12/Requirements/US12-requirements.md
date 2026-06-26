# US12 - Make a complaint about a political agent

## 1. Requirements Engineering

### 1.1. User Story Description

As a citizen, I want to make a complaint about a political agent in a specific role and on a specific date; 

#### 1.1.1 Use Case Diagram
![US012-UCD](svg/use-case-diagram.svg)

### 1.2. Customer Specifications and Clarifications

The complaint cannot be generic; it must specifically target a Political Agent and a specific date when the alleged behavior occurred. 

The identification of the political figures involved is done via open-text fields. The citizen can list multiple political figures, but the system must ensure that at least one of the mentioned politicians is currently holding office.

### 1.3. Acceptance Criteria

* **AC1**: The complaint must reference at least one politician who currently holds an active office (Mandate where the current date falls between `startDate` and `endDate`, or `endDate` is null).
* **AC2**: The complaint date must be chronologically valid and logically related to the active mandate of the primary targeted political agent.
* **AC3**: The complaint category must be selected from a predefined list (e.g., Conflict of Interest, Illicit Enrichment, Omission of Information, Misconduct, Other).
* **AC4**: The reference note and attachment fields must be treated as optional during submission.

### 1.4. Found out Dependencies

* **US01 & US02**: The user must be a successfully registered and authenticated "Citizen" to access this feature.
* **Data Dependency**: The system must already have Political Agents and their respective Mandates (roles) registered in the database, otherwise, the Citizen will have no one to complain about.

### 1.5 Input and Output Data
**Input Data:**
* **Typed Data**: Involved Political Agents, Complaint Date, Description, Reference Note (Optional), Attachment (Optional).
* **Selected Data**: Complaint Category.

**Output Data:**
* A success message confirming the complaint has been registered, or a validation error message.

### 1.6. System Sequence Diagram (SSD)

![US12-SSD](svg/US12-SSD.svg)
