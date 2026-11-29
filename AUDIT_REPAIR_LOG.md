# NekOS Repair Log

Last updated: 2026-11-29

## Workflow
One repair at a time: inspect current source -> make the smallest targeted change -> build and run relevant tests -> record commit and result -> proceed only after verification.

## Stage 1 scope — image and asset pipeline

- Keep visual assets as files under Android resources; Kotlin should reference resource IDs rather than embed pixel arrays or hand-written bitmap data.
- Preserve original source artwork. Add build-time optimization/conversion only where format and visual content permit it; do not blindly convert transparent artwork, spritesheets, or assets whose sharp edges require lossless storage.
- Decode raster artwork near its rendered pixel size before recoloring or caching. Keep full source dimensions only for artwork that relies on fixed source coordinates or needs the full display resolution.
- Right-size the startup logo separately and verify its visual quality.

## Repair queue

| # | Task | Status | Completion evidence | Next |
|---|---|---|---|---|
| 1 | Optimize Tag icon decoding | IMPLEMENTED — build, unit tests, and lint pass | Commit `2a62f586`; CI #520 passed APK build, unit tests, and lint with the current source. | Visual verification on device remains outstanding |
| 2 | Optimize UI artwork decoding/recoloring | IMPLEMENTED — build, unit tests, and lint pass | CI #520 passed APK build, unit tests, and lint with the current source. Small UI icons target 128 px; title artwork and coordinate-based frames retain up to 512 px. | Visual verification on device remains outstanding |
| 3 | Right-size startup logo bitmap | IMPLEMENTED — build, unit tests, and lint pass | CI #520 passed APK build, unit tests, and lint with the current source. Original PNG remains untouched; decoding is off the main thread with a 1280 px maximum dimension. | Visual verification on device remains outstanding |
| 4 | Harden background lifecycle cleanup for transient gestures/overlays | IMPLEMENTED — build, unit tests, lint, and emulator UI tests pass | Commit `173176ab` resets drawer state, cancels active drags, rolls back incomplete Favorite/Tag reorder operations, clears temporary action overlays, and keys Home `pointerInput` to `backgroundSignal`. The missing parameter forwarding was fixed in `40ccee0`. CI #520 passed APK build, unit tests, lint, and emulator UI tests. | Verify the reported background/resume symptom on a physical device |
| 5 | Harden icon cache/catalog validation | IMPLEMENTED — build, unit tests, and emulator instrumentation pass | Commits `57d36c6`, `f893865`, `ba9899c`, `c56eefe`, `39d636f`, and `87b8c6e`. Disk icon dimensions are checked before and after decode; catalog equality includes density; entries and asset paths are validated for completeness and uniqueness. Current 100-entry JSON index has no invalid entries or duplicate IDs/paths. | Physical-device cache/catalog behavior remains unverified |
| 6 | Repair CI lint issue | IMPLEMENTED — lint passed | Commit `6209c78` replaces the invalid `fillMaxWidth(1.02f)` with full width plus a 1.02x graphics-layer scale anchored at the start, preserving the intentional visual bleed. CI #520 `lintDebug` passed. | Keep lint in CI |
| 7 | Build-time resource asset optimization | REVIEWED — native pipeline retained; raw catalog asset conversion deferred pending benchmark | AAPT2 already compiles and crunches PNG resources; release PNG crunching is enabled by default. The 100 icon PNGs under `src/main/assets` total about 12.44 MiB and are not AAPT2 drawable resources. WebP lossless is a possible candidate, but conversion is deferred until file-by-file pixel/alpha and size comparisons can prove a benefit without visual regression. | Benchmark lossless WebP against the original catalog icons before any conversion; keep originals unchanged |
| 8 | Android app archiving lifecycle | REVIEWED — Android 15+ path already supported by LauncherApps catalog; no safe code change indicated | Current `loadLaunchableApps()` uses `LauncherApps.getActivityList()`; Android's archived apps are exposed as displayable launcher entries through LauncherApps. Those entries therefore remain in `installedAppIds`, so Favorite/Tag cleanup retains them. Tapping the archived launcher entry follows Android's unarchive flow. Android 14 Play auto-archive is store/device dependent and needs physical-device validation; it is not equivalent to the Android 15 platform archive API. | Verify archive → visible in NekOS → tap to restore → Favorite/Tag retained on an Android 15 device; separately test Play auto-archive on Android 14 if available |
| 9 | Package replacement and profile lifecycle | IMPLEMENTED — automated verification passed | Android documents that an update is reported through `onPackageChanged`, while a package removed during update also uses `onPackageChanged` rather than `onPackageRemoved`. NekOS already refreshes the catalog from that callback. Profile removal now prunes persisted temporary/suspended markers by checking whether each profile serial still resolves, including when the removed `UserHandle` already returns serial `-1`. Added a unit test for retaining existing-profile markers and dropping deleted/malformed entries. CI #1398 passed unit tests, lint, APK builds, and emulator UI tests on 2026-11-29. | Physical-device verification of update, profile quiet-mode off/on, and profile deletion |

