# MG4 Install 1.6.0

- Restore visible background progress at the top left: preparation stage, project count and repository checked. Saved apps remain usable throughout.
- Add **Updates → App updates**, installed-versus-release version information and update badges.
- Add **Review / Update all** with per-app selection, explicit choices for multiple APK variants and a final firmware-warning review.
- Install queued updates one at a time, waiting for Android's result. Record individual failures and continue; cancel remaining updates or resume an interrupted download queue.
- Verify downloaded update APK package IDs, signing certificates and higher numeric Android version codes before replacement.
- Recognise MG4Link/MG4Dash automatically and learn other package IDs from successful installations. Use **Link an app installed elsewhere** for older or external installations.
- Keep self-updates separate. App checks use release metadata and never install automatically; unusual version labels need manual review.
- Fix a refresh callback that could schedule work after the app closed.

Update through **Updates → MG4 Install → Check now** (or **Updates → Check now** on an older version).
