# US011 - Consult the Assets of a Political Agent on a Specific Date

## 3. Design

### 3.1. Rationale

**The rationale grounds on the SSD interactions and the identified input/output data.**

| Interaction ID | Question: Which class is responsible for... | Answer | Justification (with patterns) |
|:---|:---|:---|:---|
| Step 1 — Citizen/Journalist asks to consult assets | ...handling the user's request to initiate the use case? | `ConsultPoliticalAgentAssetsUI` | **Pure Fabrication** — the UI class manages all direct interaction with the user. |
| Step 2 — System shows list of Political Agents | ...knowing all registered Political Agents? | `PoliticalAgentRepository` | **Information Expert** — holds all `PoliticalAgent` instances. **Pure Fabrication** — created for **Low Coupling**. |
| Step 2 — System shows list of Political Agents | ...coordinating the retrieval and returning the list to the UI? | `ConsultPoliticalAgentAssetsController` | **Controller** — receives system events and delegates to the appropriate classes. |
| Step 3 — User selects a Political Agent | ...receiving the selected agent from the user? | `ConsultPoliticalAgentAssetsUI` | **Pure Fabrication** — the UI captures all user input. |
| Steps 4–5 — System requests and receives consultation date | ...prompting and capturing the consultation date? | `ConsultPoliticalAgentAssetsUI` | **Pure Fabrication** — the UI handles all input/output. |
| Step 6 — System retrieves most recent VALIDATED declaration | ...knowing the most recent VALIDATED declaration of an agent on or before a given date? | `DeclarationRepository` | **Information Expert** — holds all `DeclarationOfInterests` instances and can query by agent and date. **Pure Fabrication** — created for **Low Coupling**. |
| Step 6 — System retrieves asset items | ...knowing the asset items of a declaration? | `AssetSection` | **Information Expert** — has direct access to its `AssetItem` list. |
| Step 6 — System applies role-based visibility filter | ...deciding which location detail to expose based on the current user's role? | `ConsultPoliticalAgentAssetsController` | **Controller / Protected Variations** — isolates the visibility logic from the UI. The UI always receives already-filtered `AssetDTO` objects and never accesses the full address directly. |
| Step 6 — System displays assets or message | ...presenting the filtered asset list or an informative message? | `ConsultPoliticalAgentAssetsUI` | **Pure Fabrication** — the UI is responsible for all output to the user. |

### Systematization

According to the taken rationale, the conceptual classes promoted to software classes are:

* `PoliticalAgent`
* `DeclarationOfInterests`
* `AssetSection`
* `AssetItem`
* `RealEstate`
* `Municipality`
* `Parish`

Other software classes (i.e. Pure Fabrication) identified:

* `ConsultPoliticalAgentAssetsUI`
* `ConsultPoliticalAgentAssetsController`
* `PoliticalAgentRepository`
* `DeclarationRepository`
* `AssetDTO`

---

## 3.2. Sequence Diagram (SD)

![US011-SD](svg/US011-SD.svg)

---

## 3.3. Class Diagram (CD)

![US011-CD](svg/US011-CD.svg)
