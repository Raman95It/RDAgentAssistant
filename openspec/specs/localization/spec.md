# localization Specification

## Purpose

Shows foundation UI text in English, Tamil, or Hindi, and uses English when the device language is none of those.

## Requirements

### Requirement: English foundation text

When the device language is English, the app SHALL show foundation UI text in English.

#### Scenario: Device language is English

- **WHEN** the device language is English and a foundation screen is visible
- **THEN** the foundation UI text on that screen is English

### Requirement: Tamil foundation text

When the device language is Tamil, the app SHALL show foundation UI text in Tamil.

#### Scenario: Device language is Tamil

- **WHEN** the device language is Tamil and a foundation screen is visible
- **THEN** the foundation UI text on that screen is Tamil

### Requirement: Hindi foundation text

When the device language is Hindi, the app SHALL show foundation UI text in Hindi.

#### Scenario: Device language is Hindi

- **WHEN** the device language is Hindi and a foundation screen is visible
- **THEN** the foundation UI text on that screen is Hindi

### Requirement: Other languages use English

When the device language is not English, Tamil, or Hindi, the app SHALL show foundation UI text in English.

#### Scenario: Device language is unsupported

- **WHEN** the device language is not English, Tamil, or Hindi and a foundation screen is visible
- **THEN** the foundation UI text on that screen is English

### Requirement: Foundation text avoids business workflows

Foundation UI text SHALL be allowed to name the customer entry, and SHALL NOT name collection or financial workflows.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry
- **AND** that text does not name collection or financial workflows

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
