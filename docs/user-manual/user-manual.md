# Crystal Clear — Transparency Portal

**User Manual · Sprint 3 · Group G143**

Crystal Clear is a graphical desktop application. Every feature described in this manual is accessed through the same window: a dark sidebar on the left for navigation, and a content panel on the right that changes as you click. No command line or browser is needed.

---

## Table of contents

1. [About Crystal Clear](#1-about-crystal-clear)
2. [Starting the platform](#2-starting-the-platform)
3. [Demo accounts](#3-demo-accounts)
4. [Interface conventions](#4-interface-conventions)
5. [Requesting an account (US01)](#5-requesting-an-account-us01)
6. [Logging in](#6-logging-in)
7. [The Dashboard](#7-the-dashboard)
8. [Administrator](#8-administrator)
    - [8.1 Review registration requests (US02)](#81-review-registration-requests-us02)
    - [8.2 Register a new institution (US04)](#82-register-a-new-institution-us04)
    - [8.3 Register a new function (US05)](#83-register-a-new-function-us05)
    - [8.4 Export datasets (US24, US25, US37)](#84-export-datasets-us24-us25-us37)
9. [Political Agent](#9-political-agent)
    - [9.1 List registered institutions (US03)](#91-list-registered-institutions-us03)
    - [9.2 Submit a Declaration of Interests (US06)](#92-submit-a-declaration-of-interests-us06)
    - [9.3 My Declarations (US07)](#93-my-declarations-us07)
10. [Ethics Committee Member](#10-ethics-committee-member)
    - [10.1 Validate Declarations (US08)](#101-validate-declarations-us08)
    - [10.2 All Declarations](#102-all-declarations)
    - [10.3 Integrated Situation (US09)](#103-integrated-situation-us09)
    - [10.4 Citizen Complaints — view and assess (US12 + US27)](#104-citizen-complaints--view-and-assess-us12--us27)
11. [Citizen](#11-citizen)
    - [11.1 Submit a Complaint (US12)](#111-submit-a-complaint-us12)
    - [11.2 Real Estate Properties (US11)](#112-real-estate-properties-us11)
12. [Journalist](#12-journalist)
    - [12.1 Income Evolution (US10)](#121-income-evolution-us10)
    - [12.2 Real Estate Properties (US11)](#122-real-estate-properties-us11)
13. [Email notifications](#13-email-notifications)
14. [Logging out](#14-logging-out)
15. [Troubleshooting](#15-troubleshooting)
16. [Frequently asked questions](#16-frequently-asked-questions)

---

## 1. About Crystal Clear

Crystal Clear is a Political Transparency Portal. Political agents — deputies, ministers, mayors, parish council presidents — file their Declarations of Interests here. An Ethics Committee validates each declaration. Citizens and journalists can consult what was disclosed, and citizens can file formal complaints.

There are five roles:

| Role | What they can do |
|---|---|
| **Administrator** | Approve or reject registration requests; register institutions and functions; export official CSV datasets. |
| **Political Agent** | List institutions; submit Declarations of Interests; consult previously submitted declarations. |
| **Ethics Committee Member** | Validate submitted declarations; browse all declarations; consult an agent's Integrated Situation; view and formally assess citizen complaints. |
| **Citizen** | Submit complaints about political agents; consult declared real estate (privacy-filtered). |
| **Journalist** | Analyse an agent's income evolution; consult declared real estate with full address detail. |

---

## 2. Starting the platform

Run the application. The login screen appears automatically. There is nothing to configure before first use — demo data is seeded on every start.

---

## 3. Demo accounts

The platform seeds these accounts automatically each time it starts:

| Role | Email | Password |
|---|---|---|
| Administrator | `admin@this.app` | `ADM123it` |
| Political Agent | `joao.silva@gov.pt` | `JOA123sil` |
| Journalist | `pedro@media.pt` | `PED123jor` |
| Ethics Committee | `ana@etica.pt` | `ANA123eti` |
| Citizen | `carlos@cidadao.pt` | `CAR123car` |

The seed also creates:
- **4 institutions**: Assembleia da República, Câmara Municipal de Lisboa, Câmara Municipal do Porto, Junta de Freguesia de Paranhos.
- **5 functions**: Presidente da Câmara Municipal, Vereador, Deputado, Ministro, Secretário de Estado.
- **3 pending registration requests** for the Administrator to review.
- **2 VALIDATED declarations** by Joao Silva (reference years 2024 and 2025), which power the income evolution report (US10) and the integrated situation (US09).

All data lives in memory. Closing and reopening the application resets everything to this seeded state.

---

## 4. Interface conventions

**Sidebar.** After login a permanent sidebar appears on the left. The top section shows your name and role. The navigation section below lists only the screens your role can access. Clicking any item loads that screen on the right without reloading the window.

**Toast notifications.** Brief feedback messages slide in from the bottom of the screen. Green means success, orange means a warning, red means an error. They disappear automatically after a few seconds.

**Tables.** Most screens use a two-pane layout: a table on the left (or top) to select a record, and a detail panel on the right (or bottom) that fills in when you click a row.

**Dates.** Date pickers display a calendar icon. You can type a date directly in `dd/MM/yyyy` format or click the icon to open the calendar.

**Password rule (BR15).** Every password must be at least 7 alphanumeric characters, with at least 3 uppercase letters and at least 2 digits. Examples that pass: `ADM123it`, `ANA123eti`. Examples that fail: `admin1` (too short), `Password!1` (contains a symbol).

---

## 5. Requesting an account (US01)

On the login screen, click **Request Registration**. The registration form opens full-screen.

![Registration request form](screenshots/19-register-request.png)

Fill in the fields from top to bottom:

1. **Full Name** — displayed in menus and reports.
2. **Email** — used as the login identifier; must be unique.
3. **Password** — the rule from [§4](#4-interface-conventions) applies. The hint under the field reminds you of the requirements.
4. **Role** — select from the dropdown: CITIZEN, JOURNALIST, POLITICAL_AGENT, ADMINISTRATOR, or ETHICS_COMMITTEE_MEMBER.
5. **Role-specific field** — the form adapts depending on the role selected:
    - **Citizen**: National ID Number (NIF — 9 digits, must pass the AT check-digit algorithm).
    - **Journalist**: Press card number.
    - **Political Agent**: National ID Number (NIF), then political role (DEPUTY, MINISTER, COUNCILLOR, MAYOR, PARISH_COUNCIL_PRESIDENT), then the institution where elected, then mandate start date.
    - **Administrator / Ethics Committee**: no additional fields.

Click **Submit Registration Request**. The platform submits your request in PENDING state. You cannot log in until an Administrator approves it (see [§8.1](#81-review-registration-requests-us02)).

Click **Back to Login** at any time to return to the login screen without submitting.

---

## 6. Logging in

On the login screen, enter your email and password and press **Sign In**.

![Login screen](screenshots/00-login.png)

If the credentials are wrong, a red toast appears and the password field is cleared. Correct the information and try again.

Once authenticated, the main layout opens with the sidebar configured for your role, and the Dashboard is shown by default.

---

## 7. The Dashboard

Every role lands on the Dashboard after login. It shows a live summary of the system state:

- **Total Declarations** — total declarations in the system.
- **Pending Validation** — declarations submitted and awaiting Ethics Committee review.
- **Validated** — declarations approved by the committee.
- **Rejected** — declarations returned with comments.
- **Political Agents** — total registered agents.
- **Pending Requests** — registration requests still awaiting Administrator action.

Below the metric cards, a **Recent Declarations** table shows the latest submissions with agent name, reference year, type, status, and submission date.

The **Refresh Metrics** button updates all numbers without navigating away.

The sidebar menu changes per role — each section below shows what each role sees.

---

## 8. Administrator

Log in as `admin@this.app` / `ADM123it`.

The sidebar shows: Dashboard · Registration Requests · Register Institution · Register Function · Export Datasets (CSV).

![Administrator dashboard](screenshots/01-admin-dashboard.png)

---

### 8.1 Review registration requests (US02)

Click **Registration Requests** in the sidebar.

![Registration Requests screen](screenshots/02-admin-review-requests.png)

The screen lists every request currently in PENDING state, in a table with columns Name, Email, Role, Request Date, and Status. A badge at the top shows the count of pending requests.

Click any row to select it. A detail panel opens on the right with all fields the applicant submitted, including role-specific data (NIF for citizens and political agents, press card for journalists, mandate details for political agents).

**Approving a request.** Click **Approve**. The platform creates the user account immediately and removes the request from the list. The applicant receives an email notification confirming the approval.

**Rejecting a request.** Click **Reject**. A dialog appears asking for a rejection reason (mandatory — BR12). An empty reason is refused. Once confirmed, the request is marked rejected, the applicant receives an email with the reason (see [§13](#13-email-notifications)), and the row disappears from the pending list.

Use **Refresh** to reload the list if new requests have arrived while the screen was open.

---

### 8.2 Register a new institution (US04)

Click **Register Institution** in the sidebar.

![Register Institution screen](screenshots/03-admin-register-institution.png)

Fill in all mandatory fields (marked with `*`):

| Field | Notes |
|---|---|
| **Name** | Full official name of the institution. |
| **Type** | Dropdown: PARLIAMENT, MUNICIPALITY_COUNCIL, PARISH_COUNCIL, GOVERNMENT, COMPANY, POLITICAL_PARTY, FOUNDATION, INSTITUTE, ASSOCIATION. |
| **Tax Reg. Number** | NIF of the institution (9 digits). |
| **Nature** | Free-text description, e.g. "Local government body" or "Public". |
| **Address** | Street address. |
| **Municipality** | Municipality where the institution is located. |
| **Parish** | Optional. Leave blank if not applicable. |

Click **Register Institution** to save. A green toast confirms success and the form clears, ready for the next entry. Click **Clear** at any time to reset all fields without saving.

The new institution becomes immediately visible to Political Agents when they list institutions (US03) and when they fill Professional Positions, Incomes, or Business Participations in a declaration (US06).

---

### 8.3 Register a new function (US05)

Click **Register Function** in the sidebar.

![Register Function screen](screenshots/04-admin-register-function.png)

The screen is split into two panels. The left panel has a single input field:

- **Function Name** — the title of the role, e.g. "Director", "Consultant", "Secretary-General".

Click **Register Function** to save. The new function appears immediately in the **Registered Functions** list on the right panel, which shows all functions currently in the system.

Functions are the job titles Political Agents pick when adding a Professional Position to a declaration. The seeded data already includes five common ones. Add more here whenever new roles need to be captured.

---

### 8.4 Export datasets (US24, US25, US37)

Click **Export Datasets (CSV)** in the sidebar.

![Export Datasets screen](screenshots/05-admin-export-datasets.png)

The screen has three export sections. Each section reads from VALIDATED declarations only — submissions still pending validation or that were rejected are not included.

#### Declaration Dataset — Table 2 (US24)

One row per VALIDATED Declaration of Interests. Columns follow Table 2 of the Crystal Clear v2.2 specification: agent identifier, mandate, declaration type, reference year, submission date, status.

Click **Export CSV** next to the Declaration Dataset section. A Save dialog opens. Choose the destination folder and filename (default: `declarations_dataset.csv`). The platform writes the file and shows a green toast with the row count.

#### Holdings Dataset — Table 3 (US25)

One row per business participation belonging to a VALIDATED declaration. Columns follow Table 3 of the specification: agent, company, participation type, acquisition cost, current market value.

Click **Export CSV** next to the Holdings Dataset section. The same Save dialog appears (default filename: `holdings_dataset.csv`).

#### Family Network — Entities and Relationships (US37)

This export produces **two CSV files** intended for ingestion into a heterogeneous multi-relational graph. It reads the Household Section of all VALIDATED declarations and applies three inference rules automatically:

- **Symmetric** — if A is SPOUSE of B, then B is SPOUSE of A.
- **Inverse** — if A declares B as CHILD, then B has a PARENT relationship to A (and vice versa).
- **Transitive** — if A→CHILD→B and B→CHILD→C, then A has a GRANDPARENT relationship to C.

Inferred relationships that would duplicate a declared one are suppressed.

You can set the two output paths independently:

- **Export Entities CSV** — opens a Save dialog for the entities file (default: `entities.csv`). One row per person node: political agents and declared family members.
- **Export Relationships CSV** — opens a Save dialog for the relationships file (default: `relationships.csv`). One row per edge with relationship type, direction, and weight.
- **Export Both Files** — if neither path has been set, this button opens both Save dialogs in sequence. If one or both paths were already set via the individual buttons, only the missing ones are prompted.

After a successful export, a toast reports the row counts for both files (e.g. "Entities: 4 rows, Relationships: 6 rows exported").

---

## 9. Political Agent

Log in as `joao.silva@gov.pt` / `JOA123sil`.

The sidebar shows: Dashboard · List Institutions · Submit Declaration · My Declarations.

![Political Agent dashboard](screenshots/06-agent-dashboard.png)

---

### 9.1 List registered institutions (US03)

Click **List Institutions** in the sidebar.

![List Institutions screen](screenshots/09-agent-list-institutions.png)

The screen shows a table of all institutions currently registered in the system, with columns Type, Name, Nature, and Municipality. A counter at the top shows the total. Click **Refresh** to reload the list.

This catalogue is a read-only reference. Use it to check which institutions are available before submitting a declaration. If an institution you need is missing, ask the Administrator to register it (US04).

---

### 9.2 Submit a Declaration of Interests (US06)

Click **Submit Declaration** in the sidebar.

![Submit Declaration form](screenshots/07-agent-submit-declaration.png)

A declaration has one header and four content sections. All sections are optional (BR10) — you can submit a declaration with only a mandate and reference year if nothing else applies.

#### Header (Section 1)

- **Mandate** — dropdown listing your active mandates. Select the mandate this declaration covers. If you have no mandates registered, the platform prevents submission with an error.
- **Declaration Type** — INITIAL, REGULAR, or EXCEPTIONAL. The first declaration for a mandate must be INITIAL (BR07). Choosing REGULAR before an INITIAL exists will be blocked with an error message. EXCEPTIONAL is used to correct a previously submitted declaration (BR04) or to react to a significant change outside the normal cycle.
- **Reference Year** — the fiscal year covered by the declaration (e.g. `2026`).
- **Import from Previous Declaration** — clicking this button pre-fills all four sections with data from the most recent declaration for the same mandate, so you only need to change what has actually changed.

When you pick EXCEPTIONAL type, a banner explains that you can use this to correct a previous declaration. The system will link this declaration to the one it supersedes.

#### Section 2 — Professional Positions

Click **+ Add Position** to add a professional position. For each position:

- Institution — pick from the registered list.
- Function(s) — pick one or more from the registered functions list.
- Position type — PUBLIC, PRIVATE, or SOCIAL.
- Start date — mandatory.
- End date — leave blank if still active.
- Annual gross payment in EUR.

Repeat for each position. Click the **×** on any row to remove it. Click **Clear All** to remove every position at once.

#### Section 3 — Incomes

Click **+ Add Income** to add an income source. For each income:

- Amount in EUR.
- Description — free text, mandatory and cannot be blank.
- Source — SUPPORT_SUBSIDY, DIVIDEND, RENTAL, or OTHER.
- Institution — optional (BR17); leave blank if the income has no institutional source.
- Start date and optional end date.

#### Section 4 — Assets (Real Estate / Vehicles)

Click **+ Add Asset** to open the asset type selector. Two types are available:

**Real Estate:**
- Description, type (URBAN or RURAL), full address, municipality.
- Parish — optional.
- Estimated value in EUR and acquisition date.

**Vehicle:**
- Description, type (CAR, BOAT, AIRCRAFT, or OTHER).
- License plate, estimated value, acquisition date.

#### Section 5 — Business Participations

Click **+ Add Participation** to add a business participation. Only institutions of type COMPANY appear here (BR02). If no company is registered, the section cannot be filled.

For each participation:
- Company — pick from the companies list.
- Type — QUOTA, SHARE, BOND, or GOVERNMENT_BOND. Only QUOTA asks for a stake percentage (BR11); the others must not have one.
- Acquisition cost and current market value in EUR.

#### Submitting

When all sections are filled to your satisfaction, scroll to the bottom and click **Submit Declaration**. The declaration status becomes SUBMITTED and it enters the Ethics Committee's validation queue (US08). An Ethics Committee Member will review it next.

To discard everything and start fresh, click **Clear Form**.

---

### 9.3 My Declarations (US07)

Click **My Declarations** in the sidebar.

![My Declarations screen](screenshots/08-agent-my-declarations.png)

The top panel shows a table of all your submitted declarations, with columns Type, Reference Year, Submission Date, and Status. Each row can have one of three statuses:

| Status | Meaning |
|---|---|
| **SUBMITTED** | Waiting for Ethics Committee review. |
| **VALIDATED** | Approved. This declaration is now the official source for reports. |
| **REJECTED** | Returned with comments. Read the comments and submit an EXCEPTIONAL correction. |

Click any row to load its full detail in the bottom panel. The detail shows:
- Header data: type, year, submission date, status, and the validator's name (if already reviewed).
- Summary line: number of positions, incomes, assets, and participations.

If the declaration was **REJECTED**, the bottom panel also shows the Ethics Committee comments, specifying the section or item that was flagged. Use those comments to prepare an EXCEPTIONAL corrective declaration through [§9.2](#92-submit-a-declaration-of-interests-us06).

---

## 10. Ethics Committee Member

Log in as `ana@etica.pt` / `ANA123eti`.

The sidebar shows: Dashboard · Validate Declarations · All Declarations · Integrated Situation · Citizen Complaints.

![Ethics Committee dashboard](screenshots/10-ethics-dashboard.png)

---

### 10.1 Validate Declarations (US08)

Click **Validate Declarations** in the sidebar.

The screen lists every declaration currently in SUBMITTED status across all political agents. Each row shows Agent, Type, Reference Year, Submission Date, and Status.

Click a row to load the full declaration in the detail panel. Every section is shown in full — positions, incomes, assets, participations, and family members — so you can read the complete content before deciding.

**Validating as correct.** Click **Validate**. The declaration status moves to VALIDATED. It becomes the authoritative source for Integrated Situation reports (US09), income evolution analyses (US10), and public real estate queries (US11).

**Rejecting with comments.** Click **Reject**. You must add at least one comment before confirming. For each comment:
1. Choose whether the comment targets an entire section or a specific item (BR21 — a single comment cannot target both).
2. Type the comment text.
3. Click **Add Comment** to queue it.
4. Repeat for as many comments as needed.
5. Click **Confirm Rejection**.

The declaration status moves to REJECTED. The Political Agent can read these comments in their My Declarations screen and submit an EXCEPTIONAL correction.

If there are no submitted declarations to validate, the screen shows an empty state message. The seeded demo declarations are already VALIDATED, so this screen is empty on a fresh start until someone submits a new one.

---

### 10.2 All Declarations

Click **All Declarations** in the sidebar.

![All Declarations screen](screenshots/13-ethics-all-declarations.png)

This screen is a read-only registry of every declaration in the system, regardless of status. Use it to browse the full history across all agents.

The table columns are Agent, Type, Year, Status, and Submitted. Use the **Filter by status** dropdown to narrow the list to SUBMITTED, VALIDATED, or REJECTED, or leave it set to ALL to see everything.

Click a row to see the declaration detail on the right: agent name, type, year, status, submission date, the validator's name (if reviewed), and a content summary (positions, incomes, assets, participations, family members count).

---

### 10.3 Integrated Situation (US09)

Click **Integrated Situation** in the sidebar.

![Integrated Situation screen](screenshots/12-ethics-integrated-situation.png)

This report computes a snapshot of a political agent's declared situation on a specific reference date, drawing from all VALIDATED declarations up to and including that date (BR04 supersession chain applied).

**Running a report:**
1. Select the **Political Agent** from the dropdown.
2. Set the **Reference Date** — type it or use the calendar picker.
3. Click **Generate Report**.

The report appears below the query bar and has several blocks:

- **Agent Identification** — name, National ID, reference date, and number of source declarations used.
- **Active Positions** — count and total gross annual payment for professional positions active on the reference date.
- **Total Income** — sum of all income items active on that date.
- **Assets Value** — estimated total value of all real estate and vehicles active on that date.
- **Participations** — total market value of business participations active on that date.
- **Active Professional Positions table** — each active position with type, institution, start/end dates, and payment.
- **Active Incomes table** — each income with source, description, amount, and dates.

The report uses a single point-in-time query by design. Income *evolution over a period* is a separate feature aimed at journalists (US10).

---

### 10.4 Citizen Complaints — view and assess (US12 + US27)

Click **Citizen Complaints** in the sidebar.

![Citizen Complaints screen](screenshots/11-ethics-complaints.png)

This screen combines two User Stories in a single interface: reading complaints submitted by citizens (US12 read-only view) and formally assessing them (US27 write operation).

**Left panel — complaints table.** Shows all complaints with columns Citizen, Category, Date, and Status. Status values are:

| Status | Meaning |
|---|---|
| **OPEN** | Submitted by a citizen, not yet reviewed. |
| **UNDER_REVIEW** | Being reviewed by the committee. |
| **CLOSED** | Assessment completed; result recorded. |

Click **Refresh** to reload the list.

**Right panel — complaint detail.** Click any row to load the full record:

- **Citizen** — the person who submitted it.
- **Category** — CONFLICT_OF_INTEREST, ILLICIT_ENRICHMENT, OMISSION_OF_INFORMATION, MISCONDUCT, or OTHER.
- **Complaint date** — the date when the alleged conduct took place.
- **Submitted at** — when the citizen submitted the complaint to the platform.
- **Status** — current lifecycle status with colour coding.
- **Targeted Mandates** — the political agent and mandate the complaint refers to.
- **Description** — the full text the citizen wrote.
- **Reference note** — optional administrative reference the citizen may have included.
- **Attachment** — if the citizen attached a file, its name appears here with a **View Attachment** button. Clicking it opens the file: images open in an in-app modal; other formats (PDF, DOC) are opened in the system's default application.
- **Generate Report** — produces a formatted HTML report of the complaint that you can print or save as PDF via the browser.

**Assessing a complaint (US27).** For complaints whose status is OPEN or UNDER_REVIEW (BR25), an assessment form appears below the details:

- Click **Mark as Valid** to classify the complaint as VALID. The platform closes the complaint (BR27), records the assessor (you) and the assessment date, and shows a green toast.
- Click **Mark as Invalid** to classify it as INVALID. A reason field appears — type the justification (mandatory — BR26) and click **Confirm**. The complaint is closed with the reason attached. Click **Cancel** to hide the reason field without assessing.

Once a complaint is CLOSED, the assessment section shows the result (VALID / INVALID), the reason (if invalid), the assessor's name, and the date of assessment. No further changes can be made to a closed complaint.

---

## 11. Citizen

Log in as `carlos@cidadao.pt` / `CAR123car`.

The sidebar shows: Dashboard · Submit Complaint · Real Estate Properties.

![Citizen interface](screenshots/14-citizen-submit-complaint.png)

---

### 11.1 Submit a Complaint (US12)

Click **Submit Complaint** in the sidebar.

A complaint is always tied to one political agent, one of their mandates, and a specific date when the alleged conduct occurred.

The form has three sections:

**Section 1 — Select Political Agent & Mandate**
- **Political Agent** — dropdown of all registered political agents. Select the one the complaint concerns.
- **Mandate** — once an agent is selected, this dropdown shows their mandates. Select the mandate relevant to the complaint.

**Section 2 — Complaint Information**
- **Complaint Date** — the date when the alleged conduct took place (not the date you are filing). Type it or use the calendar.
- **Category** — CONFLICT_OF_INTEREST, ILLICIT_ENRICHMENT, OMISSION_OF_INFORMATION, MISCONDUCT, or OTHER.
- **Description** — mandatory free text. Cannot be blank. Describe what happened in as much detail as you can.

**Section 3 — Optional Extras (BR13 / BR14)**
- **Administrative Reference Note** — any case reference, legal process number, or other administrative identifier.
- **Attachment** — drag a file into the dashed area or click **browse** to select one. Supported formats: JPG, PNG, GIF, PDF, DOC, TXT. This is optional.

Click **Submit Complaint** to file. A green toast confirms submission. The complaint is now visible to every Ethics Committee Member through their Citizen Complaints screen ([§10.4](#104-citizen-complaints--view-and-assess-us12--us27)), where it can be assessed.

Click **Clear Form** to reset everything without submitting.

---

### 11.2 Real Estate Properties (US11)

Click **Real Estate Properties** in the sidebar.

![Citizen — Real Estate Properties](screenshots/15-citizen-properties.png)

This screen lets you look up the real estate declared by any political agent on a given date.

**Query Parameters:**
- **Political Agent** — dropdown of all registered agents.
- **Reference Date** — the date for which you want the snapshot. Type it or use the calendar.

Click **Search Properties**. The results table shows all real estate items declared in VALIDATED declarations on or before the reference date.

As a Citizen, the privacy rule (BR25) applies: you see the property description, type (URBAN/RURAL), parish, municipality, and estimated value — but **the street address is hidden**. If you need the full address, that access level is reserved for Journalists (see [§12.2](#122-real-estate-properties-us11)).

If the agent has no VALIDATED declaration covering that date, the results area shows an empty state.

---

## 12. Journalist

Log in as `pedro@media.pt` / `PED123jor`.

The sidebar shows: Dashboard · Income Evolution · Real Estate Properties.

![Journalist dashboard](screenshots/16-journalist-dashboard.png)

---

### 12.1 Income Evolution (US10)

Click **Income Evolution** in the sidebar.

![Income Evolution screen](screenshots/17-journalist-income.png)

This screen analyses how a political agent's declared income changed over a time period, comparing VALIDATED declarations that fall within the selected window.

**Analysis Parameters:**
- **Political Agent** — dropdown of all registered agents.
- **Start Date** — beginning of the analysis period.
- **End Date** — end of the analysis period.

Click **Analyse Income**. The **Income Report** section shows a text report. For each VALIDATED declaration whose reference year falls in the period, the report prints:

- The declaration date and reference year.
- **Total Income** — sum of all income items in that declaration.
- **Breakdown by Source** — amounts split by SUPPORT_SUBSIDY, DIVIDEND, RENTAL, and OTHER.
- **Evolution compared to previous declaration** (from the second declaration onwards):
    - Absolute variation in EUR (e.g. `+1,500.00 EUR`).
    - Relative variation as percentage (e.g. `+37.50%`).

If only one declaration falls in the period, the report shows a warning that there is no previous declaration to compare against and omits the evolution block.

If no VALIDATED declarations exist in the period, the report explains that there is nothing to show.

---

### 12.2 Real Estate Properties (US11)

Click **Real Estate Properties** in the sidebar.

![Journalist — Real Estate Properties](screenshots/18-journalist-properties.png)

The flow is identical to the citizen version ([§11.2](#112-real-estate-properties-us11)) — select an agent and a reference date, click **Search Properties**.

The key difference: as a Journalist you see the **full address** of every property (street, number, municipality, parish), reflecting the journalist's right of access to administrative information under the customer clarifications (Q16). Citizens see only the parish.

---

## 13. Email notifications

When the Administrator approves or rejects a registration request (US02), the platform sends an automated email to the applicant's address.

![Email notification — rejection example](screenshots/20-email-notification.png)

**Approval email.** Addressed to the applicant by name. States that the registration was approved and the account is now active. The applicant can log in immediately with the email and password they chose during registration.

**Rejection email.** States that the registration was not approved. Displays the **Reason for Rejection** the Administrator provided (BR12 makes this mandatory). Includes a "What happens next?" paragraph explaining that the applicant is welcome to submit a new request at any time with correct and complete information.

Both email types carry the Crystal Clear branding (Portal de Transparência, Group G143) and a footer noting that this is an automated message.

---

## 14. Logging out

Click **Logout** at the bottom of the sidebar. The session is cleared and the login screen is shown. The application itself stays open — another user can log in without restarting.

---

## 15. Troubleshooting

**"NIF inválido"** — The National ID number you entered does not pass the Portuguese NIF check-digit algorithm. It must be exactly 9 digits, start with a digit other than 0 or 4, and the last digit must match the AT modulo-11 checksum. Try a different value.

**"Invalid credentials"** — Email or password does not match any active account. Check for leading/trailing spaces in the email field. Passwords are case-sensitive. After three failed attempts the form is cleared but not locked — keep trying.

**"The first declaration for a Mandate must be of type INITIAL (BR07)"** — You cannot submit a REGULAR or EXCEPTIONAL declaration before an INITIAL one exists for the same mandate. Submit INITIAL first.

**"The percentage is mandatory for the QUOTA type (BR11)"** — A QUOTA business participation requires a stake percentage. SHARE, BOND, and GOVERNMENT_BOND must not have one.

**Validate Declarations shows an empty list** — Either no agent has submitted any declaration yet, or every submission has already been reviewed. The seeded declarations start as VALIDATED. Submit a new declaration as Joao Silva first.

**"Exported 0 rows"** — The export (US24/US25/US37) only includes VALIDATED declarations. If all submissions are still SUBMITTED or REJECTED, the file has only a header row. Log in as Ana Lima and validate at least one declaration.

**Attachment file not found** — The file path stored in the complaint no longer exists on disk (e.g. the file was moved or deleted after the complaint was submitted). The path itself is still shown in the detail panel.

---

## 16. Frequently asked questions

### Registration and login

**How long does the Administrator take to approve my request?**
There is no automated deadline. The Administrator must log in and review pending requests manually ([§8.1](#81-review-registration-requests-us02)). In the demo, you can log in as the Administrator yourself and approve your own request immediately.

**Can two accounts share the same email?**
No. The email is the unique identifier. Attempting to register a second account with the same email fails at the form.

**I forgot my password. Can I reset it?**
Not in this build. There is no password recovery flow. Restart the application and the seeded accounts are restored with their original passwords. For a custom account created during a session, register again.

**Can I switch roles in the same session?**
Only if your account has more than one role. Log out and log back in — at login the platform will ask which role you want to adopt for this session.

### Declarations of Interests

**What is the difference between INITIAL, REGULAR, and EXCEPTIONAL?**
INITIAL is the first declaration filed for a mandate (BR07). REGULAR is the periodic update. EXCEPTIONAL is filed outside the normal cycle — to react to a significant event or to correct a previous declaration (BR04). A REGULAR cannot be filed before an INITIAL exists for the same mandate.

**Can I edit a declaration after submitting it?**
No. Once SUBMITTED, a declaration is locked. To correct mistakes, submit a new EXCEPTIONAL declaration. Mark it as correcting the earlier one during the header step. The Integrated Situation report will then show the supersession trail.

**Why was my declaration rejected?**
Open it in My Declarations ([§9.3](#93-my-declarations-us07)). Rejected declarations show each Ethics Committee comment with the section or item it targets. Address those specific issues in an EXCEPTIONAL corrective declaration.

**Why is the Professional Positions section empty?**
You need at least one registered Function in the system (US05). The seeded data includes five. If they were wiped or you are using a custom build, ask an Administrator to add functions.

### Complaints

**Who reads my complaint?**
Every Ethics Committee Member, through the Citizen Complaints screen ([§10.4](#104-citizen-complaints--view-and-assess-us12--us27)). No other role can read complaints — not the Administrator, not the political agent the complaint targets, not other citizens.

**Can I edit or withdraw a complaint after submitting?**
No. Once submitted the complaint is permanent. The Ethics Committee assesses it and closes it; status changes are handled by the committee, not by the citizen.

**Does the political agent get notified that a complaint was filed?**
No. There is no in-platform notification for targeted agents. The Ethics Committee triages complaints first.

### Exports and reports

**The CSV export shows "Exported 0 rows". Why?**
Only VALIDATED declarations are included. If no declaration has been validated yet, the file contains only the header row. Validate at least one declaration as Ana Lima first.

**The income evolution report skips some years. Why?**
The report is built from declarations, not from a continuous calendar. If a year has no VALIDATED declaration, it is simply absent from the output. Check that the agent submitted a declaration for that reference year and that it was validated by the Ethics Committee.

**Can a citizen see the full street address of a property?**
No. Citizens see description, type, parish, municipality, and estimated value. The street address is only shown to Journalists (US11, Q16 of the customer clarifications).

**What does the Family Network export actually produce?**
Two CSV files for graph analysis (US37). The entities file has one row per person node (agents and declared family members). The relationships file has one row per edge, including both declared and automatically inferred family relationships (symmetric, inverse, and transitive chains). Only data from VALIDATED declarations is used.

---

_End of manual — Crystal Clear · Portal de Transparência · LAPR2 · Group G143 · Sprint 3 · 2025/2026_
