# customer-search Specification

## Purpose

Lets an RD agent find a stored customer by name, mobile number, or customer ID, including a customer who is inactive.

## Requirements

### Requirement: Search matches name, mobile number, or customer ID

The app SHALL show stored customers whose name, mobile number, or customer ID matches the text the agent enters.

#### Scenario: Search matches a name

- **WHEN** the agent searches for text that appears in a stored customer's name
- **THEN** that customer appears in the results

#### Scenario: Search matches a mobile number

- **WHEN** the agent searches for a stored customer's mobile number
- **THEN** that customer appears in the results

#### Scenario: Search matches a customer ID

- **WHEN** the agent searches for a stored customer's ID
- **THEN** that customer appears in the results

#### Scenario: Search matches nobody

- **WHEN** the agent searches for text that matches no stored name, mobile number, or customer ID
- **THEN** the app shows no customers

### Requirement: Search includes inactive customers

The app SHALL include an inactive customer in the results when the entered text matches that customer.

#### Scenario: Inactive customer matches the search

- **WHEN** a customer is inactive and the agent searches for that customer's name
- **THEN** that inactive customer appears in the results
