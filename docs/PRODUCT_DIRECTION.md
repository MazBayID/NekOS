# NekOS — Product Direction

> *A cozy space for your everyday apps.*

NekOS is a simple Android launcher for everyday use with a cozy-tech, cat-themed look. Its job is to make app access comfortable, tidy, and easy. It is not meant to be a launcher with many complex features.

This document is the product intent. For what is actually implemented, see `FEATURE_INVENTORY.md`.

## 1. Philosophy

- **Simple:** only features that are genuinely useful for general use.
- **Comfortable:** warm, calm, and not tiring to look at.
- **Easy to reach:** favorites and apps grouped by tag are quick to get to.
- **Personal:** users arrange apps and tags, and can replace the visual asset skin without changing launcher behavior.
- **Stable:** everyday reliability comes before adding features.

**Usage flow:** Home → Favorite / Tag → App Drawer → Search. Settings remains directly accessible from the Home header.

## 2. Main structure

| Part | Role |
|---|---|
| **Home Screen** | Central access point with a Favorite Grid and a Tag Rail on the right. |
| **App Drawer** | Panel rising from the bottom, about 75% of the available screen height, with app search. |
| **Tag System** | Groups apps with tags that can be created, renamed, reordered, and deleted. |
| **Settings** | Appearance, wallpaper, gesture hint, version, and app information. |

## 3. Home Screen design

- **Favorite Grid:** 15 slots in 5 columns × 3 rows at the bottom. Empty slots are allowed and are never filled automatically.
- **Tag Rail:** a vertical list of tags on the right side, with up to five visible per page. Horizontal swipes move between pages; a small page indicator and add control sit beneath the list. Tapping a tag opens its app collection in a lightweight panel. The current product limit is ten tags.
- **Wallpaper:** background presets and a custom image.
- **Gestures:** swipe up from the Home canvas or the Favorite area to open the App Drawer; long-press and drag to arrange apps and tags. Pressing Home while NekOS is open returns to a clean Home.
- Keep the Android status bar and notification shade accessible, and never block system navigation.

## 4. App behavior

- **Tap** an app to launch it.
- **Long-press and release** without moving opens the app action menu: App info, Add/Remove favorite, Uninstall.
- **Long-press and move** beyond touch slop starts a drag to reorder.
- **Uninstall** is always confirmed by Android's system UI.
- **Search** matches any part of an app name, ignoring case.
- App icons in the drawer, favorites, and tag collections are always the **original Android icons**.

## 5. Tag System

- Create, rename, reorder, move between Tag Rail pages, and delete tags (up to ten total).
- Each tag has a name (max 24 characters), a color from a small palette, and an optional semantic glyph from the active skin catalog.
- The tag badge uses the shared UI color; its glyph uses a contrast-aware foreground tint.
- Legacy icon references migrate to retained glyphs or the documented fallback without changing tag names, colors, assigned apps, or order.
- Deleting a tag always asks for confirmation.
- Assign and unassign installed apps.

## 6. Icon policy

- The bundled skin in `app/src/main/assets/skins/default/` is the runtime source for tag glyphs, UI glyphs, badge, TopFrame, TagFrame, and optional motifs. Users can import data-only skin ZIP packages, switch among installed skins, and remove user-installed skins; the bundled default skin remains protected.
- Skin images are white alpha masks; runtime applies the semantic tint with `SRC_IN`.
- Catalog JSON is the source of truth for asset names and metadata; Markdown indexes are human-readable references.
- User skins are data-only ZIP packages. They may override assets, never code, navigation, gestures, permissions, or launcher behavior.
- Missing or invalid assets fall back per-file to the bundled default skin.
- Wallpapers and Android app icons remain separate from the skin system.

## 7. Visual direction

- Cozy-tech: warm, rounded, calm, with precise spacing and restrained accent colors.
- Warm neutral backgrounds; tags use soft tinted surfaces; app icons stay native.
- Animations are short and purposeful and must never slow down launching an app.
- Use UI icon assets selectively rather than decorating every surface.
- Branding: the debug APK uses `app/src/debug/res/drawable-nodpi/app_logo.webp`; release branding, startup wordmark, wallpapers, and the Home secondary wordmark remain separate from skin assets.

## 8. Settings scope

Settings stays small and simple:

1. **Appearance:** Home background presets.
2. **Wallpaper:** choose or remove a custom image.
3. **Home behavior:** show the App Drawer gesture hint again.
4. **About:** version, license, and repository link.

## 9. Features NekOS deliberately leaves out

To protect its focus, NekOS does not add:

- A widget engine.
- Nested folders.
- Multiple Home pages.
- News or recommendation feeds.
- Complex automation.
- A layout or behavior theme engine; NekOS uses an asset-only skin contract instead.
- Too many gestures.

Also deferred: AI tagging, alphabet or color search, and advanced gesture customization. Revisit these only through an explicit product decision.

## 10. Development priorities

NekOS 1.0.1 is the current released baseline; it is a maintenance update over the 1.0.0 visual baseline. Do not describe the 1.0.0 reskin as an unfinished migration. Future work should remain focused on everyday reliability:

1. Verify skin import, activation, fallback, and deletion on physical devices and across supported Android versions.
2. Verify bundled skin assets and renderer geometry on physical devices.
3. Keep app refresh, search, gestures, and drag-and-drop stable across supported Android versions.
4. Preserve tag data during upgrades and skin changes.
5. Keep wallpapers and native Android app icons independent from skins.
6. Document the existing Android backup behavior or make an explicit product decision about it.

## 11. Design principles

- Gesture discovery is subtle but not cryptic; hints are dismissible.
- Use stable identifiers (package name plus profile) for saved assignments and handle uninstalled apps gracefully.
- Build and verify the core flow before any customization.
- Add something only if it truly improves everyday comfort. If a feature does not help users reach and manage their apps more easily, leave it out.
