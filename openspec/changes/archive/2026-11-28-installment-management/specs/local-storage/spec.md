# Spec Delta

## MODIFIED Requirements

### Requirement: Business records are absent

The on-device database SHALL store customer records, RD account records, and installment records, and SHALL NOT contain a collection record.

#### Scenario: Database has no business records

- **WHEN** the on-device database is inspected after a customer, an RD account, and an installment have been saved
- **THEN** it contains that customer record, that RD account record, and that installment record
- **AND** it contains no collection record
