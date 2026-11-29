# NekOS

<p align="center">
  <img src="main_assets/branding/nekos_tagline.png" alt="NekOS" width="300">
</p>

<p align="center">
  <em>ニャーフェクトリー ミニマル</em>
</p>

<p align="center">
  <em>A cozy space for your everyday apps.</em>
</p>

NekOS is a simple Android launcher with a cozy-tech, cat-themed look. It brings everyday apps together through a small Favorite Grid, colorful Tag groups, and a searchable App Drawer—without turning the Home Screen into a complicated dashboard.

The goal is simple: **make your apps comfortable to find, organize, and open.**

## Download

**Latest release: [NekOS 1.0.1](https://github.com/MazBayID/NekOS/releases/tag/v1.0.1)**

- [Download the APK](https://github.com/MazBayID/NekOS/releases/download/v1.0.1/app-release.apk)
- [Download the SHA-256 checksum](https://github.com/MazBayID/NekOS/releases/download/v1.0.1/app-release.sha256)
- [Read the 1.0.1 release notes](docs/releases/v1.0.1.md)

To verify the downloaded APK, compare its SHA-256 digest with the value in the checksum file.

## Screenshots

The screenshots below show the NekOS 1.0.0 interface. They are retained as historical product screenshots; the current release is NekOS 1.0.1 (because v1.0.1 only updates the back button on the home page, so the appearance of v1.0.0 and v1.0.1 is no different).

<p align="center">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss1.webp" alt="NekOS 1.0.0 Home screen with visible Tags" width="32%">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss2.webp" alt="NekOS 1.0.0 Home screen with hidden Tags" width="32%">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss3.webp" alt="NekOS 1.0.0 Home screen with hidden Tags and alternate app icon colors" width="32%">
</p>
<p align="center">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss4.webp" alt="NekOS 1.0.0 App Drawer" width="32%">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss5.webp" alt="NekOS 1.0.0 Launcher Theme settings" width="32%">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss6.webp" alt="NekOS 1.0.0 Launcher Theme settings, second screen" width="32%">
</p>
<p align="center">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss7.webp" alt="NekOS 1.0.0 Launcher settings" width="32%">
  <img src="https://raw.githubusercontent.com/MazBayID/NekOS/main/user_screenshot/v1.0.0/ss8.webp" alt="NekOS 1.0.0 Tag manager" width="32%">
</p>

## Features

- **Favorite Grid** — 15 slots arranged in a 5 × 3 grid. Keep frequently used apps on Home.
- **Tag Rail** — create, rename, reorder, and delete app groups. Choose a color and an optional icon, then assign installed apps to each tag.
- **App Drawer** — browse launchable apps with their original Android icons.
- **App Search** — find apps by any part of their name, without case sensitivity.
- **App Actions** — open App info, add or remove favorites, and request uninstall through Android's system interface.
- **Personal appearance** — choose a built-in Home background or use a custom wallpaper.
- **Skin System** — import skin packages from ZIP files, switch between installed skins, and remove skins you no longer use. The built-in skin provides the default visual assets.
- **Official Skin Store** — browse the online skin catalog and install available skins. Paid skins use the Store checkout and entitlement flow.
- **Multi-profile awareness** — app entries are identified by app and Android profile, helping keep work or other profiles distinct.

For implementation-level details and current limitations, see the [Feature Inventory](docs/FEATURE_INVENTORY.md).

## How it works

| Area | Interaction |
| --- | --- |
| Open an app | Tap its icon |
| Open app actions | Long-press an app |
| Rearrange favorites | Long-press, then drag |
| Open the App Drawer | Swipe up from the Home canvas or Favorite area |
| Search apps | Type in the App Drawer search field |
| Open a Tag | Tap the Tag |
| Manage a Tag | Use its handle to open Tag actions |
| Return to Home | Press the Android Home button; Back closes the current layer and stays on Home when already at the root |

## Design philosophy

NekOS intentionally favors a focused everyday experience:

- **Simple:** only keep features that help with everyday app access.
- **Comfortable:** warm, calm colors and rounded surfaces.
- **Personal:** arrange favorites, tags, and the Home appearance.
- **Predictable:** familiar Android interactions and system UI for sensitive actions.
- **Stable:** reliability comes before adding more features.

NekOS is not intended to become a feature-heavy launcher. It deliberately avoids a widget engine, nested folders, multiple Home pages, news feeds, complex automation, and an elaborate theme system. Read [Product Direction](docs/PRODUCT_DIRECTION.md) for the design boundaries.

## Project status

- **Source version:** 1.0.1 (versionCode 6)
- **Latest published APK:** 1.0.1 (versionCode 6)
- **Application ID:** `com.nekos.android`
- **Platform:** Android 8.0 (API 26) and newer
- **Target SDK:** 35
- **Status:** in active development
- **Latest release notes:** [NekOS 1.0.1](docs/releases/v1.0.1.md) · [Previous release: 1.0.0](docs/releases/v1.0.0.md)

The feature list describes what is implemented in the source on `main`; it does not mean every interaction has been verified on every Android device. Automated tests and emulator checks do not replace physical-device testing.

## Build

### Android Studio

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle sync to finish.
4. Run the `app` configuration on an Android device or emulator.

The project uses Kotlin, Jetpack Compose, Android Gradle Plugin 8.7.3, Gradle 8.9 in CI, and Java 17. This repository does not currently include a Gradle Wrapper; use a compatible local Gradle installation or Android Studio's configured Gradle distribution.

### Termux

Termux builds may need a local AAPT2 override. Keep this machine-specific setting in `$HOME/.gradle/gradle.properties`, not in the repository:

```properties
android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2
```

Adjust the path only if AAPT2 is installed elsewhere. See [Building NekOS](docs/BUILDING.md) for additional notes.

## Repository map

- `app/` — Android application source, resources, and bundled runtime assets.
- `main_assets/branding/` — logos and project visuals.
- `main_assets/icon_pack-v2/` — source icon pack, application icon mappings, catalogs, and related tools.
- `app/src/main/assets/skins/default/` — default skin assets bundled with the application.
- `nekos_skin_kit/` — skin format, default-skin reference, authoring tools, validation tools, and creator documentation.
- `user_screenshot/` — screenshots used in this README.
- `docs/FEATURE_INVENTORY.md` — implementation status and known gaps.
- `docs/PRODUCT_DIRECTION.md` — product goals and intentionally excluded features.
- `docs/BUILDING.md` — build environment notes.
- `THIRD_PARTY_NOTICES.md` — third-party software attributions and license details.

## License

NekOS is released under the [MIT License](LICENSE). Third-party dependencies retain their respective licenses; see [Third-Party Notices](THIRD_PARTY_NOTICES.md).

## Support

To keep the fuel running this little car,
I need a little Ko-fi. 😁
You can support me on ☕[Ko-fi](https://ko-fi.com/mazbayid)
