# US12 - Submit Complaint

## 3. Design

### 3.1. Rationale

The rationale is grounded on the SSD interactions and the identified input/output data. This use case enables a Citizen to file a complaint against a political mandate. The critical business rule (BR06) requires that the complaint date falls within the period of the selected mandate; if it does not, the submission must be rejected. Optional inputs (reference note BR14 and attachment path BR13) are accommodated without complicating the flow. GRASP patterns keep the controller thin, delegate identity resolution to repositories, and let the `Complaint` domain object enforce its own construction invariants.

| Interaction ID | Question: Which class is responsible for... | Answer | Justification (with patterns) |
|:---|:---|:---|:---|
| Step 1 & 2 | ... interacting with the actor and presenting the complaint form? | SubmitComplaintUI | **Pure Fabrication**: Manages all user input/output interactions, keeping presentation concerns separated from domain logic. |
| Step 3 | ... retrieving the list of all political agents for selection? | UserRepository | **Information Expert**: Centralises retrieval of all User entities and knows how to return the PoliticalAgent subset. |
| Step 4 | ... retrieving the mandates of the selected political agent? | SubmitComplaintController | **Controller / Information Expert**: Returns the agent's mandate list held on the PoliticalAgent domain entity, avoiding an extra repository. |
| Step 5 | ... receiving the full complaint input from the UI and orchestrating submission? | SubmitComplaintController | **Controller**: Thin facade that receives the actor's inputs and delegates identity resolution, date validation, object creation, and persistence. |
| Step 6 | ... resolving the identity of the currently authenticated Citizen? | AuthenticationRepository + UserRepository | **Information Expert**: AuthenticationRepository provides the current email; UserRepository resolves the Citizen entity from it. |
| Step 7 | ... validating that the complaint date falls within the selected mandate period (BR06)? | SubmitComplaintController | **Controller / Protected Variations**: The date range validation is applied before object creation to fail fast without creating an invalid Complaint. The `Mandate.isActiveOn(date)` method provides the check. |
| Step 8 | ... instantiating the Complaint domain object? | SubmitComplaintController | **Creator**: The controller has all the required data (citizen, agent, mandate, date, category, description, optional note, optional attachment) and is responsible for creating the Complaint. |
| Step 9 | ... enforcing the optionality of referenceNote (BR14) and attachmentPath (BR13)? | Complaint (constructor) | **Information Expert**: The Complaint constructor accepts null for optional fields and stores them accordingly, making the optionality explicit at the domain level. |
| Step 10 | ... persisting the new complaint? | ComplaintRepository | **Information Expert / Pure Fabrication**: Centralises all persistence operations on Complaint objects. |
| Step 11 | ... returning the success or failure outcome to the UI? | SubmitComplaintController | **Controller**: Propagates the result (success flag or exception) back to the UI layer. |

### Systematization

According to the taken rationale, the conceptual classes promoted to software classes are:

* **Citizen**: Domain entity representing the authenticated user filing the complaint.
* **PoliticalAgent**: Domain entity representing the agent against whose mandate the complaint is filed.
* **Mandate**: Domain entity representing the period of political office; provides the date range used for BR06 validation.
* **Complaint**: Domain entity encapsulating all complaint data (citizen, agent, mandate, date, category, description, optional note, optional attachment).
* **ComplaintCategory**: Enum defining the five predefined complaint categories.

Pure Fabrication software classes:

* **SubmitComplaintUI**: User interface collecting all complaint inputs and displaying the result.
* **SubmitComplaintController**: Thin controller orchestrating identity resolution, mandate retrieval, date validation, and complaint creation/persistence.
* **AuthenticationRepository**: Provides the current authenticated user's email.
* **UserRepository**: Resolves the Citizen entity from email and provides the list of all political agents.
* **ComplaintRepository**: Persists submitted complaints.

## 3.2. Sequence Diagram (SD)

![US12-SD](SVG/US12-SD.svg)

## 3.3. Class Diagram (CD)

![US12-CD](SVG/US12-CD.svg)
