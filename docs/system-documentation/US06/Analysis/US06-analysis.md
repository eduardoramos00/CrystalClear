## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

The following excerpt of the domain model highlights the main concepts involved in the submission of a Declaration of Interests by a Political Agent.

![US06-DM](DM/US06-DM.svg)

---

### 2.2. Other Remarks

The main concept in this user story is `DeclarationOfInterests`, which represents a declaration of interests submitted by a `PoliticalAgent` and always pertains to a specific `Mandate`.

Before filling in any data, the Political Agent must select the **Mandate** to which the declaration refers. This is necessary because a Political Agent may hold multiple mandates simultaneously, and the declaration is always scoped to one.

A `DeclarationOfInterests` is structured into five sections, each aggregating a specific type of information:

- `ProfessionalPositionSection`, containing `ProfessionalPositionItem` entries representing positions held by the political agent, including the institution, function(s) performed, payment, and applicable dates;
- `IncomeSection`, containing `IncomeItem` entries representing financial income such as supports, subsidies, dividends, or rentals, including amount, source, and optional associated institution;
- `AssetSection`, containing `AssetItem` entries representing owned assets. Assets are either `RealEstate` (with an urban or rural type, municipality, and optional parish) or `Vehicle` (with a vehicle type such as car, boat, or aircraft, and a licence plate);
- `BusinessParticipationSection`, containing `BusinessParticipationItem` entries representing participations in companies, including participation type, market value, and percentage stake when applicable;
- `HouseholdSection` *(new — AC1)*, containing `FamilyMember` entries representing the political agent's household, including partner, descendants, and any other family members the agent wishes to declare, each with a name, birth date, and family relationship type.

All sections may be left blank if the Political Agent has nothing to declare for that section.

The declaration type must follow specific rules (AC3): the first declaration for a given mandate must be of type `INITIAL`; `REGULAR` declarations are submitted annually; `EXCEPTIONAL` declarations must reference the declaration being corrected or state the reason for the amendment, and are linked via the `corrects` association.

When submitting a new declaration, the agent may optionally **import data from a previous declaration** (AC2). This pre-fills the form with items from the selected past declaration, allowing the agent to add new items or mark existing ones with an `endDate` rather than re-entering all data from scratch.

Each `DeclarationOfInterests` is associated with exactly one `PoliticalAgent` and one `Mandate`, while each political agent may submit multiple declarations over time, enabling the system to maintain a full temporal record of their financial situation.

Some elements have specific constraints:
- `BusinessParticipationItem` must always be associated with an `Institution` of type `COMPANY`;
- `percentageStake` is only applicable when `participationType` is `QUOTA`;
- `endDate` fields may be null when positions or income entries are still active.
