# Proposal

## Why

An agent who has already generated installments one account at a time still has to repeat that for every Active RD account at the start of a month. A single bulk request for a chosen month and year lets the agent review those accounts and initiate one installment for each of them, once for that month.

## What Changes

- Let the agent place one bulk request for a month and year. The request covers every RD account whose status is Active. The agent reviews that list and then confirms. This change does not let the agent leave an Active account off the list.
- Each included account receives one new installment. The due date is the last day of the chosen month. The installment number is the next number for that account. The amount is that account's monthly installment, already stored in paise. The stored status is Pending.
- Skip an Active account that already has any stored installment whose due date falls in that month, and still create installments for the other Active accounts. A run that would create nothing does not store a bulk request.
- Store the confirmed request against that month and year. A second request for the same month and year is refused and writes nothing. Leaving the screen before confirm writes nothing.
- Reach the bulk screen from the installment list. Home still opens customers, RD accounts, and installments, and still has no collection destination.
- Keep the existing per-account generate screen. Saving an RD account still does not create installments. This change does not write Partially Paid or Paid, and it does not store a customer collection, an agent-funded payment, a penalty, or a commission.

Assumptions recorded here: Active means the stored account status Active, so Matured, Closed, and Inactive accounts are left out; the agent may choose any month and year the screen can represent, and the screen starts on the device's current month; a skipped account, or an account created after the run, is not added by a second bulk request for that month and can still be handled from the account screen; the once-per-month rule applies to the bulk request, so the per-account screen may still add an installment in that month.

## Capabilities

### New Capabilities

- `bulk-installment-runs`: Place one bulk installment request for a month and year, review the Active RD accounts, skip accounts that already have an installment due in that month, and store one Pending installment for each remaining account.

### Modified Capabilities

- `localization`: Bulk initiation text follows English, Tamil, and Hindi, names the month and year, and does not name a collection, penalty, or commission workflow.

## Impact

- One new bulk-request table and one additive migration on the existing `rd-agent-assistant.db`. Customer rows, RD account rows, and existing installment rows stay. Each new installment still references `rd_account.id`.
- A bulk screen opened from the installment list, reusing the shared Material 3 scaffold. The per-account generate, history, detail, and correction screens stay.
- New strings in `values/`, `values-ta/`, and `values-hi/`.
- No new permission, no `INTERNET`, no server, and no change to the application id `com.rdagent.assistant`.
