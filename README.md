# AeroWind 2.0.3

**AeroWind is a local-first floating workspace for Android.** The floating handle, workspace window and Google Mini Window lifecycles stay native in Kotlin. The workspace itself has been rebuilt as a responsive HTML/CSS/JavaScript application hosted inside Android WebView. The result is a much larger product surface with a real design system, modular workspace pages, and local persistence instead of a row of basic mini-app buttons.

## What's new in 2.0.3

- **Google Mini Window:** built-in Google search and HTTP/HTTPS browsing in a separate native floating window above the workspace.
- Drag the title bar, resize from the lower-right corner, minimize to a compact bar, maximize and restore with one tap.
- Saved window position and dimensions are restored when Google Mini Window is opened again.
- Search from Jelajah Web now opens inside AeroWind instead of immediately handing off to the external browser.

## What's new in 2.0.2

- **Launch directly into the floating workspace:** when overlay permission is already enabled, opening AeroWind immediately shows the complete workspace as a near-full-screen Android overlay. The small floating handle remains available to close/reopen it.
- Default workspace size is now 96% display width and 90% display height, bounded to the visible screen.
- Saved window positions are clamped to the current display when restored.
- Fixed a malformed Kotlin string that blocked Android compilation.
- App version metadata updated to `versionCode=202`, `versionName=2.0.2`.
- Complete workspace redesign: responsive sidebar, command search, status bar, dashboard cards, responsive grids, modal flows, theme support, and subtle motion.
- HTML/CSS/JavaScript workspace shipped as local Android assets. No remote frontend bundle or CDN is required at runtime.
- Overview dashboard with task, note, planner and workspace snapshots.
- Notes library with multi-document editing, autosave, local persistence, delete and copy.
- Task board with To do, In progress and Completed columns, priority and optional due dates.
- Planner with event title, date, time, notes and upcoming-event ordering.
- Focus room with Pomodoro presets, persistent end-time tracking and a stopwatch with saved laps.
- Scientific calculator with a recursive-descent parser: arithmetic, parentheses, powers, percent, square root, absolute value, π, sin/cos/tan (degrees), log and ln. It does not use `eval` or execute user-provided code.
- Converter for length, temperature, digital storage, mass, volume and time.
- Text Studio for case conversion, whitespace cleanup, reverse, unique lines, sorting, word count and character count.
- Clipboard shelf where users explicitly save snippets. Clipboard is never watched in the background.
- Web Space with quick search, saved destinations, recent history and safe handoff to the device browser.
- Appearance controls for light/dark mode, accent colour, floating style, scale, opacity, auto-hide and edge snapping.
- Diagnostics page for Android, device, app-version and permission information.
- JSON workspace backup and restore via Android share sheet / pasted JSON.
- Kotlin bridge is deliberately small: external web navigation, clipboard write, share sheet, device/permission information, floating preferences and workspace close.

## Product structure

```text
Android app
├── Native floating handle
│   ├── Drag and edge snap
│   ├── Auto hide / collapse
│   └── WindowManager lifecycle
├── Native workspace host
│   ├── WebView configuration and safe navigation
│   ├── JavaScript bridge
│   └── Overlay sizing / keyboard handling
└── Local web workspace
    ├── index.html       App shell and navigation
    ├── styles.css       Responsive design system
    └── app.js           Workspace state and feature modules
```

Legacy Kotlin mini-app screens are retained in this release source for reference and migration safety, but the 2.0 workspace is rendered by the local web application.

## Modules

| Module | Main capabilities |
|---|---|
| Overview | Workspace snapshots, recent notes, upcoming events, task progress, quick launch |
| Web Space | Built-in Google Mini Window, HTTP/HTTPS browsing, saved destinations |
| Notes | Multiple notes, autosave, copy and delete |
| Task Board | Three workflow columns, priority, optional due dates |
| Planner | Event list, date/time ordering and detail text |
| Focus Room | 25/5/15-minute modes, pause/reset and stopwatch |
| Calculator | Parentheses, arithmetic, percent, square root and pi |
| Converter | Length, temperature, storage and mass |
| Text Studio | Case, title case, cleanup, reverse, unique lines, sorting and stats |
| Clipboard Shelf | Explicitly saved text snippets |
| Appearance | Theme, accent, pill mode, opacity, scale, auto-hide and snap |
| Diagnostics | Android version, model, SDK, ABI, app version and permission state |

## Data and privacy

- Notes, tasks, plans, bookmarks, saved snippets, theme and focus timer state are kept in WebView local storage on the device.
- There is no account, analytics endpoint or remote frontend dependency in this source.
- Clipboard content is only written when the user presses a copy action. AeroWind does not poll or monitor clipboard changes.
- Web destinations are opened in the Android browser after validating the URL scheme to HTTP or HTTPS.
- Workspace export creates a JSON text backup and opens the Android share sheet. Users choose where to send or save it.
- Reset workspace removes the locally stored workspace collections. It does not clear Android system settings or other apps' data.

## Compatibility and build

- Minimum Android: 7.0 / API 24.
- Compile SDK: 35.
- Kotlin + Android WebView; HTML/CSS/JavaScript assets are bundled locally.
- Android Gradle Plugin: 8.7.3; Gradle: 8.9; JDK: 17.
- CI also checks JavaScript syntax and runs calculator parser safety/accuracy tests.
- Application ID remains `com.avolu.aeropill` so a compatible signed release can update the existing install.
- `versionCode=202`, `versionName=2.0.2`.
- Debug build has the `.debug` application ID suffix and is intended for testing.

### Build from Termux + GitHub Actions

1. Extract the source into Android storage.
2. Open Termux in the extracted project folder and run:

   ```bash
   bash scripts/deploy.sh
   ```

3. The script targets **`AvoluProject/AeroPill`**. It syncs source, commits to `main`, pushes and monitors GitHub Actions.
4. When CI succeeds, the script prints the Actions run URL. The APK is kept as the **`AeroWind-debug-apk`** artifact on GitHub; it is not automatically downloaded to the phone.

The deployment script does not force-push. It preserves the repository's remote history and stops if the source cannot be synchronized safely. The build has not been represented as successful until GitHub Actions finishes green.

## Permissions

- **Display over other apps**: required for the floating handle and workspace.
- **Internet**: used by the system browser after the user opens a web destination.
- **Notifications**: requested on Android 13+ for the foreground service experience.

## Known limits in 2.0.2

- Google Mini Window is a single embedded WebView window, not a multi-tab browser. The main workspace can stay open behind it; the browser window supports drag, resize, minimize and maximize.
- The focus timer tracks its end time locally and catches up when the workspace is reopened. It does not yet post a separate background completion notification.
- Workspace records are local to the app's WebView profile. Clearing app data or uninstalling removes them unless exported first.
- This source package is a full project; the resulting APK still needs to be built and tested on a real device for OEM-specific overlay and keyboard behavior.

## Menggunakan jendela mengambang
1. Jalankan AeroWind sekali dan aktifkan izin **Tampil di atas aplikasi lain**.
2. Setelah izin aktif, membuka AeroWind akan langsung menampilkan workspace besar sebagai jendela mengambang, lalu layar peluncur tertutup.
3. Ketuk handle AeroWind untuk menutup atau membuka kembali workspace.
4. Seret area bilah atas untuk memindahkan jendela.
5. Seret sudut kanan bawah untuk mengubah ukuran. Posisi dan ukuran disimpan otomatis.
