# product-overview Specification

## Purpose

Gives a reader one page that states who RD Agent Assistant is for and what the app contains today.

## Requirements

### Requirement: Product identity is stated

The overview page SHALL name the product RD Agent Assistant and SHALL state that it is for Indian Post MPKBY RD agents.

#### Scenario: Reader looks up the audience

- **WHEN** a reader opens `docs/product-overview.md`
- **THEN** the page names the product RD Agent Assistant
- **AND** the page states that it is for Indian Post MPKBY RD agents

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
