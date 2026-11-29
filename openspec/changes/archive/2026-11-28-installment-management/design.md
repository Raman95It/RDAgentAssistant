# Design

## Context

See proposal.md for why this change exists. Required behavior is in the delta specs. The app already stores customers and RD accounts in Room database `rd-agent-assistant.db` at version 3, with `MIGRATION_1_2` and `MIGRATION_2_3`, and no destructive fallback. Account saves go through use cases. Screens use `FoundationScaffold`. `FoundationSchema.tableNames` is `foundation_marker`, `customer`, and `rd_account`. `FoundationSchemaTest` currently rejects a table name that contains `installment`.

## Goals / Non-Goals

**Goals:**

- One additive migration and two tables so a later collection record can reference a local installment id.
- The same use-case boundary the account screens already use, with generation and correction each committed in one Room transaction.
- Upcoming, overdue, account history, generate, and correction screens on the shared scaffold.

**Non-Goals:**

- A customer collection, an agent-funded payment, a penalty, a commission, or a server.
- An India Post due-date table, a rate table, or a rule that derives the count, the first due date, or the amount from the account's opening or maturity date.
- Writing Partially Paid or Paid from this change.
- Changing customer save, search, photo, or activation, or the account save checks.
- A new icon library or a new date library.

## Decisions

### Decision 1: Two tables at database version 4

Add `installment` and `installment_correction` in `MIGRATION_3_4`. Installment columns: local `id` integer primary key, `accountId` integer not null referencing `rd_account.id` with `ON DELETE RESTRICT`, `installmentNumber` integer not null, `dueEpochDay` integer not null, `amountPaise` integer not null, `status` text not null. Unique index on (`accountId`, `installmentNumber`). Index on `accountId`. Index on `dueEpochDay`. Correction columns: local `id`, `installmentId` integer not null referencing `installment.id` with `ON DELETE RESTRICT`, `changedAtEpochMillis` integer not null, and the previous and new number, due epoch day, and amount. Do not create a collection table. Register the migration beside the existing two and do not enable destructive fallback. Update `FoundationSchema.tableNames` and replace the schema test's ban on the substring `installment` with a ban on `collection`.

Alternative considered: store the schedule as JSON on `rd_account`. Rejected because a later collection needs a stable installment id and a unique number per account.

### Decision 2: The agent supplies the series

The generate screen is opened for one account and shows that account without a picker. It asks for the first installment number, the count, the first due date, the interval in whole months, and the amount in rupees. The number defaults to one past the highest stored number for that account, or 1 when none exist. The interval defaults to 1. The amount defaults to the account's monthly installment formatted from paise. Reuse `RdInstallment.parseRupeesToPaise`. Due dates are `java.time.LocalDate`: the first date, then `plusMonths` for each later row, which uses the last valid day when the day does not exist. Store each date as an epoch day. The Material 3 date picker already on the classpath supplies the first date, using the same UTC epoch-day conversion as the account editor.

Alternative considered: derive 60 monthly dates from the account opening date. Rejected because that is an India Post tenure rule this change is not allowed to invent.

### Decision 3: One transaction for the whole series

`SaveInstallmentSeriesUseCase` checks the account, the positive whole numbers, and the amount, builds the rows, and asks the repository to insert them only when none of the numbers already exist for that account. The DAO method is `@Transaction`: it re-checks the numbers and inserts every row, or inserts none. A new row's status is `PENDING`. The use case returns a failure and does not call insert when the check fails. The editor stays open.

Alternative considered: insert the numbers that are free and skip the duplicates. Rejected because a partial series would hide the conflict from the agent.

### Decision 4: Pending is stored, and overdue is read

Store only `PENDING`, `PARTIALLY_PAID`, or `PAID`. Generation and correction write `PENDING` for a new row and leave an existing row's status untouched. Upcoming rows are Pending with `dueEpochDay` on or after the supplied today. Overdue rows are Pending with `dueEpochDay` before today. History returns every status for one account, ordered by installment number. The list use cases take today's epoch day from a clock that defaults to the device date, so tests can pass a fixed day. Nothing in the use case or a database trigger changes status because a date has passed.

Alternative considered: store `OVERDUE` and update it when the date passes. Rejected because a stored overdue flag would become stale, and the spec keeps the stored status Pending.

### Decision 5: A correction appends an audit row

`CorrectInstallmentUseCase` changes number, due date, and amount only. It ignores a different account id and does not accept a status. The same amount and duplicate-number checks apply, and the installment may keep its own number. The repository updates the installment and inserts one `installment_correction` row in one `@Transaction`. The audit row stores the previous and new values and `System.currentTimeMillis()` at save time. A failed check writes neither row. The installment screen shows the audit list and does not save when it is opened.

Alternative considered: a second approver role. Rejected because the app has one unlocked agent and no other user.

### Decision 6: Where the agent opens the lists

Home gains one list row, Installments, under the same scaffold as Customers and RD accounts. That destination has one filter, Upcoming or Overdue, and list rows rather than buttons. It does not generate. The account detail keeps edit as its primary action and adds a secondary action to generate and a way to open that account's history. Generate's primary action is save. The installment screen's primary action is correct. The correction screen's primary action is save. Register the generate route before routes that contain an installment id. Account detail's history and generate carry the account id. There is no collection route.

Alternative considered: generate from the global upcoming list. Rejected because generation belongs to one account, and the account screen is the place the spec requires.

### Decision 7: Words and tests

New strings go in `values/`, `values-ta/`, and `values-hi/`. Reuse the existing save, edit, and back strings when they fit. Tamil and Hindi differ from English. No collection, penalty, or commission words. Unit tests cover a rejected blank or non-positive series, 150.50 rupees stored as 15050 paise, a duplicate number that writes nothing, a later series that adds only new numbers, January 31 plus one month landing on the last day of February, a correction that keeps the account and status and appends an audit row, and list queries for upcoming, overdue, and one account. A Room test opens a version 3 database, applies `MIGRATION_3_4`, and checks that both new tables exist and that no collection table exists. List tests pass a fixed today.

Alternative considered: an instrumentation test on a device. Rejected because the account migration already runs under Robolectric without a device.

## Risks / Trade-offs

- [A later month has no matching day] → `LocalDate.plusMonths` uses the last valid day. The screen shows that date. This is not an India Post rule.
- [Partially Paid and Paid cannot be reached here] → History can show them if a later change stores them. This change never writes them.
- [An installment becomes overdue at midnight without a write] → The list compares the due date with today when it is read. The stored status stays Pending.
- [Version 4 cannot migrate back to version 3] → Rollback is reverting the app before an installment is saved. The migration only adds tables.
- [Two generates could race] → The unique index and the transaction re-check reject the second series.

## Migration Plan

Ship `MIGRATION_3_4` with the installment table, the correction table, and their indexes. Existing customer and account rows stay. Uninstall is not required. Rollback is to ship the previous app only for installs that have not opened version 4. Do not delete customer, account, or installment rows in the migration.

## Open Questions

None. The series inputs, the derived overdue list, and the refusal to mark an installment paid are specified.
