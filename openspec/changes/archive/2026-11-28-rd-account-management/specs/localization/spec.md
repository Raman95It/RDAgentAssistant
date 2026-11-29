# Spec Delta

## MODIFIED Requirements

### Requirement: Foundation text avoids business workflows

Foundation UI text SHALL be allowed to name the customer entry and the RD account entry, and SHALL NOT name a collection, penalty, or commission workflow.

#### Scenario: Foundation strings are read

- **WHEN** a reader reviews the foundation UI text in English, Tamil, and Hindi
- **THEN** that text can name the customer entry and the RD account entry
- **AND** that text does not name a collection, penalty, or commission workflow

### Requirement: Customer text avoids collection and financial workflows

Customer UI text SHALL NOT name a collection, penalty, or commission workflow. Text on the customer profile MAY name the RD accounts associated with that customer.

#### Scenario: Customer strings are read

- **WHEN** a reader reviews the customer UI text in English, Tamil, and Hindi
- **THEN** that text does not name a collection, penalty, or commission workflow
- **AND** the profile may name the RD accounts for that customer

## ADDED Requirements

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
