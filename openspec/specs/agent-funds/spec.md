# agent-funds Specification

## Purpose

Lets an agent record personal money paid toward a customer's RD installments and the amount the customer later returns.

## Requirements

### Requirement: Agent can record a funding for one customer

The app SHALL record a funding when the agent chooses one customer, a date, and a positive amount for each of one or more existing installments of that customer. The agent enters each amount in rupees. The app SHALL store it as paise and SHALL assign the local ids. The funding total SHALL be the sum of those amounts.

#### Scenario: Rupee amount is stored as paise

- **WHEN** the agent funds 150.50 rupees for one installment of the chosen customer
- **THEN** the app stores 15050 paise for that allocation
- **AND** the funding has a local id assigned by the app

#### Scenario: One funding covers two installments

- **WHEN** the agent confirms a funding with a positive amount for two installments of the chosen customer
- **THEN** the app stores both allocations under that one funding
- **AND** the funding total is the sum of those amounts

#### Scenario: A second funding of the same installment is stored

- **WHEN** the agent records another funding for an installment that already has a funding
- **THEN** the app stores both fundings
- **AND** neither funding is a customer collection

#### Scenario: Installment belongs to another customer

- **WHEN** the agent includes an installment that belongs to a different customer
- **THEN** the app does not store that funding

#### Scenario: Amount is missing or not positive

- **WHEN** the agent funds an amount that is empty, zero, negative, or has more than two decimal places
- **THEN** the app does not store that funding
- **AND** the editor stays open

#### Scenario: No installment stores nothing

- **WHEN** the agent confirms a funding with no installment selected
- **THEN** the app does not store a funding

#### Scenario: Other saves do not fund

- **WHEN** the agent saves an RD account, generates installments, places a bulk run, or records a customer collection
- **THEN** the app does not create a funding row

### Requirement: Recoverable amount is funded minus recovered

The recoverable amount of a funding allocation SHALL equal its funded amount minus the net amount recovered against it. Net recovered SHALL be the sum of recovery amounts that have not been reversed. The recoverable amount SHALL NOT be negative. A recovery above the recoverable amount SHALL store none of that recovery.

#### Scenario: A partial recovery leaves the remainder

- **WHEN** the agent recovers less than a funding allocation's recoverable amount
- **THEN** the app stores that recovery allocation
- **AND** the recoverable amount is the remainder

#### Scenario: An amount above the recoverable balance stores nothing

- **WHEN** the agent recovers more than a funding allocation's recoverable amount
- **THEN** the app does not store that recovery
- **AND** the editor stays open

#### Scenario: A later recovery pays the remainder

- **WHEN** a funding allocation already has a partial recovery and the agent recovers no more than the remainder
- **THEN** the app stores that recovery allocation

#### Scenario: A full recovery leaves nothing recoverable

- **WHEN** the agent recovers the whole recoverable amount of a funding allocation
- **THEN** the recoverable amount is zero

### Requirement: One recovery settles several funding allocations

A recovery SHALL belong to one customer and SHALL apply a positive amount to each of one or more funding allocations of that customer. The recovery total SHALL be the sum of those amounts. The app SHALL NOT store a recovery that has no funding allocation.

#### Scenario: One recovery covers two allocations

- **WHEN** the agent confirms a recovery with a positive amount for two funding allocations of the chosen customer
- **THEN** the app stores both recovery allocations under that one recovery
- **AND** the recovery total is the sum of those amounts

#### Scenario: Funding allocation belongs to another customer

- **WHEN** the agent includes a funding allocation that belongs to a different customer
- **THEN** the app does not store that recovery

#### Scenario: No allocation stores nothing

- **WHEN** the agent confirms a recovery with no funding allocation selected
- **THEN** the app does not store a recovery
- **AND** it does not store an unallocated credit

### Requirement: A funding is not a customer collection

A funding and a recovery SHALL NOT be stored as a customer collection. They SHALL NOT create a collection row or an installment row, and they SHALL NOT change an installment's stored status.

#### Scenario: Funding leaves the installment pending

- **WHEN** the agent funds an installment whose stored status is Pending
- **THEN** the stored status remains Pending
- **AND** the app does not store a customer collection

#### Scenario: Recovery does not mark the installment paid

- **WHEN** the agent recovers money against a funding of a Pending installment
- **THEN** the stored status remains Pending
- **AND** the app does not store a customer collection or an installment payment

### Requirement: Agent can correct a funding or a recovery

The unlocked agent SHALL be able to change the date or an active allocation amount of a stored funding or recovery, using the same checks as recording. A new funding amount SHALL NOT be below the net amount already recovered for that allocation. The app SHALL NOT move the record to another customer, installment, or funding allocation. Each accepted correction SHALL append an audit row with the previous and new values and the time. A failed check SHALL write neither the change nor an audit row.

#### Scenario: A valid funding amount correction is stored

- **WHEN** the agent changes a stored funding allocation to another positive amount that is at least the net amount already recovered and saves
- **THEN** the stored amount is the new amount
- **AND** the recoverable amount matches the new funded amount minus the net recovered amount
- **AND** the audit history shows the previous amount and the time of the correction

#### Scenario: A funding amount below the recovered amount is refused

- **WHEN** the agent changes a funding allocation to an amount below the net amount already recovered
- **THEN** the previous funding remains stored
- **AND** no audit row is added
- **AND** the editor stays open

#### Scenario: An invalid recovery correction is not stored

- **WHEN** the agent saves a recovery correction that exceeds the recoverable amount
- **THEN** the previous recovery remains stored
- **AND** no audit row is added
- **AND** the editor stays open

#### Scenario: Audit history is shown

- **WHEN** the agent opens a corrected funding
- **THEN** the screen shows the audit history
- **AND** the stored funding is unchanged

### Requirement: Agent can reverse a funding or a recovery

The app SHALL reverse one allocation or a whole funding or recovery and leave the original row stored. Reversing a recovery SHALL restore the recoverable amount. Reversing a funding allocation SHALL be refused while a net recovery remains against it. A reversal SHALL append an audit row and SHALL NOT delete the original row.

#### Scenario: Reversing a recovery restores the balance

- **WHEN** the agent reverses one recovery allocation
- **THEN** that allocation no longer reduces the recoverable amount
- **AND** the original recovery row remains stored
- **AND** the audit history records the reversal

#### Scenario: Reversing a whole recovery restores each allocation

- **WHEN** the agent reverses a recovery that settled two funding allocations
- **THEN** neither recovery allocation reduces a recoverable amount
- **AND** the original recovery row remains stored

#### Scenario: Reversing an unrecovered funding removes the balance

- **WHEN** the agent reverses a funding allocation that has no net recovery
- **THEN** that allocation no longer has a recoverable amount
- **AND** the original funding row remains stored

#### Scenario: Reversing a recovered funding is refused

- **WHEN** the agent reverses a funding allocation that still has a net recovery
- **THEN** the previous funding remains stored
- **AND** no audit row is added
