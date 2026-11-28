# Spec Delta

## MODIFIED Requirements

### Requirement: Business records are absent

The on-device database SHALL store customer records and SHALL NOT contain RD account, collection, or financial records.

#### Scenario: Database has no business records

- **WHEN** the on-device database is inspected after a customer has been saved
- **THEN** it contains that customer record
- **AND** it contains no RD account, collection, or financial records

## ADDED Requirements

### Requirement: Customer photo stays on the device

The app SHALL keep a customer's photo on the device and SHALL NOT upload that photo.

#### Scenario: Photo is saved with the customer

- **WHEN** the agent saves a customer with a photo
- **THEN** the photo remains on the device
- **AND** the app does not send the photo to a remote service
