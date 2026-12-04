# MG4 Install 1.5.5

- Fix README/release-note force closes in the car: Android blocks WebView in the app's system-UID process. Documents now render using native Android views, with formatted text, tables and code; raster images load on tap.
- Move saved compatibility decoding and parsing off the UI thread. Show the app immediately and refresh progress without rebuilding every card for each project.
- Give README loading its own worker so feed refresh does not delay the reader.
- Validated the actual car APK on Android 9 under UID 1000, including the live camera README, loading/retry behaviour and a 1.7 MB cached startup.

Update through Updates → Check now.
