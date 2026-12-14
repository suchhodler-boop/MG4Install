# Validation — version 1.4.0

- Feed-parser regression suite passes.
- 21 firmware, evidence and ranking checks pass.
- 20 updater/feed checks pass: supplemental sources offline, case-insensitive deduplication, upstream-description preservation, idempotent merge, newer-version comparison, stable HTTPS release URL restrictions, checksum format, matching signing identities, wrong package/signature/version rejection.
- Android instrumentation exercised actual signed APK metadata against the installed 1.3.0 emulator app: accepted the same-signed 1.4.0 upgrade; rejected same version, car package mismatch and expected-version mismatch.
- Both car and emulator builds pass apksigner verification.
- Emulator smoke checks at 1920 × 720: 29 catalog entries, larger fullscreen UI, Updates settings with automatic checks enabled and automatic installation disabled by default, retained preferences and package-replaced status.
- Previous 1.3.0 validation completed a real MG4-HVACFloat v0.5.4 download and Android installation. Compatibility warnings remain advisory.

## Limits

The Android test uses a separate emulator package and does not verify OEM system-UID installation, SWI detection, vehicle functionality or dock behavior on the actual car. Automatic checks run when the app opens, not as a continuous background daemon. A future car self-update still needs validation on compatible hardware. GitHub API limits and availability can affect live metadata.

All task emulator files and bounded logs are kept in the project scratch directory on E:. Test-owned emulators are shut down after validation.

## Version 1.4.1 — reader loading

- Reader opens immediately with a spinner and loading message, and replaces its own content on completion.
- Android device regression: 17 checks passed covering rapid repeated taps, one window/request, cancellation, stale-result rejection, same-window completion, error feedback and Retry.
- Test holds the network worker before repeated taps so loading and cancellation checks do not depend on connection speed. Live requests verify the completion and missing-repository error paths.
- Run `build.ps1 -Emulator`, install the emulator APK, then run `test-reader.ps1` against the isolated test device. Android's asynchronous dismissal callback is allowed to complete before inspecting cancellation state.
- Existing parser, firmware/ranking and updater/feed regression checks pass. Signed car and emulator builds pass APK signature verification.

## Version 1.4.2 — Rivela360 source

- Added andneg7/rivela360-mg4 to supplemental sources used by both live and saved feeds.
- Parser suite, 21 firmware/ranking checks and 23 updater/feed checks pass, including Rivela360 case-insensitive deduplication, upstream description preservation and unverified SWI165 status.
- Reviewed upstream README and all 11 published release-note entries on 1 December 2026. APK discovery inputs verified: default GitHub non-prerelease v2.11-beta9; opt-in prerelease v2.70-beta6. Upstream still describes the app as experimental.
- Car APK built and passed signature verification. No camera functionality or car installation test was performed for this catalog-only change.

## Version 1.4.3 — EVSuite sources

- Added the five sources from malys/MG4Install's add-evsuite-apps branch while preserving all three existing supplements.
- Parser suite, 21 firmware/evidence/ranking checks and 42 updater/feed checks passed, including mixed-case duplicate prevention and upstream description preservation for each addition.
- Verified stable releases containing APKs: EVTasker v2.25.0, EVABRPUploader v2.4.1, EVChargePilot v0.3.0, EVLauncher v2.9.1 and EVSwipe v3.1.1 on 1 December 2026.
- Reviewed the four newly listed projects' READMEs; they remain unverified for SWI165. Existing EVTasker evidence/version checks are unchanged. Installation warnings remain advisory.
- Car APK built and passed signature verification. No vehicle functionality or car installation test was performed for this catalog-only change.

## Version 1.4.4 — persistent project compatibility

