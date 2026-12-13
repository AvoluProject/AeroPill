# Changelog

## 2.0.3 — Google Mini Window

- Added a separate native Google Mini Window above the AeroWind workspace.
- Search terms and HTTP/HTTPS addresses now open inside the floating WebView.
- Added draggable title bar, lower-right resize handle, minimize, maximize/restore, back, forward, reload and close controls.
- Saved Google window position and size locally and restored them on reopen.
- Added a direct launch action to the Jelajah Web page.
- Updated app metadata to `versionCode 203` / `versionName 2.0.3`.


## 2.0.2 — Workspace overlay launch

- Opening AeroWind now starts the native floating handle and immediately displays the complete workspace in a near-full-screen Android overlay.
- The floating handle remains available to close and reopen the workspace.
- Increased the default workspace size to 96% of display width and 90% of display height, within safe screen bounds.
- Clamp saved workspace coordinates when restoring the window so it cannot reopen outside the visible display.
- Fixed the malformed multiline Kotlin string in the permission-gate screen that prevented compilation.
- Updated app metadata to `versionCode 202` / `versionName 2.0.2`.
- Updated the Termux deploy script to report the GitHub Actions artifact page instead of automatically downloading APK files.

## 2.0.1 — Complete workspace redesign

- Replaced the old native tab-strip workspace surface with a responsive local HTML/CSS/JavaScript workspace.
- Added dashboard and command search, notes library, task board, planner, focus room, stopwatch, calculator, converters, text studio and clipboard shelf.
- Added saved web destinations with HTTP/HTTPS validation and external browser handoff.
- Added light/dark appearance, accent selection and live floating-handle preferences.
- Added local JSON backup through the Android share sheet and native device/permission diagnostics.
- Retained the native Kotlin floating handle, drag behavior, edge snap, auto-hide and WindowManager lifecycle.
- App metadata: `versionCode 201` / `versionName 2.0.1`.

### Migration notes

- Existing notes and settings from the previous native mini-app storage are not automatically imported into the WebView workspace. Export or copy anything important from the previous build before replacing it.
- Android applies app update signatures strictly. An APK must be signed with the same key as the installed APK to update in place. The CI workflow currently creates a debug APK with a `.debug` application ID suffix, so it installs as a separate test app.
