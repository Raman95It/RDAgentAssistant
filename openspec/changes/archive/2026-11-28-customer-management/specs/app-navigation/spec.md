# Spec Delta

## MODIFIED Requirements

### Requirement: Business destinations are absent

The foundation navigation SHALL offer a destination for customers and SHALL NOT offer a destination for RD accounts, collections, or financial records.

#### Scenario: User looks through foundation navigation

- **WHEN** the user views the destinations available after unlock
- **THEN** a customer destination is available
- **AND** none of those destinations is for RD accounts, collections, or financial records

#### Scenario: Home opens the customer destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the customer destination
