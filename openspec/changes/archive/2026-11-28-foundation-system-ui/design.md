# Design

## Context

See proposal.md for why this change exists. Required behavior is in `specs/app-shell/spec.md`. The theme in `ui.theme` already turns on dynamic color and the system dark theme, then overrides the scheme with the template purple palette. Lock, home, and the customer screens are each a `Scaffold` whose content is a padded `Column` of titles, text fields, and full-width buttons. There is no top app bar. Customer data, routes, and the lock rules are already implemented.

## Goals / Non-Goals

**Goals:**

- One shared screen chrome that every current screen uses.
- A contact-list layout for the customer list, a contact header for the profile, and a form for the editor.
- Keep the existing view models, routes, and strings unless a new content description is required.

**Non-Goals:**

- A custom visual language, a bottom navigation bar, or a new destination.
- Changing save, search, activation, photo storage, or the PIN flow.
- The extended Material icon set, an image-loading library, or screenshot tests.

## Decisions

### Decision 1: One screen scaffold

Add a small composable next to the theme, used by lock, home, and the three customer screens. It owns the `Scaffold`, the Material 3 top app bar, the optional back icon, the optional primary action in the app bar, and the content padding. Lock passes no back icon. After unlock, the foundation home is the root because the lock screen is removed from the back stack, so home passes no back icon. A screen that still has a parent passes the system back action. The primary action is either the app-bar action or the floating action button, never both for the same verb.

Alternative considered: restyle each screen independently. Rejected because the next screen would invent its own chrome.

### Decision 2: Keep dynamic color and drop the template palette

Leave dynamic color and `isSystemInDarkTheme()` on. Replace `Purple40`, `Purple80`, and the related template colors with the unmodified Material 3 light and dark schemes, used only when the device cannot provide dynamic colors. Do not pick a brand color in this change.

Alternative considered: a custom green palette for India Post. Rejected because the request is to look like the Android system, and a private palette would fight the device colors.

### Decision 3: Contact rows, not buttons

The customer list uses a Material 3 list item. The leading mark is the customer's photo when a file exists, otherwise a circle with the first character of the name. The headline is the name. The supporting line is the mobile number. An inactive customer keeps that row and adds the existing inactive label. The row click opens the profile. Search stays the one existing field, placed under the app bar. Add is a floating action button, which is the primary action on that screen. The list fills the space under the search field so it scrolls.

Alternative considered: the experimental Material 3 search bar. Rejected because a normal text field already matches the search behavior and does not depend on an experimental API.

### Decision 4: Home, profile, editor, and lock

Home uses the same app bar, with no back control, and shows Customers as one list row. The database status is text under that row. The profile app bar's primary action is edit. The photo or initial and the name come first. Customer ID, alias, mobile number, address, active state, and the existing empty RD-account line are separate rows. Activate and deactivate are a text button, secondary to edit. The editor app bar's primary action is save. Its fields stay the existing outlined fields in a scrollable column. Create still has no ID field. Edit still shows the ID as read-only text. The lock screen uses the scaffold without back, with the PIN field and the continue button centered under the title.

Alternative considered: a bottom bar with Customers, profile, and settings. Rejected because the app has one business entry and a bottom bar would add navigation the specs do not ask for.

### Decision 5: Icons

Use the core Material icon set for back, add, and edit. Add `androidx.compose.material:material-icons-core` through the existing Compose BOM if those icons are not already on the classpath. Do not add `material-icons-extended`.

Alternative considered: drawing the marks with text only. Rejected because back and add are the system controls an agent already recognizes.

## Risks / Trade-offs

- [Dynamic color makes two phones look different] → That is the system look. Devices before Android 12 share the fixed Material 3 scheme.
- [A list item inside a column does not scroll] → The list is the remaining body of the scaffold, not a short column of buttons.
- [New content descriptions need Tamil and Hindi] → Reuse the existing add, edit, and save strings for those descriptions. Add a string only when none of those fits, and add it in all three language folders.
- [customer-management is not archived] → This change only restyles the screens that change already built. It does not edit that change's specs.

## Migration Plan

No stored data moves. Rollback is reverting the theme and the screen composables. The customer table, routes, and PIN store stay.
