# US06 - Submit a Declaration of Interests

## 1. Requirements Engineering

### 1.1 User Story Description

US06 - As a Political Agent, I want to submit a declaration of interests including professional positions, income, assets, and business participations.

---

### 1.2 Customer Specifications and Clarifications

**From the requirements document:**
- Declarations of interests must include:
  - professional positions (public, private, social), including institution, function, and applicable dates;
  - income (e.g., supports, subsidies, dividends, rentals), including their source;
  - assets (urban and rural real estate; vehicles such as cars, boats, and aircraft) with their estimated value;
  - business participations (e.g., quotas, shares, bonds) in companies, with their respective values;
  - household information, including the agent's partner, descendants, and any other family members the agent wishes to declare *(AC1)*.

- Declarations may be of type:
  - INITIAL (at the start of a mandate),
  - REGULAR (periodically),
  - EXCEPTIONAL (when relevant changes occur or corrections are needed, in which case information regarding the declaration being amended or the reason for the amendment must be provided) *(AC3)*.

- Declarations are submitted by Political Agents and later validated by the Ethics Committee.

- When submitting a new declaration, the agent may import data from a previous declaration to simplify the process *(AC2)*.

---

**From client clarification / modelling decisions:**
- A declaration may be submitted even if one or more sections are left blank, provided the Political Agent has no information to declare in those sections.
- The declaration is structured around five main sections: professional positions, income, assets, business participations, and household.
- Income includes all types of declared income, including side income, dividends, rental income, supports, and subsidies.
- Business participations include non-real-estate financial participations, typically shares, company quotas, government bonds, and other bonds, and may include acquisition cost, market value, and percentage stake when applicable.
- Assets must include the acquisition date, since that information is relevant for analysing changes over time.
- No supporting documents are required during the declaration submission process.
- Before filling in the declaration, the Political Agent must select the **Mandate** to which the declaration pertains, since an agent may hold multiple mandates simultaneously.

---

**Team interpretation:**
- A declaration acts as a **snapshot of the political agent's financial situation at a given moment in time**, always scoped to a specific mandate.
- The Political Agent may submit multiple declarations over time, allowing temporal tracking of changes.
- The system must support different declaration types:
  - INITIAL declarations are required at the start of a mandate and may only be submitted once per mandate;
  - REGULAR declarations capture periodic updates;
  - EXCEPTIONAL declarations may be used to correct or update previous declarations, and must reference the declaration being amended or state the reason.
- All declaration sections may be empty if the Political Agent has nothing to declare in that category.
- The submission process must ensure that all data is correctly structured and associated with the declaration before being persisted.
- Since `Income` is a dedicated section of the declaration, financial gain is modelled there rather than as an attribute of `ProfessionalPositionItem`.

---

### 1.3 Acceptance Criteria

**AC1:** The declaration of interests must include a section in which the Political Agent declares their household (including their partner, descendants, and any other family members the agent wishes to declare).

**AC2:** When submitting the declaration of interests, the agent should be able to import data from a previous declaration in order to simplify the process. Imported items may be kept, extended with an end date, or supplemented with new ones.

**AC3:** Declarations of Interest are submitted according to their type: Initial (only the first time for a given mandate); Regular (once a year); and Exceptional (in which case information regarding the Declaration of Interest being amended or the reason for the amendment must be provided).

**AC4:** The Political Agent must be authenticated in the system before submitting a declaration of interests.

**AC5:** Before filling in the declaration, the Political Agent must select the Mandate to which the declaration pertains.

**AC6:** Each professional position must include the position type, the institution, the function performed, payment, and the applicable dates.

**AC7:** Each income entry must include the amount, description, source, and applicable dates.

**AC8:** Each asset must include its type, estimated value, and acquisition date. Real estate must also include municipality and optional parish; vehicles must also include vehicle type and licence plate.

**AC9:** Each business participation must include the company (institution), the participation type, percentage stake (when applicable), acquisition cost, and market value.

**AC10:** Each family member in the household section must include their name, birth date, and family relationship type.

**AC11:** The declaration must be associated with the Political Agent and Mandate it pertains to.

**AC12:** After submission, the declaration must be stored in the system with status **SUBMITTED**.

---

### 1.4 Found out Dependencies

* **US01**, since the Political Agent must be registered in the platform.
* **US02**, since the registration must be approved by the Administrator.
* **US03**, since institutions must be available in the system.
* **US04**, since institutions must be registered in the system before being used in a declaration.
* **US05**, since functions must be defined for professional positions.

---

### 1.5 Input and Output Data

#### Input Data

**Mandate selection**

* mandate (selected from the agent's active mandates)

**Declaration header**

* declaration type (INITIAL / REGULAR / EXCEPTIONAL)
* reference year
* submission date
* reference to amended declaration or reason *(EXCEPTIONAL only)*
* previous declaration to import from *(optional)*

**Professional Position**

* position type (PUBLIC / PRIVATE / SOCIAL)
* institution
* function(s) performed
* payment
* start date
* end date *(optional — null if still active)*

**Income**

* amount
* description
* source (SUPPORT\_SUBSIDY / DIVIDEND / RENTAL / OTHER)
* institution *(optional)*
* start date
* end date *(optional — null if still active)*

**Asset — Real Estate**

* asset type (URBAN / RURAL)
* description
* municipality
* parish *(optional)*
* estimated value
* acquisition date

**Asset — Vehicle**

* vehicle type (CAR / BOAT / AIRCRAFT / OTHER)
* description
* licence plate
* estimated value
* acquisition date

**Business Participation**

* company (institution of type COMPANY)
* participation type (QUOTA / SHARE / BOND / GOVERNMENT\_BOND)
* percentage stake *(only for QUOTA)*
* acquisition cost
* market value

**Household — Family Member**

* name
* birth date
* family relationship type (SPOUSE / CHILD / PARENT / SIBLING / GRANDCHILD / GRANDPARENT / OTHER)

---

#### Output Data

* summary of the submitted declaration of interests
* identification of the Political Agent and Mandate associated with the declaration
* declaration status (**SUBMITTED**)

---

### 1.6 System Sequence Diagram (SSD)

![US06-SSD](SVG/US006-SSD.svg)

---

### 1.7 Other Relevant Remarks

**(i) Special requirements:**
- The system must enforce that only authenticated Political Agents can submit declarations.
- Each submitted declaration must be associated with exactly one Political Agent and one Mandate.
- The declaration must be stored with status **SUBMITTED**, meaning it is pending validation by the Ethics Committee.
- The system must ensure consistency of the data:
  - Business participations must be linked to institutions of type COMPANY;
  - Percentage stake must only be provided when the participation type is QUOTA;
  - Dates must be coherent (startDate ≤ endDate when endDate is provided);
  - The first declaration for a given mandate must be of type INITIAL.

---

**(ii) Data and/or technology variations:**
- Some fields are optional and depend on real-world scenarios:
  - endDate may be null for ongoing professional positions or income;
  - parish is optional for real estate assets;
  - institution is optional for income entries.
- The system must support partial declarations where some sections are empty.
- The correction of previous declarations is supported through EXCEPTIONAL declarations, which must reference the amended declaration or state the reason for the amendment.
- When importing from a previous declaration, the agent may add new items or set an end date on existing ones; the import does not modify the original declaration.
