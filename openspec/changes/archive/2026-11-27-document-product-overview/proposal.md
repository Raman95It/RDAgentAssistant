# Proposal

## Why

Someone opening this repository can see the app name RD Agent Assistant, but nothing in the project says who it is for. The audience, Indian Post MPKBY RD agents, exists only in conversation. A one-page overview should record that intent without building product features.

## What Changes

- Add `docs/product-overview.md` describing the product name, the audience, and the current technical shape of the app.
- State that the app is a native Android project (Kotlin, Jetpack Compose, package `com.rdagent.assistant`) and that business features are not built yet.
- Leave all Android source, Gradle files, and resources unchanged.

## Capabilities

### New Capabilities

- `product-overview`: A reader can learn who the app is for and what exists today by reading one documentation page.

### Modified Capabilities

- None. The app's behavior does not change.

## Impact

- `docs/product-overview.md`: new documentation page.
- No changes under `app/`.
