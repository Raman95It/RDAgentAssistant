# Design

## Context

See proposal.md for why this change exists. The app is Room version 6. A collection is stored in `customer_collection` and its allocations, and only that path writes `PARTIALLY_PAID` or `PAID`. There is no agent-funding table. Home offers Customers, RD accounts, Installments, and Collections. Screens use `FoundationScaffold`. Money is a `Long` paise value parsed with `RdInstallment.parseRupeesToPaise`. Dates are epoch days. The database migration is additive and has no destructive fallback.

## Goals / Non-Goals

**Goals:**

- Add the funding, recovery, and audit records on database version 7.
- Derive the recoverable amount as funded minus net recovered, and refuse any write that would make it negative.
- Commit each funding, recovery, correction, and reversal in one Room transaction without writing a collection or an installment status.

**Non-Goals:**

- Remittance, a penalty, a commission, an interest calculation, or a server.
- A payment mode or a reference number on a funding or a recovery.
- An unallocated credit, or a funding that covers more than one customer.
- Changing how a customer, an RD account, an installment, a bulk run, or a customer collection is saved.
- A funding action on the installment screen or the collection screen.
- A new icon library or a new date library.

## Decisions

### Decision 1: Five tables at database version 7

Add these tables in `MIGRATION_6_7`. Do not add a remittance table and do not change the collection tables.

- `agent_funding`: local `id`, `customerId` referencing `customer.id` with `ON DELETE RESTRICT`, `fundedOnEpochDay`, `createdAtEpochMillis`, and nullable `reversedOnEpochDay`.
- `agent_funding_allocation`: local `id`, `fundingId` referencing `agent_funding.id` with `ON DELETE RESTRICT`, `installmentId` referencing `installment.id` with `ON DELETE RESTRICT`, `amountPaise`, and nullable `reversedOnEpochDay`.
- `agent_recovery`: local `id`, `customerId` referencing `customer.id` with `ON DELETE RESTRICT`, `recoveredOnEpochDay`, `createdAtEpochMillis`, and nullable `reversedOnEpochDay`.
- `agent_recovery_allocation`: local `id`, `recoveryId` referencing `agent_recovery.id` with `ON DELETE RESTRICT`, `fundingAllocationId` referencing `agent_funding_allocation.id` with `ON DELETE RESTRICT`, `amountPaise`, and nullable `reversedOnEpochDay`.
- `agent_fund_audit`: local `id`, `subjectType`, `subjectId`, `changeType`, the previous and new amount and date, and `changedAtEpochMillis`.

Index the foreign keys and the two date columns. Register the migration beside the existing five and do not enable destructive fallback. Add the five names to `FoundationSchema.tableNames`.

The recoverable amount is not a column. For an allocation that is not reversed, it is `amountPaise` minus the sum of recovery allocations against it whose `reversedOnEpochDay` is null. A reversed funding allocation has no recoverable amount.

Alternative considered: store the recoverable balance on the funding allocation. Rejected because a reversal would have to keep that cache in step, and the spec defines the balance as funded minus net recovered.

### Decision 2: Funding does not write installment status

A funding or recovery transaction does not update `installment.status` and does not insert a `customer_collection` row. The funded amount is the parsed paise amount. It is not compared with the installment amount. `CorrectInstallmentUseCase` and the collection use cases stay as they are.

A funding correction may lower an allocation only to the net amount already recovered. A recovery correction may raise an allocation only up to the current recoverable amount plus that allocation's own amount. The repository checks the balance again inside the transaction and rolls back when the check fails.

Alternative considered: cap a funding at the installment amount. Rejected because the spec records the amount the agent entered, and a cap would be an India Post-style rule this change does not define.

### Decision 3: Eight transactions

`RecordAgentFundingUseCase`, `CorrectAgentFundingUseCase`, `ReverseAgentFundingUseCase` for one allocation and for the whole funding, `RecordAgentRecoveryUseCase`, `CorrectAgentRecoveryUseCase`, and `ReverseAgentRecoveryUseCase` for one allocation and for the whole recovery each ask the repository for one `@Transaction`. Every installment in a funding belongs to the chosen customer, and every recovery allocation points at a funding allocation of that customer. Reversal sets `reversedOnEpochDay`, inserts one audit row, and leaves the original row. Reversing a funding allocation that still has a net recovery throws, and the use case returns a result without writing. Repository work stays on `Dispatchers.IO`.

The unlocked agent is the only actor. The audit row stores the previous and new values and `System.currentTimeMillis()`. Tests pass a fixed time and a fixed epoch day. Money parsing reuses `RdInstallment.parseRupeesToPaise`.

Alternative considered: delete the funding when it is reversed. Rejected because the history and the audit trail must still show it.

### Decision 4: Agent funds is a home destination

Add a home list row and the route `agent-funds`. From that list the agent opens record-funding, record-recovery, a customer history, the outstanding list, and a summary. Literal routes are `agent-funds/new`, `agent-funds/recover`, `agent-funds/summary`, and `agent-funds/customers`, and they are registered before `agent-funds/{fundingId}` and `agent-funds/recovery/{recoveryId}`. Record and correction screens put save in the app bar. Rows are `ListItem`s. The customer is chosen first. Dates use the existing Material 3 date picker and the same UTC epoch-day conversion. The installment screen and the collection screen do not gain a funding action.

The summary takes one date. It shows that day's funded, recovered, and reversed totals, and the same three totals for the calendar month that contains the date. A reversal dated on the chosen day is in the reversed sum and not in that day's funded or recovered sum. A reversal in a later month leaves the original month's funded or recovered sum unchanged.

Alternative considered: put a fund action on the installment screen. Rejected because one funding can cover several installments of the same customer, and the installment screen stays as it is.

### Decision 5: New strings in the three existing locales

Add the agent-funds labels to `values/`, `values-ta/`, and `values-hi/`. Tamil and Hindi differ from English. The text names the funding, the recovery, and the recoverable balance. It does not name a penalty, commission, remittance, or a customer collection. Reuse `customer_save` for confirm and `action_back` for back. Update `docs/product-overview.md` so it states that agent funds are present and that remittance is not.

Device-locale instrumentation stays out of scope, as it did for collections.

## Risks / Trade-offs

- [A funding can exceed the installment amount] → The installment status and the collection outstanding stay unchanged. The recoverable balance is only the funded amount minus recoveries.
- [Two fundings of one installment are both stored] → Each allocation has its own recoverable balance. Nothing is merged into a collection.
- [A recovered funding cannot be reversed until the recovery is reversed] → The refused reversal writes no row and no audit row, and the editor stays open.
- [Version 7 cannot migrate back to version 6] → The migration only adds tables. Existing rows are not rewritten.

## Migration Plan

Add `MIGRATION_6_7` to the database builder next to `MIGRATION_5_6`. Do not enable destructive fallback. Do not delete collection rows, installment rows, or customer rows.

## Open Questions

None.
