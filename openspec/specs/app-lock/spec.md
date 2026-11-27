# app-lock Specification

## Purpose

Requires a device PIN before the foundation home is shown, and allows biometric unlock when the device supports it.

## Requirements

### Requirement: First use creates a PIN

The app SHALL require the user to create a numeric PIN before showing the foundation home for the first time.

#### Scenario: No PIN has been set

- **WHEN** the user opens the app and no PIN has been set
- **THEN** the app asks the user to create a PIN
- **AND** the foundation home is not shown

### Requirement: Later use requires unlock

When a PIN exists, the app SHALL show the foundation home only after a successful PIN entry or a successful biometric check.

#### Scenario: Correct PIN unlocks the app

- **WHEN** a PIN exists and the user enters that PIN
- **THEN** the app shows the foundation home

#### Scenario: Wrong PIN does not unlock the app

- **WHEN** a PIN exists and the user enters a different PIN
- **THEN** the app does not show the foundation home

### Requirement: Biometrics unlock when the device supports them

When a PIN exists and the device supports biometrics, the app SHALL accept a successful biometric check as an unlock.

#### Scenario: Biometric check succeeds

- **WHEN** a PIN exists, the device supports biometrics, and the biometric check succeeds
- **THEN** the app shows the foundation home

#### Scenario: Biometrics are unavailable

- **WHEN** a PIN exists and the device does not support biometrics
- **THEN** the user can unlock the app by entering the PIN

### Requirement: Unlock stays on the device

The app SHALL decide unlock using data on the device and SHALL NOT send the PIN or the biometric result to a server.

#### Scenario: Unlock with no network

- **WHEN** the user unlocks the app while the device has no network connection
- **THEN** the app accepts or rejects the unlock using data stored on the device
