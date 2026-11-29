# Tasks

## 1. Account rules

- [x] 1.1 Add the account model and save use case: required account number, unique number with the edited account allowed to keep its own, required positive installment stored as paise, optional opening date, maturity date, and interest rate, default status Active, and a customer link that an edit cannot change — verify: unit tests reject a blank number, another account's number, a missing customer, and an installment that is empty, zero, negative, or longer than two decimal places; a save of 150.50 rupees stores 15050 paise; two creates receive different local ids; an edit keeps the original customer and local id
- [x] 1.2 Add search and per-customer lookup use cases — verify: unit tests show an empty query returns every status, a query matches an account number and a customer name, an unknown query returns nobody, a Closed account is still returned, an Active filter hides other statuses without removing them, and a customer lookup returns only that customer's accounts

## 2. On-device storage

- [x] 2.1 Add the `rd_account` table, `MIGRATION_2_3`, and the schema table list on database version 3 — verify: `FoundationSchema.tableNames` contains `rd_account` and does not contain a collection or installment table, and `AppDatabase` registers `MIGRATION_2_3` without a destructive fallback
- [x] 2.2 Add the Room repository behind the account use cases, with database work on `Dispatchers.IO` and the customer foreign key enforced — verify: a save for an unknown customer fails, and a repository unit test does not call the network
- [x] 2.3 Test search and the migration against Room — verify: a Robolectric test runs the DAO search for account number, customer name, nobody, and a Closed account, and a second test opens a version 2 database, applies `MIGRATION_2_3`, and finds `rd_account` with no collection or installment table

## 3. Navigation

- [x] 3.1 Provide the account DAO, repository, and use cases from Hilt — verify: the account screens can receive those use cases and `:app:compileDebugKotlin` resolves them
- [x] 3.2 Add the account list, create, detail, and edit routes, and add an RD accounts list row on the foundation home — verify: an `AppNav` test shows the start destination is still lock, home can open customers and RD accounts, create is registered before the id routes, and no destination contains a collection route

## 4. Account screens

- [x] 4.1 Build the account list on the shared scaffold with one search field, one status filter, one row per account, and a floating add action — verify: the list screen does not use a `Button` as an account row, and the existing customer list screen is unchanged
- [x] 4.2 Build the detail and editor screens — verify: detail shows the stored fields and puts edit in the scaffold action; the editor puts save in the scaffold action; create from the profile fixes the customer; create from the list asks for a customer; edit shows the local id as read-only text and does not offer a different customer; view-model tests keep the editor open for each failed save and return the stored id for a valid save
- [x] 4.3 Show the customer's accounts on the profile — verify: the profile lists only that customer's accounts, offers add and open, still shows the existing empty-account text when there are none, keeps customer edit as the scaffold action, and the existing profile view-model test still passes

## 5. Language and overview

- [x] 5.1 Add the new account strings in `values/`, `values-ta/`, and `values-hi/` — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, and none of the values name a collection, penalty, or commission workflow
- [x] 5.2 Update `docs/product-overview.md` — verify: the page still names RD Agent Assistant, Indian Post MPKBY RD agents, and Kotlin with Jetpack Compose, and it states that customer management and RD accounts are present and that collections are not

## 6. Integration

- [x] 6.1 Confirm the module stays on the device — verify: `applicationId` is still `com.rdagent.assistant`, `AndroidManifest.xml` still has no `INTERNET` permission, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` succeed

## Workflow follow-up

- Archive this change after review.
- Archive syncs the delta specs. It does not replace customer behavior outside the profile account list.
