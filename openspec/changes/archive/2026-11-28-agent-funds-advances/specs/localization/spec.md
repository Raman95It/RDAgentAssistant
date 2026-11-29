# Spec Delta

## REMOVED Requirements

### Requirement: Foundation text names the home entries

**Reason**: The home screen now names the agent-funds entry.
**Migration**: Use "Foundation text names the agent-funds entry" instead.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry, the RD account entry, the installment entry, and the collections entry
- **AND** that text does not name a penalty, commission, remittance, or agent-funds workflow

## ADDED Requirements

### Requirement: Foundation text names the agent-funds entry

Foundation UI text SHALL be allowed to name the customer entry, the RD account entry, the installment entry, the collections entry, and the agent-funds entry, and SHALL NOT name a penalty, commission, or remittance workflow.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry, the RD account entry, the installment entry, the collections entry, and the agent-funds entry
- **AND** that text does not name a penalty, commission, or remittance workflow

### Requirement: Agent-funds text follows the device language

When the device language is English, Tamil, or Hindi, the app SHALL show agent-funds UI text in that language. When the device language is none of those, the app SHALL show agent-funds UI text in English.

#### Scenario: Device language is English

- **WHEN** the device language is English and an agent-funds screen is visible
- **THEN** the agent-funds UI text on that screen is English

#### Scenario: Device language is Tamil

- **WHEN** the device language is Tamil and an agent-funds screen is visible
- **THEN** the agent-funds UI text on that screen is Tamil

#### Scenario: Device language is Hindi

- **WHEN** the device language is Hindi and an agent-funds screen is visible
- **THEN** the agent-funds UI text on that screen is Hindi

#### Scenario: Device language is unsupported

- **WHEN** the device language is not English, Tamil, or Hindi and an agent-funds screen is visible
- **THEN** the agent-funds UI text on that screen is English

### Requirement: Agent-funds text avoids other financial workflows

Agent-funds UI text SHALL name the funding, the recovery, and the recoverable balance, and SHALL NOT name a penalty, commission, remittance, or a customer-collection workflow.

#### Scenario: Agent-funds strings are read

- **WHEN** a reader reviews the agent-funds UI text in English, Tamil, and Hindi
- **THEN** that text can name the funding, the recovery, and the recoverable balance
- **AND** that text does not name a penalty, commission, remittance, or a customer-collection workflow
