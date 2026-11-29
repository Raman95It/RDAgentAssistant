# rd-account-records Specification

## Purpose

Lets an agent keep each customer's RD account on the device, including the installment, the dates and rate the agent has, and the account status.

## Requirements

### Requirement: Agent can create an RD account

The app SHALL store a new RD account for an existing customer when the agent supplies the account number and a monthly installment, including when the device has no network connection. A customer MAY have more than one RD account.

#### Scenario: Valid account is saved offline

- **WHEN** the device has no network connection and the agent saves an RD account for an existing customer with an account number and a monthly installment
- **THEN** the app stores that account on the device
- **AND** the account is associated with that customer

#### Scenario: A second account is saved for the same customer

- **WHEN** a customer already has one stored RD account and the agent saves another account for that customer with a different account number
- **THEN** both accounts remain stored
- **AND** both are associated with that customer

#### Scenario: Account is saved from the customer profile

- **WHEN** the agent adds an RD account from a customer's profile
- **THEN** the new account is associated with that customer

#### Scenario: Account is saved from the account list

- **WHEN** the agent adds an RD account from the account list and chooses an existing customer
- **THEN** the new account is associated with the chosen customer

### Requirement: App assigns the local account id

The app SHALL assign the local id of a new RD account. The agent SHALL NOT enter that id. The RD account number is a separate value entered by the agent.

#### Scenario: New account has no local id to enter

- **WHEN** the agent creates an RD account
- **THEN** the create screen does not ask for a local account id
- **AND** the stored account has a local id assigned by the app

#### Scenario: Two new accounts receive different ids

- **WHEN** the agent saves two new RD accounts
- **THEN** the two accounts have different local ids

### Requirement: Account number is required and unique

The app SHALL require an RD account number and SHALL reject a number already stored for a different account. The app SHALL NOT check the number against an external account-number format. An account MAY keep its own number when it is edited.

#### Scenario: Account number is missing

- **WHEN** the agent saves an RD account whose account number is empty
- **THEN** the app does not store that save
- **AND** the editor stays open

#### Scenario: Account number is already used

- **WHEN** the agent saves an account number that is already stored for a different RD account
- **THEN** the app does not store that save
- **AND** the editor stays open

#### Scenario: Edit keeps the same account number

- **WHEN** the agent edits an RD account and saves it with that account's existing account number
- **THEN** the app stores the edit

### Requirement: Monthly installment is stored in paise

The app SHALL require a monthly installment and SHALL store it as a positive whole number of paise. The agent enters the amount in rupees. The app SHALL reject an empty amount, zero, a negative amount, or an amount with more than two decimal places.

#### Scenario: Rupee amount is stored as paise

- **WHEN** the agent saves a monthly installment of 150.50 rupees
- **THEN** the app stores 15050 paise
- **AND** the account details show 150.50 rupees

#### Scenario: Installment is missing or not a positive rupee amount

- **WHEN** the agent saves an installment that is empty, zero, negative, or has more than two decimal places
- **THEN** the app does not store that save
- **AND** the editor stays open

### Requirement: Dates and interest rate are optional

The app SHALL save an RD account when the opening date, maturity date, or interest rate is absent. When the agent supplies one of those values, the app SHALL store and show that value. The app SHALL NOT calculate a date, an interest rate, a penalty, or a commission from the other values, and a date SHALL NOT change the account status.

#### Scenario: Optional values are omitted

- **WHEN** the agent saves an RD account with an account number and a monthly installment and leaves the opening date, maturity date, and interest rate empty
- **THEN** the app stores the account

#### Scenario: Supplied values are kept as entered

- **WHEN** the agent saves an opening date, a maturity date, and an interest rate
- **THEN** the account details show those same values
- **AND** the app does not replace them with a calculated value

### Requirement: Agent sets the account status

The app SHALL let the agent set an RD account to exactly one of Active, Matured, Closed, or Inactive. A new account SHALL start as Active. Changing the status SHALL keep the account and its local id. Deactivating the linked customer SHALL NOT change the account status.

#### Scenario: New account is active

- **WHEN** the agent creates an RD account and does not choose another status
- **THEN** the stored account is Active

#### Scenario: Status changes without deleting the account

- **WHEN** the agent changes an RD account from Active to Matured, Closed, or Inactive
- **THEN** the account remains stored
- **AND** its local id is unchanged
- **AND** the account details show the chosen status

#### Scenario: Customer deactivation leaves the account status

- **WHEN** an RD account is Active and the agent deactivates the linked customer
- **THEN** the account remains Active

### Requirement: Account details are shown

The app SHALL show the local id, RD account number, linked customer, monthly installment, opening date, maturity date, interest rate, and status for a stored account. Opening the details SHALL NOT change the stored account.

#### Scenario: Agent opens an account

- **WHEN** the agent opens a stored RD account
- **THEN** the screen shows each stored field
- **AND** the stored account is unchanged

### Requirement: Agent can edit an account

The app SHALL let the agent edit the account number, monthly installment, opening date, maturity date, interest rate, and status of a stored account, using the same checks as create. The linked customer SHALL remain the customer chosen when the account was created. A failed check SHALL leave the editor open and SHALL NOT write the failed edit.

#### Scenario: Valid edit is stored

- **WHEN** the agent changes the monthly installment of a stored account to another positive rupee amount and saves
- **THEN** the stored installment is the new amount
- **AND** the local id and linked customer are unchanged

#### Scenario: Invalid edit is not stored

- **WHEN** the agent saves an edit that fails a create check
- **THEN** the previous account remains stored
- **AND** the editor stays open

#### Scenario: Customer link is not changed

- **WHEN** the agent edits a stored RD account
- **THEN** the editor does not offer a different customer
- **AND** the account stays associated with the original customer

### Requirement: No installment schedule is stored

The app SHALL NOT store an installment schedule, a collected payment, a penalty, or a commission when an RD account is saved.

#### Scenario: Saving an account does not store a schedule

- **WHEN** the agent saves an RD account
- **THEN** the app stores that account
- **AND** it does not store an installment schedule, a collected payment, a penalty, or a commission
