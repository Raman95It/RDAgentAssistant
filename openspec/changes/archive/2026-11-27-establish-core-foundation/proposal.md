# Proposal

## Why

RD Agent Assistant is still the generated greeting screen. Later modules for Indian Post MPKBY RD agents need a local, offline foundation before any business feature is added. This change builds that foundation and does not invent India Post rules.

## What Changes

- Keep the application id and namespace `com.rdagent.assistant`.
- Replace the greeting screen with a Kotlin, Jetpack Compose, and Material 3 shell split into UI, domain, and data layers.
- Add dependency injection and run asynchronous work with coroutines.
- Add a navigation structure with a foundation home destination that future modules can attach to. Do not add those modules.
- Add a Room database the app can open with no network. Do not create customer, RD account, collection, or financial tables.
- Add a device PIN and biometric app lock. This unlocks the app on this device. It is not an India Post login and it does not call a server.
- Store sensitive local values so they are protected on the device.
- Provide the foundation UI strings in English, Tamil, and Hindi. English stays the default. Do not invent business vocabulary.
- Leave Google Drive out of this change. Backup and restore is a later change. This app must work offline and must not treat Drive as live synchronization.
- Leave `docs/product-overview.md` unchanged. Business features are still not implemented.

## Capabilities

### New Capabilities

- `app-shell`: The app presents a Compose Material 3 interface through UI, domain, and data layers, with injected dependencies and coroutine-based asynchronous work.
- `app-navigation`: The user can move through a foundation navigation graph that later modules can extend.
- `local-storage`: The app keeps its database on the device and can open it offline, with no business entities yet, and protects sensitive local values.
- `app-lock`: The user must unlock the app on this device with a PIN, and can use biometrics when the device supports them.
- `localization`: Foundation UI text is available in English, Tamil, and Hindi.

### Modified Capabilities

- None. `product-overview` still matches the approved page: the product name, the audience, Kotlin with Jetpack Compose, and the statement that business features are not implemented.

## Impact

- `app/src/main/java/com/rdagent/assistant/`: new UI, domain, data, navigation, and injection packages. `MainActivity` stops being the greeting screen.
- `app/build.gradle.kts` and `gradle/libs.versions.toml`: navigation, Room, security, biometric, injection, and coroutine libraries.
- `app/src/main/AndroidManifest.xml`: biometric permission required by the app lock.
- `app/src/main/res/values/`, `values-ta/`, and `values-hi/`: foundation strings.
- No change to `applicationId`, and no Google Drive client.
- No change to `docs/product-overview.md`.