- Reproduced on the Android emulator with SWI165 selected and current release tags: version 1.4.3 placed zero of the five projects in the documented-support group. Four former entries were downgraded by the exact-tag check, and MG4Zorst still had an outdated unverified entry.
- Rechecked current project READMEs and latest release notes on 1 December 2026. The four existing projects still document SWI165; MG4Zorst now explicitly documents SWI165 and SWI69. Project grouping remains SWI165-specific; exact APK review remains separate.
- Emulator regression: seven checks passed for five grouped projects, all three sort modes, a future release, unverified future APKs and other-firmware separation. Before/after screenshots were visually inspected at 1920x720. Fixtures use current GitHub tags with controlled metadata; they do not test vehicle firmware detection or physical app behavior.
- Parser tests, 32 firmware/evidence/ranking checks, 42 updater/feed checks and 17 Android README-reader checks passed. Car APK passed signing verification.
- Run build.ps1 -Emulator and install that APK, then test-compatibility.ps1. For deterministic reproduction, disable emulator networking during this fixture test; enable it again for test-reader.ps1. Expected=0 documents the pre-fix behavior on 1.4.3.

## Version 1.5.0 — live GitHub firmware evidence

- Removed the compiled repository verdict list and compatibility-review.json. Compatibility now derives from fetched README and stable-release text for the detected or manually selected firmware; no package contains per-project compatibility decisions.
- Live Android emulator integration passed 26 checks, fetching all 34 catalog repositories successfully from GitHub. No substituted README or release-note fixtures were used. Public release-page fallback was exercised under API rate limiting, including releases with no notes and projects with no releases.
- Verified MG4Zorst support for SWI165 and SWI69, and unverified status for SWI133; MG4Control's live compatibility table supports multiple firmware selections. Verified grouping in all three sort modes, evidence timestamps/sources, cache serialization, and unverified status for an unfetched beta.
- A real emulator network-off refresh changed previously supported MG4Zorst to unverified with a fetch error. Networking was restored. Final screenshots for SWI165, SWI69, SWI133 and offline status were visually inspected at 1920x720.
- Parser suite, 32 firmware/evidence/ranking checks and 42 updater/feed checks passed. Tests cover explicit support, restrictions, uncertain statements, ignored code/comments/feature fixes, removed support and expired evidence. Signed emulator and car APKs passed signature verification.
- Live parsing is conservative. Current runs grouped three projects for SWI165, four for SWI69 and two for SWI133. Historical manual judgments are not preserved; unsupported phrasing or feature-only evidence remains unverified. This is upstream-document parsing, not testing vehicle functionality or firmware detection on physical hardware.
- Scratch evidence and screenshots stayed under the project on E:. Emulator logs stayed below 10 MiB; the task emulator and isolated ADB server were stopped after validation.

## Version 1.5.1 — contextual support and faster refresh

- Added header-aware firmware/status tables, explicitly listed firmware-family members in single-APK installation tables, and documented capability scopes for firmware-adaptive apps with runtime filtering. No repository allowlists or shipped verdicts were introduced.
- Required live gate passed: EVTasker and HVAC-Clima-MG4 both had freshly fetched README/release evidence and appeared in the first SWI165 group in all three sort modes. Evidence retained EVTasker's on-vehicle-testing caveat and HVAC's explicit SWI165 family membership.
- Live emulator: 38 checks passed against all 34 real GitHub projects, with no fetch failures. End-to-end refresh took 24,522 ms (including feed/startup); the app showed 19 seconds for the compatibility phase. The supported SWI165 group contained MG4Control, MG4Dash, HVAC-Clima-MG4, EVTasker, MG4Zorst and MG4WirelessADP. Both rows were visually inspected at 1920x720.
- Three concurrent fetches update progress incrementally; selected-firmware parsing happens on background workers. Refresh waits at most 75 seconds and marks unfinished entries unverified. Outstanding futures are cancelled and the executor is shut down when the activity is destroyed.
- Parser suite, 46 firmware/context/ranking checks and 42 updater/feed checks passed. Negative cases cover planned or uncertain capabilities, missing adaptive context, changelog-only mentions, absent family members, reordered restrictions and conflicting negative claims. Car and emulator APK signature verification passed.
- Existing live checks for SWI69/SWI133, saved evidence serialization and real offline refresh also passed. Emulator results establish catalog behavior, not vehicle functionality. Timing depends on connection and upstream service availability.

## Version 1.5.2 — refresh failures separate from compatibility (2 December 2026)

