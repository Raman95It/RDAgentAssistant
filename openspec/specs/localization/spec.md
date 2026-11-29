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

Customer UI text SHALL NOT name a collection, penalty, or commission workflow. Text on the customer profile MAY name the RD accounts associated with that customer.

#### Scenario: Customer strings are read

- **WHEN** a reader reviews the customer UI text in English, Tamil, and Hindi
- **THEN** that text does not name a collection, penalty, or commission workflow
- **AND** the profile may name the RD accounts for that customer

### Requirement: RD account text follows the device language

When the device language is English, Tamil, or Hindi, the app SHALL show RD account UI text in that language. When the device language is none of those, the app SHALL show RD account UI text in English.

#### Scenario: Device language is English

- **WHEN** the device language is English and an RD account screen is visible
- **THEN** the RD account UI text on that screen is English

#### Scenario: Device language is Tamil

- **WHEN** the device language is Tamil and an RD account screen is visible
- **THEN** the RD account UI text on that screen is Tamil

#### Scenario: Device language is Hindi

- **WHEN** the device language is Hindi and an RD account screen is visible
- **THEN** the RD account UI text on that screen is Hindi

#### Scenario: Device language is unsupported

- **WHEN** the device language is not English, Tamil, or Hindi and an RD account screen is visible
- **THEN** the RD account UI text on that screen is English

### Requirement: RD account text avoids collection workflows

RD account UI text SHALL name the account and its fields, and SHALL NOT name a collection, penalty, or commission workflow.

#### Scenario: RD account strings are read

- **WHEN** a reader reviews the RD account UI text in English, Tamil, and Hindi
- **THEN** that text can name the account number, monthly installment, dates, interest rate, and status
- **AND** that text does not name a collection, penalty, or commission workflow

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
