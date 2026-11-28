# Proposal

## Why

The screens are Material 3 in name only. Lock, home, and the customer screens are centered titles and stacked buttons, so the app looks unfinished and does not resemble the Android apps an agent already knows how to use. The people who will use this app are not technical. A familiar system layout is easier for them than a custom one, and that layout belongs in the foundation so later screens inherit it.

## What Changes

- Give the foundation one Material 3 look that follows the device: system light and dark theme, the device's dynamic colors on Android 12 and newer, and a current fixed scheme on older devices. Remove the unused template purple palette.
- Give every current screen the same chrome: a top app bar, the system back control when the screen has a parent, and one obvious primary action. Keep touch targets at least 48dp.
- Show a list of people the way the phone's contact list does. The customer list is that list today: a search field, a row with an initial or photo, the name, and the mobile number, and a floating action to add a customer. A full-width button is not a row.
- Show the foundation home as a short list of entries. Customers is one row. The database status stays secondary.
- Show a customer profile as a contact header plus detail rows, and the editor as a system form with save in the app bar.
- Keep the lock screen a PIN screen, using the same type, color, and spacing as the other screens.
- Do not add destinations, RD accounts, collections, permissions, or a server. Do not change how a customer is saved, searched, or activated.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `app-shell`: Foundation screens still use Material 3, and they now follow Android system layout: shared chrome, a familiar primary action, and a contact-list pattern for a list of people.

## Impact

- `ui.theme` and the lock, home, customer list, profile, and editor screens. Customer data, routes, and the lock rules stay as they are.
- Any new user-visible words go in `values/`, `values-ta/`, and `values-hi/`.
- A small Material icons dependency may be added if the core icon set is not already on the classpath. The extended icon set is not added.
- `customer-management` is implemented and not archived. This change restyles those screens. It does not replace that change's customer rules, and it does not edit `app-navigation` or `localization`, which that change already modifies.
