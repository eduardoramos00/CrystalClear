# US011 - Consult Political Agent Assets on a Specific Date

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

![US011-DM](svg/US011-DM.svg)

---

### 2.2. Other Remarks

The `location` attribute of `Asset` stores the full address.
  The filtering of location detail by user role (AC2) must be
  enforced at the application layer — the system must never expose
  the full address to a Citizen, even partially.

The `acquisitionDate` attribute of `Asset` is required to support
  temporal analysis of asset value changes over time (client Q6).
  It must always be displayed regardless of the user's role, as it
  carries no sensitive information.

The "specific date" parameter acts as a temporal filter over
  `AssetDeclaration.submissionDate`. The system must return assets
  from the most recent VALIDATED declaration submitted on or before
  the given date — not all declarations up to that date.

If the political agent has multiple VALIDATED declarations before
  the given date, only the assets from the most recent one should
  be displayed, as it represents the most current known state.

Declarations with status SUBMITTED, NEEDS_CORRECTION, or REJECTED
  must be excluded from the query. Only VALIDATED declarations are
  publicly accessible (AC6).
