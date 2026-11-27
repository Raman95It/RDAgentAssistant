# Design

## Context

The app module is one Gradle module. `MainActivity` shows the generated greeting "Hello Android!" inside the existing Material 3 theme. Compose is already enabled. There is no navigation graph, database, injection graph, or locale-specific strings beyond the default `values/` resources. The application id is `com.rdagent.assistant`. See proposal.md for why this foundation exists. Required behavior is in the delta specs under `specs/`.

## Goals / Non-Goals

**Goals:**

- Keep one installable app module and the current application id.
- Give implementation a fixed package layout, library set, startup flow, and PIN storage method.
- Make the first navigation destination a lock screen, and the destination after a successful unlock the foundation home.

**Non-Goals:**

- Gradle feature modules. Layers stay as packages inside the existing app module.
- A Google Drive client, the `INTERNET` permission, or any upload path.
- Choosing a PIN length other than four digits. Four digits is the rule for this change.
- Translating text that names customers, RD accounts, collections, or financial workflows.

## Decisions

### Decision 1: Packages inside the existing app module

New code goes under `com.rdagent.assistant` in these packages:

- `ui.lock` and `ui.home` for Compose screens and their view models
- `ui.theme` stays the Material 3 theme already in the project
- `domain.lock` for lock use cases and the repository contract
- `data.db` for Room
- `data.lock` for the PIN store
- `navigation` for the route graph
- `di` for the injection module

UI calls use cases. Use cases call repository interfaces. Only `data` implements those interfaces. Screens do not reference Room or the PIN store.

Alternative considered: a Gradle module per layer. Rejected because this change has no business feature to isolate, and a second module would not change the single application id.

### Decision 2: Hilt and coroutines

Hilt constructs the database, the PIN store, repositories, and view models. An `Application` class annotated for Hilt is the process entry for injection. `MainActivity` is an entry point and hosts Compose.

View models expose `StateFlow` and do waiting work in `viewModelScope`. Opening the database uses `Dispatchers.IO`. PIN-store reads and writes run on that same view-model coroutine: the stored values are only a salt and a hash. The screen collects state and stays visible while that work runs.

Alternative considered: Koin or hand-written constructors. Rejected because Hilt is the Android integration that already knows how to supply view models and a single app-scoped database.

### Decision 3: Navigation Compose with two routes

`MainActivity` hosts one `NavHost`. The routes are `lock` and `home`. `lock` is the start destination. A successful PIN or biometric check navigates to `home` and removes `lock` from the back stack, so the system Back control does not return to an unlocked lock screen.

No other routes are registered. Later modules add routes to this same host rather than a second activity.

Alternative considered: separate activities for lock and home. Rejected because a route list is the extension point the navigation spec asks for.

### Decision 4: Room with one non-business table

The database class lives in `data.db` and has a single table, `foundation_marker`, with one row written the first time the database opens. That row proves the database opened. It is not a customer, RD account, collection, or financial record. No other tables are created.

Opening the database runs at startup on `Dispatchers.IO`, including when the device has no network. The foundation home shows a visible error if that open fails. The app does not declare `INTERNET` and does not add a Drive dependency, so there is no upload path.

Alternative considered: Room with an empty entity list. Rejected because Room needs at least one entity to build the database the offline scenario checks.

### Decision 5: Four-digit PIN stored as a salted hash

The first launch shows a create-PIN screen until the user submits a numeric PIN of exactly four digits. Later launches show PIN entry. A wrong PIN stays on the lock screen.

The store keeps a random salt and a PBKDF2 hash in `EncryptedSharedPreferences`. It does not keep the PIN characters. Unlock hashes the entered PIN with the same salt and compares the hashes on the device.

When `BiometricManager` reports that biometric authentication can succeed, the lock screen also offers `BiometricPrompt`. Success navigates to `home`. If biometrics are missing, not enrolled, or cancelled, PIN entry remains available. The prompt result is not sent off the device.

Alternative considered: storing the PIN in encrypted preferences as recoverable text. Rejected because the local-storage spec forbids the PIN as readable text, and a hash cannot be turned back into the PIN.

### Decision 6: Locale resource folders

Foundation strings live in `values/` (English), `values-ta/` (Tamil), and `values-hi/` (Hindi). Android's normal fallback supplies English for every other device language. The strings cover the lock screen, PIN errors, the foundation home, and the database-open error. They do not name business workflows.

Alternative considered: an in-app language picker. Rejected because the localization spec follows the device language, and a picker would be a separate preference.

## Risks / Trade-offs

- [A four-digit PIN is short] → It is a device app lock, stored as a salted PBKDF2 hash, with biometrics as an additional check. It is not an India Post credential.
- [`foundation_marker` could be mistaken for product data] → The table has one technical row and no business columns. The design forbids further tables in this change.
- [Hilt and Room versions must match AGP 9.5.1] → Kotlin is 2.3.0 and KSP is 2.3.6. KSP 2.2.10-2.0.2 registers generated sources through an API that AGP 9 rejects, so the compiler and KSP move together. Add them through the version catalog and confirm the project still compiles before calling the foundation done.
- [Tamil and Hindi strings can be wrong] → Limit them to the foundation screens and review those strings against the English source. Do not add business terms to fill gaps.

## Migration Plan

There is no existing user database or PIN to migrate. Installing over the current greeting build replaces that screen with the lock flow. Rollback is reverting this change; the app returns to the greeting screen and the new database and PIN store can be cleared with the app's data.
