# Tasks

## 1. Foundation chrome

- [x] 1.1 Replace the template purple palette with the unmodified Material 3 light and dark schemes, and keep dynamic color and the system dark theme — verify: `Theme.kt` no longer references `Purple40` or `Purple80`, and it still selects dynamic color on Android 12 and newer and `isSystemInDarkTheme()` otherwise
- [x] 1.2 Add one shared screen scaffold with a top app bar, an optional system back icon, an optional primary action, and content padding — verify: the composable exists under `ui.theme` or `ui.shell` and exposes those three slots
- [x] 1.3 Add `androidx.compose.material:material-icons-core` through the Compose BOM only if back, add, or edit icons are not already on the classpath — verify: `app/build.gradle.kts` does not depend on `material-icons-extended`

## 2. Lock and home

- [x] 2.1 Restyle the lock screen on the shared scaffold with no back control, keeping the PIN field, continue action, and biometric action — verify: `LockScreen` passes no back action, still calls the existing submit path, and `:app:compileDebugKotlin` succeeds for that screen
- [x] 2.2 Restyle the foundation home so Customers is one list row and the database status sits under it — verify: `HomeScreen` opens customers from a list row and does not use a centered `Button` as that entry

## 3. People screens

- [x] 3.1 Restyle the customer list as a contact list: one search field under the app bar, a scrolling list item per customer with an initial or photo, the name, and the mobile number, the inactive label on an inactive row, and a floating add action — verify: a unit test covers the initial when no photo exists and the photo mark when a photo path exists, and `CustomerListScreen` does not use a `Button` as a customer row
- [x] 3.2 Restyle the profile as a contact: photo or initial and name first, then separate rows for customer ID, alias, mobile number, address, active state, and the empty RD-account line; edit is the app-bar action and activate or deactivate is a text button — verify: `CustomerProfileScreen` places edit in the scaffold action slot and activation in a text button, and the existing profile view-model test still passes
- [x] 3.3 Restyle the editor as a form under the app bar with save as the app-bar action, keeping create without an ID field and edit with the ID as read-only text — verify: `CustomerEditorScreen` places save in the scaffold action slot, and the existing editor view-model tests still pass

## 4. Wording and integration

- [x] 4.1 Put any new user-visible string in `values/`, `values-ta/`, and `values-hi/`, reusing the existing add, edit, and save strings when they already fit — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, and none of the values name a collection or financial workflow
- [x] 4.2 Confirm the restyle does not change identity, routes, or permissions — verify: `applicationId` is still `com.rdagent.assistant`, `AndroidManifest.xml` still has no `INTERNET` permission, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` succeed

## Workflow follow-up

- Archive this change after review.
- Archive does not replace `customer-management`. That change still owns the customer behavior rules.
