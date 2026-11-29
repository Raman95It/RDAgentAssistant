# customer-records Specification

## Purpose

Lets an RD agent keep a local record of each customer, including who they are and whether they are active.

## Requirements

### Requirement: Agent can create a customer

The app SHALL store a new customer on the device when the agent supplies a name and a mobile number, including when the device has no network connection.

#### Scenario: Valid customer is saved offline

- **WHEN** the device has no network connection and the agent saves a new customer with a name and a mobile number
- **THEN** the app stores that customer on the device
- **AND** the customer appears in the customer list

### Requirement: App assigns the customer ID

The app SHALL assign a unique customer ID when a customer is created, and the agent SHALL NOT enter that ID.

#### Scenario: New customer receives an ID

- **WHEN** the agent creates a customer
- **THEN** the stored customer has a customer ID assigned by the app
- **AND** that ID is not a value the agent typed

#### Scenario: Each customer ID is unique

- **WHEN** the agent creates another customer
- **THEN** the new customer ID is different from every customer ID already stored

### Requirement: Name and mobile number are required

The app SHALL reject a save when the name is missing or the mobile number is missing.

#### Scenario: Name is missing

- **WHEN** the agent saves a customer without a name
- **THEN** the app does not store that save

#### Scenario: Mobile number is missing

- **WHEN** the agent saves a customer without a mobile number
- **THEN** the app does not store that save

### Requirement: Alias, address, and photo are optional

The app SHALL store a customer when the alias, address, and photo are empty, and SHALL keep an alias, an address, and a photo when the agent supplies them.

#### Scenario: Optional fields are left empty

- **WHEN** the agent saves a customer with a name and a mobile number and leaves the alias, address, and photo empty
- **THEN** the app stores the customer

#### Scenario: Optional fields are supplied

- **WHEN** the agent saves a customer with an alias, an address, and a photo
- **THEN** the profile shows that alias, that address, and that photo

### Requirement: Repeated mobile number is rejected

The app SHALL reject a save when the mobile number already belongs to another customer.

#### Scenario: Mobile number belongs to someone else

- **WHEN** the agent saves a customer whose mobile number already belongs to a different customer
- **THEN** the app does not store that save
- **AND** the existing customer keeps that mobile number

#### Scenario: Customer keeps their own mobile number

- **WHEN** the agent edits a customer and keeps that customer's own mobile number
- **THEN** the app stores the edit

### Requirement: Edit keeps the assigned customer ID

The app SHALL update the stored name, alias, mobile number, address, and photo when the agent edits a customer, and SHALL keep the customer ID assigned at creation.

#### Scenario: Name is changed

- **WHEN** the agent changes the name of an existing customer and saves
- **THEN** the profile shows the new name
- **AND** the customer ID is unchanged

### Requirement: Profile is read-only until edit

The app SHALL show a read-only profile for a customer, and SHALL NOT save changes from that profile until the agent edits the customer.

#### Scenario: Agent opens a profile

- **WHEN** the agent opens a customer's profile
- **THEN** the profile shows that customer's stored ID, name, alias, mobile number, address, photo, and active state
- **AND** opening the profile does not change the stored customer

### Requirement: Activation keeps the record

The app SHALL let the agent deactivate a customer and activate that customer again, and SHALL keep the record in both cases.

#### Scenario: Customer is deactivated

- **WHEN** the agent deactivates a customer
- **THEN** the customer remains stored
- **AND** the customer is shown as inactive

#### Scenario: Customer is activated again

- **WHEN** the agent activates an inactive customer
- **THEN** the customer is shown as active
- **AND** the customer ID is unchanged

### Requirement: Profile lists associated RD accounts

The profile SHALL show each RD account associated with the customer. The profile SHALL offer a way to add an RD account for that customer and a way to open a listed account. The profile SHALL NOT edit an account's fields itself.

#### Scenario: No RD account is stored

- **WHEN** the agent opens a profile and no RD account is stored for that customer
- **THEN** the profile shows that no RD account is associated

#### Scenario: Profile lists only that customer's accounts

- **WHEN** the agent opens a profile for a customer who has one or more RD accounts
- **THEN** the profile lists each of those accounts
- **AND** the list does not include an account associated with a different customer

#### Scenario: Profile opens an account

- **WHEN** the agent views a customer's profile
- **THEN** the profile offers a way to add an RD account for that customer
- **AND** the profile offers a way to open a listed account
