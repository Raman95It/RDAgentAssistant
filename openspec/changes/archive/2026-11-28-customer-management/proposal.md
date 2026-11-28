# Proposal

## Why

An RD agent cannot record who they serve. The app still stops at the foundation home, and the current specs forbid customer destinations, customer records, and customer wording. This change adds local customer management and leaves RD accounts and collections for a later change.

## What Changes

- Let the agent create a customer, edit that customer, and open a read-only profile.
- Let the agent search customers on the device by name, mobile number, or customer ID.
- Let the agent deactivate a customer and activate that customer again. Deactivation keeps the record.
- Assign the customer ID in the app when the customer is created. The agent does not type it, and the assigned ID stays unique.
- Reject a save when the name or the mobile number is missing. An alias, an address, and a photo may be left empty.
- Reject a save when another customer already uses the same mobile number.
- On the profile, show the RD accounts associated with that customer. This change does not create, edit, or store RD accounts, so the section is empty until a later change stores them.
- Store each customer in the existing on-device Room database. The record is the generated customer ID, the name, an optional alias, the mobile number, an optional address, an optional photo, and whether the customer is active. The photo stays on the device and is not uploaded. No other India Post customer attributes are added.
- Keep the app offline. Do not add a server, the `INTERNET` permission, or a Google Drive client.
- Show customer UI text in English, Tamil, and Hindi, with English as the fallback.
- Update `docs/product-overview.md` so it still names the product and audience, and so it states that customer management exists while RD accounts and collections do not.
- Leave the lock, PIN, and biometric behavior unchanged. After unlock, the foundation home is still the first screen, and home is the way into customers.

## Capabilities

### New Capabilities

- `customer-records`: Create, edit, and view a customer; activate and deactivate that customer; assign a unique customer ID; require a name and a mobile number; allow an optional alias, address, and photo; reject a repeated mobile number; show associated RD accounts without storing them.
- `customer-search`: Find stored customers by name, mobile number, or customer ID, including customers who are inactive.

### Modified Capabilities

- `app-navigation`: The foundation home stays the screen after unlock. Navigation may offer a customer destination. It still must not offer an RD account, collection, or financial destination.
- `local-storage`: The on-device database may contain customer records. It still must not contain RD account, collection, or financial records. Offline open, the hashed PIN, and the rule against uploading the database stay as they are.
- `localization`: Customer screens follow the device language in English, Tamil, or Hindi, and fall back to English. Foundation text may name the customer entry. It still must not name collection or financial workflows.
- `product-overview`: The page keeps the product name, the audience, and Kotlin with Jetpack Compose. It no longer says that every business feature is absent. It states that customer management is present and that RD accounts and collections are not.

## Impact

- New customer UI, domain, and data code in the existing app module, using the current Compose, Material 3, and MVVM layout.
- The existing Room database gains customer storage. `foundation_marker` stays.
- The navigation graph gains customer routes from the foundation home. No RD account or collection routes.
- New strings in `values/`, `values-ta/`, and `values-hi/`.
- `docs/product-overview.md` changes only to keep the stated scope honest.
- No new libraries are required for a server or for Google Drive. The lock flow is left in place.
