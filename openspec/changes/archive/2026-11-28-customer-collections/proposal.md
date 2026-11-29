# Proposal

## Why

The app can store an RD installment, but it cannot record money the customer actually paid. An on-time payment, a partial payment, and an advance for a future installment all stay untracked, and the installment remains Pending.

## What Changes

- Let the agent record one collection for one customer: a date, one payment mode, an optional reference, and a positive amount allocated to one or more of that customer's existing installments. Amounts are entered in rupees and stored as paise. The app assigns the local ids.
- Treat the collection total as the sum of its allocations. A partial allocation leaves an outstanding balance. An allocation that equals the installment amount clears it. An allocation to an installment due after the collection date is an advance payment.
- Set the installment status from the net amount received from the customer: none stays Pending, part of the installment becomes Partially Paid, and the full installment amount becomes Paid. A due date does not set the status. Generating or correcting an installment still does not mark it paid.
- Start payment modes with Cash, UPI, and Bank Transfer. Let the agent add another mode by name. A collection uses exactly one stored mode.
- Show that customer's collection history, the outstanding balance of each installment, and the total collected and reversed on a chosen day.
- Let the unlocked agent correct the date, mode, reference, or an allocation amount, and reverse an allocation or the whole collection. Each accepted change appends an audit row. A failed check writes nothing.
- Do not record an agent-funded amount as a collection. Do not add Agent Funds & Advances or Post Office Remittance. Do not add a penalty, a commission, or a server.

This replaces the unapplied `agent-funds-advances` change. That change is removed without archiving, so its rules are not added to the main specs.

Assumptions recorded here: one collection belongs to one customer, and every installment in it belongs to that customer; an advance is an allocation to an existing installment whose due date is after the collection date, and the app does not store unallocated credit; the agent generates a future installment before an advance can be recorded against it; a non-empty reference is unique on the device, and an empty reference is allowed more than once; Cash, UPI, and Bank Transfer are built in and are not deleted, and a mode the agent adds is also not deleted in this change; an installment amount cannot be corrected once any amount has been collected for that installment, while its number and due date still can; the unlocked agent is the only user, and the audit stores the change and the time rather than a second approver.

## Capabilities

### New Capabilities

- `customer-collections`: Record money received from a customer, allocate it across that customer's installments, set Partially Paid or Paid only from that allocation, and correct or reverse it with an audit trail.
- `customer-collection-balances`: Show a customer's collection history, each installment's outstanding balance, and the collected and reversed totals for a chosen day.

### Modified Capabilities

- `local-storage`: The on-device database stores collection records as well as customers, RD accounts, and installments. The old rule that the database has no collection record is removed.
- `app-navigation`: After unlock, the agent can open collections as well as customers, RD accounts, and installments. The old rule that collections have no destination is removed.
- `localization`: Foundation text may name the collections entry. Collection text follows English, Tamil, and Hindi, and does not name a penalty, commission, remittance, or agent-funds workflow.
- `product-overview`: The overview states that collections are present. The statement that collections are not implemented is removed.
- `installment-records`: An installment amount correction is refused once any amount has been collected for that installment. Its number and due date can still be corrected, and that correction still does not mark it paid.

## Impact

- New payment-mode, collection, allocation, and audit tables, and one additive migration on the existing `rd-agent-assistant.db`. An allocation references `installment.id`. The installment status is updated in the same transaction as the allocation. No agent-funding table is added.
- New collection screens on the shared Material 3 scaffold, opened from a home row. Customer save, search, photo, and activation stay as they are. Installment generation, installment correction, and bulk initiation stay as they are, apart from refusing an amount change after a collection.
- Strings in `values/`, `values-ta/`, and `values-hi/`, and `docs/product-overview.md`.
- No new permission, no `INTERNET`, no server, and no change to the application id `com.rdagent.assistant`.
