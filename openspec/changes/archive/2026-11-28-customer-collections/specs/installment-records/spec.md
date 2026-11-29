# Spec Delta

## ADDED Requirements

### Requirement: Installment amount stays fixed after a collection

The app SHALL reject an installment amount correction when the net amount collected for that installment is greater than zero. A correction of the installment number or due date SHALL still be stored and SHALL leave the stored status unchanged.

#### Scenario: Amount correction after a collection is refused

- **WHEN** the agent corrects the amount of an installment that has a net collected amount
- **THEN** the previous installment remains stored
- **AND** the stored status is unchanged
- **AND** the editor stays open

#### Scenario: Due date correction after a collection is stored

- **WHEN** the agent corrects the due date of an installment that has a net collected amount
- **THEN** the stored due date is the new date
- **AND** the stored status is unchanged
