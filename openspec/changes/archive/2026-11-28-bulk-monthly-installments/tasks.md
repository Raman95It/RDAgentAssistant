# Tasks

## 1. Bulk request rules

- [x] 1.1 Add the preview and place use cases: year 1 through 9999, month 1 through 12, Active accounts only, due date on the last day of that month, next installment number, the account's monthly amount in paise, and status Pending — verify: unit tests show January uses the 31st, February 2025 uses 28 February, February 2024 uses 29 February, 150.50 rupees stores 15050 paise, the next number is 4 after 3 and 1 when none exist, Matured, Closed, and Inactive accounts are absent, and a preview writes nothing
- [x] 1.2 Skip an account that already has any installment due in that month, and store one Pending installment for each remaining account in one request — verify: unit tests show a Pending installment and a Partially Paid or Paid installment in that month are both skipped, another Active account still receives one Pending installment, the skipped row is unchanged, and no local id is supplied by the caller
- [x] 1.3 Record a request only when at least one installment is stored, and refuse a second request for that month and year — verify: unit tests show an empty confirm stores no request and leaves the month available, leaving before confirm stores nothing, a second confirm writes nothing, an account created after the request is not added by another bulk request, saving an RD account creates neither an installment nor a request, and the per-account generate path still accepts an installment

## 2. On-device storage

- [x] 2.1 Add the `bulk_installment_run` table, `MIGRATION_4_5`, and the schema table list on database version 5 — verify: `FoundationSchema.tableNames` contains the new table and does not contain a collection table, `AppDatabase` registers `MIGRATION_4_5` without a destructive fallback, and the `installment` table is not given a new column
- [x] 2.2 Add the Room repository behind the preview and place use cases, with database work on `Dispatchers.IO` and the confirm in one `@Transaction` — verify: a Robolectric test skips one account and inserts the other, a duplicate month inserts nothing, an empty set inserts neither a run nor an installment, a repository test does not call the network, and a version 4 database migrates to `bulk_installment_run` with no collection table

## 3. Navigation

- [x] 3.1 Provide the bulk DAO, repository, and use cases from Hilt — verify: the bulk screen can receive those use cases and `:app:compileDebugKotlin` resolves them
- [x] 3.2 Add the `installments/bulk` route and a way to open it from the installment list — verify: an `AppNav` test shows the start destination is still lock, home can still open customers, RD accounts, and installments, the bulk route is present, and no destination contains a collection route

## 4. Bulk screen

- [x] 4.1 Build the review screen on the shared scaffold — verify: the installment list offers the bulk screen from its app bar action, the screen lists only Active accounts with account, customer, included or skipped, next number, monthly amount, and due date, rows are not `Button`s, there is no control to exclude an included account, and opening it or changing the month does not save
- [x] 4.2 Confirm from the app bar only when the month has no stored run and at least one account is included — verify: view-model tests keep the screen open and store nothing for an invalid year, a month that already has a run, and a month with nothing to add; a valid confirm returns after storing the Pending installments

## 5. Language

- [x] 5.1 Add the new bulk strings in `values/`, `values-ta/`, and `values-hi/` — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, the text can name the month and year, and none of the values name a collection, penalty, or commission workflow

## 6. Integration

- [x] 6.1 Confirm the module stays on the device — verify: `applicationId` is still `com.rdagent.assistant`, `AndroidManifest.xml` still has no `INTERNET` permission, saving an RD account still does not create installment rows or a bulk request, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` succeed

## Workflow follow-up

- Archive this change after review. Archive syncs the delta specs. It does not add collection processing, and it does not generate installments when an RD account is saved.
