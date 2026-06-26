# US011 - Consult the Assets of a Political Agent

## 1. Requirements Engineering

### 1.1. User Story Description

As a citizen/journalist, I want to consult the assets of a political
agent on a specific date.

---

### 1.2. Customer Specifications and Clarifications

**From the requirements document:**
- Assets include real estate (urban and rural) with their estimated value.
- Sensitive data must be partially omitted based on the user's role (AC1).

**From client clarification (Forum):**
- Knowing the properties (rural or urban) owned by a political agent,
  including their value, is relevant to the general public. (Q16)
- For security reasons, the address may be partially withheld — for
  instance, only the parish might be disclosed to citizens, rather than
  the full street and house number. Ideally, the information to be
  disclosed should be configurable. (Q16)
- In the current scope, assets are limited to real estate property
  (urban or rural). Future iterations may include vehicles, aircraft,
  and boats. (Q22)
- The acquisition date of an asset is required, as it is necessary
  to assess changes in asset value over time. (Q6)

**Team interpretation:**
- Both Citizen and Journalist can consult assets, but with different
  levels of detail:
  - Citizen: asset type, estimated value, acquisition date, and
    location restricted to parish level.
  - Journalist: asset type, estimated value, acquisition date, and
    full location detail, given their specific rights of access to
    administrative information.
- The "specific date" parameter means the system must return assets
  declared in the most recent VALIDATED Asset Declaration submitted
  on or before that date, reflecting the most recent known state of
  the agent's assets at that point in time.
- The configurable nature of data visibility is noted as a future
  consideration beyond Sprint 1 scope.

---

### 1.3. Acceptance Criteria

**AC1:** The system must display the assets of a political agent that
were declared in the most recent VALIDATED Asset Declaration submitted
on or before the specified date.

**AC2:** The level of detail displayed must vary according to the
authenticated user's role:
- Citizen: asset type, estimated value, acquisition date, and
  location restricted to parish level only.
- Journalist: asset type, estimated value, acquisition date, and
  full location detail.

**AC3:** If no assets are found for the specified political agent
on or before the given date, the system must inform the user
accordingly.

**AC4:** The political agent must be selected from a list of
registered political agents.

**AC5:** The configurable nature of data visibility is out of
scope for Sprint 1 and will be addressed in a future sprint.

**AC6:** Only assets belonging to Asset Declarations with status
VALIDATED are displayed. Declarations with status SUBMITTED,
NEEDS_CORRECTION, or REJECTED are not visible to Citizens
or Journalists.

---

### 1.4. Found out Dependencies

**US01 — Register on the platform:**
A Citizen or Journalist must have a registered account on the platform
to access this feature. Without US01, no authenticated user exists.

**US02 — Accept/Reject registration requests:**
The registration request submitted in US01 must be approved by an
Administrator before the user can authenticate and consult assets.

**US06 — Submit a Declaration of Interests:**
Assets are declared as part of an Asset Declaration. Without at least
one submitted declaration, there are no assets to consult.

**US08 — Validate a Declaration of Interests:**
Only Asset Declarations with status VALIDATED are visible to Citizens
and Journalists. Declarations with status SUBMITTED, NEEDS_CORRECTION,
or REJECTED are not publicly accessible.

---

### 1.5. Input and Output Data

**Input Data:**

* **Selected Data:**
  - Political Agent (selected from a list of registered political agents)

* **Typed Data:**
  - Consultation date (typed by the user)

**Output Data:**

For Citizen:
- Asset type (URBAN or RURAL)
- Estimated value
- Acquisition date
- Location restricted to parish level

For Journalist:
- Asset type (URBAN or RURAL)
- Estimated value
- Acquisition date
- Full location detail

In both cases, if no validated assets exist for the specified agent
on or before the given date, the system displays an informative
message to the user.

---

### 1.6. System Sequence Diagram (SSD)

![US011-SSD](SVG/US011-SSD.svg)

---

### 1.7. Other Relevant Remarks

**(i) Special requirements:**
- The system must enforce role-based data visibility at the query level —
  sensitive location data must never be transmitted to the client and
  then hidden on the interface. The filtering must occur server-side.

**(ii) Data and/or technology variations:**
- The client has indicated that the level of detail to be disclosed
  should ideally be configurable in the future. For Sprint 1, visibility
  rules are fixed as defined in AC2 and AC6. Configurability is
  deferred to a future sprint.
- Assets are currently limited to real estate (urban or rural).
  Future sprint iterations may extend this to include vehicles,
  aircraft, and boats (client Q22).

**(iii) How often this US is held:**
- This is a read-only consultation feature expected to be used
  frequently by Citizens and Journalists, particularly during periods
  of political scrutiny (e.g. elections, public investigations).
  No data is created or modified by this interaction.