## Completed
- Initial source-level audit and prioritization: completed 2026-11-23.
- Repairs 1–3: bounded icon/artwork decoding and startup logo downsampling are implemented; CI #520 passed APK build, unit tests, lint, and emulator UI tests. Physical-device visual verification remains outstanding.
- Repair 6: the existing width-range lint error is fixed without removing the intentional logo bleed; CI #520 lint passed.
- Stage 7 review: confirmed AAPT2 is already the build-time PNG resource compiler/cruncher for `res` assets. No duplicate custom crunch task was added. A local lossless WebP benchmark script is available; no icon source assets have been changed. Commit `5014446` documents Termux's native `python-pillow` package so the benchmark setup does not unnecessarily attempt a slow Pillow source build.
- Stage 2 lifecycle audit — Android app archiving: source review completed 2026-11-24. No production code change was made because the Android 15+ platform path is already handled by the existing LauncherApps catalog flow. This is a source/API compatibility finding, not a physical-device test result.

- Stage 3 lifecycle audit — Package replacement and profile lifecycle: Android callback semantics reviewed 2026-11-24. Package updates are delivered through `onPackageChanged`; NekOS already refreshes the catalog there, while actual removals clear availability markers. Hardened profile-removal cleanup so persisted temporary/suspended markers for deleted profiles are pruned even if the removed `UserHandle` no longer maps to a serial number. Added a focused unit test; build and tests have not yet been run.

## References
- Android Developers, Optimize bitmap images in Jetpack Compose: https://developer.android.com/develop/ui/compose/graphics/images/optimization
- Android Developers, Loading Large Bitmaps Efficiently: https://developer.android.com/topic/performance/graphics/load-bitmap.html
- Android Developers, BitmapFactory.Options / inSampleSize: https://developer.android.com/reference/android/graphics/BitmapFactory.Options
- Android Developers, Modifier.pointerInput: https://developer.android.com/reference/kotlin/androidx/compose/ui/input/pointer/pointerInput.modifier
- Android Developers, AAPT2 resource compilation and PNG crunching: https://developer.android.com/tools/aapt2
- Android Developers, Convert images to WebP (lossless support and alpha-channel considerations): https://developer.android.com/studio/write/convert-webp
- Android Developers, Optimize build speed / WebP trade-offs: https://developer.android.com/build/optimize-your-build
- Android Developers, optimized resource shrinking (AGP 8.12+): https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- Android Developers, PackageInstaller.requestArchive / requestUnarchive: https://developer.android.com/reference/android/content/pm/PackageInstaller
- Android Developers, LauncherApps.getActivityList: https://developer.android.com/reference/android/content/pm/LauncherApps
- Android Developers, LauncherApps.Callback: https://developer.android.com/reference/android/content/pm/LauncherApps.Callback
- Android Developers, PackageManager.MATCH_ARCHIVED_PACKAGES: https://developer.android.com/reference/android/content/pm/PackageManager#MATCH_ARCHIVED_PACKAGES
- Google Play Help, Archive unused apps on Android: https://support.google.com/android/answer/15523443
- Android Developers Blog, Reduce uninstalls for your app with auto-archive: https://android-developers.googleblog.com/2023/04/reduce-uninstalls-for-your-app-with-auto-archive.html

