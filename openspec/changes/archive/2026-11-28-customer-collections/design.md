# Design

## Context

See proposal.md for why this change exists. Required behavior is in the delta specs. Room database `rd-agent-assistant.db` is version 5, with migrations through `MIGRATION_4_5`, and no destructive fallback. An installment already stores `amountPaise` and a status of `PENDING`, `PARTIALLY_PAID`, or `PAID`. Generation and correction write only `PENDING`. Screens use `FoundationScaffold`. The home screen lists Customers, RD accounts, and Installments. There is no collection table and no collection destination. The unapplied `agent-funds-advances` change is not part of this work.

## Goals / Non-Goals

**Goals:**

- One additive migration so a collection, its allocations, its payment mode, and its audit rows have stable local ids.
- Outstanding amount and Partially Paid or Paid status derived from the net amount collected, and written in the same transaction as the allocation.
- Collection, correction, reversal, and adding a payment mode each committed in one Room transaction.

**Non-Goals:**

- Agent Funds & Advances, a Post Office remittance, a penalty, a commission, or a server.
- Unallocated customer credit, an oldest-first allocation rule, interest, or any India Post calculation.
- Changing customer save, search, photo, or activation, installment generation, bulk initiation, or the installment correction of number and due date.
- A new icon library or a new date library.
- Deleting a payment mode.

## Decisions

### Decision 1: Four tables at database version 6

Add these tables in `MIGRATION_5_6`. Do not add an agent-funding table or a remittance table.

- `payment_mode`: local `id`, `name`, and `builtIn`. A unique index on `name`. The migration inserts Cash, UPI, and Bank Transfer with `builtIn` set. Those three names are stable stored values. The UI shows them from string resources so Tamil and Hindi differ from English. A mode the agent adds stores the trimmed name the agent entered and is shown as entered.
- `customer_collection`: local `id`, `customerId` referencing `customer.id` with `ON DELETE RESTRICT`, `collectedOnEpochDay`, `modeId` referencing `payment_mode.id` with `ON DELETE RESTRICT`, nullable `referenceNumber`, `createdAtEpochMillis`, and nullable `reversedOnEpochDay`.
- `customer_collection_allocation`: local `id`, `collectionId` referencing `customer_collection.id` with `ON DELETE RESTRICT`, `installmentId` referencing `installment.id` with `ON DELETE RESTRICT`, `amountPaise`, and nullable `reversedOnEpochDay`.
- `customer_collection_audit`: local `id`, `subjectType`, `subjectId`, `changeType`, the previous and new amount, date, mode, and reference, and `changedAtEpochMillis`.

Store an empty reference as null. A unique index on `referenceNumber` then allows more than one collection with no reference and rejects a repeated non-empty reference. Index the foreign keys and `collectedOnEpochDay`. Register the migration beside the existing four and do not enable destructive fallback. Add the table names to `FoundationSchema.tableNames`.

An advance is not a column. An allocation is an advance when the installment's `dueEpochDay` is after the collection's `collectedOnEpochDay`.

Alternative considered: store the outstanding balance on the installment. Rejected because a reversal would have to keep that cache in step, and the spec defines outstanding as the installment amount minus the net amount collected.

### Decision 2: Status is written from the net collected amount

Net collected for an installment is the sum of its allocation amounts whose `reversedOnEpochDay` is null and whose collection is not reversed. Outstanding is `amountPaise` minus that net. The collection transaction sets the stored status to `PENDING` when the net is zero, `PARTIALLY_PAID` when the net is greater than zero and below `amountPaise`, and `PAID` when the net equals `amountPaise`. An allocation above the outstanding amount stores none of the collection.

`CorrectInstallmentUseCase` refuses an amount change when the net collected amount is greater than zero. It still saves a number or due-date change and does not change the status. Generation and bulk placement do not create a collection and do not write `PARTIALLY_PAID` or `PAID`.

Alternative considered: let the agent raise the installment amount after a collection and recalculate the status. Rejected because installment correction is required to leave the stored status unchanged. The agent reverses the collection, corrects the amount, and records the collection again.

### Decision 3: Four transactions

`RecordCustomerCollectionUseCase`, `CorrectCustomerCollectionUseCase`, `ReverseCustomerCollectionUseCase`, and `AddPaymentModeUseCase` each ask the repository for one `@Transaction`. Every installment in a collection belongs to the chosen customer. Correction updates the date, mode, reference, or an allocation amount and inserts one audit row. It does not change `customerId` or `installmentId`. Reversal of one allocation, or of the whole collection, sets `reversedOnEpochDay`, inserts one audit row, and recalculates the status of each affected installment. The original rows stay. Repository work stays on `Dispatchers.IO`. The use cases do not call the network and do not call installment generation or bulk placement.

The unlocked agent is the only actor. The audit row stores the previous and new values and `System.currentTimeMillis()`. Tests pass a fixed time and a fixed epoch day. Money parsing reuses `RdInstallment.parseRupeesToPaise`.

Alternative considered: delete the collection on reversal. Rejected because the history and the audit trail must still show it.

### Decision 4: Collections is a home destination

Add a home list row and the route `collections`. From that list the agent opens record-collection, add-mode, a customer history, the outstanding list, and a daily summary. Literal create routes are registered before collection id routes. Record and correction screens put save in the app bar. Rows are `ListItem`s. The customer is chosen first, and the installment choices are only that customer's installments. Dates use the Material 3 date picker and the same UTC epoch-day conversion as the account editor. The screen starts the date at `LocalDate.now()`. The installment screen does not gain a collection action, so its existing text stays free of a collection workflow. Customer profile, installment generation, and bulk initiation stay as they are. No destination contains an agent-funds route or a remittance route.

Alternative considered: put a collect action on the installment screen. Rejected because that screen's text is required not to name a collection workflow, and one collection can cover several installments of the same customer.

### Decision 5: New strings in the three existing locales

Add the collection labels, including Cash, UPI, and Bank Transfer, to `values/`, `values-ta/`, and `values-hi/`. Tamil and Hindi differ from English. The text names the collection, the payment mode, the reference, and the outstanding balance. It does not name a penalty, commission, remittance, or agent-funds workflow. Reuse `customer_save` for confirm and `action_back` for back. Update `docs/product-overview.md` so it states that collections are present and that agent funds and remittance are not.

Tests cover the paise conversion, a two-installment collection, a partial payment and a later remainder, an over-allocation that stores nothing, an advance against a future due date, Partially Paid and Paid, a repeated reference, two empty references, reversal restoring Pending, a refused amount correction after a collection, a daily summary for a fixed day, a version 5 to 6 migration that seeds the three modes and adds no agent-funding table, and an `AppNav` assertion that the collections route exists and no destination contains an agent-funds or remittance route. Device-locale instrumentation stays out of scope.

## Risks / Trade-offs

- [A Paid installment cannot have its amount corrected] → The agent reverses the collection, corrects the amount, and records the collection again. Number and due date can still be corrected.
- [Two cash payments on the same day are both stored] → They have no reference. A non-empty reference cannot be stored twice.
- [Status is stored and also defined by the net collected amount] → Only the collection transaction writes `PARTIALLY_PAID` or `PAID`. Generation and installment correction do not.
- [Version 6 cannot migrate back to version 5] → The migration is additive and does not delete rows. Do not enable destructive fallback.

## Migration Plan

1. Ship `MIGRATION_5_6` with the version 6 database and the three built-in payment modes. Existing customer, account, installment, correction, and bulk-run rows stay.
2. Rollback is a later migration only if a future change must undo this. Do not delete the new tables or rewrite installment rows as part of this change.

## Open Questions

None.
