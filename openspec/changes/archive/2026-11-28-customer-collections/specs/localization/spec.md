# Spec Delta

## REMOVED Requirements

### Requirement: Foundation text avoids business workflows

**Reason**: The home screen now names the collections entry.
**Migration**: Use "Foundation text names the home entries" instead.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry, the RD account entry, and the installment entry
- **AND** that text does not name a collection, penalty, or commission workflow

## ADDED Requirements

### Requirement: Foundation text names the home entries

Foundation UI text SHALL be allowed to name the customer entry, the RD account entry, the installment entry, and the collections entry, and SHALL NOT name a penalty, commission, remittance, or agent-funds workflow.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry, the RD account entry, the installment entry, and the collections entry
- **AND** that text does not name a penalty, commission, remittance, or agent-funds workflow

### Requirement: Collection text follows the device language

When the device language is English, Tamil, or Hindi, the app SHALL show collection UI text in that language. When the device language is none of those, the app SHALL show collection UI text in English.

#### Scenario: Device language is English

- **WHEN** the device language is English and a collection screen is visible
- **THEN** the collection UI text on that screen is English

#### Scenario: Device language is Tamil

- **WHEN** the device language is Tamil and a collection screen is visible
- **THEN** the collection UI text on that screen is Tamil

#### Scenario: Device language is Hindi

- **WHEN** the device language is Hindi and a collection screen is visible
- **THEN** the collection UI text on that screen is Hindi

#### Scenario: Device language is unsupported

- **WHEN** the device language is not English, Tamil, or Hindi and a collection screen is visible
- **THEN** the collection UI text on that screen is English

### Requirement: Collection text avoids other financial workflows

Collection UI text SHALL name the collection, the payment mode, the reference, and the outstanding balance, and SHALL NOT name a penalty, commission, remittance, or agent-funds workflow.

#### Scenario: Collection strings are read

- **WHEN** a reader reviews the collection UI text in English, Tamil, and Hindi
- **THEN** that text can name the collection, the payment mode, the reference, and the outstanding balance
- **AND** that text does not name a penalty, commission, remittance, or agent-funds workflow
