# Spec Delta

## REMOVED Requirements

### Requirement: Current scope is stated honestly

**Reason**: The overview no longer says that collections are absent.
**Migration**: Use "Current scope includes collections" instead.

#### Scenario: Reader checks what exists today

- **WHEN** a reader opens `docs/product-overview.md`
- **THEN** the page states that the app is a native Android project written in Kotlin with Jetpack Compose
- **AND** the page states that customer management is present
- **AND** the page states that RD accounts are present
- **AND** the page states that installments are present
- **AND** the page states that collections are not implemented

## ADDED Requirements

### Requirement: Current scope includes collections

The overview page SHALL describe the app as a native Android application written in Kotlin with Jetpack Compose, and SHALL state that customer management, RD accounts, installments, and collections are present and that agent funds and remittance are not.

#### Scenario: Reader checks what exists today

- **WHEN** a reader opens `docs/product-overview.md`
- **THEN** the page states that the app is a native Android project written in Kotlin with Jetpack Compose
- **AND** the page states that customer management is present
- **AND** the page states that RD accounts are present
- **AND** the page states that installments are present
- **AND** the page states that collections are present
- **AND** the page states that agent funds are not implemented
- **AND** the page states that remittance is not implemented
