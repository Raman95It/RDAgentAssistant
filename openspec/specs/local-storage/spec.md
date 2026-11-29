# local-storage Specification

## Purpose

Keeps foundation data on the device so the app can open it without a network, and protects the stored PIN from plain-text disclosure.

## Requirements

### Requirement: Local database opens offline

The app SHALL open its on-device database when the device has no network connection.

#### Scenario: Launch with no network

- **WHEN** the device has no network connection and the user opens the app
- **THEN** the app opens its on-device database successfully

### Requirement: On-device records include agent funds

The on-device database SHALL store customer records, RD account records, installment records, collection records, and agent-funded records, and SHALL NOT contain a remittance record.

#### Scenario: Database stores a funding

- **WHEN** the on-device database is inspected after a customer, an RD account, an installment, a collection, and a funding have been saved
- **THEN** it contains that customer record, that RD account record, that installment record, that collection record, and that funding record
- **AND** it contains no remittance record

### Requirement: PIN is not stored as plain text

The app SHALL NOT store the user's PIN as readable plain text on the device.

#### Scenario: Stored PIN is unreadable

- **WHEN** the user has set a PIN
- **THEN** the value stored for that PIN is not the PIN as readable text

### Requirement: Local data is not uploaded

During foundation use, the app SHALL NOT upload its on-device database to Google Drive or any other remote service.

#### Scenario: Use does not upload the database

- **WHEN** the user uses the foundation app
- **THEN** the app does not upload the on-device database

### Requirement: Customer photo stays on the device

The app SHALL keep a customer's photo on the device and SHALL NOT upload that photo.

#### Scenario: Photo is saved with the customer

- **WHEN** the agent saves a customer with a photo
- **THEN** the photo remains on the device
- **AND** the app does not send the photo to a remote service
