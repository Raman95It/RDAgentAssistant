# Tasks

## 1. Libraries and process entry

- [x] 1.1 Add Navigation Compose, Room, Hilt, KSP, AndroidX Security, Biometric, and coroutines to `gradle/libs.versions.toml` and `app/build.gradle.kts` at versions compatible with AGP 9.5.1 and Kotlin 2.2.10 — verify: both files name those libraries and the app module applies the Hilt and KSP plugins
- [x] 1.2 Add a Hilt `Application` class, register it in `AndroidManifest.xml`, and mark `MainActivity` as a Hilt entry point that still hosts Compose — verify: the manifest `android:name` points at the new application class and `MainActivity` is annotated as an entry point

## 2. On-device database

- [x] 2.1 Add a Room database in `data.db` whose only entity is `foundation_marker`, and write one row the first time it opens — verify: the entity list contains only that table and no customer, RD account, collection, or financial table
- [x] 2.2 Open that database from startup work on `Dispatchers.IO`, and expose a failure state the home screen can show — verify: the open call uses `Dispatchers.IO` and a failed open produces a visible error state
- [x] 2.3 Leave `INTERNET` undeclared and add no Google Drive dependency — verify: `AndroidManifest.xml` has no `INTERNET` permission and `app/build.gradle.kts` has no Drive artifact

## 3. PIN store and lock rules

- [x] 3.1 Store a random salt and a PBKDF2 hash of the PIN in `EncryptedSharedPreferences`, and compare a later entry with that hash on the device — verify: a unit test shows the stored value is not the four PIN characters, the original PIN matches, and a different PIN does not
- [x] 3.2 Accept only a numeric PIN of exactly four digits when the PIN is created — verify: a unit test rejects fewer than four digits, more than four digits, and any non-digit input
- [x] 3.3 Add domain use cases for creating a PIN, checking a PIN, and recording biometric success, depending only on the repository contract — verify: use-case tests pass without referencing Room, Compose, or `EncryptedSharedPreferences`

## 4. Lock flow and navigation

- [x] 4.1 Host one `NavHost` in `MainActivity` with start route `lock` and a `home` route, and remove `lock` from the back stack after a successful unlock — verify: the start destination is `lock`, the only other route is `home`, and a successful unlock does not leave `lock` on the back stack
- [x] 4.2 Build the create-PIN screen for a missing PIN and the enter-PIN screen for an existing PIN, and keep a wrong PIN on the lock screen — verify: with no stored PIN the home route is not shown, a matching PIN navigates to `home`, and a non-matching PIN stays on `lock`
- [x] 4.3 Offer `BiometricPrompt` only when `BiometricManager` can authenticate, and still allow PIN entry when biometrics are missing, not enrolled, or cancelled — verify: the prompt is shown only in the can-authenticate case, and each negative case still presents PIN entry
- [x] 4.4 Replace the greeting with a Material 3 foundation home that does not show "Hello Android!" — verify: `MainActivity` and the home screen contain no "Hello Android!" text and the home controls use Material 3 components

## 5. Foundation strings

- [x] 5.1 Add the lock, PIN-error, home, and database-error strings to `values/`, `values-ta/`, and `values-hi/` — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, and none of the values name customer, RD account, collection, or financial workflows
- [x] 5.2 Leave `docs/product-overview.md` unchanged — verify: `git diff -- docs/product-overview.md` is empty

## 6. Integration verification

- [x] 6.1 Confirm the application id is still `com.rdagent.assistant` and the debug Kotlin compile succeeds — verify: `applicationId` in `app/build.gradle.kts` is `com.rdagent.assistant` and `:app:compileDebugKotlin` completes successfully
