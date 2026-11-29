# Proposal

## Why

An RD account stores one monthly installment amount, but the agent still has no schedule of the installments that belong to that account. The next record is the installment itself: its number, due date, and amount, plus whether it is still pending or already overdue, without turning that schedule into a collection.

## What Changes

- Let the agent generate installment rows for an existing RD account. Each installment belongs to exactly one account, and that account still belongs to exactly one customer. The app assigns the local installment id. The agent supplies the schedule: the first installment number, how many installments, the first due date, the interval in whole months, and the installment amount.
- Store the installment number, due date, and amount. The amount is entered in rupees and stored as whole paise. Saving an RD account does not generate these rows.
- Store status as Pending, Partially Paid, or Paid. A new installment is Pending. This change never writes Partially Paid or Paid. Overdue is shown when a Pending installment's due date is before today. A due date, or the fact that an agent has funded the account, does not mark an installment paid.
- Show upcoming Pending installments, overdue Pending installments, and the full installment history of one RD account. Opening a list does not change the stored rows.
- Reject a generation that would repeat an installment number already stored for that account, and write none of that generation. A later generation may add numbers that are not already stored.
- Let the unlocked agent correct an installment's number, due date, and amount. The account link and the status stay as they are. Each accepted correction keeps the previous values in an audit history. A failed correction writes nothing.
- Do not record a customer collection, an agent-funded payment, a penalty, or a commission, and do not calculate an India Post due date, rate, or maturity.

Assumptions recorded here: the unlocked agent is the authorized user, and the audit row stores the change and the time rather than a second approver; the interval is a positive number of calendar months, and a missing day lands on the last valid day of that month; the amount defaults to the account's monthly installment and the agent may enter another positive amount for the generated rows; the first installment number defaults to the next number for that account; Overdue is derived when the list is read and is not stored.

## Capabilities

### New Capabilities

- `installment-records`: Generate installments for an existing RD account, keep number, due date, amount, and status, prevent a duplicate number, and record a correction without marking the installment paid.
- `installment-lists`: Show upcoming installments, overdue installments, and the installment history of one RD account.

### Modified Capabilities

- `local-storage`: The on-device database stores installment records as well as customers and RD accounts, and still has no collection record.
- `app-navigation`: After unlock, the agent can open installments as well as customers and RD accounts, and still cannot open a collection destination.
- `localization`: Foundation text may name the installment entry. Installment text follows English, Tamil, and Hindi, and does not name a collection, penalty, or commission workflow.
- `product-overview`: The overview states that installments are present and that collections are not.

## Impact

- New installment and correction tables, and one additive migration on the existing `rd-agent-assistant.db`. Customer rows and RD account rows stay. An installment references `rd_account.id`.
- New installment list, account history, generate, and correction screens. The account detail gains a way to open that account's installments. The shared Material 3 scaffold is reused.
- Strings in `values/`, `values-ta/`, and `values-hi/`, and `docs/product-overview.md`.
- No new permission, no `INTERNET`, no server, and no change to the application id `com.rdagent.assistant`.
