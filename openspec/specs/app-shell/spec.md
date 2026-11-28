# app-shell Specification

## Purpose

Presents the foundation of RD Agent Assistant as a Material 3 interface and keeps the installed application identity unchanged.

## Requirements

### Requirement: Greeting screen is replaced

After the app lock is satisfied, the app SHALL show a foundation home and SHALL NOT show the generated "Hello Android!" greeting.

#### Scenario: Unlocked app opens

- **WHEN** the user opens the app and the app lock is already satisfied
- **THEN** the visible screen is the foundation home
- **AND** the screen does not show the text "Hello Android!"

### Requirement: Application identity is preserved

The installed application id SHALL remain `com.rdagent.assistant`.

#### Scenario: Installed identity is checked

- **WHEN** the app is installed on a device
- **THEN** its application id is `com.rdagent.assistant`

### Requirement: Foundation screens use Material 3

Foundation screens SHALL present their controls with Material 3 styling, SHALL follow the device light or dark theme, and SHALL use the device colors when the device provides them.

#### Scenario: Home uses Material 3

- **WHEN** the foundation home is visible
- **THEN** its visible controls follow Material 3 styling
- **AND** the screen follows the device light or dark theme

#### Scenario: Device does not provide colors

- **WHEN** a foundation screen is visible and the device does not provide dynamic colors
- **THEN** the screen still uses the foundation Material 3 scheme

### Requirement: Screens share system chrome

A screen SHALL show a top app bar with its title. A screen that still has a parent screen SHALL offer the system back control. The lock screen SHALL NOT offer back. After unlock, the foundation home is the root and SHALL NOT offer back. A visible action SHALL be at least 48dp in height and width.

#### Scenario: A child screen is open

- **WHEN** the user is on a screen that was opened from another screen and that parent is still available
- **THEN** the screen shows a top app bar with its title
- **AND** the app bar offers the system back control

#### Scenario: The foundation home is open

- **WHEN** the foundation home is visible after unlock
- **THEN** the screen shows its title in the app bar
- **AND** the screen does not offer a back control

#### Scenario: The lock screen is open

- **WHEN** the lock screen is visible
- **THEN** the screen shows its title in the foundation type and colors
- **AND** the screen does not offer a back control

### Requirement: Each screen has one primary action

When a screen offers more than one action, the app SHALL present exactly one of them as the primary action and SHALL present the others as secondary.

#### Scenario: A screen has two actions

- **WHEN** a screen offers two actions
- **THEN** one action is presented as the primary action
- **AND** the other action is visually secondary

### Requirement: Home entries are list rows

When the foundation home offers a way to open another screen, that way SHALL be a list row with a title. The database status SHALL stay secondary to those rows.

#### Scenario: Home offers another screen

- **WHEN** the foundation home is visible and it can open another screen
- **THEN** that opening is a list row
- **AND** it is not a lone button centered on the screen
- **AND** the database status is not the main content of the screen

### Requirement: A list of people follows the contact list

When the app shows a list of people, each person SHALL be a row with a visual mark, the person's name, and a second line of identifying text. The list SHALL include one search field and one add action. A person row SHALL NOT be a full-width button whose only content is a line of text.

#### Scenario: The customer list is visible

- **WHEN** the customer list is visible
- **THEN** each customer is a row with an initial or photo, the name, and the mobile number
- **AND** the screen has one search field and one add action
- **AND** a customer row is not a full-width button

### Requirement: A person opens as a contact

When the user opens one person from a list of people, the screen SHALL show that person's visual mark and name first, then each remaining detail as its own row. Edit SHALL be the primary action when editing is offered.

#### Scenario: A customer profile is visible

- **WHEN** the user opens a customer profile
- **THEN** the profile shows the customer's photo or initial and name first
- **AND** the mobile number, alias, address, customer ID, and active state are separate rows
- **AND** edit is the primary action

### Requirement: A person form keeps save in the app bar

When the user is creating or editing a person, the screen SHALL show the fields as a form and SHALL put the save action in the app bar.

#### Scenario: The customer editor is visible

- **WHEN** the user is creating or editing a customer
- **THEN** the save action is in the app bar
- **AND** the name, mobile number, and optional fields are shown as form fields under that bar
