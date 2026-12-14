# MG4 Install 1.5.10

- On Android 9, keep MG4Link (`com.allgo.app.androidauto`) and MG4Dash (`app.mg4dash`) running during replacement of an already installed copy, using `INSTALL_DONT_KILL_APP` alongside `INSTALL_INTERNAL`.
- Restart the updated app only after a matching PackageInstaller success callback. Pending confirmation, failure and duplicate callbacks do not restart it; settings are preserved.
- Hand MG4Dash updates to an installed Rescue v4+ receiver when available; otherwise stop and relaunch after successful installation. MG4Link uses the same stop/relaunch fallback.
- Fresh installs, other packages and other Android versions retain their existing installation behavior.

Addresses issue #3. Tested with actual fixture APK replacements on Android 9 under the car app's system UID. The reported SAIC firmware crash and separate MG4Dash freeze cannot be reproduced on this emulator and still need car confirmation.

Update through **Updates → Check now**.
