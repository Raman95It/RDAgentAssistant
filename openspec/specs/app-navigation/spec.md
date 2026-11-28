# app-navigation Specification

## Purpose

Gives the foundation a home destination that later modules can extend, without adding business destinations in this change.

## Requirements

### Requirement: Foundation home is the start destination

After the user unlocks the app, the app SHALL show the foundation home as the start destination.

#### Scenario: Unlock opens the home destination

- **WHEN** the user completes a successful unlock
- **THEN** the visible destination is the foundation home

### Requirement: Business destinations are absent

The foundation navigation SHALL offer a destination for customers and SHALL NOT offer a destination for RD accounts, collections, or financial records.

#### Scenario: User looks through foundation navigation

- **WHEN** the user views the destinations available after unlock
- **THEN** a customer destination is available
- **AND** none of those destinations is for RD accounts, collections, or financial records

#### Scenario: Home opens the customer destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the customer destination
