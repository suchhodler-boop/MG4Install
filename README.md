# MG4 Install

A fullscreen Android app catalog and installer for compatible MG4 head units.
Browse large app cards, read project information inside the app, and download
APKs directly into Android’s installer without finding them in Downloads.

**[Download the latest release](https://github.com/suchhodler-boop/MG4Install/releases/latest)**

![MG4 Install](docs/catalog.png)

## Catalog

The app refreshes [hojnikb’s MG4 Apps list](https://github.com/stars/hojnikb/lists/mg4-apps)
and always includes [MG4Zorst](https://github.com/suchhodler-boop/MG4Zorst),
[MG4WirelessADP](https://github.com/suchhodler-boop/MG4WirelessADP),
[Rivela360](https://github.com/andneg7/rivela360-mg4),
[EVTasker](https://github.com/malys/EVTasker),
[EVABRPUploader](https://github.com/malys/EVABRPUploader),
[EVChargePilot](https://github.com/malys/EVChargePilot),
[EVLauncher](https://github.com/malys/EVLauncher),
[EVSwipe](https://github.com/malys/EVSwipe), and
[MG4Link](https://github.com/Skittle6938/MG4Link). Repository
names are deduplicated without regard to capitalization, so adding any of these to
the upstream list does not create another card. Supplemental apps are also
present when browsing the saved feed offline. MG4 Install itself is excluded from
the catalog; use **Updates** to update this app.

- Live GitHub descriptions, stable APK releases and download counts; optional prereleases.
- Search, recommended order, download-count order and recently-updated order.
- Compatibility groups follow the detected or selected SWI. README support lists,
  compatibility tables and stable release notes are fetched live from GitHub;
  there is no bundled compatibility list. Tap a label for the evidence and fetch time.
- Ambiguous mentions, individual feature fixes and unavailable evidence remain
  unverified. Refresh rechecks upstream text; saved evidence is labelled as stale after 24 hours.
  See [how compatibility works](COMPATIBILITY.md).
- Automatic SWI detection with a visible manual override. Compatibility is
  advisory: unverified or incompatible apps show **Install anyway**, not a block.
- In-app README/release-note reader with centred loading feedback, a single window, cancellation and retry; large dark dialogs. **Load all images** downloads pictures and badges in the background with progress and retry for failures.
- Saved apps open immediately. The top-left status shows saved-evidence preparation, live repository counts and the last checked project while refreshing in the background. Manual Refresh retains the central spinner.
- Android 9 updates of installed MG4Link and MG4Dash keep the app running during replacement, then restart after Android confirms success. MG4Dash uses its Rescue handover when available.
- APKs published directly in repositories are supported when no eligible
  release APK exists. Projects without an APK retain their source information.

GitHub’s public list HTML is parsed because public star-list membership is not
available through its REST API. Layout changes or outages preserve the saved
feed. Unauthenticated GitHub API rate limits apply. APK download counts cover
up to 100 releases and include prereleases. Saved counts are retained if the API
is unavailable; compatibility can fall back to public GitHub release pages. A `+`
marks a lower bound; downloads are not unique users or a compatibility rating.

## Installed apps and Update all

Open **Updates → App updates** to compare installed versions with published releases.
Background checks run at most every six hours; **Check now** refreshes immediately.
These checks download release metadata, not all APKs. Installation always needs your confirmation.

MG4Link and MG4Dash are recognised by verified package IDs. Other apps become tracked
when an installation succeeds through this version of MG4 Install. For apps installed
previously or elsewhere, use **Link an app installed elsewhere**, select its GitHub
project and the installed Android app, then confirm the link.

Comparable numeric release tags (such as `v1.2.3`) flag potential updates against the
installed version name. Unusual version labels require manual review; a release that
only changes versionCode while keeping the same version name is not automatically
flagged. Before replacement, the downloaded APK must match the installed package and
signing certificate and have a strictly higher Android versionCode. Same-version,
older, wrong-package and wrong-signer APKs are not installed by the update queue.

**Review / Update all** includes selected apps. Single-APK updates are selected initially;
uncheck any you do not want. Releases with multiple APKs require an explicit variant
choice. The final review retains firmware warnings and lists the actual APK names.
Updates install sequentially and wait for Android's terminal result, including any
confirmation screen, before advancing. Individual failures are recorded and the queue
continues. **Last update results** shows the outcome for each app.

**Cancel remaining updates** cancels a download and stops subsequent entries; it cannot
undo an install already committed to Android. An interrupted download queue can be
resumed from App updates when no install is pending. Settings are preserved through
normal package replacement. MG4 Install's own updater remains a separate menu item.

## Compatibility guidance for app maintainers

MG4 Install reads your repository's **current README and stable release notes**
from GitHub and compares explicit support statements with the user's detected or
selected SWI firmware. There is no bundled per-project compatibility list.
You do not need an MG4 Install-specific metadata file or API integration.

### Recommended README format

Add a **Compatibility** section to your default-branch `README.md`. Use a Markdown
table with the firmware in the **first column** and its status in the **second**
for the simplest format. The parser also recognises labelled `Firmware` and
`Status` / `Support` columns in a different order.
Keep one firmware per row and write the full identifier, such as `SWI165`.

The following is an illustrative template, **not a claim about your app**. Replace
its versions and statuses with your actual evidence. Paste it as normal Markdown
in your README, **without the surrounding triple-backtick code fence**:

```markdown
## Compatibility

| Firmware | Status | Notes |
| --- | --- | --- |
| SWI165 | Supported | Tested on [your firmware build and vehicle trim]. |
| SWI69 | Supported | Requires [your hardware or vendor service]. |
| SWI133 | Untested | No on-car confirmation yet. |
| SWI173 | Not supported | Incompatible vendor interface. |
```

`Supported`, `Compatible` or `Tested` are recognised positive statuses.
`Untested`, `Unknown` and `Unverified` stay unverified. `Not supported` or
`Incompatible` indicate an explicit restriction. An omitted firmware remains
unverified; it is not automatically treated as incompatible.

For a simple positive list, this format is also recognised. Again, change the
versions to match your evidence and omit the code fence when adding it:

```markdown
## Compatibility

Support is confirmed for:

- SWI69
- SWI165
```

### Keep claims precise

- State **whole-app support** separately from individual feature support.
  “Fixed SWI165 telemetry” or “Seat heating works on SWI165” does not establish
  that the app as a whole supports that firmware. A firmware-compatibility section
  that explicitly describes one APK adapting to the car and filtering supported
  capabilities can establish documented support with feature limitations; the
  evidence display retains those capabilities and diagnostic/testing caveats.
- Describe required hardware, vehicle trim, firmware build/revision, signing,
  vendor services, APK variants and feature limitations in the notes. The parser
  locates labelled firmware/status columns (or uses the first two columns for
  simple tables); it does **not** automatically
  validate these additional requirements. If a restriction makes whole-app support
  uncertain, put `Unverified` in the status column rather than hiding it in Notes.
- Only claim support you can substantiate. A green badge means **documented
  upstream support**, not certification or testing by MG4 Install.
- Put the summary directly in the README. Screenshots, badges alone, linked
  documents, code blocks, HTML comments, repository names and APK filenames are
  not substitutes. English status words in the format above are the most reliable;
  unfamiliar wording or languages may remain unverified.

Installation tables are also recognised when the surrounding section explicitly
says a single APK covers the listed vehicles. Firmware-family members must be
named: “SWI68 (including SWI165)” can establish SWI165 support; SWI68 alone cannot.
This recognises a documented installation target, not on-car test certification.

### Release changes and checking the result

Keep the README and current stable release notes consistent. If a release drops
support or has unknown compatibility, state that explicitly, preferably using the
same table format. Recognised restrictions and uncertainty override positive
claims; older contradictory text in either checked source can therefore prevent
promotion to the supported group. Do not remove genuine limitations to obtain a
badge. Prereleases or other APK versions whose notes have not been checked remain
unverified during installation.

Refresh fetches up to three projects concurrently, shows progress as results arrive,
and stops waiting after 75 seconds; unfinished checks retain their last successful result with a warning. Network
conditions affect the total time.

After publishing your documentation, open MG4 Install, select the relevant SWI,
and tap **Refresh**. Tap the app's compatibility label to inspect the source
excerpt, URL and fetch time. Repeat for each firmware you document. Saved evidence
is labelled as saved after 24 hours. Failed checks show an amber last-known result
and the refresh error; projects without a successful check remain unverified. **Install anyway**
remains available after a warning.

These instructions affect compatibility for projects already in the catalog;
adding this section does not automatically add your repository to the catalog.
See [how live compatibility works](COMPATIBILITY.md) for the parser's scope.

## Install and use

Install `MG4-Install-1.5.1-car.apk` once on the head unit. Use while parked.
Tap **Install**, choose a variant if more than one exists, then continue through
the compatibility warning. The app downloads, checks and submits the APK to
Android’s PackageInstaller. Download/installation failures are displayed.

The car build uses `android.uid.system` and the public AOSP platform test
certificate, following MG4Dash. It requires firmware that accepts that
certificate. Android still enforces certificate, version, ABI and SDK rules.
Unknown firmware does not prevent proceeding through the warning.

The app uses immersive fullscreen and requests the OEM dock to hide while it
is open, restoring it when leaving. Firmware-specific dock behavior needs
verification on the car. Emulator checks do not establish vehicle compatibility.

## MG4 Install updates

Open **Updates** for the installed version, **Check now** and update settings.

- Automatic checks are enabled by default. They run when the app opens, at
  most once every 12 hours after a successful check.
- **Automatically download and install MG4 Install updates** is optional and
  off by default. When enabled, a newer stable release is installed while the
  app is open, provided another download is not running. Otherwise use **Update now**.
- Updates come only from this repository’s latest non-prerelease GitHub release.
  Checksums, published asset metadata, package identity, a strictly newer Android
  version code and the installed signing certificate are checked before commit.
- Android may require confirmation. The app can close as it replaces itself;
  reopen it afterwards. Preferences are retained by the normal Android upgrade.
- This updates **MG4 Install itself**, not other catalog apps automatically.
  No background daemon runs when the app is closed. Emulator builds never
  accept the car APK as a self-update.

![Update settings](docs/updates.png)

## Build

Requires PowerShell, Android SDK platform 34/build-tools 36.0.0 and JDK 17+.
No Gradle or third-party Java library download is needed. Intermediates, APKs
and task caches stay inside the project.

```powershell
# Obtain the public AOSP platform test certificate/key; never use a private key in Git.
.\setup-public-test-keys.ps1
.\test.ps1 -Jdk 'E:\Tools\jdk-17'
.\build.ps1 -Sdk 'E:\Android\Sdk' -Jdk 'E:\Tools\jdk-17'
.\prepare-release.ps1
```

`build.ps1 -Emulator` produces a separate package without the system UID for
desktop validation. Build and signing paths are configurable. Keys, SDKs,
build directories and scratch files are excluded from Git.

For each release, increase `versionCode` and `versionName` in
`AndroidManifest.xml`, build and verify, then run `prepare-release.ps1`.
Publish a stable `v<versionName>` tag with the car APK, generated `update.json`,
`SHA256SUMS.txt` and corresponding source ZIP. Publish all assets together;
the updater expects exactly that tag, version and APK metadata. Preserve the
signing certificate across releases. Build output may vary with tool versions
and archive timestamps.

## License and attribution

Copyright (C) 2026 MG4 Install contributors.

**GNU General Public License, version 3 only (`GPL-3.0-only`).** See [LICENSE](LICENSE)
and [NOTICE](NOTICE). The full license is also available offline under About.
This software is distributed without warranty.

The PackageInstaller flow is adapted from [MG4Dash](https://github.com/Skittle6938/MG4Dash)
(GPL-3.0). Firmware detection uses the MIT-licensed MG4Control v2.6.5 method;
its original notice is preserved in [MG4Control-LICENSE.MIT](MG4Control-LICENSE.MIT).
See [THIRD_PARTY.md](THIRD_PARTY.md). Catalog applications retain their own licenses.
This is an independent community project, not an official MG or GitHub app.

README and release-note readers use native Android views for Markdown and embedded HTML, including headings, formatted text, lists, tables and code. PNG/JPEG images, GIF previews and SVG badges load on tap. Image results survive row redraws. Release notes fall back to GitHub’s public releases page when the API is unavailable or rate-limited. No WebView is used, so the reader works under the car app's system UID. Library sources and licenses are included in libs/.