- Passed 49 firmware/parser/ranking checks, the feed parser suite and 42 updater/feed checks. Cached positive and negative verdicts survive failure; absent evidence remains unverified; successful upstream removal still replaces previous support.
- Passed 53 live Android emulator checks with actual GitHub README/release text. Initial refresh captured 34 repositories in 17,641 ms. EVTasker and HVAC-Clima-MG4 appeared in the first SWI165 group in all three sort modes; SWI69 and SWI133 grouping also passed.
- Disabled emulator Wi-Fi and mobile data, refreshed the full catalog, and verified all six SWI165-supported projects retained their previous verdict. Verified saved timestamps, error labels, cache round-trip and advisory APK warning. Re-enabled networking and refreshed all projects; all six recovered fresh evidence and cleared stale warnings.
- Visually inspected offline and recovery screenshots at 1920x720: six-item group retained, amber last-known labels readable without clipping, fresh labels green after recovery.
- Signed emulator and car APKs built successfully; car APK v2 signature verified. Emulator scratch and logs remained on E:, below the 10 MiB log limit. This validates refresh behavior, not the cause of the original car incident or physical-car functionality.

## Version 1.5.3 — download cancellation visibility (3 December 2026)

- Fixed the permanently visible footer button. UI visibility now follows a transient service download-phase flag rather than persisted status text or the broader install busy flag. State-only broadcasts refresh visibility without reopening installation-result dialogs.
- Eight Android emulator checks passed: idle after update, active download phase, validation/installation phase, completion, cancellation request, and actual worker failure/cleanup. Phase visibility uses controlled service flags; the failure check runs the real worker against an intentionally rejected insecure URL, without installing a package.
- Feed parser suite, 49 compatibility/ranking checks and 42 updater/feed checks passed. Emulator and car APK builds passed signature verification.

## Version 1.5.4 — rendered Markdown and HTML (3 December 2026)

- Replaced plain source text with a dark in-app document view. CommonMark 0.21.0 targets Java 8 for Android 9 compatibility; GFM tables/strikethrough and jsoup sanitization handle Markdown plus embedded HTML. APK includes data resources and library licenses; repository includes pinned binaries, sources and checksums.
- Passed 13 rendering checks for headings, emphasis, lists, tables, code, links, local anchors, relative images, HTML badges, entities and removal of active HTML. An additional two checks passed against the live camera README.
- All 17 existing Android loading/repeated-tap/cancellation/stale-response/retry checks passed. Live camera README rendered in a WebView with JavaScript and file access disabled. Final renderer also tested in the API30 emulator; physical Android9 validation remains with the user.
- Existing feed, 49 compatibility/ranking and 42 updater/feed checks passed. Signed car and emulator builds verified.

## Version 1.5.5 — system-UID reader and responsive startup (4 December 2026)

- Confirmed the production manifest uses android.uid.system. The ordinary Google API30 emulator cannot install the car signature under that shared UID, so a separate AOSP Android9/API28 x86_64 image was downloaded and checksum-verified entirely under E:.
- Installed the actual signed car APK on the API28 emulator; dumpsys and instrumentation confirmed UID 1000. A direct WebView construction probe reproduced Android's privileged-process prohibition. The native replacement rendered the live camera README and prepared simple Markdown, HTML and table content without WebView. Screenshot visually inspected.
- All 17 reader loading/repeated-tap/cancellation/stale-response/retry checks passed under Android9 UID1000.
- Startup responsiveness test seeded 1,702,111 bytes of cached evidence. Activity launch took 438 ms, worst 16-ms UI heartbeat gap was 301 ms over 1,193 ticks. About could be opened during background parsing. This is emulator timing, not a measurement on the physical car.
- Cached JSON decoding and uncached verdict parsing now run off the UI thread; per-project refresh completions only update progress/data, with one final grid rebuild. Reader requests have their own executor. Native document rows are lazy, with images downloaded only on request and bounded to 5 MiB.
- Parser/feed checks, 49 firmware/ranking checks, 42 updater/feed checks and 13 Markdown checks passed. Both signed APK builds verified.
- MG4Control's live README changed from the prior explicit support table to a feature matrix. Updated the offline/recovery regression to capture the current supported set instead of hardcoding the old six projects; production compatibility parsing was not changed.
- Final API28 UID1000 live integration: all 53 checks passed against 34 GitHub projects in 12,623 ms, including SWI165/69/133 grouping and real offline/recovery. Task emulator and isolated ADB server stopped after validation; emulator logs remained below 10 MiB.

