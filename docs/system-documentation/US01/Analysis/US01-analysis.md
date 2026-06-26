# US01 - Request Platform Registration

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt
_The domain model excerpt illustrates the structural representation of a new user applying for platform access. When a future user initiates a registration request, the system instantiates a specific subclass of `RegistrationRequest` (e.g., `CitizenRegistrationRequest`, `JournalistRegistrationRequest`, etc.) based on the requested `UserRole`. This entity captures the user's basic credentials (name, email, password) alongside any role-specific data. Upon creation, the request is automatically assigned a `RegistrationRequestStatus` of PENDING. It is then persisted in the system, where it remains associated with the `Administrator` entity, who will eventually be responsible for processing it._

![US01-DM](DM/US01-DM.svg)

### 2.2. Other Remarks

* **Actor vs. Entity:** The "Future User" initiating this User Story is an external actor interacting with the system. They are not represented as a `User` entity in the domain model at this stage. Instead, their interaction results in the instantiation of a specific `RegistrationRequest` subclass (e.g., `CitizenRegistrationRequest` if they chose the Citizen role).
* **Initial State:** When a new `RegistrationRequest` is successfully instantiated by the system through this US, its `status` attribute must be automatically set to `PENDING` (from the `RegistrationRequestStatus` enum), and the `processedAt` attribute must remain `null` (as per BR03).
* **Role-Specific Data:** The UI/Controller must dynamically ask for specific data based on the chosen role to satisfy the subclass requirements (e.g., if `JOURNALIST` is selected, the system must prompt for and capture the `pressCardNumber` to instantiate `JournalistRegistrationRequest`).
* If `POLITICAL_AGENT` is selected, capture the `nationalIdNumber`, and prompt the user to select their `politicalRole` and their elected `Institution` (which means the UI must fetch and display the existing list of Institutions).
* **Password Validation (BR15 Context):** Although the `User` class is not instantiated yet, the `password` captured in the `RegistrationRequest` must immediately be validated against the system's security rule before the request is allowed to be submitted.