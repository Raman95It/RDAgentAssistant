# customer-collection-balances Specification

## Purpose

Lets an agent see what a customer has paid, what each installment still owes, and how much was collected or reversed on a chosen day.

## Requirements

### Requirement: Outstanding installment balances are shown

The app SHALL show each installment whose outstanding amount is greater than zero, with the customer, the RD account, the installment number, the due date, the installment amount, the amount collected, and the outstanding amount. An installment with no outstanding amount SHALL NOT appear in that list. Opening the list SHALL NOT change a stored row.

#### Scenario: A partly paid installment is shown

- **WHEN** the agent opens the outstanding list and an installment still has an outstanding amount
- **THEN** the list shows that customer, RD account, installment number, due date, installment amount, amount collected, and outstanding amount

#### Scenario: A paid installment is not outstanding

- **WHEN** an installment's outstanding amount is zero
- **THEN** the outstanding list does not show it

#### Scenario: Opening the list does not change rows

- **WHEN** the agent opens the outstanding list
- **THEN** the stored collection and installment rows are unchanged

### Requirement: Customer collection history is shown

The app SHALL show the collections for one customer, including reversed collections, with the date, payment mode, reference, and each allocation. An allocation whose installment is due after the collection date SHALL be shown as an advance. The list SHALL NOT include another customer's collection. The history SHALL NOT edit a row itself.

#### Scenario: History lists only that customer

- **WHEN** the agent opens the collection history of one customer
- **THEN** the list shows that customer's collections
- **AND** the list does not include another customer's collection

#### Scenario: An advance is labeled in the history

- **WHEN** a collection allocated money to an installment due after the collection date
- **THEN** the customer history shows that allocation as an advance

#### Scenario: History includes a reversed collection

- **WHEN** a customer's collection has been reversed
- **THEN** the customer history still shows that collection
- **AND** the history does not change the stored row

#### Scenario: No collection is stored

- **WHEN** the agent opens the collection history of a customer who has no collection
- **THEN** the history has no collection rows

### Requirement: Daily collection summary is shown

The app SHALL show, for a chosen calendar day, the sum of collection amounts dated that day and the sum of amounts reversed that day. A reversal SHALL NOT be included in the collected sum. Opening the summary SHALL NOT change a stored row.

#### Scenario: A collection on the chosen day is counted

- **WHEN** the agent opens the summary for a day on which a collection is dated
- **THEN** that collection's amount is included in the collected sum
- **AND** it is not included in the reversed sum

#### Scenario: A reversal is counted on its own day

- **WHEN** the agent opens the summary for the day on which a collection was reversed
- **THEN** the reversed amount is included in the reversed sum
- **AND** it is not included in that day's collected sum

#### Scenario: A collection on another day is excluded

- **WHEN** a collection is dated on a day other than the chosen day
- **THEN** the summary for the chosen day does not include it

#### Scenario: Opening the summary does not change rows

- **WHEN** the agent opens the daily summary
- **THEN** the stored collection rows are unchanged
