# US01 - Request Platform Registration

## 1. Requirements Engineering

### 1.1. User Story Description

_As a future user, I want to request to be registered in the platform with the appropriate permissions for a specific role._

#### 1.1.1 Use Case Diagram
![US01-UCD](svg/use-case-diagram.svg)


### 1.2. Customer Specifications and Clarifications 

* Roles: Users can register as Political Agent, Ordinary Citizen, Journalist, Ethics Committee Member, or System Administrator.

* Process: The registration is a "request" that requires subsequent validation by an Administrator.

* Role-Specific Data: The system must capture different data depending on the selected role (e.g., Press Card for Journalists, Political Role and Institution for Political Agents).

* Password Constraint: Passwords must be exactly seven alphanumeric characters, including three capital letters and two digits.

### 1.3. Acceptance Criteria

_AC1: The role must be selected from a predefined list of available roles._

### 1.4. Found out Dependencies

* **US02:** There is a direct dependency with US02 ("As an Administrator, I want to accept/reject registration requests on the platform").  US01 must be completed first so that the System Administrator has registration requests to review and process.

### 1.5 Input and Output Data

**Input Data:**

- Typed Data: User identification details (e.g., Name, Email/Username), a secure Password. Specific typed data based on role (e.g., National ID Number for Citizens/Political Agents, Press Card Number for Journalists).
- Selected Data: The specific role requested, chosen from a predefined list of available roles.
- If the "Political Agent" role is selected, the user must also select their `PoliticalRole` (e.g., DEPUTY, MAYOR) and the `Institution` where they were elected.

**Output Data:**
- A success or failure message confirming that the registration request has been submitted to the system administrators for review.

### 1.6. System Sequence Diagram (SSD)

1. The Future User initiates the interaction by requesting to start the registration process within the system.
2. The System responds by asking the user to provide their identification data and to select their platform role.
3. The Future User enters the requested information and selects a role from the available options, submitting it to the system.
4. (Validation Block): The system evaluates the submitted data, resulting in one of two possible outcomes:
- Success: If the data is valid and the password meets the system's security rules, the system records the request and informs the user that their registration was successful but is pending approval from an Administrator.
- Failure: If the data is missing, invalid, or the password rules are not met, the system displays an error message and prompts the user to correct their information.


![US001-SSD](svg/US001-SSD.svg)

### 1.7 Other Relevant Remarks

_Security: All users authenticating to use the application must use a password consisting of exactly seven alphanumeric characters, which must specifically include three capital letters and two digits.  This rule should be validated at the time the user creates their registration request._