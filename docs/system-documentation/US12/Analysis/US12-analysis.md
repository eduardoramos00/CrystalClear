# US012 - Submit a Complaint about a Political Agent

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

_The domain model excerpt illustrates the structural representation of a Citizen submitting a Complaint. The `Complaint` entity captures all the details provided by the user, including the mandatory description, date, and category (using the `ComplaintCategory` enum), as well as the optional reference note and attachment. Crucially, the system must link the `Complaint` to at least one active `Mandate` exercised by a `PoliticalAgent`, fulfilling the requirement that the targeted politician currently holds office._

![US012-DM](svg/US012-DM.svg)
---

### 2.2. Other Remarks
* **Open-Text Resolution (Client Clarification):** Although the citizen inputs the involved politicians via an open-text field, the domain model strictly requires a structural link between the `Complaint` and one or more `Mandate` entities (`Complaint "0..*" --> "1..*" Mandate : refers to >`). The system/controller must parse the text input, query the persistence layer for matching `PoliticalAgent` records, find their active `Mandate`s, and establish this relationship upon saving.
* **Date Validation (BR06 context):** The system must enforce BR06 strictly: the `complaintDate` provided by the citizen must fall between the `startDate` and `endDate` of at least one of the `Mandate`s associated with the complaint. If the mandate is currently active (meaning `endDate` is null), the `complaintDate` just needs to be after the `startDate`.
* **Optional Attributes (BR13 & BR14 context):** The UI and the corresponding creation methods in the software must treat `attachment` and `referenceNote` as fully optional. The system must successfully instantiate and save a `Complaint` even if these fields are null or empty.
* **No explicit "Status":** Unlike the `RegistrationRequest` entity, the `Complaint` entity does not have an explicit status (like PENDING or REVIEWED) in the Sprint 1 domain model. Once the validation passes and the `Complaint` is created and associated with a `Citizen` and a `Mandate`, its lifecycle for this sprint is considered complete (it is simply stored for future analysis/scrutiny).