- Android Developers, LauncherApps.Callback package update/removal semantics: https://developer.android.com/reference/android/content/pm/LauncherApps.Callback
- Android Developers, UserManager.getSerialNumberForUser / getUserForSerialNumber: https://developer.android.com/reference/android/os/UserManager
- Android Developers, managed profile available/unavailable/removed broadcasts: https://developer.android.com/reference/android/content/Intent

## CI efficiency pass — 2026-11-23
- [x] Android CI: use `gradle/actions/setup-gradle@v6` enhanced cache (the default) instead of basic cache. NekOS is a public repository, so the enhanced cache is available without a paid private-repository entitlement.
- [x] Android CI: ignore documentation-only changes (`**/*.md`, `docs/**`, `.gitignore`) on push and pull requests; Android resources and source remain covered.
- [x] Android CI: retain the existing branch-scoped concurrency cancellation and Ubuntu runner.
- [x] Android CI: reduce the generous 60-minute job timeout to 35 minutes; this still leaves room for Android emulator startup and Compose UI tests.
- [x] Android CI: remove `--no-daemon` from both Gradle invocations so the job can reuse its Gradle daemon between build/test and emulator test steps.
- [x] Release: switch to enhanced Gradle cache, reduce timeout to 35 minutes, and restore default shallow checkout because release validation only compares the tag name with app version; no git history is used.
- [x] Keep build, unit tests, and lint in one runner/job. Splitting them into parallel runners would duplicate JDK/SDK setup and Gradle configuration/cache work, increasing total billed minutes. No matrix is used, so `fail-fast` is not applicable.
- [x] CI #520 completed successfully: APK build, unit tests, lint, Compose UI tests on Android emulator, and debug APK artifact upload all passed.
- References: GitHub Actions dependency caching and workflow syntax; Gradle Actions setup-gradle v6 documentation.


## Stage 4 — Pre-release memory and performance audit (2026-11-29)

### Verified baseline
- Branch baseline: `main` commit `70950e85e06249eca0344c444ba5f76d3f928953`.
- CI run #1398 passed: debug/release APK builds, unit tests, lint, and Compose UI tests on an API 35 emulator.
- The CI release-candidate artifact contains an unsigned APK of 6,048,822 bytes (about 5.77 MiB). This is the current comparison baseline, not a signed public release.
- The packaged app icon map contains 15,343 package entries (699 full-artwork mappings and 14,644 glyph-only mappings). The JSON is 2.73 MB uncompressed and compresses to about 289 KiB in the APK. The 699 full icons are already 96×96 WebP; no resizing/conversion is justified.
- Startup logo is animated WebP at 640×360 with 30 frames; preserve the animation and current source unless profiling demonstrates a measurable cost.

