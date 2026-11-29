# installment-records Specification

## Purpose

Lets an agent generate the installments for an existing RD account and correct one without recording a customer payment.

## Requirements

### Requirement: Agent can generate installments

The app SHALL create installment rows for an existing RD account when the agent supplies a first installment number, a positive count, a first due date, a positive interval in whole months, and a positive amount. Saving the RD account SHALL NOT create those rows. The app SHALL NOT calculate the count, the first due date, or the amount from an external rate or maturity table.

#### Scenario: Generation is stored offline

- **WHEN** the device has no network connection and the agent generates installments for an existing RD account with a number, a count, a due date, an interval, and an amount
- **THEN** the app stores those installments on the device
- **AND** each installment is associated with that account

#### Scenario: Saving an account does not generate installments

- **WHEN** the agent saves an RD account
- **THEN** the app stores that account
- **AND** it does not create installment rows

#### Scenario: A missing day uses the last valid day

- **WHEN** the agent generates installments whose first due date is 31 January and whose interval is one month
- **THEN** the next due date is the last day of February
- **AND** the app does not replace the dates with an external due-date table

### Requirement: Installment stores number, due date, and amount

The app SHALL store the installment number, the due date as a calendar date, and the amount as a positive whole number of paise. The agent enters the amount in rupees. The app SHALL reject an empty amount, zero, a negative amount, or an amount with more than two decimal places, and SHALL store none of that generation.

#### Scenario: Rupee amount is stored as paise

- **WHEN** the agent generates an installment amount of 150.50 rupees
- **THEN** the app stores 15050 paise
- **AND** the installment details show 150.50 rupees

#### Scenario: Amount is missing or not positive

- **WHEN** the agent generates an amount that is empty, zero, negative, or has more than two decimal places
- **THEN** the app does not store that generation
- **AND** the editor stays open

#### Scenario: Count, interval, or first number is not positive

- **WHEN** the agent generates a count, an interval, or a first installment number that is not a positive whole number
- **THEN** the app does not store that generation
- **AND** the editor stays open

### Requirement: Each installment belongs to one account

The app SHALL assign the local id of a new installment. The agent SHALL NOT enter that id. Each installment SHALL reference exactly one existing RD account and SHALL keep that account when it is corrected. The customer shown for the installment SHALL be the customer linked to that account.

#### Scenario: New installment has no local id to enter

- **WHEN** the agent generates installments
- **THEN** the generate screen does not ask for a local installment id
- **AND** each stored installment has a local id assigned by the app

#### Scenario: Account is missing

- **WHEN** the agent generates installments for an account that is not stored
- **THEN** the app does not store those installments

#### Scenario: Correction keeps the account

- **WHEN** the agent corrects a stored installment
- **THEN** the installment stays associated with its original account
- **AND** the customer shown is still that account's customer

### Requirement: Installment number is unique for the account

The app SHALL reject a generation when any installment number in the requested series is already stored for that account, and SHALL store none of that generation. An installment SHALL be allowed to keep its own number when it is corrected. A generation whose numbers are not already stored SHALL add those installments and SHALL leave the existing rows unchanged.

#### Scenario: Duplicate number stores nothing

- **WHEN** the agent generates a series that includes an installment number already stored for that account
- **THEN** the app does not store that generation
- **AND** the previously stored installments remain unchanged

#### Scenario: Correction keeps the same number

- **WHEN** the agent corrects an installment and saves it with that installment's existing number
- **THEN** the app stores the correction

#### Scenario: A later series adds new numbers

- **WHEN** an account already has installments and the agent generates a series whose numbers are not stored for that account
- **THEN** the app stores the new installments
- **AND** the previously stored installments remain unchanged

### Requirement: Status is not set by the due date

The app SHALL store a new installment as Pending. The stored status SHALL be exactly one of Pending, Partially Paid, or Paid. Generation and correction SHALL NOT write Partially Paid or Paid. A due date before today SHALL NOT change the stored status.

#### Scenario: Generated installment is pending

- **WHEN** the agent generates an installment and does not choose another status
- **THEN** the stored installment is Pending

#### Scenario: An earlier due date stays pending

- **WHEN** a Pending installment's due date is before today
- **THEN** the stored status remains Pending

#### Scenario: Generation and correction do not mark it paid

- **WHEN** the agent generates or corrects an installment
- **THEN** the stored status is not Partially Paid or Paid

### Requirement: Agent can correct an installment

The unlocked agent SHALL be able to change the installment number, due date, and amount of a stored installment, using the same amount and duplicate-number checks as generation. The app SHALL keep the previous number, due date, amount, and the time of the correction in an audit history. A failed check SHALL leave the editor open and SHALL NOT write the installment or an audit row. The correction SHALL NOT change the stored status.

#### Scenario: Valid correction is stored

- **WHEN** the agent changes the amount of a stored installment to another positive rupee amount and saves
- **THEN** the stored amount is the new amount
- **AND** the audit history shows the previous amount and the time of the correction
- **AND** the stored status is unchanged

#### Scenario: Invalid correction is not stored

- **WHEN** the agent saves a correction that fails a generation check
- **THEN** the previous installment remains stored
- **AND** no audit row is added
- **AND** the editor stays open

#### Scenario: Audit history is shown

- **WHEN** the agent opens a corrected installment
- **THEN** the screen shows the audit history
- **AND** the stored installment is unchanged

### Requirement: No customer collection is stored

The app SHALL NOT store a customer collection, an agent-funded payment, a penalty, or a commission when an installment is generated or corrected.

#### Scenario: Generation does not store a collection

- **WHEN** the agent generates or corrects an installment
- **THEN** the app stores that installment change
- **AND** it does not store a customer collection, an agent-funded payment, a penalty, or a commission

### Requirement: Installment amount stays fixed after a collection

The app SHALL reject an installment amount correction when the net amount collected for that installment is greater than zero. A correction of the installment number or due date SHALL still be stored and SHALL leave the stored status unchanged.

#### Scenario: Amount correction after a collection is refused

- **WHEN** the agent corrects the amount of an installment that has a net collected amount
- **THEN** the previous installment remains stored
- **AND** the stored status is unchanged
- **AND** the editor stays open

#### Scenario: Due date correction after a collection is stored

- **WHEN** the agent corrects the due date of an installment that has a net collected amount
- **THEN** the stored due date is the new date
- **AND** the stored status is unchanged
