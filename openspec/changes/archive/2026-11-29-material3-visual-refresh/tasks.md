# Tasks

## 1. Color, type, and spacing

- [x] 1.1 Add one spacing object and the shared corner radii, and make `titleMedium` bold — verify: a unit test asserts the screen inset is 16dp, the card gap is 12dp, related elements are 8dp, the card radius is 20dp, the control radius is 12dp, and each value is a multiple of 4
- [x] 1.2 Keep light, dark, and dynamic color on the existing theme, and paint screens from `colorScheme` only — verify: `RDAgentAssistantTheme` still follows the system theme, still uses dynamic color on API 31 and newer, and still falls back to the Material 3 schemes otherwise, and `app/src/main/java` contains no `Color.White`, `Color.Black`, or `Color.Gray`

## 2. Chrome

- [x] 2.1 Give `FoundationScaffold` a large collapsing bar for home and the top-level lists, and a medium bar for every other screen — verify: a Compose test shows the home title with no back control, shows back on a child scaffold, shows no back on the lock scaffold, and the expanded large title uses headline medium
- [x] 2.2 Apply the scaffold content padding once on every screen so content stays clear of the status bar and the navigation bar — verify: each screen under `ui/` applies the scaffold padding, `MainActivity` still calls `enableEdgeToEdge()`, and no screen adds a second status-bar inset on top of that padding

## 3. Cards

- [x] 3.1 Add one destination card with a rounded leading icon in a tinted circle, a primary line, an optional secondary line, and a trailing indicator, using `surfaceContainerLow`, 0dp elevation, and a 20dp radius — verify: a Compose test shows those parts, the card is not a `Button`, and its minimum height is at least 48dp
- [x] 3.2 Use that card for home, customers, RD accounts, installments, collections, and agent funds — verify: home destinations are cards, a customer card still shows the mark, name, and mobile number, the customer list still has one search field and one add action, and save stays in the app bar on the customer, RD account, collection, funding, and recovery editors

## 4. States and motion

- [x] 4.1 Show skeleton placeholders until a list's first result, then crossfade to the rows or to an empty state with an icon, the existing empty message, and the screen's existing primary action when it has one — verify: a Compose test shows the skeleton before the first result, shows the empty message after an empty result, and composing either state does not call a save callback
- [x] 4.2 Animate an error into the screen and leave the editor open — verify: a failed amount check on the funding or collection editor still shows its message and does not navigate away, and the existing view-model tests for a rejected save still pass
- [x] 4.3 Use rounded icons, including an auto-mirrored rounded back icon — verify: the scaffold back icon is `Icons.AutoMirrored.Rounded.ArrowBack`, the card icons use `Icons.Rounded` or `Icons.AutoMirrored.Rounded`, and `app/build.gradle.kts` still depends on `material-icons-core` and not on `material-icons-extended`
- [x] 4.4 Add a rounded icon to each add, edit, save, search, date, dropdown, biometric, and empty-state control — verify: each of those controls shows an icon and its existing text, and the app-bar actions stay at least 48dp

## 5. Login splash

- [x] 5.1 Show the existing launcher icon as a splash before the PIN form — verify: opening the lock screen shows the app icon and then the create-PIN or enter-PIN form, the lock screen still has no back, a rejected PIN does not show home, and the splash does not mark the app unlocked
- [x] 5.2 Install the AndroidX splash screen so the cold start uses that same icon — verify: `app/build.gradle.kts` depends on `androidx.core:core-splashscreen`, `MainActivity` installs it before `setContent`, and the manifest still has no `INTERNET` permission

## 6. Boundary

- [x] 6.1 Confirm the refresh stays visual — verify: `applicationId` is still `com.rdagent.assistant`, `AndroidManifest.xml` has no `INTERNET` permission, the start destination is still lock, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` succeed

## Workflow follow-up

- Archive this change after review. The archive syncs the appearance delta and does not add remittance, a server, or a change to unlock, records, money, or dates. The splash does not skip the PIN.
