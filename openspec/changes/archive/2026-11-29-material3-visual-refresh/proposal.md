# Proposal

## Why

The screens already use Material 3, but they still look like a default scaffold: a small app bar, plain list rows, one text style, and empty states that are a line of text. The agent uses this app every day, and the current layout does not separate content, titles, and actions clearly in light or dark.

## What Changes

- Apply one Material 3 appearance to the lock screen, the home screen, and every customer, RD account, installment, collection, and agent-fund screen.
- Take every color from `MaterialTheme.colorScheme`, including the surface steps `surface`, `surfaceContainerLow`, `surfaceContainer`, and `surfaceContainerHigh`. Keep light and dark in step with the system, and keep dynamic color when the device provides it.
- Space the screens on a 4dp grid, round cards and controls, and give titles, card headers, body text, and metadata different type styles.
- Keep edge-to-edge, pad content for the status bar and the navigation bar, and use a large collapsing app bar on home and the top-level lists and a medium app bar on the other screens.
- Show list destinations as cards with a leading rounded icon, a primary line, a secondary line where the screen already has one, and a trailing indicator when the card opens another screen.
- Add a rounded icon beside every add, edit, save, search, date, dropdown, and biometric action, and on every empty state. The existing text stays.
- Replace a blank first load with skeleton placeholders, show an empty state with an icon and the screen's existing action, and keep a failed check on the screen.
- Animate the change between loading, content, empty, and error. Use rounded icons from the icon set the app already depends on.
- Open the lock screen on the app icon, then reveal the existing PIN form. The splash does not unlock the app.
- Leave routes, PIN and biometric unlock, records, money, dates, and the offline boundary unchanged.

## Capabilities

### New Capabilities

- `app-appearance`: The shared Material 3 color, surface, spacing, type, chrome, card, icon, splash, and state rules for every screen.

### Modified Capabilities

- None. The existing shell, lock, navigation, and business requirements stay true. Cards remain rows rather than buttons, home and the lock screen still have no back, and a child screen still offers back.

## Impact

- UI only: `Theme.kt`, `Type.kt`, `FoundationScaffold.kt`, and the existing screen composables under `ui/`.
- One new dependency, the AndroidX splash screen library, so the cold start shows the same app icon. Rounded icons stay in `material-icons-core`. Skeleton placeholders are drawn in Compose. Dynamic color and edge-to-edge are already present.
- `applicationId` stays `com.rdagent.assistant`. No new permission, no `INTERNET`, and no server.
- A new visible string is added in English, Tamil, and Hindi only when an existing string does not fit, and it does not name a penalty, a commission, or remittance.
