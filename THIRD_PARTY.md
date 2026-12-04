MG4Dash by Skittle6938, GPL-3.0. Source: https://github.com/Skittle6938/MG4Dash . Installer adapted from app/src/main/java/app/mg4dash/system/RadioDashUpdater.kt at commit c4b6623c5c3d2dcc96f9daa4ab019a7f2f21b97c. Changes: Java port; arbitrary chosen APK support; APK/digest/size validation; foreground download service; ordinary Android user-action handling.

Firmware detection: learned from MG4Control v2.6.5, commit 0a6f188b92056747b80a516eccac97a03c32dccb, app/src/main/java/com/mg4/control/util/FirmwareInfo.kt (MIT, copyright 2026 Slice Denkins). See MG4Control-LICENSE.MIT. Java adaptation uses the same property order with strict prefix parsing, SWI173 support, and unknown fallback. Current upstream detector also documents DBI distributor prefixes. No vehicle command APIs are used.

Supplemental EVSuite source selection and descriptions follow the GPL-3.0 fork
[malys/MG4Install, add-evsuite-apps](https://github.com/malys/MG4Install/tree/add-evsuite-apps).

Markdown rendering uses commonmark-java 0.21.0 (core, GFM tables and strikethrough), BSD 2-Clause: https://github.com/commonmark/commonmark-java .
HTML sanitization uses jsoup 1.21.2, MIT: https://jsoup.org/ .
Pinned binaries, corresponding source jars, upstream license notices and SHA-256 hashes are in libs/. Library licenses are also included in APK assets/licenses/.

Native SVG decoding uses AndroidSVG 1.4 by Paul LeBeau (Apache-2.0): https://github.com/BigBadaboom/androidsvg . Binary, corresponding sources, license and checksum are in libs/. No WebView or external-file resolver is used.
