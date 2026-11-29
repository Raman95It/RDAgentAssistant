# bulk-installment-runs Specification

## Purpose

Lets an agent review every Active RD account for a chosen month and year and initiate one installment for each included account, once for that month.

## Requirements

### Requirement: Agent can review Active accounts for a month

The installment list SHALL offer a way to open a bulk request for a month and year. The screen SHALL list every RD account whose status is Active and SHALL show the account, the customer, whether it is included, the next installment number, the monthly amount, and the due date. Matured, Closed, and Inactive accounts SHALL NOT appear. The screen SHALL NOT offer a way to exclude an included account. Opening the screen or changing the month SHALL NOT store a request or an installment.

#### Scenario: The installment list opens the bulk screen

- **WHEN** the agent is on the installment list
- **THEN** the list offers a way to open a bulk request

#### Scenario: Active accounts are listed

- **WHEN** the agent opens a bulk request for a month that has an Active RD account
- **THEN** that account is shown with its customer, whether it is included, its next installment number, its monthly amount, and the due date

#### Scenario: Other account statuses are left out

- **WHEN** an RD account is Matured, Closed, or Inactive
- **THEN** the bulk screen does not list that account

#### Scenario: Review does not store a request

- **WHEN** the agent opens the bulk screen or changes the month and year
- **THEN** the app does not store a bulk request
- **AND** the app does not store an installment

#### Scenario: An included account cannot be excluded

- **WHEN** the agent reviews an Active account that the bulk request will include
- **THEN** the screen does not offer a way to leave that account out

### Requirement: Due date is the last day of the month

For a bulk request, the app SHALL use the last day of the chosen month and year as the due date for every included account.

#### Scenario: A 31-day month uses the 31st

- **WHEN** the agent reviews a bulk request for January
- **THEN** the due date shown is 31 January of the chosen year

#### Scenario: February uses its last day

- **WHEN** the agent reviews a bulk request for February 2025
- **THEN** the due date shown is 28 February 2025

#### Scenario: A leap-year February uses the 29th

- **WHEN** the agent reviews a bulk request for February 2024
- **THEN** the due date shown is 29 February 2024

### Requirement: Confirm stores one Pending installment per included account

When the agent confirms a bulk request, the app SHALL store one installment for each included account. The installment SHALL use the next number for that account, that account's monthly installment amount, the last day of the chosen month as the due date, and the status Pending. The app SHALL assign the local id. The agent SHALL NOT enter that id.

#### Scenario: Confirm stores the installment

- **WHEN** the agent confirms a bulk request that includes an Active account
- **THEN** the app stores one installment for that account
- **AND** the due date is the last day of the chosen month
- **AND** the stored status is Pending

#### Scenario: Amount and number come from the account

- **WHEN** the included account's monthly installment is 150.50 rupees and its highest stored installment number is 3
- **THEN** the new installment stores 15050 paise
- **AND** the installment number is 4

#### Scenario: The first installment number is one

- **WHEN** the included account has no stored installment
- **THEN** the new installment number is 1

#### Scenario: The agent does not enter a local id

- **WHEN** the agent confirms a bulk request
- **THEN** the screen does not ask for a local installment id
- **AND** each stored installment has a local id assigned by the app

### Requirement: An account already due in that month is skipped

The app SHALL leave out an Active account that already has a stored installment whose due date falls in the chosen month, whatever that installment's status is. The app SHALL still store installments for the other included accounts. The skipped account's existing installments SHALL remain unchanged.

#### Scenario: A pending installment in that month is skipped

- **WHEN** an Active account already has a Pending installment due in the chosen month and another Active account does not
- **THEN** the bulk request does not add an installment for the first account
- **AND** the bulk request stores an installment for the second account
- **AND** the first account's existing installment remains unchanged

#### Scenario: A paid installment in that month is skipped

- **WHEN** an Active account already has an installment stored as Partially Paid or Paid whose due date falls in the chosen month
- **THEN** the bulk request does not add an installment for that account

### Requirement: A month with nothing to add stores no request

When no Active account would receive an installment, the app SHALL NOT store a bulk request and SHALL NOT store an installment. That month SHALL remain available for a later bulk request.

#### Scenario: Every Active account is skipped

- **WHEN** every Active account already has an installment due in the chosen month and the agent confirms
- **THEN** the app does not store a bulk request
- **AND** the app does not store an installment
- **AND** the agent can place a bulk request for that month later

#### Scenario: No Active account exists

- **WHEN** the agent confirms a month that has no Active RD account
- **THEN** the app does not store a bulk request

### Requirement: A month accepts one successful bulk request

A confirmed request that stores at least one installment SHALL be recorded for that month and year. A later bulk request for the same month and year SHALL be refused and SHALL leave stored installments unchanged. An account that was skipped, or an account created after the request, SHALL NOT be added by another bulk request for that month.

#### Scenario: A second request is refused

- **WHEN** a bulk request for a month and year has already stored at least one installment and the agent confirms that month again
- **THEN** the app does not store another bulk request
- **AND** the previously stored installments remain unchanged

#### Scenario: Leaving the screen does not consume the month

- **WHEN** the agent opens a bulk request and leaves without confirming
- **THEN** the app does not record that month
- **AND** the agent can confirm that month later

#### Scenario: A later account is not added by another bulk request

- **WHEN** a bulk request for a month has already stored an installment and an Active account is created afterward
- **THEN** another bulk request for that month does not add an installment for the new account

### Requirement: Bulk initiation does not record a collection

A bulk request SHALL NOT write Partially Paid or Paid. It SHALL NOT store a customer collection, an agent-funded payment, a penalty, or a commission. Saving an RD account SHALL NOT create installment rows. The per-account generate screen SHALL remain available after a bulk request.

#### Scenario: Confirm does not mark an installment paid

- **WHEN** the agent confirms a bulk request
- **THEN** each new installment is Pending
- **AND** the app does not store a customer collection, an agent-funded payment, a penalty, or a commission

#### Scenario: Saving an account does not start a bulk request

- **WHEN** the agent saves an RD account
- **THEN** the app stores that account
- **AND** it does not create installment rows
- **AND** it does not record a bulk request

#### Scenario: The account screen can still generate an installment

- **WHEN** a bulk request for a month has already stored an installment
- **THEN** the agent can still generate an installment from that account's screen
