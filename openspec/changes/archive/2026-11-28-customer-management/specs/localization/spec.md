# Spec Delta

## MODIFIED Requirements

### Requirement: Foundation text avoids business workflows

Foundation UI text SHALL be allowed to name the customer entry, and SHALL NOT name collection or financial workflows.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry
- **AND** that text does not name collection or financial workflows

## ADDED Requirements

### Requirement: Customer text follows the device language

When the device language is English, Tamil, or Hindi, the app SHALL show customer UI text in that language. When the device language is none of those, the app SHALL show customer UI text in English.

#### Scenario: Device language is English

- **WHEN** the device language is English and a customer screen is visible
- **THEN** the customer UI text on that screen is English

#### Scenario: Device language is Tamil

- **WHEN** the device language is Tamil and a customer screen is visible
- **THEN** the customer UI text on that screen is Tamil

#### Scenario: Device language is Hindi

- **WHEN** the device language is Hindi and a customer screen is visible
- **THEN** the customer UI text on that screen is Hindi

#### Scenario: Device language is unsupported

- **WHEN** the device language is not English, Tamil, or Hindi and a customer screen is visible
- **THEN** the customer UI text on that screen is English

### Requirement: Customer text avoids collection and financial workflows

Customer UI text SHALL NOT name collection or financial workflows.

#### Scenario: Customer strings are read

- **WHEN** a reader reviews the customer UI text in English, Tamil, and Hindi
- **THEN** that text does not name collection or financial workflows
