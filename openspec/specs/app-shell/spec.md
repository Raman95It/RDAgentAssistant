# app-shell Specification

## Purpose

Presents the foundation of RD Agent Assistant as a Material 3 interface and keeps the installed application identity unchanged.

## Requirements

### Requirement: Greeting screen is replaced

After the app lock is satisfied, the app SHALL show a foundation home and SHALL NOT show the generated "Hello Android!" greeting.

#### Scenario: Unlocked app opens

- **WHEN** the user opens the app and the app lock is already satisfied
- **THEN** the visible screen is the foundation home
- **AND** the screen does not show the text "Hello Android!"

### Requirement: Application identity is preserved

The installed application id SHALL remain `com.rdagent.assistant`.

#### Scenario: Installed identity is checked

- **WHEN** the app is installed on a device
- **THEN** its application id is `com.rdagent.assistant`

### Requirement: Foundation screens use Material 3

Foundation screens SHALL present their controls with Material 3 styling.

#### Scenario: Home uses Material 3

- **WHEN** the foundation home is visible
- **THEN** its visible controls follow Material 3 styling
