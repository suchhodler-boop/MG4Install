# Live firmware compatibility

MG4 Install does not ship a repository compatibility list. On opening or refreshing the catalog it downloads each project's README and the latest stable APK release notes from GitHub, alongside download statistics. Firmware detection and the manual selection choose which SWI the evidence is evaluated against.

The parser recognises explicit support lists, compatibility-table verdicts (including reordered labelled columns), whole-app support statements and firmware restrictions. It also recognises explicitly listed firmware-family members in single-APK installation tables, and capability scopes inside firmware-compatibility sections that describe one APK adapting to the car with runtime filtering. These contextual results retain hardware, diagnostic and testing limitations; they do not claim all features work or that the vehicle was tested. It does not infer support from repository names, filenames, isolated feature fixes, code samples or a mere mention of an SWI number. Unsupported and explicit unknown claims override positive claims. Unfamiliar wording, languages and linked documents that are not in the README or latest stable release notes may remain unverified; the parser does not claim to understand arbitrary prose.

Tap an app's compatibility label for its source excerpt, URL, fetch time and release tag. A green label means the upstream text documents support, not that MG4 Install tested the car, every feature or each APK variant. A different release, including a prerelease whose notes were not fetched, remains unverified at installation. All warnings allow Install anyway.

Fetched text is cached locally, labelled as saved after 24 hours, and re-evaluated when the SWI selection changes. Refresh replaces it from GitHub, including when support is removed. Failed refreshes preserve the last successful verdict and timestamp, with an amber Last known label and refresh error. With no previous successful check, the app shows Couldn't refresh compatibility and remains unverified. Stale evidence still triggers an advisory installation warning. No historical bundled verdict is used as a fallback.

One release-API request per project supplies both release notes and download counts; README requests normally use raw.githubusercontent.com. When release API requests fail or hit their limit, compatibility falls back to the public latest-stable-release page while retaining saved download counts. If that page cannot be fetched or parsed either, the last successful evidence is retained with a refresh warning, or stays unverified if none exists.

## Validation

Run `test.ps1` for deterministic positive, negative, uncertain, stale-cache and multi-firmware tests. `test-compatibility.ps1` runs `LiveCompatibilityTest` in the Android emulator with real GitHub traffic and no substituted README or release-note fixtures. It saves fetched evidence and screenshots for SWI165, SWI69 and SWI133. A test failure prevents publication.

Refresh uses three concurrent fetches and a 75-second overall waiting limit. Timed-out projects retain last-known results with a warning, and outstanding jobs are cancelled. Parsing the selected firmware happens on workers before publishing results to the UI. The live emulator release gate requires EVTasker and HVAC-Clima-MG4 to have freshly fetched evidence and appear in the first SWI165 group in every sort mode, with a full refresh below 60 seconds on the test connection.

Startup loads saved evidence and parses compatibility on background workers. Refresh updates its progress indicator per project, then rebuilds the grid once when the batch finishes. README requests use a separate worker so they do not queue behind feed refresh.
