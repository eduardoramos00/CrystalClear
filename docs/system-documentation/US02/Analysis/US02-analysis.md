# US02 - Accept or Reject Registration Requests

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

This User Story focuses on the management of registration requests by the Administrator and the subsequent creation of system users. It ensures that only authorized entities gain access to the platform with the correct permissions.

![US02-DM](DM/US02-DM.svg)

### 2.2. Other Remarks

* **Administrator Responsibility**: The Administrator is the actor responsible for accepting or rejecting registration requests on the platform.
* **Request Status Transition**: Every request starts with a `PENDING` status and must be transitioned to either `APPROVED` or `REJECTED` by the Administrator.
* **User Creation (BR03)**: Upon approval, the system must automatically instantiate the corresponding `User` subclass (Citizen, Journalist, Political Agent, etc.) and assign the appropriate permissions for that specific role.
* **Traceability**: The `processedAt` attribute must be updated automatically by the system when the Administrator makes a decision to maintain a record for audit purposes.
* **Rejection Logic (BR12)**: If a request is `REJECTED`, the Administrator must provide a `rejectionReason`. The system must validate that this field is not empty before finalizing the operation.
* **Security Constraints**: All created users must conform to the password policy: 7 alphanumeric characters, including 3 capital letters and 2 digits.
* **Data Persistence**: Requests marked as `REJECTED` do not result in the creation of a `User` account, preventing unauthorized access to the platform.
* **Consistency**: Once a request is processed, its status cannot be changed back to `PENDING`.

### 2.3. Email Notification Analysis (AC1 and AC2)

The acceptance criteria introduced in the enunciado v3.0 add an email notification obligation to this use case. The following points were identified during analysis:

#### 2.3.1. Notification Requirement (AC1)

After every decision — approval or rejection — the system must dispatch an email to the registrant's address stored in the `RegistrationRequest`. The content of the notification differs by outcome:

* **Approval**: the email must confirm that the account has been created and that the registrant may now log in to the platform.
* **Rejection**: the email must communicate the decision and include the rejection reason provided by the Administrator, in accordance with BR12.

The sending of the notification is a side-effect of the business operation and must not be treated as an optional step. However, it is an infrastructure concern and should not pollute the domain model: the `RegistrationRequest` entity remains unaware of how the notification is delivered.

#### 2.3.2. Configurable Email Provider (AC2)

The system must support at least two email service providers — Gmail and the DEI institutional service — and the active provider must be selectable through a configuration file without requiring code changes. This leads to the following design constraints:

* The email-sending behaviour must be encapsulated behind an abstraction (`EmailNotificationService` interface), following the **Strategy** pattern. Each provider is a concrete strategy.
* A **Factory** (`EmailServiceFactory`) is responsible for reading the configuration file and returning the correct concrete implementation. This isolates the rest of the system from the selection logic.
* The configuration file (e.g., `config/email.properties`) must expose a single key (e.g., `email.provider`) whose value identifies the active provider (`gmail` or `dei`).

#### 2.3.3. Impact on the Domain Model

The email notification service is an **infrastructure concern** and does not belong to the domain model. The domain model excerpt above remains unchanged: the `RegistrationRequest` entity only captures the data required to perform and record the decision. The notification is orchestrated at the service layer, after the domain state transition and persistence steps have been completed.