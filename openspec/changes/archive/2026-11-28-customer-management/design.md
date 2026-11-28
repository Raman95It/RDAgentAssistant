# Design

## Context

The app is one module. After unlock, `MainActivity` shows the foundation home. Routes are only `lock` and `home`. Room database `rd-agent-assistant.db` is version 1 and has only `foundation_marker`. Hilt provides that database, and customer code does not exist yet. See proposal.md for why this change exists. Required behavior is in the delta specs under `specs/`.

## Goals / Non-Goals

**Goals:**

- Add customer list, search, profile, create, and edit on the existing navigation host.
- Store customers in the existing Room database and keep each photo in app-private files.
- Keep validation and duplicate checks in domain use cases so the UI does not talk to Room.

**Non-Goals:**

- An RD account table, a collection table, or any screen that creates or edits an account.
- A server, the `INTERNET` permission, Google Drive, or a new image-loading library.
- Changing the lock, PIN, or biometric flow.
- Changing the existing `allowBackup` setting.

## Decisions

### Decision 1: Packages beside the lock feature

New code stays in the app module under `com.rdagent.assistant`:

- `ui.customer` for the list, profile, and editor screens and their view models
- `domain.customer` for the repository contract and the save, load, activation, and search use cases
- `data.customer` for the Room entity, DAO, photo files, and repository implementation
- `data.db` keeps `AppDatabase` and adds the customer entity to it
- `navigation.AppNav` gains the customer routes
- `di.AppModule` provides the repository and use cases

The UI calls use cases. Use cases call the repository interface. Only `data.customer` uses Room and the file system.

Alternative considered: a second Gradle module. Rejected because the foundation design keeps layers as packages in the one installable app.

### Decision 2: One customer table, version 2

`AppDatabase` moves from version 1 to version 2 with an additive migration that creates table `customer`. `foundation_marker` stays. There is no destructive fallback.

Columns:

- `id` integer primary key, assigned by Room when the row is inserted
- `name` and `mobileNumber`, both required text
- `aliasName`, `address`, and `photoFileName`, each nullable text
- `active` boolean, true for a new customer

A unique index on `mobileNumber` rejects a second row with the same number. The save use case also checks that number before writing, and it ignores the row being edited so a customer can keep their own number. The displayed customer ID is the decimal form of `id`. The editor does not show an ID field on create, and it shows the ID as read-only text on edit.

Name and mobile number are trimmed. A value that is empty after trimming is missing, and the save is rejected. No phone-number format is invented.

Alternative considered: a UUID the agent must read and type. Rejected because search by customer ID has to be practical on this device, and Room already assigns a unique integer. Cross-device identity is out of scope because this change does not sync.

### Decision 3: Photo file next to the database

The photo bytes are not a Room column. On a successful save, the repository copies the chosen image into the app-private `filesDir/customer-photos/` directory and stores only the file name in `photoFileName`. Replacing a photo deletes the previous file after the new file is in place. Clearing the photo deletes the file and stores no file name. A rejected save does not keep a new file.

The agent picks an existing image with the system photo picker. The app does not request the camera permission or broad photo-library permission. The profile loads the private file itself. Nothing in this path opens a network connection.

Alternative considered: a blob column. Rejected because the spec keeps the photo on the device as a file the app does not send away, and a path keeps the database limited to the customer fields.

### Decision 4: Routes on the existing host

`AppNav` keeps `lock` as the start destination and `home` as the screen after unlock. It adds:

- `customers` for the list and search
- `customer/{customerId}` for the read-only profile
- `customer/new` for create
- `customer/{customerId}/edit` for edit

The foundation home keeps its database status and adds one Material 3 action that navigates to `customers`. Back from the list returns to home. The profile does not offer create or edit for an RD account. Its accounts section always states that no RD account is associated, because this change creates no account rows.

Alternative considered: a second activity for customers. Rejected because the foundation navigation spec adds destinations to this host.

### Decision 5: One search field over the local rows

The list screen has one text field. An empty field lists every customer, with inactive customers marked inactive. Any other text keeps a customer when it occurs, ignoring case, in the name, the mobile number, or the displayed customer ID. Results stay ordered by name. The query runs in Room on `Dispatchers.IO`. The view model exposes the result with `StateFlow` and collects it while the screen stays visible.

Alternative considered: three separate search fields. Rejected because the spec is one match across name, mobile number, and customer ID.

### Decision 6: Save outcomes

`SaveCustomer` returns one of: saved, missing name, missing mobile number, or mobile number already used. The editor stays open on the three failures and shows the matching string. Create inserts a row and then, if a photo was chosen, writes the file and stores its name. Edit updates the same row and does not change `id`. Activation is a separate use case that flips `active` and does not delete the row.

Alternative considered: throwing on a duplicate and letting the screen parse the exception. Rejected because the screen should not depend on Room constraint text.

### Decision 7: Strings and the overview page

Customer strings, including the home entry, go in `values/`, `values-ta/`, and `values-hi/`. Other device languages fall back to English. Those strings may name customers and the empty RD-account section. They do not name collection or financial workflows. `docs/product-overview.md` keeps the product name, the audience, and Kotlin with Jetpack Compose, and it states that customer management is present while RD accounts and collections are not.

Alternative considered: an in-app language picker. Rejected because the localization spec follows the device language.

## Risks / Trade-offs

- [Customer IDs are unique only on this device] → This change does not sync. The integer key is enough until a later backup or account change defines a shared identity.
- [Two different spellings of one mobile number are not treated as the same number] → The duplicate check compares the trimmed stored text. No national phone format is invented here.
- [A photo file can outlive a failed update] → The file is written only after the customer row exists, and a replaced file is deleted only after the new file is stored.
- [Tamil and Hindi wording can be wrong] → Limit the new strings to the customer screens and the home entry, and review them against the English source.
- [The existing backup setting can still copy app files] → This change adds no upload client and does not change that setting.

## Migration Plan

Devices already on database version 1 gain the `customer` table through the version 2 migration. The marker row and the PIN store stay. There is no customer data to convert. Rollback is reverting this change and clearing app data if the new table or photo files must be removed.
