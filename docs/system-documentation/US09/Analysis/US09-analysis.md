# US09 - Consult the Integrated Situation of a Political Agent on a Given Date

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

The following excerpt highlights the main concepts involved in consulting the integrated situation of a Political Agent on a given date, strictly aligned with the project's **Domain Model v10.0**.

To fulfill this requirement, the **Ethics Committee Member** selects a **Political Agent** and a specific reference date. The system traverses the association between the agent and their multiple **AssetDeclarations**. Since the integrated situation is a point-in-time snapshot, the system evaluates the temporal attributes—such as `startDate`, `endDate`, and `acquisitionDate`—of the declared items (**ProfessionalPositions**, **Incomes**, **Assets**, **FamilyMember**, and **BusinessParticipations**) to determine which records were active and valid on the chosen date.

![US09-DM](DM/US09-DM.svg)

### 2.2. Other Remarks

* **Temporal Snapshot:** The integrated situation is a temporal view (snapshot) of the Political Agent's financial profile exactly on the provided date, rather than a full historical list.
* **Declaration Filtering:** The system must only consider **AssetDeclarations** that have been previously **validated** by an Ethics Committee Member (Status: `VALIDATED`).
* **Active Status Logic:** * For **ProfessionalPositions** and **Incomes**, an item is active if the reference date falls within `[startDate, endDate]`.
    * For **Assets**, it is active if the reference date is greater than or equal to the `acquisitionDate`.
* **Correction Logic (BR04):** If an **Exceptional Declaration** exists to correct errors or omissions via the `corrects` association, the system must prioritize the data from the correcting declaration.
* **Validation Responsibility (BR08):** Although multiple members exist, only one Ethics Committee Member is responsible for the validation of a specific declaration at any given time.
* **Data Completeness (BR10):** The system must be able to handle "blank" sections if a Political Agent has no information to declare for a specific category on that date.
* **Income Sources (BR09/BR17):** Incomes (which now include subsidies, dividends, etc.) may or may not be linked to an Institution, depending on the `IncomeSource`.