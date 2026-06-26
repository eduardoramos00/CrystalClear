# US02 - Accept/Reject Registration Requests

## 4. Tests

Tests are located in `src/test/java/pt/ipp/isep/dei/ReviewRequestIntegrationTest.java`.

All 17 tests pass (`mvn test`).

### 4.1 Listing pending requests

**Test 1** — With no requests, the pending list is empty.

**Test 2** — Submitted requests appear in the pending list.

**Test 3** — Already-approved requests do not appear as pending.

### 4.2 Selecting a request

**Test 4** — Selecting a valid index returns the correct request.

**Test 5** — Selecting an out-of-range index throws `IndexOutOfBoundsException`.

### 4.3 Approving a request (BR03)

**Test 6** — Approving a Citizen request creates a `Citizen` in `UserRepository` and sets status APPROVED.

**Test 7** — Approving a Journalist request creates a `Journalist` in `UserRepository`.

**Test 8** — Approving a Political Agent request creates a `PoliticalAgent` in `PoliticalAgentRepository` (not in `UserRepository`).

**Test 9** — Approving an Administrator request creates an `Administrator` in `UserRepository`.

**Test 10** — Approving an Ethics Committee Member request creates an `EthicsCommitteeMember` in `UserRepository`.

**Test 11** — After approval the request no longer appears in the pending list.

### 4.4 Rejecting a request (BR12)

**Test 12** — Rejecting with a valid reason sets status REJECTED and stores the reason.

**Test 13** — Rejecting with a blank reason throws `IllegalArgumentException` (BR12).

**Test 14** — Rejecting with a null reason throws `IllegalArgumentException` (BR12).

**Test 15** — After rejection the request no longer appears in the pending list.

### 4.5 Guard conditions

**Test 16** — Calling `approveSelected()` without first selecting a request throws `IllegalStateException`.

**Test 17** — Calling `rejectSelected()` without first selecting a request throws `IllegalStateException`.


## 5. Construction (Implementation)

### Service layer — `ReviewRequestService`

`ReviewRequestService` owns the business logic for US02.  
On `approve(request)`:
1. calls `request.approve()` → sets status APPROVED and `processedAt` in the domain object (BR03)
2. switches on `request.getRole()` to instantiate the correct subclass and save it to the right repository:
   - `CITIZEN` → `Citizen` → `UserRepository`
   - `JOURNALIST` → `Journalist` → `UserRepository`
   - `POLITICAL_AGENT` → `PoliticalAgent` → `PoliticalAgentRepository` (PoliticalAgent is not a User subclass)
   - `ADMINISTRATOR` → `Administrator` → `UserRepository`
   - `ETHICS_COMMITTEE_MEMBER` → `EthicsCommitteeMember` → `UserRepository`

On `reject(request, reason)`:
- delegates entirely to `request.reject(reason)`, which enforces BR12 (reason mandatory) in the domain.

### Controller — `ReviewRequestController`

Thin facade that holds `selectedRequest` between step 2 (select) and step 3 (decide), following the same pattern as `ValidateDeclarationController`.

### UI — `ReviewRequestUI`

- Shows the numbered pending list with role, name, email, and submission date.
- Shows role-specific fields (National ID, Press Card, Political Role, Institution) after selection.
- Decision prompt loops until A / R / B is entered.
- Rejection reason is read inline with `readNonBlank()` — blank input is rejected immediately with an explanation, matching the inline-validation pattern established in US01.

### Repositories updated

`Repositories.java` was extended with `UserRepository` and `PoliticalAgentRepository` fields, constructor initialisation, and getters.

### Bootstrap

`Bootstrap.addInstitutions()` seeds four institutions (two municipalities, one parish, one national assembly).  
`Bootstrap.addDemoPendingRequests()` seeds three PENDING requests (one Citizen, one Journalist, one PoliticalAgent) so the admin can exercise US02 immediately on first run.


## 6. Integration and Demo

- `AdminUI` now lists **"Review Registration Requests"** as its first option, launching `ReviewRequestUI`.
- `MainMenuUI` provides **"Request Registration"** (US01), which feeds the pending queue consumed here.
- The full flow can be demonstrated without any additional setup: run the application, log in as `admin@this.app`, and the three seeded requests are ready to review.


## 7. Observations

- `PoliticalAgent` does not extend `User` (noted as a `TODO` in the class). The separate `PoliticalAgentRepository` was created as a clean workaround that avoids touching the declaration submission tests.
- BR12 is enforced at the domain level inside `RegistrationRequest.reject(reason)`, not in the service or UI, keeping the constraint close to the data it protects.
- BR03 (create the correct User subclass on approval) is implemented via a `switch` in the service layer, consistent with the `RegisterUserService.buildRequest()` pattern.
