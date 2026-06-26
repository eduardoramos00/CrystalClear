# US01 - Request Platform Registration

## 3. Design

### 3.1. Rationale

The rationale is grounded on the SSD interactions and the identified input/output data. It follows GRASP patterns and introduces a Service Layer to ensure a highly cohesive and decoupled architecture.

| Interaction ID | Question: Which class is responsible for... | Answer  | Justification (with patterns)  |
|:-------------  |:--------------------- |:------------|:---------------------------- |
| Step 1 & 2  	 | ... interacting with the actor and presenting the registration form? | RegisterUserUI | **Pure Fabrication**: Manages all user input/output interactions, keeping presentation concerns separated from domain logic. |
| Step 3  		 | ... encapsulating the inputted data to be sent across layers? | RegistrationRequestDTO | **Data Transfer Object (DTO)**: Bundles varying input parameters into a single object, reducing method signature complexity. |
| Step 4  		 | ... receiving the request from the UI and delegating it to the business layer? | RegisterUserController | **Controller**: Acts as a thin facade. It receives the DTO from the UI and passes it to the appropriate Service, keeping UI concerns out of the business logic. |
| Step 5  		 | ... coordinating the core business logic of the registration use case? | RegisterUserService | **Pure Fabrication / High Cohesion**: Centralizes the orchestration of retrieving institutions, creating requests, and saving them. It keeps the Controller thin and prevents domain logic from leaking into the UI. |
| Step 6 (Opt)   | ... retrieving the list of available Institutions if the user selects the Political Agent role? | InstitutionRepository | **Information Expert**: Centralizes the persistence and retrieval of `Institution` objects needed for the form. Called by the Service. |
| Step 7  		 | ... instantiating the correct subclass of Registration Request based on the DTO data? | RegisterUserService | **Creator**: The Service reads the DTO's `UserRole` and assumes the responsibility of instantiating the specific subclass (e.g., `CitizenRegistrationRequest`). |
| Step 8  		 | ... validating the password against the strict system security rules (BR15)? | RegistrationRequest | **Information Expert**: The entity being created is responsible for enforcing its own structural business rules and data integrity before instantiation is complete. |
| Step 9  		 | ... setting the initial status of the new request to PENDING (BR03)? | RegistrationRequest | **Information Expert / Creator**: The abstract constructor of the request sets its default lifecycle state upon creation. |
| Step 10  		 | ... storing the newly created registration request? | RegistrationRequestRepository | **Information Expert**: Responsible for persisting the `RegistrationRequest` objects. Called by the Service. |
| Step 11  		 | ... returning the success or failure status of the operation? | RegisterUserService | **Pure Fabrication**: Passes the outcome of the domain/repository operations back to the Controller, which then gives it to the UI. |

### Systematization

According to the taken rationale, the conceptual classes promoted to software classes are:

* **RegistrationRequest**: Abstract domain entity encapsulating common registration data (name, email, password, status).
* **CitizenRegistrationRequest**: Domain entity subclass for citizens.
* **JournalistRegistrationRequest**: Domain entity subclass for journalists.
* **PoliticalAgentRegistrationRequest**: Domain entity subclass for political agents.
* **Institution**: Domain entity required to link a political agent to where they were elected.
* **UserRole**: Enum containing the available roles.
* **PoliticalRole**: Enum containing specific political offices.
* **RegistrationRequestStatus**: Enum defining the lifecycle states.

Other software classes (i.e. Pure Fabrication) identified:

* **RegisterUserUI**: User interface responsible for collecting data dynamically.
* **RegistrationRequestDTO**: Carries the raw, unconverted input data across layers.
* **RegisterUserController**: Thin controller handling UI requests.
* **RegisterUserService**: Orchestrates the business rules, object creation, and repository interactions.
* **InstitutionRepository**: Provides access to the list of institutions.
* **RegistrationRequestRepository**: Stores the submitted registration requests.

## 3.2. Sequence Diagram (SD)

![US01-SD](svg/US01-SD.svg)

## 3.3. Class Diagram (CD)

![US01-CD](svg/US01-CD.svg)