## Version 1.5.6 — images and release-note API fallback

- Fixed image state loss during native list redraw: loading, error and decoded-bitmap state are keyed by URL, and completion notifies the adapter rather than updating a detached row.
- Added AndroidSVG 1.4 with entities disabled and no external-file resolver. PNG/JPEG/GIF previews and SVG images decode off the UI thread into bounded bitmaps (maximum 1600x1200); downloads are bounded at 20 MiB. Images are not enlarged past their decoded dimensions. Image errors now distinguish generic server failures from GitHub API quota failures.
- Release-note fetching uses the public releases page after API failure and skips the API when its limit is already known. Public HTML parsing retains release headings, prerelease labels and formatted note bodies, with a maximum ten releases.
- Passed 14 live image/release checks on the actual car APK, Android9/API28 UID1000: camera PNG, camera GIF preview, live SVG badge, PNG/SVG UI row redraws, API-limit simulation with real public notes for camera/Zorst/EVTasker, known-limit API skip, empty/unrecognised page handling, and native release-note display. SVG and notes screenshots visually inspected.
- Existing 17 reader loading/cancellation/retry checks, 49 compatibility/ranking checks, 42 updater/feed checks, feed parser tests and 13 Markdown checks passed. Car and emulator APK signatures verified.

## Version 1.5.7 — centred loading, all images and MG4Link

- Added a central animated spinner, large startup message, refresh stage and project counter. Browse saved apps dismisses the overlay while background refresh continues. README/release loading uses the same centred presentation.
- Added Skittle6938/MG4Link to supplemental sources with case-insensitive deduplication. Description directs users to firmware-specific wireless restrictions rather than asserting broad compatibility.
- Parser tests, 49 firmware/ranking checks, 44 updater/feed checks and 13 Markdown checks passed. Android9 preview checks verified the overlay hides after live refresh, browsing dismisses it, and MG4Link appears exactly once. Captured staged startup/README loading screenshots at 1920x720.
- User approved the emulator preview before publication. The final car APK passed the loading lifecycle, saved-app browsing and MG4Link deduplication checks on Android 9/API28 under UID 1000.
- Added Load all images with progress, URL deduplication, retries and background decoding. Per-document disk cache is capped at 64 MiB, decoded bitmap cache at 32 MiB; closing skips queued loads and cleans temporary files.
- Passed 22 live image/release checks on the signed car APK, including all 25 unique images in the current camera README, SVG/PNG/GIF bulk loading, duplicate URLs, cache reload after bitmap eviction and idempotent cleanup. Screenshot of the completed bulk load visually inspected.
- Passed 17 reader loading/repeated-tap/cancellation/stale-result/retry checks. Both APK signatures verified.

## Version 1.5.8 — usable saved browsing and self-exclusion

- Cached firmware verdicts are prepared off the UI thread before the initial catalog renders and the browse button is offered. Live feed membership no longer replaces the saved catalog until compatibility refresh finishes. Browse mode keeps its background-refresh status instead of the foreground project counter.
- Excluded the official MG4Install slug case-insensitively in the shared feed merge, covering both live and previously saved feeds. Self-updates are unchanged.
- Passed feed parser tests, 49 firmware/ranking checks, 46 updater/feed checks and 13 Markdown checks. Both APK signatures verified.
- Installed the signed car APK on Android 9/API28 under UID 1000. Eight regression checks passed with compatibility refresh deliberately held: cached cards exist, browse reveals them, search works, background status remains and the app itself is absent.
- Full live refresh/loading lifecycle test passed, including MG4Link deduplication and MG4Install exclusion in the final live catalog.

## Version 1.5.9 — immediate saved catalog startup

