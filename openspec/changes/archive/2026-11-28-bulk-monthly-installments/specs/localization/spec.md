# Spec Delta

## ADDED Requirements

### Requirement: Bulk installment text follows the device language

When the device language is English, Tamil, or Hindi, the app SHALL show bulk installment UI text in that language. When the device language is none of those, the app SHALL show bulk installment UI text in English.

#### Scenario: Device language is English

- **WHEN** the device language is English and the bulk installment screen is visible
- **THEN** the bulk installment UI text on that screen is English

#### Scenario: Device language is Tamil

- **WHEN** the device language is Tamil and the bulk installment screen is visible
- **THEN** the bulk installment UI text on that screen is Tamil

#### Scenario: Device language is Hindi

- **WHEN** the device language is Hindi and the bulk installment screen is visible
- **THEN** the bulk installment UI text on that screen is Hindi

#### Scenario: Device language is unsupported

- **WHEN** the device language is not English, Tamil, or Hindi and the bulk installment screen is visible
- **THEN** the bulk installment UI text on that screen is English

### Requirement: Bulk installment text avoids collection workflows

Bulk installment UI text SHALL name the month and year, and SHALL NOT name a collection, penalty, or commission workflow.

#### Scenario: Bulk installment strings are read

- **WHEN** a reader reviews the bulk installment UI text in English, Tamil, and Hindi
- **THEN** that text can name the month and year
- **AND** that text does not name a collection, penalty, or commission workflow
