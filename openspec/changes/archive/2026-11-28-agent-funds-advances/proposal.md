# Proposal

## Why

An agent sometimes pays an RD installment from personal funds before the customer pays the agent back. The app can record a customer collection, and it cannot record that advance or the amount still recoverable from the customer.

## What Changes

- Record a funding for one customer, on a date, with a positive rupee amount stored as paise for one or more of that customer's existing installments. The funding total is the sum of those amounts.
- The recoverable amount of each funding allocation is the funded amount minus the net amount later recovered against it. That balance is never negative.
- Record a recovery for that customer which settles one or more of that customer's funding allocations, in part or in full. One recovery can cover several allocations. Its total is the sum of those amounts.
- A funding and a recovery are not customer collections. They do not create a collection row, an installment row, or an installment payment, and they do not change an installment's stored status.
- Show outstanding recoverable balances, the customer's funding and recovery history, and the funded and recovered totals for a chosen day and for that day's calendar month.
- The unlocked agent can correct the date or an active amount, and can reverse one allocation or the whole funding or recovery. Each accepted change appends an audit row. A funding amount cannot fall below the net amount already recovered.
- This change does not add Post Office remittance, a penalty, a commission, an India Post calculation, or a server.

## Capabilities

### New Capabilities

- `agent-funds`: Record, correct, and reverse an agent's personal funding of a customer's installments, and record the customer's later recovery of that money.
- `agent-fund-balances`: Show what is still recoverable, the customer's funding and recovery history, and the daily and monthly totals.

### Modified Capabilities

- `local-storage`: The database stores an agent-funded record as well as a collection record, and still stores no remittance record.
- `app-navigation`: Home offers an agent-funds destination and still offers no remittance destination.
- `localization`: Foundation text may name the agent-funds entry. Agent-funds text follows the device language and does not name a penalty, commission, remittance, or customer-collection workflow.
- `product-overview`: The overview states that agent funds are present and that remittance is not.

## Impact

- Room moves from version 6 to version 7 with an additive migration. New tables hold a funding, its installment allocations, a recovery, its allocations to funding lines, and an audit row. Existing collection and installment tables stay as they are.
- A new home row opens the outstanding, record, recovery, history, summary, detail, and correction screens. Installment and collection screens do not gain a funding action.
- New strings go in `values/`, `values-ta/`, and `values-hi/`. `docs/product-overview.md` states that agent funds are present.
- No new permission, no `INTERNET` permission, and no change to `com.rdagent.assistant`.

## Assumptions

- One funding and one recovery each belong to one customer. Every installment in a funding belongs to that customer, and a recovery settles only that customer's funding allocations.
- The funded amount is the amount the agent enters. It is not limited to the installment amount, and it does not change what the customer still owes on the installment.
- A funding or recovery with no allocation is not stored. There is no unallocated credit.
- Two fundings of the same installment are both stored. The duplicate rule is that this path creates no collection and no installment payment.
- A funding allocation cannot be reduced or reversed while a net recovery remains against it. The agent reverses that recovery first.
- A summary uses the calendar day and the calendar month of the chosen date. A reversal counts on its own day and month, and a later reversal leaves the original day and month in the funded or recovered sum.
- The unlocked agent is the only user. The audit stores the change and the time.
- A funding or recovery has no payment mode and no reference number.
