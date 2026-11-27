# Design

## Context

The repository has no `docs/` folder. The app name, package `com.rdagent.assistant`, Kotlin, and Jetpack Compose are already declared in the Android project. See proposal.md for why a reader still cannot tell who the app is for. The spec in `specs/product-overview/spec.md` defines the facts the page must state.

## Goals / Non-Goals

**Goals:**

- Add one Markdown page at `docs/product-overview.md` that a reader can open and check against the spec scenarios.
- Keep the page short enough to read in one sitting.

**Non-Goals:**

- Editing anything under `app/`, including Kotlin, resources, the manifest, and Gradle files.
- Describing MPKBY agent workflows that the app does not implement.
- Adding a README or linking this page from other documents.

## Decisions

### Decision 1: One Markdown file at `docs/product-overview.md`

The proposal names this path, and Markdown is readable in the repository without a build step. Putting the overview in `strings.xml` or `README.md` would either touch Android resources or mix the product page with repository instructions.

Alternative considered: a root `README.md`. Rejected for this change because the proposal and spec both name `docs/product-overview.md`.

### Decision 2: State only facts the spec requires

The page will name RD Agent Assistant, name the audience (Indian Post MPKBY RD agents), state that it is a native Android app written in Kotlin with Jetpack Compose, and state that business features are not implemented yet. It will also mention the application id `com.rdagent.assistant`, which the proposal includes and which is already set in the project.

Alternative considered: a longer product vision. Rejected because the app has no business behavior yet, and the spec forbids claiming features that are not built.

## Risks / Trade-offs

- [The page can become stale when the app later gains features] → Keep this page limited to the facts in the spec. A future change can update it when behavior exists.
- [A reader may treat "not implemented yet" as a roadmap] → The page states current scope only. It does not list future features.

## Migration Plan

No existing document is replaced. Adding the file is the whole rollout. Removing `docs/product-overview.md` rolls the change back.

## Open Questions

None. The path, the required facts, and the decision to leave Android source unchanged are already fixed by the proposal and the spec.
