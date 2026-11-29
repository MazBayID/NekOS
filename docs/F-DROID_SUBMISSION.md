# F-Droid Submission Readiness

> Status: preparation only — **NekOS has not been submitted to or approved by F-Droid**.
>
> Last checked: 2026-11-29  
> Upstream repository: https://github.com/MazBayID/NekOS  
> Application ID: `com.nekos.android`  
> Current upstream release: `1.0.0` (`versionCode = 5`)

This document tracks the work required before proposing NekOS for the official F-Droid repository. It is not an assertion that the app already meets every F-Droid inclusion requirement.

## Verified from the current source

- The upstream repository is public and contains the Android application source.
- The project declares the MIT License in the repository root.
- The app module uses application ID `com.nekos.android`, version name `1.0.0`, and version code `5` on the current `main` branch.
- The app's declared minimum Android version is API 26.
- The currently listed runtime libraries are AndroidX / Jetpack Compose components and Reorderable. Reorderable is declared under Apache-2.0 in `THIRD_PARTY_NOTICES.md`.
- The project includes third-party license texts for Reorderable and the imported Lawnicons app-filter mapping data.
- Release signing credentials are read from environment variables. They are not required to be committed to the source repository.
- The project uses Gradle Kotlin DSL, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Java 17, and Gradle 8.9 in the current CI workflow.
- The repository does not currently include a Gradle Wrapper. This is not automatically disqualifying; F-Droid build metadata selects a build toolchain. The exact F-Droid build recipe must still be validated.

## Required review before submission

- [ ] Review every runtime dependency and transitive dependency for FOSS licensing and compatibility with F-Droid inclusion policy.
- [ ] Review the Official Store, purchase, checkout, download, and installation flows. Determine whether any service dependency, proprietary component, non-free network service, or other anti-feature must be removed, disabled, or declared.
- [ ] Inspect all network requests, analytics, crash reporting, telemetry, update checks, and externally hosted assets. Document what the app contacts and why.
- [ ] Verify that all assets shipped in the APK are original or have compatible, documented licenses. Keep source and attribution records for imported mapping data; the Lawnicons snapshot currently lacks an exact upstream commit SHA.
- [ ] Confirm that the app can build entirely from the tagged source without private credentials, prebuilt binaries, or unavailable services.
- [ ] Test a clean unsigned release build using the same Gradle / Android SDK versions and task configuration that will be declared in F-Droid metadata.
- [ ] Verify whether the macrobenchmark module or any other project configuration needs to be excluded from the F-Droid build.
- [ ] Prepare the F-Droid build metadata file `com.nekos.android.yml` in the `fdroiddata` repository, using a verified tag and commit.
- [ ] Prepare Fastlane metadata under `fastlane/metadata/android/`, including accurate descriptions, icon, screenshots, and changelog.
- [ ] Run the relevant fdroidserver metadata checks and build tests before opening a merge request.
- [ ] Submit a merge request to the official `fdroiddata` repository and address reviewer feedback.

## Build and signing notes

F-Droid normally builds the app from source and signs the resulting APK with F-Droid's signing key. Do not send the upstream release keystore, signing passwords, or GitHub Actions secrets to F-Droid.

The current upstream release build can be configured without the private signing environment variables; in that case, the release APK is unsigned. This behavior must be confirmed by a clean build in the F-Droid-compatible environment before submission.

A Gradle Wrapper is not a blanket requirement for F-Droid. The metadata must declare a supported Gradle build and the exact build-server toolchain; do not add a wrapper solely on the assumption that F-Droid requires one.

## Version consistency

The current `main` source declares `1.0.0` / version code `5`. The root README and release note should agree with that release. Historical release notes, such as `docs/releases/v0.7.1.md`, should remain historical and must not be rewritten to describe the current release.

Before submission, use an immutable release tag and verify that the tag's source, version name, version code, and changelog all refer to the same release.

## Official references

- [F-Droid quick start submission guide](https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide/)
- [F-Droid inclusion policy](https://f-droid.org/en/docs/Inclusion_Policy/)
- [F-Droid build metadata reference](https://f-droid.org/en/docs/Build_Metadata_Reference/)
- [F-Droid reproducible builds](https://f-droid.org/en/docs/Reproducible_Builds/)
- [Official fdroiddata repository](https://gitlab.com/fdroid/fdroiddata)

## Important distinction

Passing a local Android build, GitHub Actions, or upstream release checks does not mean F-Droid has accepted the app. Inclusion depends on F-Droid's own source, licensing, policy, metadata, and build review.
