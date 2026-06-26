# OO Analysis
## Transparency Portal — Sprint 1

The construction process of the domain model is based on the client
specifications, especially the nouns (for _concepts_) and verbs
(for _relations_) used.

---

## Rationale to identify domain conceptual classes

To identify domain conceptual classes, we started by making a list of
candidate conceptual classes inspired by the list of categories suggested
in the book _"Applying UML and Patterns: An Introduction to Object-Oriented
Analysis and Design and Iterative Development"_ (Craig Larman), cross-referenced
with the problem statement and client clarifications.

---

### Conceptual Class Category List

---

**Business Transactions**

> Events or interactions that the system must record because they have
> business significance and must be traceable.

* `AssetDeclaration` — the central transaction of the system; a formal
  submission by a Political Agent disclosing their financial situation.
* `Complaint` — a formal report submitted by a Citizen about a Political
  Agent's behaviour.
* `RegistrationRequest` — a formal request submitted by a future user
  to gain access to the platform.

---

**Transaction Line Items**

> The individual items or entries that make up a transaction.

* `Income` — an individual income entry declared within an Asset Declaration,
  classified by source type (subsidy, dividend, rental, other).
* `ProfessionalPosition` — an individual position entry declared within
  an Asset Declaration.
* `Asset` — an individual real estate property declared within an Asset
  Declaration, with its estimated value and acquisition date.
* `BusinessParticipation` — an individual shareholding or financial
  instrument declared within an Asset Declaration.
* `DeclarationComment` — an individual comment written by an Ethics
  Committee member on a specific section of a declaration.

---

**Product/Service related to a Transaction or Transaction Line Item**

> The subject or object that the transaction is about.

* `Function` — the specific professional role performed within a
  Professional Position (e.g. director, consultant, professor).

---

**Transaction Records**

> Documents or records that log or support a transaction.

* `AssetDeclaration` — also serves as the formal record of a Political
  Agent's financial disclosure at a given point in time.

---

**Roles of People or Organizations**

> The roles that people or organizations play in the system.

* `PoliticalAgent` — the individual who submits Asset Declarations.
* `Citizen` — the individual who consults declarations and submits complaints.
* `Journalist` — the individual who analyses income evolution and consults assets.
* `Administrator` — the individual who manages registration requests and master data.
* `EthicsCommitteeMember` — the individual who validates declarations.

---

**Places**

> Physical or logical locations relevant to the domain.

* Not applicable in the current scope. Location is captured as an
  attribute of `Asset` (the address of a real estate property) rather
  than as a standalone concept.

---

**Noteworthy Events**

> Events that occur at a point in time that the system must remember.

* `Mandate` — the period during which a Political Agent exercises a
  specific political role; a time-bounded event with a start and
  optional end date.
* `RegistrationRequest` — the event of a user requesting access to
  the platform, with a recorded timestamp.

---

**Physical Objects**

> Tangible objects relevant to the domain.

* `Asset` — real estate property (urban or rural) owned by a Political Agent.

---

**Descriptions of Things**

> Descriptions or specifications that classify or characterize other concepts.

* `AssetDeclarationType` — describes whether a declaration is Initial,
  Regular, or Exceptional.
* `DeclarationStatus` — describes the current validation state of a
  declaration.
* `InstitutionType` — describes the legal form of an Institution.
* `PoliticalRole` — describes the political function exercised during
  a Mandate.
* `PositionType` — describes whether a Professional Position is public,
  private, or social.
* `AssetType` — describes whether an Asset is urban or rural real estate.
* `ParticipationType` — describes the type of financial instrument
  (quota, share, bond, government bond).
* `IncomeSource` — describes the origin of an Income entry (subsidy,
  dividend, rental, other).
* `ComplaintCategory` — describes the nature of a Complaint.
* `DeclarationSection` — describes which section of a declaration a
  comment refers to.

---

**Catalogs**

> Predefined lists of items from which users select.

* `Function` — a catalogue of predefined functions registered by the
  Administrator, from which Political Agents select when declaring
  Professional Positions.
* `Institution` — a catalogue of registered institutions maintained by
  the Administrator, from which Political Agents select when declaring
  positions, income sources, or business participations.

---

**Containers**

> Concepts that contain or aggregate other concepts.

