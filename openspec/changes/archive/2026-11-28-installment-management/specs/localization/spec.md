# Spec Delta

## MODIFIED Requirements

### Requirement: Foundation text avoids business workflows

Foundation UI text SHALL be allowed to name the customer entry, the RD account entry, and the installment entry, and SHALL NOT name a collection, penalty, or commission workflow.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry, the RD account entry, and the installment entry
- **AND** that text does not name a collection, penalty, or commission workflow

## ADDED Requirements

### Requirement: Installment text follows the device language

When the device language is English, Tamil, or Hindi, the app SHALL show installment UI text in that language. When the device language is none of those, the app SHALL show installment UI text in English.

#### Scenario: Device language is English

- **WHEN** the device language is English and an installment screen is visible
- **THEN** the installment UI text on that screen is English

#### Scenario: Device language is Tamil

- **WHEN** the device language is Tamil and an installment screen is visible
- **THEN** the installment UI text on that screen is Tamil

#### Scenario: Device language is Hindi

- **WHEN** the device language is Hindi and an installment screen is visible
- **THEN** the installment UI text on that screen is Hindi

#### Scenario: Device language is unsupported

- **WHEN** the device language is not English, Tamil, or Hindi and an installment screen is visible
- **THEN** the installment UI text on that screen is English

### Requirement: Installment text avoids collection workflows

Installment UI text SHALL name the installment number, due date, amount, and status, and SHALL NOT name a collection, penalty, or commission workflow.

#### Scenario: Installment strings are read

- **WHEN** a reader reviews the installment UI text in English, Tamil, and Hindi
- **THEN** that text can name the installment number, due date, amount, and status
- **AND** that text does not name a collection, penalty, or commission workflow
