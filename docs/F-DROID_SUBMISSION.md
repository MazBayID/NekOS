# F-Droid Submission Readiness

> Status: preparation only — NekOS has **not** been submitted to or approved by F-Droid.
>
> Audit date: 2026-11-29  
> Upstream repository: https://github.com/MazBayID/NekOS  
> Application ID: `com.nekos.android`  
> Current upstream release: `1.0.1` (`versionCode = 6`)  
> Audit branch: `fdroid/variant-preparation`

This document records the current repository audit and the agreed preparation direction. It is not a claim of F-Droid compliance or approval.

## Agreed edition strategy

NekOS will have two Gradle product flavors:

- **regular** — preserves the current upstream APK behavior, including Official Skin Store, checkout, payment providers, Supabase catalog/API, and official skin package downloads.
- **fdroid** — excludes the Official Store, payment UI and transaction logic, Supabase client/backend calls, and Store-only preview downloads. Local skin ZIP import, validation, installation, selection, and removal remain available.

The F-Droid build must not merely hide the Store entry point. Store network code and its runtime call paths must be absent from the F-Droid variant. The merged F-Droid manifest must also be checked to ensure that it does not request `android.permission.INTERNET` unless a separately justified F-Droid feature requires it.

Both flavors are intended to retain the application ID `com.nekos.android`. The F-Droid flavor is the only flavor to be declared in the F-Droid build metadata. The two APKs therefore are alternatives, not side-by-side installations. F-Droid's signing key will normally differ from the upstream release key, so users switching an existing regular installation to the F-Droid-signed package may need to uninstall the former first; this can remove app data unless it is backed up.

## Audit findings (read-only inspection)

### Build configuration

- Application ID: `com.nekos.android`.
- Current source version: `1.0.1`, version code `6`.
- Minimum SDK: API 26; target and compile SDK: 35.
- Android Gradle Plugin: 8.7.3; Kotlin: 2.0.21; Java: 17; CI uses Gradle 8.9.
- The app module currently has no product flavors. The build configuration must be extended before a flavor-specific F-Droid build can be declared.
- The repository does not include a Gradle Wrapper. This is not automatically a blocker; the F-Droid build metadata must declare and validate a compatible build toolchain.
- The existing release workflow builds and signs the current single release variant. It does not yet build or test an F-Droid flavor. After flavors are introduced, release tasks and APK paths must explicitly target `regularRelease` so the published APK keeps its current Store behavior.
- The `:macrobenchmark` test module targets `:app` and currently has no product flavors. Android's macrobenchmark guidance requires matching flavor dimensions when the target app has product flavors, so this module and the `:macrobenchmark:assembleBenchmark` CI task must be adjusted deliberately rather than assumed to keep working.

### Store and network boundary

The current Store is not isolated in a single screen or class:

- `OfficialSkinStoreClient.kt` calls a Supabase Edge Function and Supabase Storage, sends the Android ID, handles catalog/ownership/purchase/status/cancellation/download requests, and installs downloaded skin archives.
- `NekOSRoot.kt` owns Store state and invokes pending-payment reconciliation when the launcher resumes. It also calls the Store client for catalog refresh, purchase, cancellation, payment checks, and installation.
- `NekOSSettingsDialog.kt` contains the Store page, Store action buttons, and remote preview loading.
- `OfficialSkinPreviewLoader.kt` downloads Store preview images.
- `PaymentProviderDialog.kt` exposes payment-provider selection.
- `MidtransCheckoutDialog.kt` contains Midtrans WebView checkout and PayPal browser handoff.
- Store-specific unit tests currently live in the shared `app/src/test` source set and will need to be moved to the regular flavor test source set or otherwise isolated when Store implementation files are moved.
- The main manifest currently declares `android.permission.INTERNET`.

This means removing only the Store card from Settings would be insufficient. The flavor boundary must cover the background reconciliation path, checkout UI, remote preview loading, all Store-related UI/network code, and Store-specific tests.

The local `SkinInstaller` is a separate, archive-validation and installation path used for importing local skin ZIP files. It is not the Supabase downloader and should remain available in the F-Droid flavor.

