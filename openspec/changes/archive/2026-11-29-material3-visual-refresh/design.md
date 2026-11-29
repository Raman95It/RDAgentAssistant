# Design

## Context

See proposal.md for why this change exists. `RDAgentAssistantTheme` already follows the system light and dark theme and uses dynamic color on API 31 and newer. `MainActivity` already calls `enableEdgeToEdge()`. `FoundationScaffold` uses a small `TopAppBar`, and the screens under it are `ListItem` rows or plain text. `Type.kt` overrides only `bodyLarge`. Icons come from `material-icons-core` and are the filled style. There is no card, no skeleton, and no shared spacing value. The app-shell requirements still require a title bar, no back on home or the lock screen, back on a child screen, a 48dp action, list rows rather than a lone button, and save in the app bar.

## Goals / Non-Goals

**Goals:**

- Put the color, shape, spacing, bar size, card, skeleton, empty state, and motion in shared UI pieces so each screen does not invent its own.
- Keep a first load visually distinct from an empty list without writing a record.

**Non-Goals:**

- A theme picker, a custom font, a shimmer library, or `material-icons-extended`.
- A splash that unlocks the app or replaces the PIN.
- A change to routes, PIN or biometric unlock, records, money, dates, or the offline boundary.
- A new primary action on a screen that does not already have one.

## Decisions

### Decision 1: One scaffold, two bar sizes

Extend `FoundationScaffold`. Home and the customer, RD account, installment, collection, and agent-fund lists use `LargeTopAppBar` with `exitUntilCollapsedScrollBehavior`, and their scrollable content connects to that behavior. Every other screen, including the lock screen and the editors, uses `MediumTopAppBar` without collapsing, so save and back stay on screen. The expanded large title uses headline medium. Back stays `Icons.AutoMirrored.Rounded.ArrowBack` where a parent exists, and is omitted on home and the lock screen. The content slot still receives the scaffold padding, and every screen applies it. Do not add a second status-bar padding on top of that.

Alternative considered: a large bar on every screen. Rejected because a collapsing bar hides the save action on a short form.

### Decision 2: Scheme colors and zero elevation

`Scaffold` uses `surface`. A card uses `surfaceContainerLow` with 0dp elevation and a 20dp corner radius. A nested group uses `surfaceContainer`. A leading icon circle uses `surfaceContainerHigh` with the icon tinted `primary`. Text uses `onSurface`, metadata uses `labelMedium` and `onSurfaceVariant`, and errors use `error`. No `Color.White`, `Color.Black`, or `Color.Gray`. No divider between cards. `titleMedium` is bold in `Type.kt`. Buttons and text fields use a 12dp corner radius even when the Material 3 default is a stadium shape.

Spacing lives in one object: 16dp screen inset, 12dp between cards, 8dp between related elements. All three are multiples of 4.

Alternative considered: drop shadows to lift the cards. Rejected because the spec separates regions with surface steps.

### Decision 3: One card row

Add one card composable for a destination row: rounded leading icon, primary line, optional secondary line, and a trailing rounded chevron when the row opens another screen. The card is clickable and is not a `Button`. Home destinations, customer rows, account rows, installment rows, collection rows, and agent-fund rows use it. The customer mark, name, and mobile number stay. Search and add stay. Save stays in the app bar. The home database line stays secondary metadata.

Alternative considered: keep `ListItem` and only change its colors. Rejected because the spec asks for a card, a leading icon, and a trailing indicator.

### Decision 4: Loaded, empty, and error are different

A list state gains a loaded flag where an empty collection cannot be told from "not loaded yet". Before the first result, show three skeleton cards whose alpha pulses. After that, crossfade to the rows or to an empty state. The empty state shows a rounded icon, the screen's existing empty string, and the screen's existing primary action when it has one. An error uses `AnimatedVisibility` and does not pop the screen. `animateContentSize` runs on the card. Opening these states does not call a save use case.

Skeleton drawing stays in Compose. The app runtime does not gain a dependency. A unit test may use the Compose UI test artifact already listed in the version catalog.

Alternative considered: keep `CircularProgressIndicator` for every load. Rejected because a spinner does not reserve the card layout, and a finished empty list must not look like the first load.

### Decision 5: Rounded icons from the core set

Use `Icons.Rounded` and `Icons.AutoMirrored.Rounded` from `material-icons-core` on destination cards and on every add, edit, save, search, date, dropdown, biometric, and empty-state control. The existing text stays beside the icon. The back icon stays auto-mirrored. If a rounded icon is not in that set, use the closest rounded icon that is. Do not add the extended icon library. App-bar actions keep the 48dp touch target.

Alternative considered: add `material-icons-extended` for the full symbol set. Rejected because the screens only need a small set and the core artifact already supplies the rounded style.

### Decision 6: The lock screen opens on the launcher icon

Add `androidx.core:core-splashscreen` and install it in `MainActivity` before `setContent`, using the existing launcher icon and the theme surface. The lock screen then shows that same icon and crossfades to the current PIN form. The splash does not set the unlocked state, does not offer back, and does not wait on a network. A rejected PIN stays on the form.

Alternative considered: a Compose splash only, after the first frame. Rejected because the window would still flash empty before the lock screen draws.

## Risks / Trade-offs

- [A large bar plus a collapsing list can leave a gap or clip the first card] → Connect only that screen's scrollable content to the bar behavior, and apply the scaffold padding once.
- [Applying both scaffold padding and safe-drawing insets doubles the top gap] → Use the scaffold insets only.
- [A card click target can fall below 48dp] → The card's minimum height stays 48dp, and the existing `foundationTouchTarget` stays on app-bar actions.
- [An empty list flashes the skeleton on every recomposition] → The loaded flag stays true after the first result.
- [Default Material 3 buttons are stadiums] → Pass the 12dp shape at the button and the text field.
- [The splash is mistaken for unlock] → The splash never writes the unlocked state, and the PIN form is the next thing on the lock screen.

## Migration Plan

This change does not migrate stored data. Shipping it is an app update. Reverting the UI files restores the previous appearance. Existing rows are not rewritten.

## Open Questions

None.
