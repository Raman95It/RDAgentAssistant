# Tasks

## 1. Installment rules

- [x] 1.1 Add the installment model and the generate use case: required account, positive first number, count, and month interval, required positive amount stored as paise, due dates stepped with calendar months, default status Pending, and no write when a number in the series already exists — verify: unit tests reject a missing account, a non-positive count, interval, or first number, and an amount that is empty, zero, negative, or longer than two decimal places; a generation of 150.50 rupees stores 15050 paise; 31 January plus one month lands on the last day of February; a duplicate number writes nothing and leaves existing rows unchanged; a later series with new numbers adds only those rows; every new row is Pending
- [x] 1.2 Add the correction use case — verify: unit tests show a valid amount change keeps the local id, account, and Pending status and appends an audit row with the previous amount; the same installment may keep its own number; a duplicate number or an invalid amount writes neither the installment nor an audit row
- [x] 1.3 Add upcoming, overdue, and per-account history use cases that take a supplied today — verify: unit tests show a Pending installment due today is upcoming and not overdue, a Pending installment due before today is overdue and stays Pending, a Partially Paid or Paid installment is in neither list, history returns only that account's installments in number order and includes every stored status, and opening a list does not change a row

## 2. On-device storage

- [x] 2.1 Add the `installment` and `installment_correction` tables, `MIGRATION_3_4`, and the schema table list on database version 4 — verify: `FoundationSchema.tableNames` contains both new tables and does not contain a collection table, `FoundationSchemaTest` no longer rejects the substring `installment`, and `AppDatabase` registers `MIGRATION_3_4` without a destructive fallback
- [x] 2.2 Add the Room repository behind the installment use cases, with database work on `Dispatchers.IO`, the account foreign key enforced, and generation and correction each in one `@Transaction` — verify: a save for an unknown account fails, a duplicate generation inserts nothing, a correction updates the installment and inserts one audit row together, and a repository unit test does not call the network
- [x] 2.3 Test the lists and the migration against Room — verify: a Robolectric test runs upcoming, overdue, and one-account history for a fixed today, and a second test opens a version 3 database, applies `MIGRATION_3_4`, and finds `installment` and `installment_correction` with no collection table

## 3. Navigation

- [x] 3.1 Provide the installment DAO, repository, and use cases from Hilt — verify: the installment screens can receive those use cases and `:app:compileDebugKotlin` resolves them
- [x] 3.2 Add the installment list, account history, generate, detail, and correction routes, and add an Installments list row on the foundation home — verify: an `AppNav` test shows the start destination is still lock, home can open customers, RD accounts, and installments, the generate route is registered before the installment id routes, and no destination contains a collection route

## 4. Installment screens

- [x] 4.1 Build the upcoming and overdue list on the shared scaffold with one filter and one row per installment — verify: the list screen does not use a `Button` as an installment row, opening it does not save, and the existing customer and account list screens are unchanged
- [x] 4.2 Build account history and the generate screen — verify: the account detail keeps edit as its scaffold action and offers history and generate; history lists only that account and does not edit fields itself; generate shows the account without a picker, defaults the first number, the interval, and the account amount, puts save in the scaffold action, and view-model tests keep the editor open for each failed generation
- [x] 4.3 Build the installment screen and the correction screen — verify: the installment screen shows the stored fields and the audit history and puts correct in the scaffold action; the correction screen puts save in the scaffold action, shows status as read-only, and does not offer another account; view-model tests keep the editor open for a failed correction and return the stored id for a valid correction without changing status

## 5. Language and overview

- [x] 5.1 Add the new installment strings in `values/`, `values-ta/`, and `values-hi/` — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, and none of the values name a collection, penalty, or commission workflow
- [x] 5.2 Update `docs/product-overview.md` — verify: the page still names RD Agent Assistant, Indian Post MPKBY RD agents, and Kotlin with Jetpack Compose, and it states that customer management, RD accounts, and installments are present and that collections are not

## 6. Integration

- [x] 6.1 Confirm the module stays on the device — verify: `applicationId` is still `com.rdagent.assistant`, `AndroidManifest.xml` still has no `INTERNET` permission, saving an RD account still does not create installment rows, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` succeed

## Workflow follow-up

- Archive this change after review.
- Archive syncs the delta specs. It does not add customer collection processing, and it does not generate installments when an RD account is saved.
