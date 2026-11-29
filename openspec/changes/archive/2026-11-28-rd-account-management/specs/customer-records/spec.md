# Spec Delta

## ADDED Requirements

### Requirement: Profile lists associated RD accounts

The profile SHALL show each RD account associated with the customer. The profile SHALL offer a way to add an RD account for that customer and a way to open a listed account. The profile SHALL NOT edit an account's fields itself.

#### Scenario: No RD account is stored

- **WHEN** the agent opens a profile and no RD account is stored for that customer
- **THEN** the profile shows that no RD account is associated

#### Scenario: Profile lists only that customer's accounts

- **WHEN** the agent opens a profile for a customer who has one or more RD accounts
- **THEN** the profile lists each of those accounts
- **AND** the list does not include an account associated with a different customer

#### Scenario: Profile opens an account

- **WHEN** the agent views a customer's profile
- **THEN** the profile offers a way to add an RD account for that customer
- **AND** the profile offers a way to open a listed account

## REMOVED Requirements

### Requirement: Profile shows associated RD accounts

**Reason**: The profile now lists stored accounts and opens add and detail. The previous rule only reported that none were associated and offered no way forward.
**Migration**: Use "Profile lists associated RD accounts" in this delta.
