# agent-fund-balances Specification

## Purpose

Lets an agent see what a customer still owes for money the agent advanced, and the funded and recovered totals for a day and a month.

## Requirements

### Requirement: Outstanding recoverable balances are shown

The app SHALL show each funding allocation whose recoverable amount is greater than zero, with the customer, the RD account, the installment number, the due date, the funded amount, the recovered amount, and the recoverable amount. An allocation with no recoverable amount SHALL NOT appear. Opening the list SHALL NOT change a stored row.

#### Scenario: A partly recovered allocation is shown

- **WHEN** the agent opens the outstanding list and a funding allocation still has a recoverable amount
- **THEN** the list shows that customer, RD account, installment number, due date, funded amount, recovered amount, and recoverable amount

#### Scenario: A fully recovered allocation is not outstanding

- **WHEN** a funding allocation's recoverable amount is zero
- **THEN** the outstanding list does not show it

#### Scenario: Opening the list does not change rows

- **WHEN** the agent opens the outstanding list
- **THEN** the stored funding and recovery rows are unchanged

### Requirement: Customer funding and recovery history is shown

The app SHALL show one customer's fundings and recoveries, including reversed records, with the date and each allocation. The list SHALL NOT include another customer's record. The history SHALL NOT edit a row itself.

#### Scenario: History lists only that customer

- **WHEN** the agent opens the funding history of one customer
- **THEN** the list shows that customer's fundings and recoveries
- **AND** the list does not include another customer's record

#### Scenario: History includes a reversed funding

- **WHEN** a customer's funding has been reversed
- **THEN** the customer history still shows that funding
- **AND** the history does not change the stored row

#### Scenario: No funding is stored

- **WHEN** the agent opens the funding history of a customer who has no funding
- **THEN** the history has no funding or recovery rows

### Requirement: Daily and monthly summaries are shown

The app SHALL show, for a chosen calendar day and for that day's calendar month, the sum of funding amounts dated in that period and the sum of recovery amounts dated in that period. An amount reversed in a period SHALL be excluded from that period's funded or recovered sum and included in that period's reversed sum. Opening a summary SHALL NOT change a stored row.

#### Scenario: A funding on the chosen day is counted

- **WHEN** the agent opens the summary for a day on which a funding is dated
- **THEN** that funding's amount is included in the day's funded sum
- **AND** it is not included in the day's reversed sum

#### Scenario: A recovery on the chosen day is counted

- **WHEN** the agent opens the summary for a day on which a recovery is dated
- **THEN** that recovery's amount is included in the day's recovered sum
- **AND** it is not included in the day's reversed sum

#### Scenario: A reversal is counted on its own day

- **WHEN** the agent opens the summary for the day on which a funding or a recovery was reversed
- **THEN** the reversed amount is included in that day's reversed sum
- **AND** it is not included in that day's funded or recovered sum

#### Scenario: A later reversal leaves the original day counted

- **WHEN** a funding is reversed on a day after the funding date
- **THEN** the funding date's funded sum still includes that funding
- **AND** the reversal date's funded sum does not include it

#### Scenario: A funding in the chosen month is counted

- **WHEN** a funding is dated on a day in the chosen calendar month
- **THEN** the monthly funded sum includes that funding

#### Scenario: A record in another month is excluded

- **WHEN** a funding or a recovery is dated in a month other than the chosen month
- **THEN** the monthly summary does not include it

#### Scenario: Opening the summary does not change rows

- **WHEN** the agent opens the daily and monthly summary
- **THEN** the stored funding and recovery rows are unchanged
