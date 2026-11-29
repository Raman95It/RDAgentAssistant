# Tasks

## 1. Collection rules

- [x] 1.1 Add the collection use case: one customer, a date, one payment mode, an optional reference, and a positive rupee amount stored as paise for one or more of that customer's installments — verify: unit tests store 15050 paise for 150.50 rupees, store two allocations whose total is the sum, reject another customer's installment, reject an empty, zero, negative, or over-two-decimal amount, reject a collection with no installment, and show that saving an account, generating installments, and placing a bulk run create no collection row
- [x] 1.2 Add partial payment, full payment, advance payment, and the status update — verify: unit tests leave the remainder after a partial payment, reject an amount above the outstanding balance, accept a later collection up to that remainder, mark an allocation advance when the due date is after the collection date, set Partially Paid and Paid from the net amount, leave a due date with no collection Pending, and store no agent-funded payment, penalty, commission, or remittance
- [x] 1.3 Add payment modes and reference checks — verify: unit tests offer Cash, UPI, and Bank Transfer, store a new uniquely named mode and use it, reject a duplicate mode name, reject a repeated non-empty reference, and store two collections with an empty reference
- [x] 1.4 Add correction and reversal — verify: unit tests keep a valid amount change, update the installment status to the new net amount, append an audit row with the previous amount and the time, write neither the row nor an audit row for a failed check, show the audit history without changing the row, restore the outstanding amount and status when one allocation or the whole collection is reversed, and leave the original row stored
- [x] 1.5 Refuse an installment amount correction after a collection — verify: a unit test rejects an amount change when the net collected amount is greater than zero and leaves the status unchanged, and a due-date change on that installment is stored without changing the status

## 2. On-device storage

- [x] 2.1 Add the payment-mode, collection, allocation, and audit tables, `MIGRATION_5_6`, and the schema table list on database version 6 — verify: `FoundationSchema.tableNames` contains the four new tables and does not contain an agent-funding table or a remittance table, `AppDatabase` registers `MIGRATION_5_6` without a destructive fallback, and the migration seeds Cash, UPI, and Bank Transfer
- [x] 2.2 Add the Room repository behind the collection use cases, with database work on `Dispatchers.IO` and each collection, correction, reversal, and new mode in one `@Transaction` — verify: a Robolectric test stores a partial payment and a two-installment collection, rolls back an over-allocation, sets Partially Paid and Paid, reverses a collection back to Pending, and a version 5 database migrates to the new tables with the three modes and no agent-funding table

## 3. Navigation

- [x] 3.1 Provide the collection DAO, repository, and use cases from Hilt — verify: the collection screens can receive those use cases and `:app:compileDebugKotlin` resolves them
- [x] 3.2 Add the Collections home row and the outstanding, record, mode, customer-history, daily-summary, detail, and correction routes — verify: an `AppNav` test shows the start destination is still lock, home can open customers, RD accounts, installments, and collections, the create routes are registered before the collection id routes, and no destination contains an agent-funds route or a remittance route

## 4. Collection screens

- [x] 4.1 Build the outstanding list and the customer history on the shared scaffold — verify: the outstanding list shows only installments with a positive outstanding amount and does not use a `Button` as a row, customer history shows only that customer's collections, labels an advance, includes a reversed collection, and opening either screen does not save
- [x] 4.2 Build the record-collection screen and the add-mode screen — verify: the customer is chosen first, only that customer's installments are offered, save is in the scaffold action, a failed check keeps the editor open, and view-model tests cover an invalid amount, an amount above the outstanding balance, a repeated reference, and a new payment mode
- [x] 4.3 Build the daily summary, the detail screen, and correction and reversal — verify: a fixed day shows the collected sum and the reversed sum, correction and reversal stay on the detail screen, a refused correction leaves the row and the audit unchanged, and the installment screen does not gain a collection action

## 5. Language and overview

- [x] 5.1 Add the new collection strings, including Cash, UPI, and Bank Transfer, in `values/`, `values-ta/`, and `values-hi/` — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, the text can name the collection, the payment mode, the reference, and the outstanding balance, and none of the values name a penalty, commission, remittance, or agent-funds workflow
- [x] 5.2 Update `docs/product-overview.md` — verify: the page still names RD Agent Assistant, Indian Post MPKBY RD agents, and Kotlin with Jetpack Compose, and it states that customer management, RD accounts, installments, and collections are present and that agent funds and remittance are not

## 6. Integration

- [x] 6.1 Confirm the module stays on the device — verify: `applicationId` is still `com.rdagent.assistant`, `AndroidManifest.xml` still has no `INTERNET` permission, saving an RD account still does not create a collection row, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` succeed

## Workflow follow-up

- Archive this change after review. Archive syncs the delta specs. It does not add Agent Funds & Advances, a Post Office remittance, or a collection when an RD account is saved, when installments are generated, or when a bulk run is placed.
