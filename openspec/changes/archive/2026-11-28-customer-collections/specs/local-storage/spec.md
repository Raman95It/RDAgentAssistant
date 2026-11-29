# Spec Delta

## REMOVED Requirements

### Requirement: Business records are absent

**Reason**: The database now stores a collection when a customer pays.
**Migration**: Use "On-device records include collections" instead.

#### Scenario: Database has no business records

- **WHEN** the on-device database is inspected after a customer, an RD account, and an installment have been saved
- **THEN** it contains that customer record, that RD account record, and that installment record
- **AND** it contains no collection record

## ADDED Requirements

### Requirement: On-device records include collections

The on-device database SHALL store customer records, RD account records, installment records, and collection records, and SHALL NOT contain an agent-funded payment record or a remittance record.

#### Scenario: Database stores a collection

- **WHEN** the on-device database is inspected after a customer, an RD account, an installment, and a collection have been saved
- **THEN** it contains that customer record, that RD account record, that installment record, and that collection record
- **AND** it contains no agent-funded payment record
- **AND** it contains no remittance record
