# Spec Delta

## REMOVED Requirements

### Requirement: Business destinations are absent

**Reason**: Collections now have a destination after unlock.
**Migration**: Use "Home offers collections" instead.

#### Scenario: User looks through foundation navigation

- **WHEN** the user views the destinations available after unlock
- **THEN** a customer destination is available
- **AND** an RD account destination is available
- **AND** an installment destination is available
- **AND** none of those destinations is for collections

## ADDED Requirements

### Requirement: Home offers collections

The foundation navigation SHALL offer a destination for customers, a destination for RD accounts, a destination for installments, and a destination for collections, and SHALL NOT offer a destination for agent funds or remittance.

#### Scenario: User looks through foundation navigation

- **WHEN** the user views the destinations available after unlock
- **THEN** a customer destination is available
- **AND** an RD account destination is available
- **AND** an installment destination is available
- **AND** a collection destination is available
- **AND** none of those destinations is for agent funds or remittance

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