* `AssetDeclaration` — contains all four sections of a declaration:
  Income entries, Professional Positions, Assets, and Business
  Participations.

---

**Elements of Containers**

> The items contained within a container.

* `Income` — element of an Asset Declaration.
* `ProfessionalPosition` — element of an Asset Declaration.
* `Asset` — element of an Asset Declaration.
* `BusinessParticipation` — element of an Asset Declaration.
* `DeclarationComment` — element of an Asset Declaration.

---

**Organizations**

> Organizations or institutions relevant to the domain.

* `Institution` — an entity (Company, Political Party, Foundation,
  Institute, or Association) referenced in declarations.

---

**Other External/Collaborating Systems**

> External systems or bodies that interact with the platform.

* Not applicable in the current scope. The Ethics Committee and
  Journalists' Union are represented as roles (`EthicsCommitteeMember`,
  `Journalist`) rather than external systems.

---

**Records of finance, work, contracts, legal matters**

> Documents that record financial, legal, or contractual information.

* `AssetDeclaration` — the formal legal record of a Political Agent's
  disclosed financial situation.
* `Mandate` — the record of a Political Agent's exercise of a political
  role during a specific period.
* `Complaint` — the formal record of a citizen's report about a
  Political Agent.

---

**Financial Instruments**

> Financial products or instruments declared in the system.

* `BusinessParticipation` — captures financial instruments such as
  company quotas, shares, bonds, and government bonds, with their
  acquisition cost and market value.
* `Income` — captures all types of financial receipts declared by a
  Political Agent, including dividends and rental income.

---

**Documents mentioned/used to perform some work**

> Documents referenced or produced during system operations.

* `AssetDeclaration` — the primary document produced and managed by
  the system.
* `RegistrationRequest` — the document submitted to request platform access.
* `DeclarationComment` — the document produced by the Ethics Committee
  during validation.

---

## Rationale to identify associations between conceptual classes

An association is a relationship between instances of objects that
indicates a relevant connection worth remembering, derived from the
List of Common Associations.

| Concept (A) | Association | Concept (B) | Justification |
|:---|:---:|---:|:---|
| `PoliticalAgent` | submits | `AssetDeclaration` | A Political Agent is the author and owner of their declarations. |
| `PoliticalAgent` | exercises | `Mandate` | A Political Agent holds one or more mandates over time, each with a distinct political role and period. |
| `AssetDeclaration` | declares | `Income` | Income entries are part of the declaration and cannot exist independently. |
| `AssetDeclaration` | declares | `ProfessionalPosition` | Professional positions are part of the declaration and cannot exist independently. |
| `AssetDeclaration` | declares | `Asset` | Real estate assets are part of the declaration and cannot exist independently. |
| `AssetDeclaration` | declares | `BusinessParticipation` | Business participations are part of the declaration and cannot exist independently. |
| `AssetDeclaration` | has | `DeclarationComment` | Comments are written on a declaration and cannot exist without it. |
| `AssetDeclaration` | corrects | `AssetDeclaration` | An Exceptional Declaration may be submitted to correct a previously submitted declaration. |
| `EthicsCommitteeMember` | validates | `AssetDeclaration` | The Ethics Committee is responsible for reviewing and validating declarations. |
| `EthicsCommitteeMember` | writes | `DeclarationComment` | Comments are produced by the Ethics Committee member during validation. |
| `ProfessionalPosition` | at | `Institution` | A Professional Position is held within a specific Institution. |
| `ProfessionalPosition` | performs | `Function` | A Professional Position involves one or more predefined functions. |
| `Income` | granted by | `Institution` | Some income types (e.g. subsidies) are received from a registered Institution. |
| `BusinessParticipation` | holds stake in | `Institution` | A Business Participation represents ownership in a specific Institution. |
| `Administrator` | processes | `RegistrationRequest` | The Administrator is responsible for approving or rejecting registration requests. |
| `Citizen` | submits | `Complaint` | A Citizen is the author of a complaint about a Political Agent. |
| `Complaint` | refers to | `Mandate` | A complaint is made about a Political Agent in a specific role and on a specific date, captured by their Mandate. |

---

## Domain Model

![Domain Model](../domain_model/domain_model_sprint1_v10_FINAL.svg)