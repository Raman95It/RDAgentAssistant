# Spec Delta

## MODIFIED Requirements

### Requirement: Business destinations are absent

The foundation navigation SHALL offer a destination for customers, a destination for RD accounts, and a destination for installments, and SHALL NOT offer a destination for collections.

#### Scenario: User looks through foundation navigation

- **WHEN** the user views the destinations available after unlock
- **THEN** a customer destination is available
- **AND** an RD account destination is available
- **AND** an installment destination is available
- **AND** none of those destinations is for collections

#### Scenario: Home opens the customer destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the customer destination

#### Scenario: Home opens the RD account destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the RD account destination

#### Scenario: Home opens the installment destination

- **WHEN** the user is on the foundation home after unlock
- **THEN** the home screen offers a way to open the installment destination
