# Design

## Context

See proposal.md for why this change exists. Required behavior is in the delta specs. Room database `rd-agent-assistant.db` is version 4, with `MIGRATION_1_2`, `MIGRATION_2_3`, and `MIGRATION_3_4`, and no destructive fallback. Installment rows already store `accountId`, `installmentNumber`, `dueEpochDay`, `amountPaise`, and `status`. Account status is `ACTIVE`, `MATURED`, `CLOSED`, or `INACTIVE`. Screens use `FoundationScaffold`, and the installment list currently has no primary action. The per-account generate screen stays as it is.

## Goals / Non-Goals

**Goals:**

- One additive migration and one bulk-request table that records a successful month without changing existing installment rows.
- A read-only preview and one Room transaction for the confirm, on the same use-case boundary the installment screens already use.
- A bulk screen opened from the installment list, on the shared scaffold.

**Non-Goals:**

- A control that lets the agent leave an included Active account off the run.
- A new home destination, a collection destination, or a change to product overview.
- Writing Partially Paid or Paid, or storing a collection, an agent-funded payment, a penalty, or a commission.
- Changing customer save, search, photo, or activation, the account save checks, or the per-account generate checks.
- A new icon library or a new date library.

## Decisions

### Decision 1: One table at database version 5

Add `bulk_installment_run` in `MIGRATION_4_5`. Columns: local `id` integer primary key, `year` integer not null, `month` integer not null, `createdAtEpochMillis` integer not null. Unique index on (`year`, `month`). Do not add a column to `installment` and do not create a collection table. A new installment is still a normal `installment` row referencing `rd_account.id` with `ON DELETE RESTRICT`. Register the migration beside the existing three and do not enable destructive fallback. Add the table name to `FoundationSchema.tableNames`.

The skip rule is "any stored installment whose due date falls in that month", so the run row does not need to point at the installments it created.

Alternative considered: store `bulkRunId` on `installment`. Rejected because the spec identifies a conflict by due date, including rows created from the account screen, and an extra column would rewrite the version 4 table.

### Decision 2: Preview reads, confirm writes once

`PreviewBulkInstallmentRunUseCase` takes a year and a month and does not write. It returns whether a run already exists, the last day of that month, and one row per Active account: account number, customer name, included or skipped, next installment number, and the account's monthly amount. Active means stored status `ACTIVE`. An account is skipped when any of its installments, of any status, has `dueEpochDay` from the first day of that month through the last day, inclusive. Next number is one past the highest stored number, or 1 when the account has none.

`PlaceBulkInstallmentRunUseCase` repeats those checks inside one `@Transaction`. If a run for that year and month already exists, it inserts nothing. If no account is included, it inserts nothing and does not record the month. Otherwise it inserts one `PENDING` installment per included account, using that next number, the account's `installmentPaise`, and the last day as `dueEpochDay`, then inserts the run row. A unique-number failure rolls the whole transaction back, so the month is not recorded. Repository work stays on `Dispatchers.IO`. The use cases do not call the network.

Year must be a whole number from 1 through 9999 and month from 1 through 12. Anything else returns a failure and does not write. The screen starts the year and month from `LocalDate.now()`. Tests pass a fixed year and month.

Alternative considered: record the month even when every account is skipped. Rejected because the spec leaves that month available for a later request.

### Decision 3: The last day comes from the calendar

The due date is `java.time.YearMonth.of(year, month).atEndOfMonth()`, stored as an epoch day. February 2024 is 29 February and February 2025 is 28 February. This is the calendar last day the agent chose for every included account. It is not derived from an account's opening date, maturity date, or an external due-date table.

Alternative considered: ask the agent for a day and then clamp it. Rejected because the chosen behavior is the last day of the month for every account.

### Decision 4: The installment list opens one bulk screen

Add route `installments/bulk`. The installment list's scaffold primary action, in the app bar, opens it. The bulk screen uses the same scaffold: back, and confirm in the app bar only when the preview has at least one included account and that month has no stored run. Rows are `ListItem`s, not buttons, and there is no checkbox. When a run already exists, the screen says so and does not offer confirm. When the agent confirms an empty set, the use case stores nothing and the screen stays open. A successful confirm returns to the installment list. Home, lock, and the per-account generate route stay as they are.

Alternative considered: a new home row. Rejected because home already opens the installment list, and this request is part of that destination.

### Decision 5: New strings in the three existing locales

Add the bulk labels to `values/`, `values-ta/`, and `values-hi/`. Tamil and Hindi differ from English. The text names the month and year and does not name a collection, penalty, or commission workflow. Reuse `customer_save` for the confirm action and `action_back` for back. Month names can come from `java.time.Month` and the device locale.

Tests cover the use case, a Robolectric migration from version 4, the transaction, and an `AppNav` assertion that the bulk route exists and no destination contains a collection route. Device-locale instrumentation stays out of scope, as it did for the installment screens.

## Risks / Trade-offs

- [A new Active account after a successful run cannot be added by another bulk request for that month] → The account screen can still generate that installment. The spec requires this.
- [The account screen can add a second installment in a month that already has a bulk installment] → The once-per-month rule applies to the bulk request. The spec keeps the account screen available.
- [Two confirms for the same month can race] → The unique index on (`year`, `month`) plus the transaction re-check records one run and rolls the other back.
- [A corrected due date moved into the month makes that account skipped] → Skip depends on the stored due date, which is what the spec names.
- [Version 5 cannot migrate back to version 4] → The migration is additive and does not delete rows. Do not enable destructive fallback.

## Migration Plan

1. Ship `MIGRATION_4_5` with the version 5 database. Existing customer, account, installment, and correction rows stay.
2. Rollback is a later migration only if a future change must undo this. Do not delete the new table or the installments a run created as part of this change.

## Open Questions

None.
