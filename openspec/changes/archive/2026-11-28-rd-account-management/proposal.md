# Proposal

## Why

An agent can store customers, but the profile still says no RD account is associated and the app has nowhere to keep the account itself. The next useful record is the RD account that belongs to a customer: the account number, the monthly installment, the dates and rate the agent already has, and whether that account is active, matured, closed, or inactive.

## What Changes

- Let the agent create more than one RD account for an existing customer. Each account belongs to exactly one customer. The app assigns the local account id. The agent enters the RD account number.
- Require the account number and a monthly installment. The installment is stored as whole paise. Opening date, maturity date, and interest rate are saved only when the agent has them. The app does not calculate a date, a rate, a penalty, or a commission.
- The agent chooses the status: Active, Matured, Closed, or Inactive. A new account starts as Active. Changing status keeps the account and its id. A date does not change the status by itself.
- Reject a save that has no account number, no customer, a duplicate account number, or an installment that is not a positive rupee amount with at most two decimal places. Editing an account may keep that account's own number. The customer link is chosen when the account is created and is not changed later.
- Show every stored field on an account screen, and edit those fields with the same checks. Search by account number or the linked customer's name, and filter by status. An empty search shows every account, including Matured, Closed, and Inactive.
- On the customer profile, list that customer's accounts and offer a way to add one or open one. When the customer has none, the profile still says that no RD account is associated. Customer create, search, photo, and activation stay as they are.
- Add an RD accounts entry on the foundation home. Do not add a collection destination, an installment schedule, or a server.
- Keep new words in English, Tamil, and Hindi. Name the account and its fields. Do not name a collection, penalty, or commission workflow.

Assumptions recorded here: the account number is unique on the device and is not checked against an India Post format; interest rate is stored as the text the agent entered; dates are calendar dates with no rule that one must follow the other; deactivating a customer does not close that customer's accounts.

## Capabilities

### New Capabilities

- `rd-account-records`: Create, view, and edit an RD account linked to one customer, including installment, optional dates and rate, and status.
- `rd-account-search`: Find stored RD accounts by account number or customer name, and filter them by status.

### Modified Capabilities

- `customer-records`: The profile lists the customer's RD accounts and can open add or detail. It no longer only shows an empty line with no way forward.
- `local-storage`: The on-device database stores RD accounts as well as customers, and still has no collection or installment-ledger records.
- `app-navigation`: After unlock, the agent can open RD accounts as well as customers, and still cannot open a collection destination.
- `localization`: Foundation text may name the RD account entry. RD account text follows English, Tamil, and Hindi, and does not name a collection workflow.
- `product-overview`: The overview states that RD accounts are present and that collections are not.

## Impact

- New account domain, Room table, and migration on the existing `rd-agent-assistant.db`. Customer rows stay. The account table references `customer.id`.
- New account list, detail, and editor screens, plus the profile section and the home entry that open them. The shared Material 3 scaffold is reused.
- Strings in `values/`, `values-ta/`, and `values-hi/`, and `docs/product-overview.md`.
- No new permission, no `INTERNET`, no server, and no change to the application id `com.rdagent.assistant`.
