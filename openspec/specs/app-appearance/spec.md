# app-appearance Specification

## Purpose

Gives every screen one Material 3 appearance, with clear surfaces, type, spacing, and states in light and dark.

## Requirements

### Requirement: Colors come from the Material 3 scheme

Screen colors SHALL come from the Material 3 color scheme. A screen, a card, or text SHALL NOT use a fixed white, black, or gray. Light and dark SHALL follow the system theme. When the device provides dynamic colors, the app SHALL use them. Otherwise it SHALL use its Material 3 light or dark scheme.

#### Scenario: The system theme is light

- **WHEN** the system theme is light and a screen is visible
- **THEN** the screen uses the light color scheme
- **AND** its background is not a fixed white

#### Scenario: The system theme is dark

- **WHEN** the system theme is dark and a screen is visible
- **THEN** the screen uses the dark color scheme
- **AND** its background is not a fixed black

#### Scenario: The device provides dynamic colors

- **WHEN** a screen is visible on a device that provides dynamic colors
- **THEN** the screen colors come from those dynamic colors

#### Scenario: The device does not provide dynamic colors

- **WHEN** a screen is visible on a device that does not provide dynamic colors
- **THEN** the screen still uses the Material 3 light or dark scheme

### Requirement: Surfaces separate the page and the cards

The page, a card, and a nested group SHALL use different steps from surface, surface container low, surface container, and surface container high. A drop shadow or a harsh divider SHALL NOT be the way those regions are separated.

#### Scenario: A card is shown on a page

- **WHEN** a card is visible on a screen
- **THEN** the card surface is a different surface step from the page surface
- **AND** the card is not separated from the page by a drop shadow

#### Scenario: A group sits inside a card

- **WHEN** a screen groups related content inside a larger region
- **THEN** that group uses a higher surface step than the region around it

### Requirement: Spacing follows a 4dp grid

Screen content SHALL be inset by 16dp or 20dp. Cards SHALL be separated by 12dp or 16dp. Related elements SHALL be separated by 8dp. Every spacing value SHALL be a multiple of 4dp.

#### Scenario: A screen shows its content

- **WHEN** a screen is visible
- **THEN** the content is inset from the screen edge by 16dp or 20dp

#### Scenario: Two cards are visible

- **WHEN** two cards are visible on the same screen
- **THEN** the space between them is 12dp or 16dp

#### Scenario: Related elements sit together

- **WHEN** a card shows a title and the line that belongs with it
- **THEN** the space between those elements is 8dp

### Requirement: Corners are rounded

A card SHALL use a 16dp or 20dp corner radius. A button and a text field SHALL use a 12dp corner radius.

#### Scenario: A card is visible

- **WHEN** a card is visible
- **THEN** its corners are rounded by 16dp or 20dp

#### Scenario: A button or a text field is visible

- **WHEN** a button or a text field is visible
- **THEN** its corners are rounded by 12dp

### Requirement: Type establishes a hierarchy

A screen title SHALL use the headline medium style. A card header SHALL use the title medium style in a bold weight. Body content SHALL use the body medium style. Secondary metadata SHALL use the label medium style in the on-surface-variant color. A screen SHALL NOT show its title, body, and metadata in one size and one weight.

#### Scenario: A screen title is visible

- **WHEN** a screen title is visible
- **THEN** that title uses the headline medium style

#### Scenario: A card shows a header and metadata

- **WHEN** a card shows a header and a secondary line
- **THEN** the header uses the title medium style in a bold weight
- **AND** the secondary line uses the label medium style in the on-surface-variant color
- **AND** the header and the secondary line do not share one size and one weight

### Requirement: Content stays clear of the system bars

The app SHALL draw edge to edge. Content SHALL be padded so it does not sit under the status bar or the navigation bar.

#### Scenario: A screen is open

- **WHEN** a screen is visible
- **THEN** its content is not drawn under the status bar
- **AND** its content is not drawn under the navigation bar

### Requirement: App bars match the screen

Home and the customer, RD account, installment, collection, and agent-fund lists SHALL use a large top app bar that collapses as their content scrolls. Every other screen SHALL use a medium top app bar. The lock screen and the foundation home SHALL NOT offer back. A screen that still has a parent SHALL offer back. A visible action SHALL be at least 48dp in height and width.

#### Scenario: Home is visible

- **WHEN** the foundation home is visible
- **THEN** it uses a large top app bar
- **AND** it does not offer back

#### Scenario: A top-level list scrolls