### Audit findings
1. **High — Compose-held artwork survives cache trimming.** App icon, Tag icon, and wallpaper state already have explicit invalidation paths. However, `SkinUiIcon`, `rememberThemedUiArtwork`, `rememberDialogMotifBrush`, `TopFrame`, and the Home Tag frame retain `ImageBitmap`/Brush references in Compose state keyed only by skin generation. Clearing `SkinAssetResolver` and `UiArtworkColorizer` caches does not release those references. Add one shared artwork-memory generation/enable state and invalidate these composables on trim; reload only after the launcher resumes.
2. **High — Official Store preview image loading is unbounded.** `OfficialStorePreview` uses `URL.openStream()` without explicit connection/read timeouts, response-size limit, image-dimension validation, or downsampling. Store rows are composed in a regular `Column` via `forEach`, so multiple previews can load concurrently and each image is decoded at its original size. Add bounded network reads, dimension checks, target-size decoding, cancellation/disconnect handling, and a concurrency limit.
3. **Medium — Installed-skin badge work runs on the main thread.** The Skins settings page reads manifests, scans the skins directory for each custom skin, and decodes badge images inside `remember`. Move lookup/decode to IO, bound decoded dimensions, and resolve each skin directory once per inventory refresh.
4. **Medium/low — Icon pack manifest is parsed twice.** `AppIconPackRepository` parses the 2.73 MB `app_icon_map.json` once for its 15,343-entry map and again for `defaultGlyph`. Parse shared metadata once and retain only the needed values.
5. **Review only — Cache concurrency and aggregate budget.** `IconCatalogRepository.loadBitmap` is synchronized across decode/composition despite a two-permit picker semaphore; several `SkinAssetResolver` instances also own independent 8 MiB LRU caches. Measure before changing lock strategy or cache sizes; do not reduce cache budgets blindly.
6. **No source-level defect found — Existing bounded caches and decode paths.** App icon RAM cache is catalog-sized and capped at 24 MiB; icon disk cache is capped at 32 MiB; Tag/UI artwork caches are bounded; wallpapers are sampled to at most 2048 px and cleared on trim. Preserve these limits pending runtime profiling.

### Repair order
- [x] P1: Add shared artwork memory invalidation on trim/resume; applied to app-independent artwork states, Store previews, and skin badges; focused lifecycle test added (CI run #1409 passed).
- [x] P1: Harden Official Store preview fetching/decoding with trusted HTTPS bucket validation, a 2 MiB byte cap, source dimension checks, 256 px sampling, 8-second timeouts, cancellation/disconnect handling, two-request concurrency, and viewport-only loading (CI run #1409 passed).
- [x] P2: Move installed-skin inventory refreshes and badge decoding to IO; replace per-badge full-directory scans with safe direct directory lookup; load the Tag icon catalog on IO (CI run #1409 passed).
- [x] P2: Parse the app icon map once and reuse its default-glyph metadata (CI run #1409 passed).
- [x] P3: No blind cache-budget or lock changes; defer aggregate cache/lock tuning until physical-device profiling provides evidence.
- [x] Final automated verification: CI run #1409 passed unit tests, lint, Debug/Release APK builds, and Compose UI tests on an API 35 emulator.
- [x] Final APK comparison: extracted `app-release-unsigned.apk` is 6,048,822 bytes, exactly matching the baseline (0-byte / 0% change). The GitHub Actions artifact ZIP itself is 5,646,058 bytes; this compressed archive size is not the APK size.

### Implementation status
- Changes are isolated in draft PR #116: https://github.com/MazBayID/NekOS/pull/116.
- Latest branch head `d466e44464622892055fd97f9bab4dee90e53d82` passed CI run #1409: build, unit tests, lint, and emulator UI tests all succeeded.
- Release APK size is unchanged from baseline: 6,048,822 bytes.
- At the time this snapshot was written, PR #116 was still open and draft; it was merged later as recorded in the reconciliation section below.

### Audit limitation
This is a source, automated-test, emulator, and build-artifact audit. No physical Android device or Android Studio memory profiler is attached to this session, so peak PSS/RSS, frame timing, cold-start duration, and real-device low-memory behavior have not been measured. No runtime memory/CPU improvement is claimed without those measurements.

## Documentation reconciliation — 2026-11-29

- Corrected the earlier PR #116 status above: GitHub confirms PR #116 was **merged** into `main` on 2026-11-29. Merge commit: `660f4e369fff9e750554c67c654ad879be06c203`. The old statement that it remained open/draft is historical and superseded by this correction.
- The merged PR contains the memory/performance work described in its summary. The PR's final state is closed and merged; do not interpret the earlier draft snapshot as current branch status.
- CI run #1398 is the pre-PR baseline. CI run #1409 is the later PR-head verification cited by the audit; retain the distinction rather than treating the two runs as contradictory.
- Physical-device profiling and visual verification remain outstanding where explicitly listed. Passing emulator/build tests is not a claim of measured real-device memory or frame-time improvement.
