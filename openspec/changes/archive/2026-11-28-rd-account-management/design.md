# Design

## Context

See proposal.md for why this change exists. Required behavior is in the delta specs. The app already stores customers in Room database `rd-agent-assistant.db` at version 2, with `MIGRATION_1_2` and no destructive fallback. Customer saves go through use cases. Screens use `FoundationScaffold`. The profile shows `customer_no_accounts` and does not load accounts. `FoundationSchema.tableNames` is `foundation_marker` and `customer`.

## Goals / Non-Goals

**Goals:**

- One additive Room migration and one account table that a later installment table can reference by local account id.
- The same use-case boundary the customer screens already use.
- Account list, detail, and editor on the shared scaffold. Profile and home only gain entries.

**Non-Goals:**

- An installment schedule, a collected payment, a penalty, a commission, or a server.
- An India Post account-number format, a rate table, or a rule that derives maturity or status from a date.
- Changing customer save, search, photo, or activation behavior.
- A new icon library or a new date library.

## Decisions

### Decision 1: One account table at database version 3

Add `rd_account` in `MIGRATION_2_3`. Columns: local `id` integer primary key, `customerId` integer not null referencing `customer.id` with `ON DELETE RESTRICT`, `accountNumber` text not null, `installmentPaise` integer not null, `openingEpochDay` integer null, `maturityEpochDay` integer null, `interestRate` text null, `status` text not null. Unique index on `accountNumber`. Index on `customerId`. Do not create a collection table or an installment table. Register the migration beside `MIGRATION_1_2` and do not enable destructive fallback.

Alternative considered: store the installment as rupee text. Rejected because later collection math needs an integer minor unit, and the request asks for paise.

### Decision 2: Rupees at the screen, paise in the database

The editor takes a rupee string of ASCII digits with at most one decimal point and at most two digits after it. The use case converts a valid amount to paise and rejects blank, zero, negative, and extra fraction digits. `150` and `150.5` are valid and become `15000` and `15050`. The detail and list screens format paise back to rupees with two digits. No floating-point column.

Alternative considered: a locale-aware amount parser. Rejected because a wrong grouping character would store the wrong paise, and the current languages can share one Western-digit field.

### Decision 3: Optional dates and a text interest rate

Store a supplied calendar date as an epoch day. Leave the column null when the field is empty. Use the Material 3 date picker already available with Material 3. Store the interest rate as the trimmed text the agent typed, or null when empty. Do not parse it into a number and do not compare the two dates.

Alternative considered: require maturity to be on or after opening. Rejected because that is a product rule this change is not allowed to invent.

### Decision 4: Status is a stored choice

Store `ACTIVE`, `MATURED`, `CLOSED`, or `INACTIVE`. The create screen defaults to `ACTIVE`. The editor can change it. Nothing in the database trigger or the use case derives status from a date or from the customer's active flag.

Alternative considered: mark the account Matured when the maturity date is in the past. Rejected because the agent may not have the date, and the status is theirs to set.

### Decision 5: Use cases own the checks

`SaveRdAccountUseCase` trims the account number, rejects a missing number, a missing customer, a non-positive installment, and another account's number, then saves. An edit passes the same account id so its own number is allowed. The use case ignores a customer id that differs from the stored account. `SearchRdAccountsUseCase` takes the query and a status filter. An empty query matches all. The filter `ALL` does not exclude a status. The DAO matches with `trim` and `instr` on the account number and the customer name, the same approach as `CustomerDao.search`, and does not use `LIKE`. Profile loading goes through a use case that returns only that customer's accounts. Screens do not call the repository.

Alternative considered: filter inactive accounts out of the default list. Rejected because the customer search already keeps inactive records visible.

### Decision 6: Where create gets its customer

The profile add route carries the customer id, and the editor shows that customer without a picker. The account-list add route has no customer id, and the editor requires a choice from existing customers before save. The edit route shows the original customer and no picker. Home gains one list row, `RD accounts`, under the same scaffold as Customers. Routes are the account list, create, detail, and edit. Register the create route before the routes that contain an id. Detail's primary action is edit. The editor's primary action is save. The list's primary action is the floating add button. Profile edit stays the profile's primary action. Add account is a secondary text action. Account rows on the profile are list rows, not full-width buttons.

Alternative considered: add accounts only from the profile. Rejected because the account list would then have search and no way to create an account for a customer the agent had already left.

### Decision 7: Words and tests

New strings go in `values/`, `values-ta/`, and `values-hi/`. Reuse the existing add, edit, save, and back strings when they fit. Tamil and Hindi differ from English. No collection, penalty, or commission words. Unit tests cover the save checks, two distinct local ids, status keeping the id, search and status filter against Room, the profile list for one customer, and the editor staying open on a failed save. A Room test opens a version 2 database, applies `MIGRATION_2_3`, and checks that `rd_account` exists and that no collection or installment table exists.

Alternative considered: an instrumentation test on a device. Rejected because the customer DAO search already runs under Robolectric without a device.

## Risks / Trade-offs

- [A real India Post number that the agent retypes is rejected as a duplicate] → The number is unique on the device. The editor stays open so the agent can correct it.
- [Interest stored as text cannot be summed later] → This change must not calculate interest. A later change can parse the text if a rule is specified.
- [Opening and maturity can be in either order] → The agent may have only one date. The screen shows what was entered.
- [SQLite `lower` is ASCII-oriented for customer names] → The same limit already accepted for customer search.
- [Version 3 cannot migrate back to version 2] → Rollback is reverting the app before an account is saved. The migration only adds a table.

## Migration Plan

Ship `MIGRATION_2_3` with the account table and its indexes. Existing customer rows stay. Uninstall is not required. Rollback is to ship the previous app only for installs that have not opened version 3. Do not delete customer or account rows in the migration.

## Open Questions

None. The account-number rule, the paise field, the optional dates and rate, and the fixed customer link are specified.
