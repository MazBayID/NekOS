# NekOS — Feature Inventory

> Snapshot: 2026-11-29 (NekOS 1.0.1; source on `main`)  
> Scope: implemented behavior visible in the current source, compared with `PRODUCT_DIRECTION.md`.

A feature is marked **implemented** when matching source code exists. This inventory does not claim that every edge case has been verified on every Android version or physical device.

## 1. Implemented

### Launcher foundation
- Manifest exposes both the Android Home launcher entry (`MAIN` + `HOME` + `DEFAULT`) and a normal app entry (`MAIN` + `LAUNCHER`).
- Single Activity, Kotlin, and Jetpack Compose.
- Launchable apps are discovered through `LauncherApps`, deduplicated per profile, and sorted alphabetically using the device locale.
- App launch uses `LauncherApps`; App info and uninstall are handed to Android system screens.
- The app catalog reacts to package added, removed, changed, available/unavailable events, and profile changes. Bursts are coalesced into one refresh.
- On resume, the catalog is retained when healthy and unchanged. A pending package event, a sufficiently long absence, or a previous failed scan triggers a refresh.
- Stale favorite and tag references are cleaned after catalog refresh. References belonging to stopped, locked, or quiet-mode profiles are retained.
- Launch failures show a short explanation rather than crashing.
- Startup splash remains visible until the first app scan and collection cleanup finish; it does not use a fixed delay.
- Pressing Android Home while NekOS is open returns to a clean Home state and closes transient launcher layers. An in-progress tag edit is dismissed.
- Back closes Settings, the app action menu, or the App Drawer in order. Back at the clean launcher root is consumed so NekOS stays in the foreground. Dialogs retain their own dismissal behavior.

### Home Screen
- Favorite Grid: 15 slots (5 × 3) at the bottom. Empty slots are preserved and never auto-filled.
- Tag Rail: framed vertical list on the right, showing up to five tags per page. Horizontal swipes change pages; page dots appear when needed, with an add control beneath the list. Up to 10 tags can be created.
- Header: secondary wordmark and Settings button.
- Home background supports built-in wallpaper choices and a custom image, alongside the available background appearance choices.
- Favorites launch on tap. Long-press opens app actions; drag reorders favorites or places an app into a slot.
- A dismissible first-use App Drawer hint is shown once.

### App Drawer
- Swipe up opens a bottom panel occupying approximately 75% of the available screen height. The gesture can start in the Home canvas or Favorite area; the Tag Rail above the Favorite band is excluded.
- The drawer handle supports swipe-down dismissal. Cancelled gestures do not open the drawer.
- The panel adapts to the available height when the keyboard is visible.
- Shows launchable apps with native Android icons in an adaptive grid; column count depends on screen width.
- Search matches any part of the app name, ignoring case. Empty results show a no-match message.
- Keyboard Search dismisses the keyboard; dragging the app list also dismisses it. Closing the drawer clears the search and keyboard.
- Tap launches an app. Long-press opens App info, Add/Remove favorite, and Uninstall actions.

### Tag System
- Create, edit, reorder, and delete tags. Names are trimmed and limited to 24 characters.
- Nine preset tag colors and an optional glyph from the bundled semantic icon catalog.
- Assign and unassign installed apps; tapping a tag opens its collection and tapping an app launches it.
- The tag body has no long-press action. Its options handle opens Edit/Delete; long-press and drag on the handle reorders tags.
- Deleting a tag asks for confirmation.
- Tags are stored as versioned JSON in private SharedPreferences, with malformed-data and duplicate filtering.
- Legacy numeric icon references are migrated to retained canonical IDs or the documented fallback while preserving other tag data.

### Settings
- Opened from the Home header.
- **Appearance:** background appearance choices and shared UI color.
- **Wallpaper:** built-in wallpaper selection, custom image selection, and removal. Custom images are copied to app-private storage with file-size and decode-dimension validation.
- **Home behavior:** show the App Drawer gesture hint again.
- **Launcher selection:** provides access to Android's launcher/default-home settings.
- **Skins:** browse installed skins, import a skin ZIP, activate an installed skin, and remove an installed skin.
- **Official Skin Store:** refresh the online catalog, inspect available skins, purchase paid skins through the configured checkout flow, install available/owned skins, and reinstall a previously purchased skin.
- **About:** app version, license, copyright, and repository link.

### Skin system

#### Bundled and installed skins
- The bundled `default` skin is always available and cannot be removed.
- User-installed skins are stored in app-private files and registered through their validated `skin.json` manifest.
- The active skin selection is persisted. If the selected skin is missing or invalid, the repository falls back to the bundled default.
- Users can switch between installed skins and delete user-installed skins. Deleting the active skin first switches the active selection to the default skin.
- Skin-dependent renderers are invalidated when a skin is installed, activated, deleted, or recovered after an interrupted update.
- Missing or invalid skin artwork falls back per asset to the bundled default skin.

