# AeroWind 2.0.3 Project Map

```text
MainActivity
  └── AeroPillService (foreground service)
        └── OverlayCoordinator
              ├── PillOverlay (native Kotlin)
              ├── WorkspaceOverlay (native WebView host)
              └── GoogleWindowOverlay (independent native browser window)
                    ├── NativeBridge
                    └── assets/aerowind/
                          ├── index.html
                          ├── styles.css
                          └── app.js
```

## Native layer

- `overlay/AeroPillService.kt`: foreground service entry point.
- `overlay/OverlayCoordinator.kt`: owns the floating handle and workspace lifecycle.
- `overlay/PillOverlay.kt`: native floating handle, touch gestures, saved placement, edge snap and auto-hide.
- `overlay/WorkspaceOverlay.kt`: full-size floating workspace WebView, WebView hardening, safe external URL routing, JavaScript bridge, clipboard and share sheet.
- `overlay/GoogleWindowOverlay.kt`: separate Google/browser window with native drag, resize, minimize, maximize/restore and saved geometry.
- `data/AeroPreferences.kt`: persistent native pill and panel preferences.
- `core/`: retained utility and legacy controller classes from the 0.3.x architecture.

## Web workspace

- `assets/aerowind/index.html`: application shell, navigation and modal/toast hosts.
- `assets/aerowind/styles.css`: responsive tokens, components, pages, interactions, dark theme and compact-screen layouts.
- `assets/aerowind/app.js`: local state, route renderer, notes, tasks, events, focus timer, stopwatch, converters, text transforms, clipboard shelf, browser handoff, appearance and backup.
- `assets/aerowind/calculator.js`: arithmetic/scientific expression parser with strict token consumption and no dynamic code execution.

## JavaScript bridge contract

| Method | Purpose |
|---|---|
| `closeWorkspace()` | Close the floating workspace window |
| `openExternal(url)` | Open only HTTP/HTTPS URLs in Android browser |
| `openGoogleWindow(query)` | Open the built-in Google window with a search query or HTTP/HTTPS address |
| `copyText(text)` | Explicit copy action to Android clipboard |
| `shareText(title, text)` | Open Android share sheet for text/JSON backup |
| `getDeviceInfo()` | Return device/app diagnostics JSON |
| `getPermissionState()` | Return overlay and notification permission state |
| `getFloatingMode()` | Return current pill shape |
| `getFloatingOpacity()` | Return current pill opacity |
| `getFloatingScale()` | Return current pill scale |
| `getFloatingAutoHide()` | Return current auto-hide preference |
| `getEdgeSnapEnabled()` | Return current edge-snap preference |
| `saveFloatingSettings(json)` | Validate and persist pill options, then refresh native handle |

## Design and safety notes

- Workspace assets are bundled locally; the app does not download its frontend at runtime.
- The bridge does not expose file-system access, arbitrary intents, shell commands, or code execution.
- External navigation is limited to HTTP and HTTPS.
- The calculator uses a bounded recursive-descent parser and never evaluates source code.
- Clipboard access is action-based. No clipboard polling or background collection is implemented.
- WebView content access and mixed content are disabled; safe browsing is enabled where supported.

## Device testing checklist

1. Test WebView text input and keyboard resizing on a small screen.
2. Open/close the workspace repeatedly and verify no stale window remains.
3. Change pill mode, opacity and scale, then verify the native handle updates immediately.
4. Revoke overlay permission from Android settings while the foreground service is active.
5. Test task, notes and planner persistence after closing and reopening the workspace.
6. Test long text, large note bodies and a JSON workspace export.
7. Test Android 7 legacy overlay behavior and Android 8+ modern overlay behavior.
8. Confirm that invalid URL schemes are rejected and normal HTTP/HTTPS destinations open externally.
