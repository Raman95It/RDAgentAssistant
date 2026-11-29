# customer-collections Specification

## Purpose

Lets an agent record money a customer actually paid and allocate it to that customer's RD installments, including a partial payment or an advance.

## Requirements

### Requirement: Agent can record a collection for one customer

The app SHALL record a collection when the agent chooses one customer, a date, one payment mode, an optional reference, and a positive amount for each of one or more existing installments of that customer. The agent enters each amount in rupees. The app SHALL store it as paise and SHALL assign the local ids. The collection total SHALL be the sum of those amounts.

#### Scenario: Rupee amount is stored as paise

- **WHEN** the agent collects 150.50 rupees for one installment of the chosen customer
- **THEN** the app stores 15050 paise for that allocation
- **AND** the collection has a local id assigned by the app

#### Scenario: One collection covers two installments

- **WHEN** the agent confirms a collection with a positive amount for two installments of the chosen customer
- **THEN** the app stores both allocations under that one collection
- **AND** the collection total is the sum of those amounts

#### Scenario: Installment belongs to another customer

- **WHEN** the agent includes an installment that belongs to a different customer
- **THEN** the app does not store that collection

#### Scenario: Amount is missing or not positive

- **WHEN** the agent collects an amount that is empty, zero, negative, or has more than two decimal places
- **THEN** the app does not store that collection
- **AND** the editor stays open

#### Scenario: Saving an account does not collect

- **WHEN** the agent saves an RD account, generates installments, or places a bulk run
- **THEN** the app does not create a collection row

### Requirement: Partial payment leaves an outstanding balance

The app SHALL reduce an installment's outstanding amount by the net amount collected for it. Outstanding SHALL equal the installment amount minus that net amount, and it SHALL NOT be negative. An allocation above the outstanding amount SHALL store none of that collection.

#### Scenario: A partial payment leaves the remainder

- **WHEN** the agent collects less than an installment's outstanding amount
- **THEN** the app stores that allocation
- **AND** the outstanding amount is the remainder

#### Scenario: An amount above the outstanding balance stores nothing

- **WHEN** the agent collects more than an installment's outstanding amount
- **THEN** the app does not store that collection
- **AND** the editor stays open

#### Scenario: A later collection pays the remainder

- **WHEN** an installment already has a partial collection and the agent collects no more than the remainder
- **THEN** the app stores that allocation

### Requirement: Advance payment is allocated to a future installment

The app SHALL treat an allocation as an advance when that installment's due date is after the collection date. The app SHALL NOT store money that is not allocated to an existing installment. An advance SHALL reduce that installment's outstanding amount.

#### Scenario: A future installment is an advance

- **WHEN** the agent collects for an installment whose due date is after the collection date
- **THEN** the app stores that allocation as an advance
- **AND** the installment's outstanding amount is reduced by that amount

#### Scenario: No installment means no stored credit

- **WHEN** the agent confirms a collection with no installment selected
- **THEN** the app does not store a collection
- **AND** it does not store an unallocated credit

### Requirement: Payment mode and reference are recorded

The app SHALL offer Cash, UPI, and Bank Transfer. The agent SHALL be able to add a payment mode with a unique non-empty name. A collection SHALL use exactly one stored mode. A non-empty reference SHALL be unique among collections. An empty reference SHALL be allowed on more than one collection. The app SHALL NOT delete a payment mode.

#### Scenario: Built-in modes are available

- **WHEN** the agent records a collection
- **THEN** Cash, UPI, and Bank Transfer are available

#### Scenario: Agent adds a payment mode

- **WHEN** the agent adds a payment mode with a new non-empty name and selects it
- **THEN** the app stores that mode
- **AND** the collection uses it

#### Scenario: Duplicate mode name is refused

- **WHEN** the agent adds a payment mode whose name matches an existing mode
- **THEN** the app does not store that mode

#### Scenario: Duplicate reference is refused

- **WHEN** the agent saves a collection whose non-empty reference is already stored
- **THEN** the app does not store that collection
- **AND** the editor stays open

#### Scenario: Empty references can repeat

- **WHEN** the agent saves two collections with an empty reference
- **THEN** the app stores both collections

### Requirement: Status follows the amount received

The app SHALL set an installment's stored status from the net amount collected for it. Zero SHALL remain Pending. An amount below the installment amount SHALL be Partially Paid. An amount equal to the installment amount SHALL be Paid. A due date SHALL NOT set the status.

#### Scenario: A partial payment is partially paid

- **WHEN** the net amount collected is greater than zero and below the installment amount
- **THEN** the stored status is Partially Paid

#### Scenario: A full payment is paid

- **WHEN** the net amount collected equals the installment amount
- **THEN** the stored status is Paid
- **AND** the outstanding amount is zero

#### Scenario: No collection stays pending

- **WHEN** the net amount collected for an installment is zero
- **THEN** the stored status is Pending

#### Scenario: An earlier due date does not mark it paid

- **WHEN** a Pending installment's due date is before today and no collection is allocated to it
- **THEN** the stored status remains Pending

### Requirement: A collection is money received from the customer

The app SHALL record only the amount the agent enters as money received from the customer. It SHALL NOT store an agent-funded payment, a penalty, a commission, or a remittance.

#### Scenario: The entered amount is the collection

- **WHEN** the agent records a collection
- **THEN** the stored collection amount is the amount entered for that customer
- **AND** the app does not store an agent-funded payment, a penalty, a commission, or a remittance

### Requirement: Agent can correct a collection

The unlocked agent SHALL be able to change the date, payment mode, reference, or an allocation amount of a stored collection, using the same checks. The app SHALL NOT move the collection to another customer or an allocation to another installment. Each accepted correction SHALL append an audit row with the previous and new values and the time. A failed check SHALL write neither the change nor an audit row.

#### Scenario: A valid amount correction is stored

- **WHEN** the agent changes a stored allocation to another positive amount within the outstanding remainder and saves
- **THEN** the stored amount is the new amount
- **AND** the installment status matches the new net amount collected
- **AND** the audit history shows the previous amount and the time of the correction

#### Scenario: An invalid correction is not stored

- **WHEN** the agent saves a correction that fails a collection check
- **THEN** the previous collection remains stored
- **AND** no audit row is added
- **AND** the editor stays open

#### Scenario: Audit history is shown

- **WHEN** the agent opens a corrected collection
- **THEN** the screen shows the audit history
- **AND** the stored collection is unchanged

### Requirement: Agent can reverse a collection

The app SHALL reverse one allocation or the whole collection, restore the outstanding amount, and set the installment status from the remaining net amount collected. A reversal SHALL append an audit row and SHALL NOT delete the original row.

#### Scenario: Reversing an allocation restores the balance

- **WHEN** the agent reverses one allocation
- **THEN** that allocation no longer reduces the outstanding amount
- **AND** the installment status matches the remaining net amount collected
- **AND** the original collection row remains stored

#### Scenario: Reversing the whole collection restores each installment

- **WHEN** the agent reverses a collection that allocated amounts to two installments
- **THEN** neither allocation reduces an outstanding amount
- **AND** the audit history records the reversal
