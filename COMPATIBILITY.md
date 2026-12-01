# SWI165 compatibility review

Reviewed 16 November 2026. All 27 listed project READMEs and all available published release-note histories were checked. Confirmation means explicit author documentation, not testing on this user’s car. Firmware revision, hardware, vendor packages and individual features still matter. Missing evidence is unverified, not incompatible.

Project support rechecked 1 December 2026 for MG4Control, EVTasker, MG4Dash, HVAC-Clima-MG4 and MG4Zorst. All five document SWI165 support. Catalog grouping reflects this project-level evidence and no longer disappears when a newer release tag arrives. Specific APK confirmation still requires the reviewed tag and asset ID. Live README viewing does not change this bundled review.

The live project feed and release downloads remain live. This evidence snapshot is curated; new tags or replaced assets require fresh review and never inherit release confirmation. Confirmed releases are identified by tag and GitHub asset ID. All sorting modes keep compatibility groups first, then sort within each group. As of app version 1.3.0 these classifications are advisory: users may continue with Install anyway after an incompatibility warning.

## Author-confirmed SWI165

### SliDeeN/MG4Control

Tagged README explicitly lists SWI165 as compatible; v2.5.0 introduced SWI165 support. Available features depend on vehicle equipment and vendor services.

Reviewed stable APK release: v2.6.10. Published release histories checked: 30. [README](https://github.com/SliDeeN/MG4Control/blob/v2.6.10/README.md) · [Release notes](https://github.com/SliDeeN/MG4Control/releases/tag/v2.6.10).

### malys/EVTasker

Tagged README explicitly supports SWI165 climate, charging, radio/calls and equipped heating features. Runtime diagnostics determine actual available bindings; not every action is supported.

Reviewed stable APK release: v2.18.4. Published release histories checked: 35. [README](https://github.com/malys/EVTasker/blob/v2.18.4/README.md) · [Release notes](https://github.com/malys/EVTasker/releases/tag/v2.18.4).

### Skittle6938/MG4Dash

SWI165 support is beta and user-tested: climate, charging/limit, cable lock and Keep climate on are confirmed in the tagged README. v1.7.3 includes older-firmware climate fixes; this does not confirm every feature or the separate radio add-on.

Reviewed stable APK release: v1.7.3. Published release histories checked: 15. [README](https://github.com/Skittle6938/MG4Dash/blob/v1.7.3/README.md) · [Release notes](https://github.com/Skittle6938/MG4Dash/releases/tag/v1.7.3).

### ernestomicco2026-cell/HVAC-Clima-MG4

Tagged README includes SWI165 in the SWI68 climate family; release history records recognition of SWI165. OEM HVAC versions .41131/.47141 are documented; verify other OEM revisions and installed equipment.

Reviewed stable APK release: 1.4.2. Published release histories checked: 9. [README](https://github.com/ernestomicco2026-cell/HVAC-Clima-MG4/blob/1.4.2/README.md) · [Release notes](https://github.com/ernestomicco2026-cell/HVAC-Clima-MG4/releases/tag/1.4.2).

## Unverified for SWI165

### Skittle6938/winclose

Documented tests cover SWI69 and several other revisions, but not SWI165. Window APIs vary by firmware revision.

Reviewed stable APK release: v1.2.0. Published release histories checked: 2. [README](https://github.com/Skittle6938/winclose/blob/HEAD/README.md) · [Release notes](https://github.com/Skittle6938/winclose/releases/tag/v1.2.0).

### Skittle6938/MG4-Radio-DABplus-Fix

Legacy radio fix; successor is MG4Radio. Requires a compatible stock Radio_eh32_ll package; no SWI165 confirmation.

Reviewed stable APK release: none. Published release histories checked: 0. [README](https://github.com/Skittle6938/MG4-Radio-DABplus-Fix/blob/HEAD/README.md) · [Release notes](https://github.com/Skittle6938/MG4-Radio-DABplus-Fix/releases).

### merthankaraman/DriveHub_Dort

README and release notes do not confirm SWI165. Vehicle integrations and platform signing require verification.

Reviewed stable APK release: v0.23. Published release histories checked: 4. [README](https://github.com/merthankaraman/DriveHub_Dort/blob/HEAD/README.md) · [Release notes](https://github.com/merthankaraman/DriveHub_Dort/releases/tag/v0.23).

### jamakr4/MG4-HVAC-Overlay-Launcher

Requires the stock SystemUI IPageService climate interface. No SWI165 confirmation.

Reviewed stable APK release: v1.0. Published release histories checked: 1. [README](https://github.com/jamakr4/MG4-HVAC-Overlay-Launcher/blob/HEAD/README.md) · [Release notes](https://github.com/jamakr4/MG4-HVAC-Overlay-Launcher/releases/tag/v1.0).

### lkernan/ABRP_Uploader

MG4 EH32 integration is described, but no SWI165 confirmation or published releases.

Reviewed stable APK release: none. Published release histories checked: 0. [README](https://github.com/lkernan/ABRP_Uploader/blob/HEAD/README.md) · [Release notes](https://github.com/lkernan/ABRP_Uploader/releases).

### lkernan/ADBUtil

Documented for SE/Excite 2022–2025 with USB OTG. No SWI165 confirmation.

Reviewed stable APK release: none. Published release histories checked: 0. [README](https://github.com/lkernan/ADBUtil/blob/HEAD/README.md) · [Release notes](https://github.com/lkernan/ADBUtil/releases).

### lkernan/CarMediaPlayer

Author describes an Excite 51 media-player replacement. No SWI165 confirmation or published releases.

Reviewed stable APK release: none. Published release histories checked: 0. [README](https://github.com/lkernan/CarMediaPlayer/blob/HEAD/README.md) · [Release notes](https://github.com/lkernan/CarMediaPlayer/releases).

### adammcdonagh/MG4-Custom-Launcher

README reports testing on Trophy SWI68 R67 only. This is not evidence of SWI165 support.

Reviewed stable APK release: v0.1. Published release histories checked: 1. [README](https://github.com/adammcdonagh/MG4-Custom-Launcher/blob/HEAD/README.md) · [Release notes](https://github.com/adammcdonagh/MG4-Custom-Launcher/releases/tag/v0.1).

### paswotz/mg4-headunit-ui-switch

README restricts use to MG4 SE / EU Standard models. No SWI165 confirmation; check trim as well as firmware.

Reviewed stable APK release: v105. Published release histories checked: 5. [README](https://github.com/paswotz/mg4-headunit-ui-switch/blob/HEAD/README.md) · [Release notes](https://github.com/paswotz/mg4-headunit-ui-switch/releases/tag/v105).

### jamakr4/MG4-360-Camera-App

Requires compatible factory 360-camera hardware. Firmware upgrade instructions are not SWI165 support evidence.

Reviewed stable APK release: v0.8.14. Published release histories checked: 13. [README](https://github.com/jamakr4/MG4-360-Camera-App/blob/HEAD/README.md) · [Release notes](https://github.com/jamakr4/MG4-360-Camera-App/releases/tag/v0.8.14).

### Tommasov/MG4_Swipe

README and all release notes contain no explicit SWI165 confirmation. Check signing and accessibility requirements.

Reviewed stable APK release: 1.5. Published release histories checked: 5. [README](https://github.com/Tommasov/MG4_Swipe/blob/HEAD/README.md) · [Release notes](https://github.com/Tommasov/MG4_Swipe/releases/tag/1.5).

### frasertag/MG4-HVACFloat

README and release notes describe HVAC features without confirming SWI165.

Reviewed stable APK release: v0.5.4. Published release histories checked: 8. [README](https://github.com/frasertag/MG4-HVACFloat/blob/HEAD/README.md) · [Release notes](https://github.com/frasertag/MG4-HVACFloat/releases/tag/v0.5.4).

### jamakr4/MG4-Dashcam-Trigger

Companion to a compatible 360-camera app; camera-app compatibility must be established first. No SWI165 confirmation.

Reviewed stable APK release: v1.0. Published release histories checked: 1. [README](https://github.com/jamakr4/MG4-Dashcam-Trigger/blob/HEAD/README.md) · [Release notes](https://github.com/jamakr4/MG4-Dashcam-Trigger/releases/tag/v1.0).

### X-Ryl669/MG4-Custom-Launcher

README reports testing on Trophy SWI68 R67 only. No SWI165 confirmation.

Reviewed stable APK release: v1.0.0. Published release histories checked: 1. [README](https://github.com/X-Ryl669/MG4-Custom-Launcher/blob/HEAD/README.md) · [Release notes](https://github.com/X-Ryl669/MG4-Custom-Launcher/releases/tag/v1.0.0).

### fatihdonmezdev/DiPlay-MG4

Tested target is SWI69; other firmware is untested. SWI165 telemetry fixes do not confirm complete CarPlay/Android Auto compatibility.

Reviewed stable APK release: v0.2.9-mg4.62. Published release histories checked: 11. [README](https://github.com/fatihdonmezdev/DiPlay-MG4/blob/HEAD/README.md) · [Release notes](https://github.com/fatihdonmezdev/DiPlay-MG4/releases/tag/v0.2.9-mg4.62).

### Skittle6938/MG4-AndroidAuto-BootFix

Author compatibility table explicitly marks SWI165 unknown because of its different software base.

Reviewed stable APK release: v1.3.0. Published release histories checked: 4. [README](https://github.com/Skittle6938/MG4-AndroidAuto-BootFix/blob/HEAD/README.md) · [Release notes](https://github.com/Skittle6938/MG4-AndroidAuto-BootFix/releases/tag/v1.3.0).

### ernestomicco2026-cell/mg4-taskmanager

SWI68-specific accessibility instructions are documented, but no SWI165 confirmation.

Reviewed stable APK release: v1.3. Published release histories checked: 5. [README](https://github.com/ernestomicco2026-cell/mg4-taskmanager/blob/HEAD/README.md) · [Release notes](https://github.com/ernestomicco2026-cell/mg4-taskmanager/releases/tag/v1.3).

### Tommasov/MG4_Simple_Launcher

README and release history do not explicitly confirm SWI165.

Reviewed stable APK release: 1.7. Published release histories checked: 6. [README](https://github.com/Tommasov/MG4_Simple_Launcher/blob/HEAD/README.md) · [Release notes](https://github.com/Tommasov/MG4_Simple_Launcher/releases/tag/1.7).

### Skittle6938/MG4Radio

SWI165 fixes are mentioned, but documented on-car testing is SWI69. Requires a compatible stock radio package; older-firmware fixes are not full-app validation.

Reviewed stable APK release: v1.6.3. Published release histories checked: 19. [README](https://github.com/Skittle6938/MG4Radio/blob/HEAD/README.md) · [Release notes](https://github.com/Skittle6938/MG4Radio/releases/tag/v1.6.3).

## Explicitly unsupported on SWI165

### ernestomicco2026-cell/Mg4-Launcher-SWI68

README explicitly says this edition works ONLY with SWI68 SAIC 1.0+ and must not be installed on other firmware.

Reviewed stable APK release: v1.0.3. Published release histories checked: 28. [README](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI68/blob/HEAD/README.md) · [Release notes](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI68/releases/tag/v1.0.3).

### ernestomicco2026-cell/Mg4-Launcher-SWI69

README explicitly limits this edition to SWI69 Color Radio; firmware-specific editions are not interchangeable.

Reviewed stable APK release: v0.4.3. Published release histories checked: 26. [README](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI69/blob/HEAD/README.md) · [Release notes](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI69/releases/tag/v0.4.3).

## Reference projects

### jamakr4/Diagnostic-for-MG4

Diagnostic trouble-code JSON/reference project, not a head-unit APK.

Reviewed stable APK release: none. Published release histories checked: 1. [README](https://github.com/jamakr4/Diagnostic-for-MG4/blob/HEAD/README.md) · [Release notes](https://github.com/jamakr4/Diagnostic-for-MG4/releases).

### MG-EV-Hackers/Open-Vehicle-Monitoring-System-3-MGEV

OVMS firmware/hardware project, not a head-unit APK. Linked Android clients are separate projects.

Reviewed stable APK release: none. Published release histories checked: 0. [README](https://github.com/MG-EV-Hackers/Open-Vehicle-Monitoring-System-3-MGEV/blob/HEAD/README.md) · [Release notes](https://github.com/MG-EV-Hackers/Open-Vehicle-Monitoring-System-3-MGEV/releases).

## Supplemental repositories (added 16 November 2026)

- [MG4Zorst README](https://github.com/suchhodler-boop/MG4Zorst/blob/main/README.md): Updated 1 December 2026: README explicitly confirms SWI165 and SWI69 project support. Audio routing depends on the head unit; no specific APK is confirmed by this project-level review.
- [MG4WirelessADP README](https://github.com/suchhodler-boop/MG4WirelessADP/blob/main/README.md): requires matching platform signing and shared system UID. Owner-reported testing does not identify SWI165. Kept unverified; enabling ADB may interrupt Android Auto.

Both repositories are supplemental feed sources and remain present offline. Upstream inclusion does not create duplicates. No compatibility claims are inferred from the repository owner or vehicle model name.

## Rivela360 supplemental review — 1 December 2026

Reviewed 1 Dec 2026: experimental camera app for compatible factory 360-camera hardware. README reports tests on SWI68 R67 and SWI133; other firmware, including SWI165, is unknown. Restore the stock 360 in Rivela settings before uninstalling or updating MG firmware. Newer builds require Include prerelease APKs.

[README](https://github.com/andneg7/rivela360-mg4/blob/main/README.md) · [Release history](https://github.com/andneg7/rivela360-mg4/releases). Checked all 11 published release-note entries. GitHub marks v2.11-beta9 as non-prerelease despite its experimental-beta description; the default APK resolver follows that upstream classification. With prereleases enabled, the latest eligible APK at review time is v2.70-beta6. No SWI165 support is inferred from names or vehicle trim.

## MG4Zorst project support — 1 December 2026

The [current README](https://github.com/suchhodler-boop/MG4Zorst#compatibility) explicitly confirms SWI165 and SWI69. MG4 Install currently groups reviewed SWI165 evidence only. This supersedes the earlier unverified project note; no specific APK confirmation is inferred. Release v0.1.97 notes still call out in-car listening and physical routing tests as outstanding.
