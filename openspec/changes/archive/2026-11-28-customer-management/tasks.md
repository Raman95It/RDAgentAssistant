# Tasks

## 1. Domain rules

- [x] 1.1 Add a `domain.customer` repository contract and a save use case that trims the name and mobile number, rejects a missing name, rejects a missing mobile number, rejects a mobile number that belongs to a different customer, and lets a customer keep their own number — verify: a unit test covers each outcome with a fake repository and does not reference Room, Compose, or the file system
- [x] 1.2 Add an activation use case that marks a customer inactive and active again without deleting the record or changing the customer ID — verify: a unit test shows the same ID after both changes and the record is still present
- [x] 1.3 Add a search match that treats an empty query as every customer and otherwise matches a case-insensitive substring of the name, mobile number, or displayed customer ID, including inactive customers — verify: a unit test covers a name match, a mobile match, an ID match, a match with nobody, and an inactive customer who still matches

## 2. Local storage

- [x] 2.1 Add the `customer` table to the existing Room database as version 2, with an additive migration from version 1, a unique index on the mobile number, and nullable alias, address, and photo file name — verify: the updated schema test lists `foundation_marker` and `customer` only, and it does not list an RD account, collection, or financial table
- [x] 2.2 Store a chosen photo under app-private `filesDir/customer-photos/` only after the customer row exists, delete the previous file when a photo is replaced or cleared, and keep no new file when the save is rejected — verify: a unit test uses a temporary directory for those three cases and the photo code opens no network connection
- [x] 2.3 Bind the customer repository from Hilt and run its database and file work on `Dispatchers.IO` — verify: `AppModule` provides the repository and the repository implementation switches to `Dispatchers.IO`

## 3. Screens and navigation

- [x] 3.1 Add `customers`, `customer/{customerId}`, `customer/new`, and `customer/{customerId}/edit` to the existing `NavHost`, keep `lock` as the start and `home` as the screen after unlock, and add one Material 3 action on the foundation home that opens `customers` — verify: the navigation test still starts at `lock`, still includes `home`, includes `customers`, and includes no RD account, collection, or financial route
- [x] 3.2 Build the customer list with one search field, show every customer when the field is empty, mark inactive customers as inactive, and show no one when the text matches nothing — verify: a view-model test covers the empty query, an inactive customer, and a query with no match, and the list controls are Material 3
- [x] 3.3 Build the read-only profile with the stored ID, name, alias, mobile number, address, photo, and active state, an accounts section that says no RD account is associated, and activation that returns to the same profile — verify: a view-model test shows those fields, the empty accounts state, no create or edit action for an RD account, and the same customer ID after activation
- [x] 3.4 Build create and edit on one editor: create has no ID field, edit shows the ID as read-only text, and a missing name, a missing mobile number, or a repeated mobile number stays on the editor — verify: a view-model test covers those three failures and a successful create returning the assigned ID, and `AndroidManifest.xml` adds no `CAMERA`, `READ_MEDIA_IMAGES`, or `INTERNET` permission

## 4. Wording

- [x] 4.1 Add the home entry and the customer-list, search, profile, editor, validation, duplicate, activation, and empty-account strings to `values/`, `values-ta/`, and `values-hi/` — verify: every new key exists in all three folders, the Tamil and Hindi values differ from the English value, and none of the values name a collection or financial workflow
- [x] 4.2 Update `docs/product-overview.md` so the stated scope matches this change — verify: the page still names RD Agent Assistant, Indian Post MPKBY RD agents, and Kotlin with Jetpack Compose, and it states that customer management is present while RD accounts and collections are not

## 5. Integration verification

- [x] 5.1 Confirm the lock flow is unchanged and the customer work compiles — verify: `applicationId` in `app/build.gradle.kts` is `com.rdagent.assistant`, `app/build.gradle.kts` has no Drive artifact, and `:app:compileDebugKotlin` and `:app:testDebugUnitTest` complete successfully

## Workflow follow-up

- Archive the change after review.
