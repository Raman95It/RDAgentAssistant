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

The foundation navigation SHALL NOT offer a destination for customers, RD accounts, collections, or financial records.

#### Scenario: User looks through foundation navigation

- **WHEN** the user views the destinations available in this change
- **THEN** none of those destinations is for customers, RD accounts, collections, or financial records
