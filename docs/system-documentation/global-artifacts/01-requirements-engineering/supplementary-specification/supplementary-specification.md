# Supplementary Specification (FURPS+)

## Functionality
* **Authentication**: All users must be authenticated with a password to access the platform.
* **Security & Access Control**: Information access and visible data vary depending on the user's role (e.g., sensitive data omission for citizens and journalists).
* **Traceability**: The system must record the date and time of administrative decisions, such as when a registration request is handled (processedAt).
* **Validation**: Business rules must be strictly respected when recording or updating data, such as validation of income, assets, and business participations.

## Usability
* **Documentation Language**: All application documentation must be written in English.
* **User Interface**: The system should provide clear consultation tools for integrated situations and asset evolution (US09, US10).
* **Consistency**: The application must adopt recognized coding standards, such as CamelCase, which extends to the naming of data fields in the UI.

## Reliability
* **Data Integrity**: The system must ensure that only VALIDATED declarations are used for public consultation and integrated analysis (US08, US09).
* **Business Rule Enforcement**: The domain model logic must prevent inconsistencies, such as overlapping mandates or illegal business participations.
* **Persistence Integrity**: Data must be consistently maintained between runs using object serialization.

## Performance
* **Efficiency**: The analysis tools must be capable of processing and listing institutions grouped by type and alphabetically without significant delay (US03).
* **Temporal Analysis**: The system must efficiently filter and present data between specific dates for income evolution analysis (US10).

## Supportability
* **Maintainability**: The class structure must be designed to allow easy maintenance and the addition of new features following best Object-Oriented practices.
* **Testability**: The team must implement unit tests for all methods (excluding I/O) using the JUnit 5 framework.
* **Test Coverage**: The JaCoCo plugin must be used to generate and monitor coverage reports.

## +

### Design Constraints
* **Software Process**: The project must follow an iterative and incremental development process using the agile SCRUM approach.
* **TDD Approach**: The implementation must follow a Test-Driven Development approach.
* **Modeling Standards**: All images and figures produced during the software development process should be recorded in SVG format.

### Implementation Constraints
* **Programming Language**: The application must be developed in Java.
* **Data Persistence**: The application must employ object serialization for data persistence.
* **Documentation Tool**: Javadoc must be used to generate documentation for the Java code.
* **Password Policy**: Passwords must consist of seven alphanumeric characters, including three capital letters and two digits.

### Interface Constraints
* **Role-Based Views**: The interface must adapt the information provided based on the specific type of user (e.g., Journalist, Citizen, Ethics Committee).
* **Platform Integration**: The portal serves as a centralized searchable portal for automated scrutiny.

### Physical Constraints
* **Hardware**: No specific physical hardware constraints are identified beyond the requirement for a digital machine-readable portal.