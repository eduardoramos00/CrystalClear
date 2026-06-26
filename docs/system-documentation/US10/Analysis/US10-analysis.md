# US010 - Analyse the Evolution of a Political Agent's Income

## 2. Analysis

### 2.1. Relevant Domain Model Excerpt

![US010-DM](svg/US010-DM.svg)

---

### 2.2. Other Remarks

Income is a first-class section of an Asset Declaration in the
domain model, represented by the `Income` class. It is not a
derived concept — each income entry is explicitly declared by
the Political Agent with an amount, description, source type
(IncomeSource: SUPPORT_SUBSIDY, DIVIDEND, RENTAL, OTHER), and
an optional associated Institution. The total income per
declaration is the sum of all `Income.amount` values declared
within that declaration.

Institution is optional for Income entries — not all income
types have an institutional source. Dividends and rental income,
for example, derive from assets owned by the agent rather than
from a registered institution (BR17).

Absolute and relative variations between consecutive declarations
are computed dynamically by the system — they are not persisted
in the domain model but calculated at query time.

The analysis period filter applies to
`AssetDeclaration.submissionDate`. Declarations whose submission
date falls outside the specified start and end dates are excluded
from the analysis, even if they are VALIDATED.

Declarations with status SUBMITTED, NEEDS_CORRECTION, or REJECTED
must be excluded from the analysis. Only VALIDATED declarations
are included (AC7).

If only one VALIDATED declaration exists within the period,
the system can display its income breakdown but cannot compute
any variation. This is the scenario captured in AC5.