- **WHEN** the user scrolls a customer, RD account, installment, collection, or agent-fund list
- **THEN** its large top app bar collapses with the scroll

#### Scenario: A child screen is open

- **WHEN** the user is on a screen that was opened from another screen and that parent is still available
- **THEN** the screen uses a medium top app bar
- **AND** the app bar offers back

#### Scenario: The lock screen is open

- **WHEN** the lock screen is visible
- **THEN** it uses a medium top app bar
- **AND** it does not offer back

### Requirement: Destination rows are cards

A row that opens another screen SHALL be a card and SHALL NOT be a button. The card SHALL show a rounded leading icon in a tinted circle, a primary line, and a trailing indicator. When that row already has a second line, the card SHALL show it. A customer row SHALL still show the person's mark, name, and mobile number. The customer list SHALL still have one search field and one add action. Save SHALL stay in the app bar on a form that already saves there.

#### Scenario: Home offers another screen

- **WHEN** the foundation home is visible
- **THEN** each destination is a card with a leading icon, a title, and a trailing indicator
- **AND** that card is not a button

#### Scenario: The customer list is visible

- **WHEN** the customer list is visible
- **THEN** each customer is a card with a mark, the name, and the mobile number
- **AND** the screen has one search field and one add action

#### Scenario: A form offers save

- **WHEN** the user is creating or editing a customer, an RD account, a collection, a funding, or a recovery
- **THEN** the save action is in the app bar

### Requirement: Loading, empty, and error states are shown

While a list is waiting for its first result, the app SHALL show skeleton placeholders instead of a blank page. When a list has no rows, the app SHALL show an icon, the empty message, and that screen's existing primary action when the screen has one. A failed check SHALL show its message on the screen and SHALL leave the editor open. Showing a loading, empty, or error state SHALL NOT write a record.

#### Scenario: A list is loading

- **WHEN** a list is waiting for its first result
- **THEN** the screen shows skeleton placeholders
- **AND** it does not show a blank page

#### Scenario: A list has no rows

- **WHEN** a list has finished loading and has no rows
- **THEN** the screen shows an icon and the empty message
- **AND** it shows that screen's existing primary action when the screen has one

#### Scenario: A check fails

- **WHEN** the user saves a value the screen rejects
- **THEN** the message stays on the screen
- **AND** the editor stays open

#### Scenario: An empty state is opened

- **WHEN** the user opens a list that has no rows
- **THEN** no record is written

### Requirement: Motion and icons stay consistent

The change between loading, empty, and content SHALL crossfade. An error message SHALL animate in. A card SHALL animate when its size changes. Icons SHALL use the rounded style. The back icon SHALL follow the device layout direction.

#### Scenario: A list finishes loading

- **WHEN** a list changes from its skeleton to its rows or to its empty state
- **THEN** the change is a crossfade

#### Scenario: A check fails

- **WHEN** an error message appears
- **THEN** the message animates into view

#### Scenario: A directional icon is shown

- **WHEN** the back icon is visible
- **THEN** the icon is rounded
- **AND** it points for the device layout direction

### Requirement: Actions and empty states show an icon

An add, edit, save, search, date, dropdown, or biometric action SHALL show a rounded icon together with its existing text. An empty state SHALL show a rounded icon together with its empty message. The icon SHALL NOT replace that text.

#### Scenario: An add or save action is visible

- **WHEN** an add, edit, or save action is visible
- **THEN** the action shows a rounded icon and its existing text

#### Scenario: A search, date, or dropdown is visible

- **WHEN** a search field, a date field, or a dropdown is visible
- **THEN** that control shows a rounded icon

#### Scenario: An empty list is visible

- **WHEN** a list has finished loading and has no rows
- **THEN** the empty state shows a rounded icon and the empty message

### Requirement: The lock screen opens on the app icon

When the lock screen opens, the app SHALL show the app icon on the theme surface before the PIN form. The splash SHALL NOT unlock the app and SHALL NOT offer back. After the splash, the app SHALL show the existing create-PIN or enter-PIN form. A PIN that fails SHALL leave that form open.

#### Scenario: The lock screen opens

- **WHEN** the lock screen opens
- **THEN** the app icon is shown before the PIN form
- **AND** the screen does not offer back

#### Scenario: The splash finishes

- **WHEN** the splash finishes and the app is still locked
- **THEN** the create-PIN or enter-PIN form is visible
- **AND** the foundation home is not visible

#### Scenario: The PIN is wrong

- **WHEN** the user enters a PIN that does not unlock the app
- **THEN** the lock screen stays open
- **AND** the foundation home is not visible
