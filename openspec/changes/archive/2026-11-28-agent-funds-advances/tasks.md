# Tasks

## 1. Domain

- [x] 1.1 Add the funding use case: one customer, a date, and a positive rupee amount stored as paise for one or more of that customer's installments — verify: unit tests store 15050 paise for 150.50 rupees, store two allocations whose total is the sum, store a second funding of the same installment, reject another customer's installment, reject an empty, zero, negative, or over-two-decimal amount, reject a funding with no installment, and show that saving an account, generating installments, placing a bulk run, and recording a collection create no funding row
- [x] 1.2 Add recovery against funding allocations — verify: unit tests leave the remainder after a partial recovery, reject an amount above the recoverable balance, accept a later recovery up to that remainder, leave zero after a full recovery, store one recovery that settles two allocations, reject another customer's funding allocation, and store nothing when no allocation is selected
- [x] 1.3 Keep funding and recovery out of collections and installment status — verify: unit tests leave a Pending installment Pending after a funding and after a recovery, and store no collection row and no installment row from either action
- [x] 1.4 Add correction and reversal — verify: unit tests keep a funding amount that stays at least the net recovered amount, update the recoverable balance, append an audit row with the previous amount and the time, write neither the row nor an audit row when the funding amount falls below the net recovered amount or a recovery exceeds the recoverable amount, show the audit history without changing the row, restore the recoverable amount when one recovery allocation or the whole recovery is reversed, remove the recoverable amount when an unrecovered funding is reversed, leave the original row stored, and refuse a reversal of a funding allocation that still has a net recovery

## 2. Database

- [x] 2.1 Add the funding, funding-allocation, recovery, recovery-allocation, and audit tables, `MIGRATION_6_7`, and the schema table list on database version 7 — verify: `FoundationSchema.tableNames` contains the five new tables and does not contain a remittance table, `AppDatabase` registers `MIGRATION_6_7` without a destructive fallback, and the collection tables are still present
- [x] 2.2 Add the Room repository behind the funding and recovery use cases, with database work on `Dispatchers.IO` and each funding, recovery, correction, and reversal in one `@Transaction` — verify: a Robolectric test stores a partial recovery and a two-allocation recovery, rolls back an over-recovery, leaves the installment Pending, refuses a funding reversal that still has a recovery, and a version 6 database migrates to the new tables with no remittance table

## 3. Wiring

- [x] 3.1 Provide the funding DAO, repository, and use cases from Hilt — verify: the agent-funds screens can receive those use cases and `:app:compileDebugKotlin` resolves them
- [x] 3.2 Add the Agent funds home row and the outstanding, record-funding, record-recovery, customer-history, summary, detail, and correction routes — verify: an `AppNav` test shows the start destination is still lock, home can open customers, RD accounts, installments, collections, and agent funds, the literal routes are registered before the funding id routes, and no destination contains a remittance route

## 4. Screens

- [x] 4.1 Build the outstanding list and the customer history on the shared scaffold — verify: the outstanding list shows only allocations with a positive recoverable amount, including the funded and recovered amounts, and does not use a `Button` as a row, customer history shows only that customer's fundings and recoveries, includes a reversed funding, and opening either screen does not save
- [x] 4.2 Build the record-funding screen and the record-recovery screen — verify: the customer is chosen first, only that customer's installments or funding allocations are offered, save is in the scaffold action, a failed check keeps the editor open, and view-model tests cover an invalid amount, an amount above the recoverable balance, and a recovery of two allocations
- [x] 4.3 Build the daily and monthly summary, the detail screens, and correction and reversal — verify: a fixed day shows the funded sum, the recovered sum, and the reversed sum, the month that contains that day shows its own three sums, a later reversal stays in the original day's funded sum, correction and reversal stay on the detail screen, a refused correction or reversal leaves the row and the audit unchanged, and the installment and collection screens do not gain a funding action

## 5. Language and overview

- [x] 5.1 Add the new agent-funds strings in `values/`, `values-ta/`, and `values-hi/` — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, the text can name the funding, the recovery, and the recoverable balance, and none of the values name a penalty, commission, remittance, or a customer-collection workflow
- [x] 5.2 Update `docs/product-overview.md` — verify: the page still names RD Agent Assistant, Indian Post MPKBY RD agents, and Kotlin with Jetpack Compose, and it states that customer management, RD accounts, installments, collections, and agent funds are present and that remittance is not

## 6. Device boundary

- [x] 6.1 Confirm the module stays on the device — verify: `applicationId` is still `com.rdagent.assistant`, `AndroidManifest.xml` still has no `INTERNET` permission, recording a collection still does not create a funding row, recording a funding still does not create a collection row, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` succeed

## Workflow follow-up

- Archive this change after review. The archive syncs the deltas and does not add remittance, a collection created by a funding, or a funding created when an account is saved, installments are generated, a bulk run is placed, or a collection is recorded.
