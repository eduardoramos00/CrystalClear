# US02 - Accept or Reject Registration Requests

## 1. Requirements Engineering

### 1.1. User Story Description

As an Administrator, I want to accept/reject registration requests on the platform.

### 1.2. Customer Specifications and Clarifications

The System Administrator is responsible for managing the system and its access privileges. Future users (Citizens, Journalists, Political Agents, etc.) request registration with specific roles, and the Administrator must evaluate these requests based on the provided information.

Upon making a decision, the system must automatically notify the registrant by email, informing them of the outcome (approval or rejection). The email service provider to be used is selected at runtime based on a configuration file; at least two provider implementations must be available (e.g., Gmail and DEI service), allowing the active provider to be changed without any code modification.

### 1.3. Acceptance Criteria

* **AC1:** A notification message must be sent to the user informing them of the decision (accepted or rejected).
* **AC2:** The system must support multiple email service providers (e.g., Gmail, DEI service). The specific provider to be used must be defined through a configuration file, and at least two different implementations must be available.

### 1.4. Found out Dependencies

* **US01:** As a future user, I want to request to be registered in the platform with the appropriate permissions for a specific role.

### 1.5 Input and Output Data

**Input Data:**

* **Selected data:**
  * Registration request
  * Decision (Accept or Reject)
* **Typed data:**
  * Rejection reason (mandatory if the decision is to reject)

**Output Data:**
* Confirmation of the operation success
* Email notification sent to the registrant informing them of the outcome of the decision

### 1.6. System Sequence Diagram (SSD)

1. **Administrator** starts the process to review pending registration requests.
2. **System** presents a list of all pending registration requests.
3. **Administrator** selects a specific request.
4. **System** requests the decision (Accept/Reject) and, if the decision is to reject, requests the rejection reason.
5. **Administrator** provides the decision and the required data.
6. **System** updates the request status and, if approved, creates the corresponding User account (BR03).
7. **System** sends an email notification to the registrant informing them of the decision (AC1), using the provider defined in the configuration file (AC2).
8. **System** confirms the operation success to the Administrator.

![US002-SSD](svg/US02-SSD.svg)

### 1.7 Other Relevant Remarks

* **Business Rule (BR03):** Upon approval, the system must automatically instantiate the correct User subclass (e.g., Citizen, Journalist, Political Agent) using the request data.
* **Business Rule (BR12):** Providing a rejection reason is mandatory whenever a request is set to the REJECTED status.
* **Security:** Access to this functionality is restricted to users with the Administrator role.
* **Persistence:** The system must use object serialization to ensure that the status of requests and new users is maintained between application runs.
* **Traceability:** The system must record the date and time of the decision (processedAt) to maintain an audit trail.
* **Notification (AC1):** After every decision — approval or rejection — the system must dispatch an email to the registrant's address. The approval email must confirm account creation; the rejection email must include the rejection reason.
* **Email Provider Configurability (AC2):** The active email provider is resolved at runtime from a configuration file (e.g., `config/email.properties`). Switching providers requires only editing the configuration file; no source-code changes are needed. At least two implementations must be available: one for Gmail and one for the DEI institutional service.