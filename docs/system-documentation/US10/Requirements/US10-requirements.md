# US010 - Analyze the Evolution of a Political Agent's Income

## 1. Requirements Engineering

### 1.1. User Story Description

As a journalist, I want to analyse the evolution of a Political Agent's
income over a given period of time (between two dates).

---

### 1.2. Customer Specifications and Clarifications

**From the requirements document:**
- Income evolution must be analysed over a given period of time,
  defined between two dates.
- Analysis Tools are designed to analyse information in declarations
  from a temporal perspective to detect omissions, inconsistencies,
  and incompatibilities.
- Only Journalists have access to this feature.

**From client clarification (Forum):**
- Income covers all types of income declared in the Income Section —
  including primary income, side incomes, dividends, rental income,
  and other income derived from assets. (Q5)
- US10 does not relate to the Integrated Declaration. The Integrated
  Declaration provides a broader overview of assets, income, positions
  held, and investment portfolios. US10 focuses exclusively on the
  temporal evolution of declared income. (Q7)

**Team interpretation:**
- Income is a first-class section of an Asset Declaration, represented
  by the Income class in the domain model. Each Income entry has an
  amount, a description, a source (IncomeSource: SUPPORT_SUBSIDY,
  DIVIDEND, RENTAL, OTHER), and an optional associated Institution.
- "Evolution over a period" is interpreted as presenting the income
  values per VALIDATED Asset Declaration whose submission date falls
  within the specified period, allowing the Journalist to observe how
  income changed across successive declarations.
- Only Asset Declarations with status VALIDATED are considered,
  consistent with the principle established in US11 (AC6) that
  unvalidated declarations are not publicly accessible.
- The political agent must be explicitly selected by the Journalist
  before the period is defined.

---

### 1.3. Acceptance Criteria

**AC1:** The political agent must be selected from a list of
registered political agents.

**AC2:** The Journalist must define the analysis period by providing
two dates — a start date and an end date.

**AC3:** The system must display, for each VALIDATED Asset Declaration
whose submission date falls within the specified period, the following
income breakdown:
- Total income per declaration (sum of all declared Income amounts)
- Income split by source type (SUPPORT_SUBSIDY, DIVIDEND, RENTAL,
  OTHER), showing for each entry:
  - Income source type
  - Amount
  - Description
  - Associated institution (if applicable)

**AC4:** The system must display, between each pair of consecutive
declarations in the period, the income variation:
- Absolute variation (value increase or decrease)
- Relative variation (percentage increase or decrease)

**AC5:** If fewer than two VALIDATED declarations exist for the
specified agent within the given period, the system must inform
the Journalist that evolution analysis is not possible, as at
least two declarations are required for comparison.

**AC6:** If no VALIDATED declarations exist for the specified agent
within the given period, the system must inform the Journalist
accordingly.

**AC7:** Declarations with status SUBMITTED, NEEDS_CORRECTION,
or REJECTED are excluded from the analysis.

---

### 1.4. Found out Dependencies

**US01 — Register on the platform:**
A Journalist must have a registered account on the platform to access
this feature. Without US01, no authenticated Journalist exists.

**US02 — Accept/Reject registration requests:**
The registration request submitted in US01 must be approved by an
Administrator before the Journalist can authenticate and analyse income.

**US06 — Submit a Declaration of Interests:**
Income data is declared as part of an Asset Declaration, specifically
through the Income section. Without at least two submitted declarations
in the given period, no evolution analysis is possible.

**US08 — Validate a Declaration of Interests:**
Only Asset Declarations with status VALIDATED are included in the
analysis. Declarations with status SUBMITTED, NEEDS_CORRECTION,
or REJECTED are excluded, consistent with AC7.

---

### 1.5. Input and Output Data

**Input Data:**

* **Selected Data:**
  - Political Agent (selected from a list of registered
    political agents)

* **Typed Data:**
  - Start date of the analysis period
  - End date of the analysis period

**Output Data:**

For each VALIDATED Asset Declaration within the specified period,
the system displays:
- Declaration submission date
- Income breakdown:
  - Total income (sum of all Income amounts in the declaration)
  - Per Income entry: source type, amount, description,
    and associated institution (if applicable)
- Variation relative to the previous declaration in the period:
  - Absolute variation (positive or negative value)
  - Relative variation (percentage increase or decrease)

If fewer than two VALIDATED declarations exist within the period,
the system displays an informative message stating that evolution
analysis requires at least two declarations.

If no VALIDATED declarations exist within the period, the system
displays an informative message accordingly.

---

### 1.6. System Sequence Diagram (SSD)

![US010-SSD](SVG/US010-SSD.svg)

---

### 1.7. Other Relevant Remarks

**(i) Special requirements:**
- This feature is exclusive to Journalists — Citizens do not have
  access to income evolution analysis.
- Income is a dedicated section of an Asset Declaration in the domain
  model. The system aggregates all Income entries per declaration to
  compute the total income for that declaration.

**(ii) Data and/or technology variations:**
- Absolute and relative variations between declarations are computed
  values — they are not stored in the domain model but calculated
  dynamically by the system when the analysis is requested.
- Only VALIDATED declarations are included in the analysis.
  Declarations with status SUBMITTED, NEEDS_CORRECTION, or REJECTED
  are excluded.
- Income entries may or may not be associated with an Institution
  (e.g. dividends and rental income have no institutional source).

**(iii) How often this US is held:**
- This is a read-only analytical feature expected to be used
  periodically by Journalists, particularly during investigative
  reporting or periods of heightened public scrutiny. No data is
  created or modified by this interaction.
