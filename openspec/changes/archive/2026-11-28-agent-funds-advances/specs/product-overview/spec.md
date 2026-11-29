# Spec Delta

## REMOVED Requirements

### Requirement: Current scope includes collections

**Reason**: The overview no longer says that agent funds are absent.
**Migration**: Use "Current scope includes agent funds" instead.

#### Scenario: Reader checks what exists today

- **WHEN** a reader opens `docs/product-overview.md`
- **THEN** the page states that the app is a native Android project written in Kotlin with Jetpack Compose
- **AND** the page states that customer management is present
- **AND** the page states that RD accounts are present
- **AND** the page states that installments are present
- **AND** the page states that collections are present
- **AND** the page states that agent funds are not implemented
- **AND** the page states that remittance is not implemented

## ADDED Requirements

### Requirement: Current scope includes agent funds

The overview page SHALL describe the app as a native Android application written in Kotlin with Jetpack Compose, and SHALL state that customer management, RD accounts, installments, collections, and agent funds are present and that remittance is not.

#### Scenario: Reader checks what exists today

- **WHEN** a reader opens `docs/product-overview.md`
- **THEN** the page states that the app is a native Android project written in Kotlin with Jetpack Compose
- **AND** the page states that customer management is present
- **AND** the page states that RD accounts are present
- **AND** the page states that installments are present
- **AND** the page states that collections are present
- **AND** the page states that agent funds are present
- **AND** the page states that remittance is not implemented