### Dependencies and licensing

- The project declares the MIT License.
- The currently declared runtime dependencies are AndroidX / Jetpack Compose components and Reorderable 3.1.0. Reorderable is documented as Apache-2.0.
- The imported Lawnicons app-filter mapping data is attributed to Apache-2.0, but the exact upstream commit SHA was not preserved. This provenance gap must be resolved or the affected imported data replaced before submission.
- The app packages the `main_assets/icon_pack-v2` directory through its Gradle asset source set. Its README documents the icon catalog and describes bespoke and monogram artwork, but does not state an explicit asset license or provide source provenance for every artwork item. This needs a clear license/provenance record.
- The app also packages the default skin assets under `app/src/main/assets/skins/default`, interface artwork under Android resources, and the Outfit font. The Outfit font has an SIL Open Font License 1.1 text in the repository; the remaining artwork still needs a source/license review.
- The full asset inventory has not yet been verified. Every shipped image, icon, font, animation, wallpaper, and other non-code asset still needs a source/license review.
- This pass did not identify a declared Firebase, analytics, or advertising dependency in `app/build.gradle.kts`; this is not a substitute for a complete transitive-dependency and source scan.

### Documentation consistency

The app source is already at 1.0.1 / version code 6, but the README still says the latest published APK is 1.0.0 / version code 5. The 1.0.1 release note also still contains the pre-publication placeholder even though the GitHub Release now contains the signed APK and checksum. These records must be synchronized before the submission proposal is opened.

## Readiness status

| Area | Current status | Remaining work |
| --- | --- | --- |
| Public source and app identity | Present | Preserve the existing application ID and release history |
| Regular APK behavior | Existing release | Keep its Store and signing path unchanged |
| F-Droid flavor | Not implemented | Add and isolate the flavor; update CI and macrobenchmark variant matching |
| Store/network exclusion | Not complete | Remove Store code paths from F-Droid, including resume reconciliation and checkout |
| Local skin import | Existing implementation | Verify it still works in the F-Droid build |
| Manifest permissions | INTERNET is in main manifest | Verify flavor-specific merged manifest |
| Dependency licensing | Partial | Check full dependency tree and build-time tools |
| Artwork/font licensing | Incomplete | Establish icon-pack and remaining artwork provenance/licenses |
| F-Droid build recipe | Not created | Add `com.nekos.android.yml` using an immutable source commit |
| Fastlane metadata | Not complete | Prepare descriptions, icon, screenshots, and changelog |
| F-Droid build validation | Not run | Test with fdroidserver/buildserver |
| Submission | Not submitted | Open fdroiddata merge request only after checks pass |

## Staged preparation plan

1. **Documentation and audit record:** keep this audit current and reconcile stale release documentation.
2. **Flavor architecture:** isolate the Official Store behind flavor-specific source code so the regular APK remains unchanged and the F-Droid APK has no Store/backend implementation.
3. **Build and regression checks:** build both variants; test Store behavior in regular; verify no Store UI, network calls, INTERNET permission, or transaction code in F-Droid; verify local skin import and core launcher features in both.
4. **License and asset review:** establish provenance and compatible licenses for all shipped content and dependencies.
5. **F-Droid metadata:** prepare the recipe and Fastlane metadata from an immutable tagged source commit.
6. **F-Droid validation and submission:** run fdroidserver checks/builds, then open a merge request to the official fdroiddata repository and address maintainer feedback.

## Official references

- [F-Droid Inclusion Policy](https://f-droid.org/en/docs/Inclusion_Policy/)
- [F-Droid Build Metadata Reference](https://f-droid.org/en/docs/Build_Metadata_Reference/)
- [F-Droid Submission Quick Start](https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide/)
- [F-Droid Reproducible Builds](https://f-droid.org/en/docs/Reproducible_Builds/)
- [Official fdroiddata repository](https://gitlab.com/fdroid/fdroiddata)

## Important distinction

A successful Android or GitHub Actions build does not mean F-Droid has accepted the app. Inclusion depends on F-Droid's independent source, license, build, metadata, and policy review.
