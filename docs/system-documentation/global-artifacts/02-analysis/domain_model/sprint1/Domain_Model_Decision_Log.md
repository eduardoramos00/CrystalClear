## Transparency Portal | Sprint 1 | v10.0

> This document explains every modeling decision made during the construction of the Conceptual Domain Model (CDM). It serves as a reference for all team members to understand the rationale behind each class, relationship, enum, and business rule.

---

## Table of Contents

1. [Core Modeling Principles](https://claude.ai/chat/dd583199-7f50-44bc-9f0d-b4f1a70b12fd#1-core-modeling-principles)
2. [Class Decisions](https://claude.ai/chat/dd583199-7f50-44bc-9f0d-b4f1a70b12fd#2-class-decisions)
3. [Relationship Decisions](https://claude.ai/chat/dd583199-7f50-44bc-9f0d-b4f1a70b12fd#3-relationship-decisions)
4. [Enum Decisions](https://claude.ai/chat/dd583199-7f50-44bc-9f0d-b4f1a70b12fd#4-enum-decisions)
5. [Business Rules Explained](https://claude.ai/chat/dd583199-7f50-44bc-9f0d-b4f1a70b12fd#5-business-rules-explained)
6. [Decisions Discarded and Why](https://claude.ai/chat/dd583199-7f50-44bc-9f0d-b4f1a70b12fd#6-decisions-discarded-and-why)

---

## 1. Core Modeling Principles

Before explaining individual decisions, these are the principles that guided every choice:

### 1.1 The CDM captures structure, not behaviour

The CDM answers _"what data exists and how is it related?"_ — not _"how does the system do X?"_. This is why actions like "list institutions", "create a user", or "consult a declaration" do not appear as classes or relationships. Those belong to Use Case Diagrams and Sequence Diagrams.

### 1.2 A relationship is only added if it stores data

Before adding any relationship, we asked: _"If this relationship does not exist, do we lose information that the system needs to remember?"_

- If YES → structural relationship → goes into the CDM.
- If NO → behavioural relationship → does not go into the CDM.

### 1.3 Composition vs Association vs Aggregation

|Type|Rule|Example in our model|
|---|---|---|
|**Composition**|The part cannot exist without the whole. If the whole is deleted, the part is deleted.|`AssetDeclaration` *--> `Income`|
|**Association**|The objects are independent. One can exist without the other.|`ProfessionalPosition` --> `Institution`|
|**Inheritance**|Subclass IS-A superclass, sharing common attributes but adding specific ones.|`Journalist` extends `User`|

### 1.4 Enums are used when values are fixed and known

When a field can only take a finite, predefined set of values with no attributes of their own, an Enum is used instead of a class or a free String.

---

## 2. Class Decisions

---

### 2.1 User (abstract)

**Why abstract?** A generic `User` is never instantiated directly. Every real user of the system is always one of the concrete subtypes: Citizen, Journalist, PoliticalAgent, Administrator, or EthicsCommitteeMember. Making `User` abstract enforces this constraint at the model level.

**Why these attributes?**

- `name` — identifies the person.
- `email` — used as the login identifier.
- `password` — required for authentication (BR15).

**Why not put role as an attribute of User?** Because the subclass hierarchy already expresses the role. Adding a `role` attribute to `User` would be redundant — if an object is of type `Journalist`, we already know its role.

---

### 2.2 Citizen, Journalist, PoliticalAgent, Administrator, EthicsCommitteeMember

**Why subclasses instead of a single User with a role attribute?** Each subtype has different attributes and different access permissions:

- `Citizen` — has `nationalIdNumber` (client clarification Q18).
- `Journalist` — has `pressCardNumber` (required by the Journalists' Union).
- `PoliticalAgent` — has `nationalIdNumber` (client clarification Q18).
- `Administrator` and `EthicsCommitteeMember` — no specific attributes, but different permissions justify their existence as distinct types for future sprints.

---

### 2.3 RegistrationRequest (abstract) and its subclasses

**Why does RegistrationRequest exist as a separate class?** When someone requests access to the platform (US01), they are not yet a `User`. The system needs to store their data before their account is created. `RegistrationRequest` captures this pre-user state.

**Why is it abstract with subclasses?** Each role requires different specific data at registration time (client clarification Q18):

- `CitizenRegistrationRequest` — `nationalIdNumber`
- `JournalistRegistrationRequest` — `pressCardNumber`
- `PoliticalAgentRegistrationRequest` — `nationalIdNumber`, `politicalRole`, and a reference to the `Institution` where they were elected.
- `AdministratorRegistrationRequest` and `EthicsCommitteeRegistrationRequest` — no additional attributes, but typed for consistency and future extensibility.

**Why does RegistrationRequest have `rejectionReason`?** Client clarification Q10 explicitly states: _"in the event of rejection, a reason must be provided/recorded."_ This field is null while the request is PENDING or APPROVED.

**Why does RegistrationRequest have `processedAt`?** Client clarification Q21 states that the timestamp of the administrator's decision must be recorded.

---

### 2.4 AssetDeclaration

**Why is this the central class of the model?** The entire system exists to capture, store, and analyse Asset Declarations. Every other class either feeds into a declaration (ProfessionalPosition, Income, Asset, BusinessParticipation) or acts upon it (EthicsCommitteeMember validates, PoliticalAgent submits).

**Why does it have `submissionDate`?** Because the temporal analysis features (US10, US11, US09) all depend on knowing _when_ each declaration was submitted. The date is the anchor for all temporal queries.

**Why `declarationType` and `status` as separate concepts?**

- `declarationType` — classifies _why_ the declaration was submitted (INITIAL, REGULAR, EXCEPTIONAL). This never changes after submission.
- `status` — represents the _current state_ of the declaration in the validation lifecycle. This changes over time as the Ethics Committee acts on it.

---

### 2.5 NEEDS_CORRECTION vs REJECTED — the most asked question

These two status values are often confused. Here is the precise distinction:

||NEEDS_CORRECTION|REJECTED|
|---|---|---|
|**What it means**|The Ethics Committee found inconsistencies and commented on specific sections. The Political Agent is expected to correct and resubmit.|The Ethics Committee definitively rejected the declaration. It cannot be reopened.|
|**What happens next**|The Political Agent reviews the comments, fixes the issues, and submits a new EXCEPTIONAL declaration to correct it.|The Political Agent must submit a brand new EXCEPTIONAL declaration from scratch.|
|**Is the declaration closed?**|No — it is in a correctable state.|Yes — it is permanently closed in REJECTED status.|
|**Source**|AC2 of US08: _"the section/item with inconsistencies must be commented."_|Client clarification Q3: _"A Declaration rejected remains in the Rejected status."_|

In practice: `NEEDS_CORRECTION` is a soft rejection with guidance; `REJECTED` is a final, definitive rejection.

---

### 2.6 DeclarationComment

**Why does this class exist?** When the Ethics Committee finds inconsistencies in a declaration (US08 AC2), they must comment on the specific section that has problems. This comment needs to be stored — it is not enough to just change the status to NEEDS_CORRECTION without explaining why.

**Why does it have `section`?** So the Political Agent knows exactly which part of their declaration to correct. The section is typed as a `DeclarationSection` enum to prevent free-text errors.

**Why is it composed by AssetDeclaration?** A `DeclarationComment` has no meaning outside the context of the declaration it refers to. If the declaration is deleted, its comments are deleted too.

---

### 2.7 Income

**Why was a dedicated Income class created instead of using SupportSubsidy?** Client clarification Q22 confirmed that declarations have four explicit sections: _income, positions held, real estate assets, and shareholdings._ Income is a first-class section of the declaration — not a subset of another section. The previous `SupportSubsidy` class mixed two concepts (subsidies as a type of income and the institutional source). The `Income` class unifies all income types under one concept, with `IncomeSource` distinguishing between them.

**Why is Institution optional for Income?** Not all income comes from an institution. Dividends and rental income, for example, are not _granted by_ an institution — they derive from assets the agent owns. Hence the `0..1` cardinality on the Institution side.

---

### 2.8 ProfessionalPosition

**Why was `payment` removed from ProfessionalPosition?** With the introduction of the `Income` class as a dedicated declaration section, the payment received for a professional position is declared as an `Income` entry — not as an attribute of the position itself. This avoids storing income data in two different places.

**Why does it still have `startDate` and `endDate`?** The enunciado specifies _"positions held (or previously held)"_ — the temporal dimension is required to distinguish current from past positions.

---

### 2.9 Institution

**Why is Institution master data (not composed by anything)?** An `Institution` exists independently of any declaration, position, or mandate. It is registered by an Administrator (US04) and then referenced by multiple other entities. Deleting a ProfessionalPosition does not delete the Institution.

**Why does it have `taxRegistrationNumber` and `nature`?** Client clarification Q17 explicitly states: _"An organisation can be identified by its name, tax registration number, type, nature and address."_

**Why is `institutionType` an Enum and `nature` a separate attribute?** The client (Q2b) confirmed that the institution _type_ is selected from a predefined list (Enum). The _nature_ is a descriptive field providing additional context about the institution (e.g. public vs private, profit vs non-profit).

---

### 2.10 Mandate

**Why does Mandate exist as a separate class instead of an attribute of PoliticalAgent?** A Political Agent may hold different political roles at different points in time (e.g. Deputy from 2019–2023, then Minister from 2024 onwards). If the role were just an attribute of `PoliticalAgent`, the system could only store the current role and would lose the historical record. `Mandate` captures each role with its temporal boundaries.

**Why is Mandate NOT linked to Institution?** Initially we considered linking Mandate to Institution. However, the `Institution` class in our model represents private/social entities (companies, parties, foundations, etc.). Political mandates are exercised in political bodies (Parliament, Government) which are not the same kind of entity. The `PoliticalRole` enum already captures the nature of the mandate sufficiently.

---

### 2.11 BusinessParticipation

**Why does it have both `acquisitionCost` and `marketValue`?** Client clarification Q4 explicitly mentions both: _"the acquisition cost, the market value."_ These two values serve different purposes:

- `acquisitionCost` — what was paid at the time of purchase.
- `marketValue` — the current worth, used to detect illicit enrichment over time.

**Why `percentageStake`?** Client clarification Q4: _"in the case of company quotas, the percentage stake in the company."_ This only applies when `participationType = QUOTA` (BR11).

**Why is it always linked to an Institution of type COMPANY?** Shareholdings, quotas, bonds and government bonds relate to companies and financial institutions — not to political parties, foundations, or associations.

---

### 2.12 Complaint

**Why is Complaint linked to Mandate (1..*) and not to PoliticalAgent directly?** US12 says: _"make a complaint about a political agent in a specific role and on a specific date."_ The Mandate already encapsulates both the role and the time period. Linking to Mandate gives us all three pieces of information implicitly.

__Why 1.._ instead of 1?_* Client clarification Q14: _"A complaint must relate to at least one politician currently holding office, but other political figures may also be listed."_ A single complaint may involve multiple political agents — each represented by their active Mandate.

**Why does Complaint have `category`?** Client clarification Q15 confirmed that predefined conflict types are appropriate. The `ComplaintCategory` enum captures these.

**Why no `ComplaintStatus`?** The client (Q15) said _"The reporting process should be simple"_ and did not validate a status lifecycle for complaints. A single-value enum would be meaningless. Status management for complaints is deferred to a future sprint.

---

## 3. Relationship Decisions

---

### 3.1 PoliticalAgent --> AssetDeclaration (Association, not Composition)

**Why Association?** Initially modelled as Composition, but corrected because: Asset Declarations are public records with value beyond the individual agent. If a PoliticalAgent account is removed from the system, the declarations should persist for transparency and auditing purposes.

### 3.2 AssetDeclaration *--> Income / ProfessionalPosition / Asset / BusinessParticipation (Composition)

**Why Composition?** These four classes represent the _content_ of a declaration. They have no meaning outside the declaration they belong to. If a declaration is deleted, all its sections are deleted with it.

### 3.3 AssetDeclaration "0..1" --> "0..1" AssetDeclaration : corrects

**Why a self-association?** An EXCEPTIONAL declaration submitted to correct a previous one needs to reference that previous declaration. This is a relationship between two instances of the same class. The `0..1` on both sides means: a declaration may correct at most one other declaration, and may be corrected by at most one other declaration.

### 3.4 EthicsCommitteeMember "0..1" --> "0..*" AssetDeclaration : validates

**Why 0..1 on the EthicsCommitteeMember side?** Client clarification Q12: _"Only one reviewer should be responsible for assessing the declaration."_ This means each AssetDeclaration is validated by at most one member at any given time. The `0..1` captures this constraint.

### 3.5 Income "0..*" --> "0..1" Institution : granted by

**Why 0..1 on the Institution side?** Not all income has an institutional source. Dividends, rental income, and other passive income types do not come from a registered institution. The optional side (`0..1`) on Institution reflects this.

### 3.6 ProfessionalPosition "0.._" --> "1.._" Function : performs

__Why 1.._ on the Function side?_* The enunciado uses the plural _"functions performed"_, implying a position may involve more than one function simultaneously. A minimum of one function is required.

---

## 4. Enum Decisions

---

### 4.1 AssetDeclarationType: INITIAL, REGULAR, EXCEPTIONAL

Directly derived from the enunciado which defines exactly three circumstances for submitting a declaration. These are fixed and known — no new types are expected.

### 4.2 DeclarationStatus: SUBMITTED, VALIDATED, NEEDS_CORRECTION, REJECTED

Represents the lifecycle of a declaration:

- `SUBMITTED` — the agent has submitted, awaiting review.
- `VALIDATED` — the Ethics Committee approved it.
- `NEEDS_CORRECTION` — inconsistencies found; agent must correct and resubmit.
- `REJECTED` — definitively rejected (client Q3). Cannot be reopened (BR16).

The key distinction between NEEDS_CORRECTION and REJECTED is explained in section 2.5.

### 4.3 DeclarationSection: INCOME, POSITIONS_HELD, REAL_ESTATE_ASSETS, SHAREHOLDINGS

Derived directly from client clarification Q22, which explicitly named the four sections of a declaration. Used in `DeclarationComment` to identify which section has inconsistencies.

### 4.4 InstitutionType: COMPANY, POLITICAL_PARTY, FOUNDATION, INSTITUTE, ASSOCIATION

Derived from US03 which lists the exact types of institutions in the system. Selected from a predefined list (client Q2b).

### 4.5 PoliticalRole: DEPUTY, MINISTER, COUNCILLOR, MAYOR, PARISH_COUNCIL_PRESIDENT

Derived from the enunciado's definition of Political Agent. Used in `Mandate` to capture what role was exercised during a given period.

### 4.6 PositionType: PUBLIC, PRIVATE, SOCIAL

Derived from the enunciado: _"public, private, and social positions held."_ Classifies each ProfessionalPosition by the nature of the institution sector.

### 4.7 AssetType: URBAN, RURAL

Derived from the enunciado: _"real estate: urban and rural."_ Only two types are currently in scope (client Q22 notes vehicles, aircraft and boats may be added in future).

### 4.8 ParticipationType: QUOTA, SHARE, BOND, GOVERNMENT_BOND

Derived from client clarification Q4: _"shares, company quotas, government bonds and other bonds."_ Replaces the earlier generic HOLDING value which was too vague.

### 4.9 IncomeSource: SUPPORT_SUBSIDY, DIVIDEND, RENTAL, OTHER

Derived from client clarification Q5: _"All types of income that are declared in the Income Section"_ — including side incomes, dividends, and other asset-derived income. `OTHER` provides a catch-all for income types not explicitly listed.

### 4.10 ComplaintCategory: CONFLICT_OF_INTEREST, ILLICIT_ENRICHMENT, OMISSION_OF_INFORMATION, MISCONDUCT, OTHER

Client clarification Q15 confirmed that predefined conflict categories are appropriate. These categories reflect the main transparency concerns the portal is designed to address.

### 4.11 UserRole: CITIZEN, JOURNALIST, POLITICAL_AGENT, ADMINISTRATOR, ETHICS_COMMITTEE_MEMBER

Used exclusively in `RegistrationRequest` to capture what role the applicant is requesting. Not used in the `User` hierarchy itself — there, the subclass type already expresses the role implicitly.

### 4.12 RegistrationRequestStatus: PENDING, APPROVED, REJECTED

Represents the lifecycle of a registration request:

- `PENDING` — submitted, awaiting administrator decision.
- `APPROVED` — account created automatically (client Q2a).
- `REJECTED` — denied, with mandatory rejection reason (client Q10, Q21).

---

## 5. Business Rules Explained

|Rule|Class|Explanation|
|---|---|---|
|**BR01**|Mandate|A Political Agent cannot have two overlapping mandates — this would be logically impossible in the real world. `endDate` may be null if the mandate is still active.|
|**BR02**|BusinessParticipation|Shareholdings only make sense in companies — not in foundations, political parties, or associations.|
|**BR03**|RegistrationRequest|Approval automatically creates the User account (client Q2a). `processedAt` is null while PENDING.|
|**BR04**|AssetDeclaration|Only EXCEPTIONAL declarations can reference a previous declaration via the `corrects` association, since only exceptional declarations are submitted to correct previous ones.|
|**BR05**|ProfessionalPosition|A null `endDate` means the position is currently active — a common pattern for open-ended temporal data.|
|**BR06**|Complaint|The complaint date must fall within the mandate's active period — you cannot complain about a role that wasn't active on that date.|
|**BR07**|AssetDeclaration|The first declaration of any Political Agent must be INITIAL — submitted when they begin their mandate.|
|**BR08**|EthicsCommitteeMember|Only one member reviews a declaration at a time (client Q12).|
|**BR09**|Income|A null `endDate` means the income source is currently active.|
|**BR10**|AssetDeclaration|All sections may be left blank (client Q1) — a declaration can be submitted even if the agent has nothing to declare in a given section.|
|**BR11**|BusinessParticipation|`percentageStake` only applies to QUOTA type participations (client Q4).|
|**BR12**|RegistrationRequest|A rejection reason is mandatory when the status is REJECTED (client Q10, Q21).|
|**BR13**|Complaint|Attachment is optional (client Q15).|
|**BR14**|Complaint|Reference note is optional — not all fields need to be mandatory (client Q15).|
|**BR15**|User|Password must be 7+ alphanumeric characters with at least 3 capital letters and 2 digits. No special characters (client Q19).|
|**BR16**|DeclarationStatus|A REJECTED declaration is permanently closed (client Q3). The Political Agent must submit a new EXCEPTIONAL declaration.|
|**BR17**|Income|Institution is optional for Income — dividends and rental income are not granted by a registered institution.|

---

## 6. Decisions Discarded and Why

|Decision|Why discarded|
|---|---|
|**Mandate linked to Institution**|Political mandates are exercised in political bodies (Parliament, Government), not in the Institution types defined in our model (companies, foundations, etc.).|
|**Inheritance for AssetDeclarationType**|INITIAL, REGULAR, EXCEPTIONAL have no distinct attributes or behaviours — an Enum is sufficient and avoids unnecessary complexity.|
|**SupportSubsidy as a separate class**|Client Q22 confirmed Income is a first-class declaration section. SupportSubsidy was absorbed into the Income class with `IncomeSource = SUPPORT_SUBSIDY`.|
|**payment attribute in ProfessionalPosition**|With Income as a dedicated section, storing payment inside ProfessionalPosition would create redundancy and inconsistency.|
|**ComplaintStatus Enum**|The client (Q15) did not validate a status lifecycle for complaints and emphasised simplicity. A single-value enum is meaningless.|
|**Income as a derived concept (not a class)**|Initially, income was derived from ProfessionalPosition.payment and SupportSubsidy.amount. Client Q22 confirmed Income is a dedicated section — it must be a first-class entity.|
|**Journalist/Citizen linked to AssetDeclaration**|These actors consult declarations, but consultation is behaviour — not structure. No data is created by the act of consulting.|
|**additionalInfo: String in RegistrationRequest**|A generic String field to store role-specific data violates OO principles. Replaced by a proper subclass hierarchy.|

---

_Document generated during Sprint 1 development. Last updated: v10.0 of the Domain Model._