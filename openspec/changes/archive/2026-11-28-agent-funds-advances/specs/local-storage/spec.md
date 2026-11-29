# Spec Delta

## REMOVED Requirements

### Requirement: On-device records include collections

**Reason**: The database now stores an agent-funded record as well as a collection.
**Migration**: Use "On-device records include agent funds" instead.

#### Scenario: Database stores a collection

- **WHEN** the on-device database is inspected after a customer, an RD account, an installment, and a collection have been saved
- **THEN** it contains that customer record, that RD account record, that installment record, and that collection record
- **AND** it contains no agent-funded payment record
- **AND** it contains no remittance record

## ADDED Requirements

### Requirement: On-device records include agent funds

The on-device database SHALL store customer records, RD account records, installment records, collection records, and agent-funded records, and SHALL NOT contain a remittance record.

#### Scenario: Database stores a funding

- **WHEN** the on-device database is inspected after a customer, an RD account, an installment, a collection, and a funding have been saved
- **THEN** it contains that customer record, that RD account record, that installment record, that collection record, and that funding record
- **AND** it contains no remittance record