#### ZIP import and validation
- Skin import uses Android's document picker and accepts data-only ZIP packages.
- The archive must contain `skin.json` at its root and use the supported schema version.
- The installer rejects unsafe paths, unsupported paths, duplicate paths, invalid manifests, missing referenced assets, and invalid image dimensions.
- Executable code and packages declaring a network requirement are rejected by the manifest compatibility checks.
- Import limits include a 32 MB archive, 400 archive entries, 8 MB per file, 32 MB total extracted content, a bounded compression ratio, and a maximum image side of 4096 pixels.
- Extraction occurs in a temporary staging directory. The installed directory is finalized only after validation succeeds.
- Interrupted skin-directory updates have a recovery path that restores a valid backup or removes an obsolete backup.

#### Runtime artwork
- The bundled default skin is stored under `app/src/main/assets/skins/default/`.
- Tag glyphs use the semantic icon catalog. Tag badges, TopFrame, TagFrame, UI glyphs, and optional motifs are resolved through the skin runtime.
- White alpha-mask assets are tinted at runtime where applicable.
- App icons remain the original Android app icons; wallpapers and app branding are separate from user skins.

### Official Skin Store
- The app can load the Store catalog from the configured backend.
- Store actions distinguish available items, owned items, installed items, and pending purchases.
- Paid skin purchases create a checkout flow and persist a pending-order marker before opening the payment page.
- Returning to NekOS or closing the checkout triggers payment-status reconciliation. Confirmed purchases can be downloaded and installed; pending or failed states are handled separately.
- Owned skins can be reinstalled when they are not currently installed.
- Store downloads pass through the same local skin installer and validation path as imported ZIP packages.
- The Store requires network access; this does not change the data-only and no-network contract for the skin package itself.

### UI icon consistency
- Settings navigation rows and action cards use semantic skin UI glyphs for wallpaper, themes, skins, launcher selection, gesture hints, photo actions, skin import/store, and navigation.
- Tag management and picker dialogs use UI glyphs for edit, color, app assignment, save, delete, cancel, close, search, and selection confirmation.
- App Drawer search and clear controls use search/close glyphs; Home Settings/add-tag controls and app action menus retain their UI glyphs.
- Color and wallpaper choices use visual swatches/previews as the primary affordance; selected states use the shared check glyph.

### Accessibility and interaction
- Favorite slots and drawer items expose button semantics.
- App items provide a TalkBack custom action for the action menu.
- Gesture handling distinguishes tap, long-press, drag, completed drag, and cancellation.
- Back navigation closes the appropriate in-launcher layer; Android system dialogs retain their own behavior.

### Backup behavior
- Android application backup is enabled in the manifest.
- Full-backup and data-extraction rule resources are configured.
- NekOS does not currently expose a dedicated in-app backup/export or restore workflow. Actual backup coverage depends on Android's backup implementation and the configured rule files; do not promise that every launcher datum or downloaded skin is included.

## 2. Remaining gaps and verification

These are known areas where implementation or documentation still needs verification. They are not claims that a feature is entirely absent.

| Area | Current state | Follow-up |
|---|---|---|
| Disabled or suspended apps | No dedicated disabled-app state is described in the launcher inventory; launch failures are handled with user feedback | Verify behavior for disabled, suspended, and unavailable apps on supported Android versions |
| Backup coverage | Android backup is enabled and rule files exist; no in-app export/restore workflow | Inspect the backup rule resources and verify which user data is actually included |
| Skin compatibility | ZIP and manifest validation exist, including image and path constraints | Continue testing malformed archives, compatibility edge cases, and fallback rendering |
| Official Store lifecycle | Catalog, checkout, pending-payment reconciliation, download, and install paths exist | Continue end-to-end testing across payment success, pending, cancellation, failure, refund, and reinstall scenarios |
| Physical-device rendering | Asset loading and tinting are implemented | Verify badge/glyph composition, TopFrame atlas crops, TagFrame slices, wallpaper scaling, and UI glyph tinting on physical devices |

## 3. Deliberately deferred product scope

The following remain outside the implemented product scope unless explicitly approved as a product change:
- Widget engine.
- Nested folders.
- Multiple Home pages.
- News or recommendation feeds.
- Complex automation.
- A layout/behavior theme engine; the supported customization model is asset-only skins.
- Excessive gesture customization.
- AI tagging, alphabet or color search, and advanced gesture customization.

## 4. Automated tests

The repository contains unit and instrumented tests covering areas including:
- Favorite slot operations and persistence.
- Tag persistence, ordering, and normalization.
- Icon catalog loading and asset paths.
- App Drawer filtering and label sorting.
- Launcher interaction controller, popup positioning, gesture thresholds, and integration.
- Reference cleanup and app identity.
- Wallpaper validation.
- Item accessibility.
- Skin installer validation, repository behavior, and skin-related runtime behavior where covered by the current test suite.

Test presence is not proof that every user journey or device-specific behavior has been verified. Keep CI green and run focused device checks for high-risk flows.

## 5. Maintenance

Update this file whenever a feature is added, removed, or deferred. Keep implemented behavior, known verification gaps, and product intent separate. Do not describe a shipped feature as a future capability.
