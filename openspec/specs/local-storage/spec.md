# local-storage Specification

## Purpose

Keeps foundation data on the device so the app can open it without a network, and protects the stored PIN from plain-text disclosure.

## Requirements

### Requirement: Local database opens offline

The app SHALL open its on-device database when the device has no network connection.

#### Scenario: Launch with no network

- **WHEN** the device has no network connection and the user opens the app
- **THEN** the app opens its on-device database successfully

### Requirement: Business records are absent

The on-device database SHALL NOT contain customer, RD account, collection, or financial records.

#### Scenario: Database has no business records

- **WHEN** the on-device database is inspected after this change
- **THEN** it contains no customer, RD account, collection, or financial records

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
