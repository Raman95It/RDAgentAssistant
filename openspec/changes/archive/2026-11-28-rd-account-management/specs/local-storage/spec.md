# Spec Delta

## MODIFIED Requirements

### Requirement: Business records are absent

The on-device database SHALL store customer records and RD account records, and SHALL NOT contain a collection record or an installment schedule.

#### Scenario: Database has no business records

- **WHEN** the on-device database is inspected after a customer and an RD account have been saved
- **THEN** it contains that customer record and that RD account record
- **AND** it contains no collection record and no installment schedule
