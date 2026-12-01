# Changelog

## 2.0.0 — Complete workspace redesign

- Replaced the old native tab-strip workspace surface with a responsive local HTML/CSS/JavaScript workspace.
- Added a new dashboard and command search.
- Added a notes library, kanban task board, planner, focus room, stopwatch, calculator, unit converters, text studio and manual clipboard shelf.
- Added saved web destinations with HTTP/HTTPS validation and external browser handoff.
- Added light/dark appearance, accent selection and live floating pill preferences.
- Added local JSON backup through Android share sheet.
- Added native device/permission diagnostics bridge.
- Retained the native Kotlin floating handle, drag behavior, edge snap, auto-hide and WindowManager lifecycle.
- Updated app metadata to versionCode 200 / versionName 2.0.0.

## Migration notes

- Existing notes and settings from the previous native mini-app storage are not automatically imported into the new WebView workspace. Export or copy anything important from the previous build before replacing it.
- Since Android applies app update signatures strictly, the 2.0.0 APK must be signed with the same key as the installed release APK to update in place. A debug APK is a separate test installation.