- Split startup into a small catalog/compatibility-summary load and background full-evidence migration. Automatic refresh leaves saved cards visible; manual Refresh retains its progress screen.
- Versioned compact summaries preserve verdict, firmware, source, excerpt, timestamp, error and release tag without README bodies. Matching timestamps/tags reuse parsed results. Missing or other-firmware summaries do not imply compatibility.
- Signed car APK tested on Android 9/API28 under UID 1000 with a 1,623,711-byte legacy evidence cache and the background worker deliberately held. Cards became visible in 838 ms for legacy-cache migration and 296 ms with saved verdicts. Worst main-thread heartbeat gaps were 420 ms and 128 ms respectively. Cached cards were searchable while work was blocked; SWI165 results were retained and not reused for SWI133. Emulator timings are not physical-car timings.
- Feed parser, 49 compatibility/ranking, 46 updater/feed and 13 Markdown checks passed; both APK signatures verified.
- Live refresh/loading lifecycle check also passed, including catalog completion, browse action, MG4Link deduplication and MG4Install exclusion.

## Version 1.5.10 — Android 9 replacement handling (issue #3)

- Reviewed the linked MG4Dash updater commit and current Rescue handover API. The workaround is scoped by APK package ID, installed state and Android API 28. Required keep-running flag failure aborts the affected replacement rather than silently losing the workaround.
- Restart intent is stored per PackageInstaller session before commit, survives pending user confirmation, and is consumed only for a matching success. Abandoned sessions and terminal failures clear it. Duplicate callbacks cannot restart twice. MG4Dash uses Rescue v4+ when its update receiver exists; otherwise the system-UID installer force-stops and relaunches only after success. No dex recompilation, app-data clearing or home-setting changes were added to MG4 Install.
- Passed 28 Android9 instrumentation checks under UID 1000: scope/flags, pending/failure/mismatch/duplicate callbacks, Rescue routing and fallback. Built harmless v1/v2 fixture APKs under both affected package IDs, installed and launched v1, replaced with v2 through real PackageInstaller sessions and the production InstallResult receiver, and observed the new APK in a new process with launch count/settings preserved. Fixtures were uninstalled after testing.
- Rescue handover routing was checked with injected actions; its car-specific recovery internals were not exercised. The original SAIC compiled-code corruption and the independently reported Dash freeze remain physical-car validation items.
- Feed parser, 49 compatibility/ranking, 46 updater/feed and 13 Markdown checks passed. Both APK signatures verified.

## Version 1.6.0 — app updates, sequential queue and visible background progress

- Added installed package tracking learned on successful PackageInstaller callbacks, explicit user linking for older/external installs, and verified MG4Link/MG4Dash defaults. Numeric release tags flag candidates; unusual labels remain manual-review items. Before queued replacement, package ID, signing certificate and a strictly higher Android versionCode are required.
- Added cached metadata checks (six-hour automatic interval, manual Check now), installed/online versions, catalog update badges and a separate App updates menu. Update all defaults to single-APK candidates; multiple variants require selection, unchecking all remains empty, and duplicate installed-package entries are refused. Final review retains firmware warnings and APK names.
- Queue state and session association are persisted. Committed installs advance only after terminal results; pending confirmation waits. Failures continue with retained per-app results. Cancellation removes remaining entries and cancels an active download, without attempting to undo committed installs. Interrupted downloads can resume when no session is pending. App updates never install automatically.
- Top-left status now shows saved-evidence preparation, repository completion counts and names, and app-update checking progress while the saved catalog stays open. Fixed a late refresh callback submitting to a terminated executor after Activity destruction.
- Passed 50 Android 9/API28 checks under UID 1000, including the existing Android9 replacement/restart scope and real sequential fixture APK installs (first success, middle validation failure, final success), numeric comparison, same-version/wrong-package/wrong-signer rejection, persisted mapping, duplicate-package rejection, queue restoration/cancellation, visible background status without overlay, update-all defaults, explicit variant exclusion and deselect-all behavior. Downloads used a test-only in-process fixture adapter; PackageInstaller sessions, APK parsing/signatures, success callbacks, force-stop/relaunch and stored results were real. Screenshot of the update-selection UI visually inspected.
- Startup regression with 1,623,711 bytes of old evidence and background processing held: saved cards shown in 634 ms on legacy cache and 322 ms with saved verdicts; worst UI heartbeat gaps 331/115 ms. Eight saved-catalog browsing checks also passed during a blocked live refresh. Timings are emulator-only.
- Feed parser, 49 firmware/ranking, 46 updater/feed and 13 Markdown checks passed; both APK signatures verified. Fixture packages removed after tests.
