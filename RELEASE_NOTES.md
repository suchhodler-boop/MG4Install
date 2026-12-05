# MG4 Install 1.5.8

- Fix **Browse saved apps**: prepare cached cards and compatibility before offering the button, and keep the saved catalog available while live checks run. The new catalog replaces it only after refresh completes.
- Keep background refresh progress from taking over the browsing status after choosing saved apps.
- Exclude MG4 Install itself from both the live catalog and saved feeds. Self-updates remain under **Updates**.

Tested on Android 9 with the signed car APK, including a deliberately blocked live refresh while browsing and searching cached cards.

Update through **Updates → Check now**.
