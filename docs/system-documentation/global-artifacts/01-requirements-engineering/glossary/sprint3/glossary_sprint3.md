# Business Domain Glossary
## Transparency Portal — Sprint 3 | Domain Model v12.1

> Terms, Expressions and Acronyms (TEA) organized alphabetically.
> Each entry is mapped to the corresponding concept in the Conceptual Domain Model (MCD v14.1).
> Synonyms and alternative designations found in the project documentation are listed where applicable.

---

## Index

[A](#a) · [B](#b) · [C](#c) · [D](#d) · [E](#e) · [F](#f) · [H](#h) · [I](#i) · [J](#j) · [L](#l) · [M](#m) · [N](#n) · [O](#o) · [P](#p) · [R](#r) · [S](#s) · [T](#t) · [U](#u) · [V](#v)

---

## A

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="administrator"></a>**Administrator** | **Administrador** | A system stakeholder (`Administrator`, subclass of [`User`](#user)) responsible for accepting or rejecting [Registration Requests](#registration-request), registering [Institutions](#institution), and registering [Functions](#function). Manages system access and master data configuration. *Also referred to as: System Administrator.* |
| <a id="asset"></a>**Asset** | **Bem Imóvel / Ativo** | In the context of [Declaration of Interests](#declaration-of-interests): real estate property (`RealEstate`) or vehicle (`Vehicle`) owned by a [Political Agent](#political-agent), declared with its estimated value and acquisition date. In the context of the [Relations Map](#relations-map): a vertex type representing a company, property, or fund associated with a political actor. *Synonyms in enunciado: property, belonging.* |
| <a id="asset-item"></a>**Asset Item** | **Item de Ativo** | An individual asset entry (`AssetItem`, abstract) within the [Asset Section](#declaration-of-interests) of a [Declaration of Interests](#declaration-of-interests). Concrete types include [Real Estate](#real-estate) and [Vehicle](#vehicle). |
| <a id="asset-section"></a>**Asset Section** | **Secção de Ativos** | The section of a [Declaration of Interests](#declaration-of-interests) that contains all declared [Asset Items](#asset-item) (real estate and vehicles). May be left blank if the agent has no assets to declare (BR10). |
| <a id="asset-type"></a>**Asset Type** | **Tipo de Bem Imóvel** | Classifies a [Real Estate](#real-estate) asset as either urban or rural (`AssetType` Enum: `URBAN`, `RURAL`). |

---

## B

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="balance-sheet"></a>**Balance Sheet** | **Balanço Patrimonial** | An informal designation used in the enunciado for a [Declaration of Interests](#declaration-of-interests), reflecting that it represents a snapshot of a political agent's financial situation. *Synonym: [Declaration of Interests](#declaration-of-interests), [Asset Declaration](#asset-declaration).* |
| <a id="business-participation"></a>**Business Participation** | **Participação Societária** | A non-real-estate financial holding (`BusinessParticipationItem`) declared by a [Political Agent](#political-agent) in a company, including its acquisition cost, market value, and participation type. Must be associated with an [Institution](#institution) of type `COMPANY` (BR02). Classified by [Participation Type](#participation-type). |
| <a id="business-participation-section"></a>**Business Participation Section** | **Secção de Participações Societárias** | The section of a [Declaration of Interests](#declaration-of-interests) that contains all declared [Business Participation](#business-participation) entries. May be left blank (BR10). |

---

## C

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="citizen"></a>**Citizen** | **Cidadão Comum** | A platform user (`Citizen`, subclass of [`User`](#user)) who scrutinises [Political Agents](#political-agent) and may submit [Complaints](#complaint). Has restricted access to sensitive data — asset location is limited to parish level. *Also referred to in the enunciado as: Ordinary Citizen.* |
| <a id="complaint"></a>**Complaint** | **Queixa / Denúncia** | A formal report (`Complaint`) submitted by a [Citizen](#citizen) regarding one or more [Political Agents](#political-agent) in a specific [Mandate](#mandate) and on a specific date. The complaint date must fall within the active period of at least one referenced [Mandate](#mandate) (BR06). May include a [Complaint Category](#complaint-category), description, reference note, and optional file attachment. |
| <a id="complaint-assessment"></a>**Complaint Assessment** | **Avaliação de Queixa** | The process by which a member of the [Ethics Committee](#ethics-committee) evaluates a submitted [Complaint](#complaint) and classifies it as valid or invalid. When classified as invalid, a reason or explanation must be provided (US27). |
| <a id="complaint-category"></a>**Complaint Category** | **Categoria de Denúncia** | Classifies a [Complaint](#complaint) according to its nature (`ComplaintCategory` Enum: `CONFLICT_OF_INTEREST`, `ILLICIT_ENRICHMENT`, `OMISSION_OF_INFORMATION`, `MISCONDUCT`, `OTHER`). |
| <a id="complaint-status"></a>**Complaint Status** | **Estado da Denúncia** | Tracks the current state of a [Complaint](#complaint) in its review lifecycle (`ComplaintStatus` Enum: `OPEN`, `UNDER_REVIEW`, `CLOSED`). |
| <a id="conflict-of-interest"></a>**Conflict of Interest** | **Conflito de Interesses** | A situation where a [Political Agent](#political-agent)'s private professional activities or financial holdings may influence their public mandate. Detected through [Declaration of Interests](#declaration-of-interests) analysis and through indirect chains in the [Relations Map](#relations-map) (e.g. a person holding a position in a public organization that influences a company). |
| <a id="crystal-clear"></a>**Crystal Clear** | **Crystal Clear** | The name of the Transparency Portal platform, as referenced in the project enunciado. *Synonym: [Transparency Portal](#transparency-portal).* |

---

## D

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="asset-declaration"></a>**Asset Declaration** | **Declaração de Interesses** | Alternative designation used in the enunciado for [Declaration of Interests](#declaration-of-interests). *Synonym: [Declaration of Interests](#declaration-of-interests), [Balance Sheet](#balance-sheet).* |
| <a id="declaration-comment"></a>**Declaration Comment** | **Comentário de Declaração** | A remark (`DeclarationComment`) written by an [Ethics Committee](#ethics-committee) member on a specific section or item of a [Declaration of Interests](#declaration-of-interests) when inconsistencies are found during validation. A comment must refer to either a Section or a specific Item, but not both (BR21). |
| <a id="declaration-of-interests"></a>**Declaration of Interests** | **Declaração de Interesses** | The central document (`DeclarationOfInterests`) submitted by a [Political Agent](#political-agent) disclosing their [Income](#income), [Professional Positions](#professional-position), [Assets](#asset), and [Business Participations](#business-participation). May be [Initial](#initial-declaration), [Regular](#regular-declaration), or [Exceptional](#exceptional-declaration). Subject to validation by the [Ethics Committee](#ethics-committee). All sections may be left blank if the agent has nothing to declare (BR10). Identified by a reference year indicating the fiscal year it pertains to (BR19). *Also referred to as: Asset Declaration, Balance Sheet.* |
| <a id="declaration-status"></a>**Declaration Status** | **Estado da Declaração** | Represents the current state of a [Declaration of Interests](#declaration-of-interests) in its lifecycle (`DeclarationStatus` Enum: `SUBMITTED`, `VALIDATED`, `REJECTED`). A declaration is `SUBMITTED` upon creation; `VALIDATED` when approved by the [Ethics Committee](#ethics-committee); `REJECTED` when definitively refused — a rejected declaration cannot be reopened (BR16). |
| <a id="declaration-type"></a>**Declaration Type** | **Tipo de Declaração** | Classifies a [Declaration of Interests](#declaration-of-interests) according to the circumstance of its submission (`DeclarationType` Enum: `INITIAL`, `REGULAR`, `EXCEPTIONAL`). |
| <a id="dataset"></a>**Dataset** | **Conjunto de Dados** | A structured set of data exported from the system for analysis. The **declaration dataset** (one row per declaration) and the **holdings dataset** (one row per agent/company pair) are the two datasets defined for Sprint 2 integration purposes. |

---

## E

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="edge"></a>**Edge** | **Aresta** | A connection between two entities in the [Relations Map](#relations-map), representing a specific type of relationship (e.g. `relativeOf`, `holdsPosition`, `ownerOf`). Edges may have direction and weight. *Synonym: Relationship (in the network context).* |
| <a id="entity"></a>**Entity** | **Entidade** | A vertex in the [Relations Map](#relations-map). Entities have four types: `person`, `organization`, `position`, and `asset`. Each entity has a life cycle defined by `startDate` and `endDate`. |
| <a id="ethics-committee"></a>**Ethics Committee** | **Comissão de Ética** | A body (`EthicsCommitteeMember`, subclass of [`User`](#user)) responsible for managing and supervising [Declarations of Interests](#declaration-of-interests), verifying incompatibilities between a [Political Agent](#political-agent)'s private activities and their [Mandate](#mandate), and investigating violations of the Code of Conduct. Only one member is responsible for reviewing a given declaration at any time (BR08). |
| <a id="exceptional-declaration"></a>**Exceptional Declaration** | **Declaração Excecional** | A [Declaration of Interests](#declaration-of-interests) (`declarationType = EXCEPTIONAL`) submitted whenever there is a significant change in declared values, when requested by the [Ethics Committee](#ethics-committee), or for the purpose of correcting errors or omissions in a previously submitted declaration. May reference the declaration it corrects (BR04). *Also referred to in the enunciado as: Extraordinary Declaration.* |

---

## F

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="family-relationship"></a>**Family Relationship** | **Relação Familiar** | A relationship inferred from the [Household](#household) section of a [Declaration of Interests](#declaration-of-interests) and exported to the [Relations Map](#relations-map) (US37). Family relationships are classified by their logical structure: **symmetric** (e.g. `spouseOf`, where A→B implies B→A); **inverse** (e.g. `childOf` vs `parentOf`, where A→B implies B→A with a different type); and **transitive** (e.g. `grandparentOf`, derived as the parent of a parent). |
| <a id="function"></a>**Function** | **Função** | A specific professional role (`Function`) performed by a [Political Agent](#political-agent) within an [Institution](#institution), as declared in a [Professional Position](#professional-position). Functions are generic across all institutions (e.g. director, professor, consultant) and are registered by an [Administrator](#administrator). *Also referred to in the enunciado as: Position.* |

---

## H

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="holdings"></a>**Holdings** | **Participações em Empresas** | A dataset (one row per agent/company pair) characterising the financial stakes held by [Political Agents](#political-agent) in companies, including total stock value, company percentage, and declaration date. Used in Sprint 2 integration (US25). |
| <a id="household"></a>**Household** | **Agregado Familiar** | The section of a [Declaration of Interests](#declaration-of-interests) in which a [Political Agent](#political-agent) declares their household members, including their partner, descendants, and any other family members the agent wishes to include (AC1 of US06). Household member data serves as the basis for inferring [Family Relationships](#family-relationship) to be exported to the [Relations Map](#relations-map) (US37). |

---

## I

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="illicit-enrichment"></a>**Illicit Enrichment** | **Enriquecimento Ilícito** | Wealth increases in a [Political Agent](#political-agent)'s successive [Declarations of Interests](#declaration-of-interests) that cannot be explained by their declared income. Detected through temporal analysis of declarations. |
| <a id="income"></a>**Income** | **Rendimento** | All financial receipts (`IncomeItem`) declared by a [Political Agent](#political-agent) as part of the Income Section of a [Declaration of Interests](#declaration-of-interests). Covers all income types including salaries, subsidies, dividends, and rental income, classified by [Income Source](#income-source). *Also referred to in the enunciado as: gross salary, side income, salaries.* |
| <a id="income-section"></a>**Income Section** | **Secção de Rendimentos** | The section of a [Declaration of Interests](#declaration-of-interests) containing all declared [Income](#income) entries. May be left blank (BR10). |
| <a id="income-source"></a>**Income Source** | **Fonte de Rendimento** | Classifies an [Income](#income) entry according to its origin (`IncomeSource` Enum: `SUPPORT_SUBSIDY`, `DIVIDEND`, `RENTAL`, `OTHER`). |
| <a id="initial-declaration"></a>**Initial Declaration** | **Declaração Inicial** | The first [Declaration of Interests](#declaration-of-interests) (`declarationType = INITIAL`) submitted by a [Political Agent](#political-agent) upon beginning a new [Mandate](#mandate). The first declaration for a given mandate must be of this type (BR07). |
| <a id="institution"></a>**Institution** | **Instituição** | An entity (`Institution`) such as a Company, Political Party, Foundation, Institute, or Association, with which a [Political Agent](#political-agent) has professional, financial, or political ties. Identified by name, tax registration number, type, nature, and location. Registered by an [Administrator](#administrator). In the [Relations Map](#relations-map) context, maps to the `organization` entity type. |
| <a id="institution-type"></a>**Institution Type** | **Tipo de Instituição** | Classifies an [Institution](#institution) according to its legal form (`InstitutionType` Enum: `COMPANY`, `POLITICAL_PARTY`, `FOUNDATION`, `INSTITUTE`, `ASSOCIATION`), selected from a predefined list. |
| <a id="integrated-situation"></a>**Integrated Situation** | **Situação Integrada** | A consolidated view of all information declared by a [Political Agent](#political-agent) up to a specific date, including their active [Mandate](#mandate), [Professional Positions](#professional-position), [Income](#income), [Assets](#asset), and [Business Participations](#business-participation). Consulted by members of the [Ethics Committee](#ethics-committee) (US09). |

---

## J

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="journalist"></a>**Journalist** | **Jornalista** | A platform user (`Journalist`, subclass of [`User`](#user)) registered with the Journalists' Union, identified by a press card number, with specific rights of access to administrative information. May analyse the evolution of a [Political Agent](#political-agent)'s [Income](#income) over time and consult [Assets](#asset) with fuller location detail than a [Citizen](#citizen). |

---

## L

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="life-cycle"></a>**Life Cycle** | **Ciclo de Vida** | The temporal progression of entities and relationships in the [Relations Map](#relations-map), defined by `startDate` and `endDate`. Entities and relationships emerge, evolve, and eventually terminate over time. |

---

## M

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="mandate"></a>**Mandate** | **Mandato** | The period (`Mandate`) during which a [Political Agent](#political-agent) exercises a specific [Political Role](#political-role), defined by a start date and an optional end date (null if still active). A political agent may hold multiple mandates simultaneously if legally compatible (BR01). Provides the temporal and role context for [Complaints](#complaint) and [Declarations of Interests](#declaration-of-interests). *Also referred to in the enunciado as: term of office.* |
| <a id="mcd"></a>**MCD** | **MCD** | Acronym for *Modelo Conceptual de Domínio* (Conceptual Domain Model). The key artefact that captures the static structure of the business domain, mapping all entities, relationships, and business rules of the Transparency Portal. |
| <a id="municipality"></a>**Municipality** | **Município** | A geographic entity (`Municipality`) that contains one or more [Parishes](#parish). Used to identify the location of [Institutions](#institution) and [Real Estate](#real-estate) assets. |

---

## N

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="nepotism"></a>**Nepotism** | **Nepotismo** | A specific conflict of interest detected through the [Relations Map](#relations-map), occurring when an individual was appointed by a relative, friend, or associate. Identified via the `appointedBy` relationship type in the network. |

---

## O

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="outlier"></a>**Outlier** | **Valor Atípico** | A financial value — such as income or asset value — that deviates significantly from the median distribution across political roles. Identified through boxplot analysis to detect potential irregularities. |

---

## P

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="parish"></a>**Parish** | **Freguesia** | A geographic entity (`Parish`) belonging to exactly one [Municipality](#municipality) (BR22). Used to identify the approximate location of [Real Estate](#real-estate) assets when full address is withheld for privacy reasons (BR20). |
| <a id="participation-type"></a>**Participation Type** | **Tipo de Participação** | Classifies a [Business Participation](#business-participation) according to its financial instrument (`ParticipationType` Enum: `QUOTA`, `SHARE`, `BOND`, `GOVERNMENT_BOND`). *Also referred to in the enunciado as: quotas, shares, holdings.* |
| <a id="political-agent"></a>**Political Agent** | **Agente Político** | An individual (`PoliticalAgent`, subclass of [`User`](#user)) who performs a political function — such as Deputy, Minister, Councillor, Mayor, or Parish Council President — and is required to submit [Declarations of Interests](#declaration-of-interests). Identified by a national identity card number. In the [Relations Map](#relations-map) context, maps to the `person` entity type. *Also referred to in the enunciado as: political actor, MP, official.* |
| <a id="political-role"></a>**Political Role** | **Cargo Político** | The specific political function exercised by a [Political Agent](#political-agent) during a [Mandate](#mandate) (`PoliticalRole` Enum: `DEPUTY`, `MINISTER`, `COUNCILLOR`, `MAYOR`, `PARISH_COUNCIL_PRESIDENT`), selected from a predefined list. |
| <a id="position-type"></a>**Position Type** | **Tipo de Posição** | Classifies a [Professional Position](#professional-position) according to the nature of the sector where it is held (`PositionType` Enum: `PUBLIC`, `PRIVATE`, `SOCIAL`). |
| <a id="product-owner"></a>**Product Owner** | **Dono do Produto** | The person representing the organisation that intends to develop the Transparency Portal. In Sprint 2, acts as the actor for integration US (US24, US25, US26) and relations map US (US19–US21). |
| <a id="professional-position"></a>**Professional Position** | **Cargo / Posição Profissional** | A public, private, or social position (`ProfessionalPositionItem`) held (or previously held) by a [Political Agent](#political-agent) in an [Institution](#institution), declared with the [Functions](#function) performed, the payment received, and the period of activity. In the [Relations Map](#relations-map) context, maps to the `position` entity type. |
| <a id="professional-position-section"></a>**Professional Position Section** | **Secção de Posições Profissionais** | The section of a [Declaration of Interests](#declaration-of-interests) containing all declared [Professional Position](#professional-position) entries. May be left blank (BR10). |

---

## R

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="real-estate"></a>**Real Estate** | **Bem Imóvel** | A real estate property (`RealEstate`, subclass of `AssetItem`) owned by a [Political Agent](#political-agent), classified as urban or rural, declared with its estimated value, acquisition date, and location. Location visibility varies by user role (BR20). *Also referred to in the enunciado as: property, homes.* |
| <a id="registration-request"></a>**Registration Request** | **Pedido de Registo** | A request (`RegistrationRequest`, abstract with subclasses per role) submitted by a future user to be registered on the platform with appropriate permissions. Includes role-specific data. Processed (accepted or rejected) by an [Administrator](#administrator). A rejection reason is mandatory when the request is refused (BR12). |
| <a id="registration-request-status"></a>**Registration Request Status** | **Estado do Pedido de Registo** | Represents the current state of a [Registration Request](#registration-request) (`RegistrationRequestStatus` Enum: `PENDING`, `APPROVED`, `REJECTED`). |
| <a id="regular-declaration"></a>**Regular Declaration** | **Declaração Regular** | A [Declaration of Interests](#declaration-of-interests) (`declarationType = REGULAR`) submitted annually by a [Political Agent](#political-agent) while performing a political function. *Also referred to in the enunciado as: annual declaration.* |
| <a id="relations-map"></a>**Relations Map** | **Mapa de Relações** | A heterogeneous and multi-relational network visualisation representing connections between political actors and other entities (persons, organisations, positions, assets). Constructed from CSV data and represented using adjacency matrices. Used to detect influence, [Nepotism](#nepotism), and [Conflicts of Interest](#conflict-of-interest). |

---

## S

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="side-income"></a>**Side Income** | **Rendimento Paralelo** | Earnings received from secondary activities such as consulting or board memberships, declared as an [Income](#income) entry. Reveals potential [Conflicts of Interest](#conflict-of-interest) between a political agent's private activities and their public mandate. *Also referred to in the enunciado as: side jobs.* |
| <a id="snapshot"></a>**Snapshot** | **Estado Temporal** | The state of the [Relations Map](#relations-map) network at a specific moment in time. The model is based on discrete time snapshots, forming a temporal sequence of network states. |

---

## T

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="term-of-office"></a>**Term of Office** | **Mandato / Período de Exercício** | The period during which a [Political Agent](#political-agent) performs their political function. *Synonym: [Mandate](#mandate).* |
| <a id="transparency-portal"></a>**Transparency Portal** | **Portal da Transparência** | The IT solution (the system as a whole, also known as *Crystal Clear*) that supports the registration, evaluation, and analysis of [Declarations of Interests](#declaration-of-interests) by [Political Agents](#political-agent), promoting transparency in the political system. *Synonym: Crystal Clear, Crystal Clear platform.* |

---

## U

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="user"></a>**User** | **Utilizador** | Any authenticated individual (`User`, abstract) with access to the Transparency Portal. Must authenticate with a password of 7 or more alphanumeric characters (no special characters), including at least 3 capital letters and 2 digits (BR15). Specialised into [Administrator](#administrator), [Citizen](#citizen), [Journalist](#journalist), [Political Agent](#political-agent), and [Ethics Committee](#ethics-committee) member. |
| <a id="user-manual"></a>**User Manual** | **Manual do Utilizador** | A stand-alone document written in English providing step-by-step instructions for using the Crystal Clear platform. Must consider the platform's diverse users and follow user guide best practices. Required as a non-functional deliverable of Sprint 2. |
| <a id="user-role"></a>**User Role** | **Papel do Utilizador** | Classifies the type of access and permissions a user holds on the platform (`UserRole` Enum: `CITIZEN`, `JOURNALIST`, `POLITICAL_AGENT`, `ADMINISTRATOR`, `ETHICS_COMMITTEE_MEMBER`). Selected from a predefined list when submitting a [Registration Request](#registration-request). |

---

## V

| **_TEA_** (EN) | **_TEA_** (PT) | **_Description_** (EN) |
|:---|:---|:---|
| <a id="vehicle"></a>**Vehicle** | **Veículo** | A vehicle asset (`Vehicle`, subclass of `AssetItem`) owned by a [Political Agent](#political-agent), classified by type (car, boat, aircraft, or other), declared with its estimated value, acquisition date, and licence plate. |