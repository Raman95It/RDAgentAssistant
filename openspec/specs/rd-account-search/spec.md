# rd-account-search Specification

## Purpose

Lets an agent find a stored RD account by its account number or the linked customer's name, and narrow that list by status.

## Requirements

### Requirement: Search matches account number or customer name

The app SHALL match a search against the RD account number and the linked customer's name. An empty search SHALL return every stored account. A search SHALL NOT hide an account because its status is Matured, Closed, or Inactive.

#### Scenario: Empty search returns every account

- **WHEN** the agent searches with an empty query
- **THEN** every stored RD account is returned
- **AND** the result includes Active, Matured, Closed, and Inactive accounts

#### Scenario: Search matches an account number

- **WHEN** the agent searches for text contained in an RD account number
- **THEN** the accounts whose account number contains that text are returned

#### Scenario: Search matches a customer name

- **WHEN** the agent searches for text contained in the linked customer's name
- **THEN** the accounts linked to a customer whose name contains that text are returned

#### Scenario: Search matches nobody

- **WHEN** the agent searches for text contained in no account number and no linked customer name
- **THEN** no account is returned

#### Scenario: Closed and inactive accounts remain searchable

- **WHEN** the agent searches for a Closed or Inactive account by its account number
- **THEN** that account is returned
- **AND** its status is unchanged

### Requirement: Agent can filter by status

The app SHALL let the agent filter the account list to one status, and SHALL let the agent show every status. A filter SHALL NOT delete the accounts it hides. Search and filter SHALL both apply when both are set.

#### Scenario: Filter shows one status

- **WHEN** the agent filters the account list to Active
- **THEN** only Active accounts are shown
- **AND** Matured, Closed, and Inactive accounts remain stored

#### Scenario: Filter shows every status

- **WHEN** the agent chooses to show every status
- **THEN** Active, Matured, Closed, and Inactive accounts are shown

#### Scenario: Search and filter apply together

- **WHEN** the agent searches for text and filters to one status
- **THEN** the shown accounts match that text and have that status
