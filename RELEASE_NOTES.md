# MG4 Install 1.5.0

- Replaced the bundled SWI165 compatibility list with live GitHub README and stable-release-note checks for the detected or selected SWI firmware.
- Added firmware-specific grouping and evidence dialogs showing the source excerpt, URL and fetch time.
- Explicit support lists and compatibility tables are recognised; ambiguous text stays unverified. Install anyway remains available.
- Refresh fetches new evidence. Cached text expires after 24 hours, and failed checks become unverified.
- Added a public release-page fallback for GitHub API limits; saved download counts are retained.
- Firmware detection now accepts other two- and three-digit SWI/DBI generations, with SWI167 added to manual selections.

Update through Updates → Check now, or install the car APK from this release.
