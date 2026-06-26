# US27 - Assess a Complaint (Ethics Committee)

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

This User Story focuses on the Ethics Committee Member's ability to formally assess a Complaint submitted by a Citizen. The assessment transitions the complaint lifecycle from OPEN/UNDER\_REVIEW to CLOSED, recording whether it is VALID or INVALID and, in the latter case, the mandatory reason.

![US27-DM](DM/US27-DM.svg)

### 2.2. Other Remarks

* **Complaint Lifecycle (BR25):** A `Complaint` may only be assessed while its status is `OPEN` or `UNDER_REVIEW`. Once `CLOSED`, the record is immutable. This protects the audit trail and prevents overwriting a previous decision.

* **Mandatory Reason for Rejection (BR26):** When the Ethics Committee Member classifies a complaint as `INVALID`, a textual justification is required. This mirrors the rejection-reason pattern used in US02 (BR12) and US08 (BR08) and ensures that every negative decision is traceable and explainable.

* **Status Transition (BR27):** The `assess()` operation on the `Complaint` domain entity is the single point responsible for all three state changes atomically: setting `assessmentResult`, setting `assessmentReason` (if applicable), and transitioning `status` to `CLOSED`. The `assessedAt` date and the responsible `EthicsCommitteeMember` are also recorded for traceability.

* **Information Expert:** The `Complaint` entity owns its own lifecycle state machine (BR25–BR27). The service layer delegates state enforcement to the domain entity, keeping business rule logic close to the data it governs.

* **Read-only vs. Write operation:** The existing `ConsultComplaintsUI` (US12 read-only view) and the new `AssessComplaintUI` (US27 write operation) are kept as separate classes. They share the same `ComplaintRepository` but serve distinct purposes: browsing vs. assessing.
