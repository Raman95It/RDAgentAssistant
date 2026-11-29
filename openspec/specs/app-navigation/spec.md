# app-navigation Specification

## Purpose

Gives the foundation a home destination that later modules can extend, without adding business destinations in this change.

## Requirements

### Requirement: Foundation home is the start destination

After the user unlocks the app, the app SHALL show the foundation home as the start destination.

#### Scenario: Unlock opens the home destination

- **WHEN** the user completes a successful unlock
- **THEN** the visible destination is the foundation home

### Requirement: Home offers agent funds

The foundation navigation SHALL offer a destination for customers, a destination for RD accounts, a destination for installments, a destination for collections, and a destination for agent funds, and SHALL NOT offer a destination for remittance.

#### Scenario: User looks through foundation navigation

- **WHEN** the user views the destinations available after unlock
- **THEN** a customer destination is available
- **AND** an RD account destination is available
- **AND** an installment destination is available
- **AND** a collection destination is available
- **AND** an agent-funds destination is available
- **AND** none of those destinations is for remittance

#### Scenario: Home opens the customer destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the customer destination

#### Scenario: Home opens the RD account destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the RD account destination

#### Scenario: Home opens the installment destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the installment destination

#### Scenario: Home opens the collection destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the collection destination

#### Scenario: Home opens the agent-funds destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the agent-funds destination
