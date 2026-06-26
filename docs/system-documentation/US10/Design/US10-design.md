# US010 - Analyse the Evolution of a Political Agent's Income

## 3. Design

### 3.1. Rationale

**The rationale grounds on the SSD interactions and the identified input/output data.**

| Interaction ID | Question: Which class is responsible for... | Answer | Justification (with patterns) |
|:---|:---|:---|:---|
| Step 1 — Journalist asks to start the analysis | ...handling the user's request to initiate the use case? | `AnalyseIncomeEvolutionUI` | **Pure Fabrication** — the UI class manages all direct interaction with the user. It does not exist in the domain model. |
| Step 2 — System shows list of Political Agents | ...knowing all registered Political Agents? | `PoliticalAgentRepository` | **Information Expert** — holds all `PoliticalAgent` instances. **Pure Fabrication** — created to achieve **Low Coupling** between the Controller and the persistence layer. |
| Step 2 — System shows list of Political Agents | ...coordinating the retrieval and returning the list to the UI? | `AnalyseIncomeEvolutionController` | **Controller** — receives system events from the UI and delegates to the appropriate classes without performing domain logic itself. |
| Step 3 — Journalist selects a Political Agent | ...receiving the selected agent from the user? | `AnalyseIncomeEvolutionUI` | **Pure Fabrication** — the UI captures all user input. |
| Steps 4–5 — System requests and receives start date | ...prompting and capturing the start date? | `AnalyseIncomeEvolutionUI` | **Pure Fabrication** — the UI handles all input/output. |
| Steps 6–7 — System requests and receives end date | ...prompting and capturing the end date? | `AnalyseIncomeEvolutionUI` | **Pure Fabrication** — the UI handles all input/output. |
| Step 8 — System retrieves VALIDATED declarations | ...knowing all VALIDATED declarations of a given agent within a period? | `DeclarationRepository` | **Information Expert** — holds all `DeclarationOfInterests` instances. **Pure Fabrication** — created for **Low Coupling**. |
| Step 8 — System computes total income per declaration | ...knowing the total income of a single declaration? | `DeclarationOfInterests` | **Information Expert** — has direct access to its `IncomeSection` and its `IncomeItem` list, making it the natural expert for computing its own total income. |
| Step 8 — System computes variation between declarations | ...computing the absolute and relative variation between consecutive declarations? | `AnalyseIncomeEvolutionController` | **Controller / Low Coupling** — aggregates the totals returned by each `DeclarationOfInterests` and computes inter-declaration variations, keeping domain classes focused on their own data. |
| Step 8 — System displays result or message | ...presenting the analysis result or the informative message to the user? | `AnalyseIncomeEvolutionUI` | **Pure Fabrication** — the UI is responsible for all output to the user. |

### Systematization

According to the taken rationale, the conceptual classes promoted to software classes are:

* `PoliticalAgent`
* `DeclarationOfInterests`
* `IncomeSection`
* `IncomeItem`

Other software classes (i.e. Pure Fabrication) identified:

* `AnalyseIncomeEvolutionUI`
* `AnalyseIncomeEvolutionController`
* `PoliticalAgentRepository`
* `DeclarationRepository`

---

## 3.2. Sequence Diagram (SD)

![US010-SD](svg/US010-SD.svg)

---

## 3.3. Class Diagram (CD)

![US010-CD](svg/US010-CD.svg)