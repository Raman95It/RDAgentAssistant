# installment-lists Specification

## Purpose

Lets an agent see which installments are upcoming, which are overdue, and which installments belong to one RD account.

## Requirements

### Requirement: Upcoming installments are shown

The app SHALL show each Pending installment whose due date is today or later. The list SHALL NOT include a Pending installment whose due date is before today, and SHALL NOT include an installment stored as Partially Paid or Paid. Opening the list SHALL NOT change a stored installment.

#### Scenario: A current pending installment is upcoming

- **WHEN** the agent opens the upcoming list and a Pending installment is due today or later
- **THEN** that installment is shown

#### Scenario: A paid installment is not upcoming

- **WHEN** an installment is stored as Partially Paid or Paid
- **THEN** the upcoming list does not show it

#### Scenario: Opening the list does not change rows

- **WHEN** the agent opens the upcoming list
- **THEN** the stored installments are unchanged

### Requirement: Overdue installments are shown

The app SHALL show a Pending installment as overdue when its due date is before today. The app SHALL NOT show that installment as Partially Paid or Paid. Opening the overdue list SHALL NOT change the stored status.

#### Scenario: An earlier pending installment is overdue

- **WHEN** the agent opens the overdue list and a Pending installment is due before today
- **THEN** that installment is shown as overdue
- **AND** its stored status remains Pending

#### Scenario: An installment due today is not overdue

- **WHEN** a Pending installment is due today
- **THEN** the overdue list does not show it

#### Scenario: Overdue display does not mark it paid

- **WHEN** the agent opens the overdue list
- **THEN** no installment changes to Partially Paid or Paid

### Requirement: Account history lists that account's installments

The app SHALL show every installment stored for one RD account, in installment-number order, including Pending, Partially Paid, and Paid. The list SHALL NOT include an installment of a different account. The account screen SHALL offer a way to open that history and a way to generate installments for that account. The history SHALL NOT edit an installment's fields itself.

#### Scenario: History lists only that account

- **WHEN** the agent opens the installment history of an RD account
- **THEN** the list shows each installment stored for that account
- **AND** the list does not include an installment of a different account

#### Scenario: No installment is stored

- **WHEN** the agent opens an RD account that has no installments
- **THEN** the account offers a way to generate installments
- **AND** the history has no installment rows

#### Scenario: History includes every stored status

- **WHEN** the account has installments stored as Pending, Partially Paid, and Paid
- **THEN** the history shows each of those installments
