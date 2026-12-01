# Peta Arsitektur AeroWind

```text
MainActivity
  └── AeroPillService (foreground service)
        └── OverlayCoordinator
              ├── PillOverlay
              └── WorkspaceOverlay
                    └── MiniAppFactory
                          ├── BrowserScreen
                          ├── CalculatorScreen
                          ├── NotesScreen
                          ├── TimeScreen
                          ├── ConverterScreen
                          ├── ClipboardScreen
                          ├── TextToolsScreen
                          ├── SettingsScreen
                          └── DiagnosticsScreen
```

## Lapisan utama

### `core/`
- `AeroConstants`: nama aksi, channel notifikasi, dan batas pengaturan.
- `AeroWindLogger`: log kejadian lokal dengan jumlah entri terbatas.
- `FocusTimerController`: mesin timer dan pemulihan waktu berjalan.
- `StopwatchController`: stopwatch berbasis elapsed realtime dan data putaran.
- `TimeFormat`: format waktu dan tanggal.

### `data/`
- `AeroPreferences`: pengaturan overlay, posisi pill, tab terakhir, dan status timer.
- `NotesRepository`: CRUD catatan dengan penyimpanan JSON lokal.
- `BrowserRepository`: bookmark dan riwayat browser.

### `overlay/`
- `AeroPillService`: pintu masuk foreground service. Tidak membangun semua UI sendiri.
- `OverlayPermissionGate`: pemeriksaan izin overlay.
- `NotificationFactory`: channel, notification, dan aksi berhenti.
- `OverlayCoordinator`: menghubungkan pill dan workspace.
- `PillOverlay`: window pill, drag, snap, collapse, dan penyimpanan posisi.
- `WorkspaceOverlay`: lifecycle window workspace, tab, dan cache mini-app.

### `workspace/`
- `WorkspaceTab`: daftar tab mini-app.
- `MiniAppScreen`: kontrak lifecycle mini-app.
- `MiniAppFactory`: pembuatan mini-app secara terpisah.

### `miniapps/`
Setiap mini-app memiliki paket sendiri agar kode UI dan logika tidak lagi menumpuk di service overlay.

## Prinsip stabilitas

1. Service hanya mengatur lifecycle dan foreground notification.
2. Setiap window memiliki pemilik dan lifecycle attach/detach sendiri.
3. Operasi `WindowManager` dibungkus penanganan kegagalan agar permission revocation atau token window yang invalid tidak langsung menjatuhkan proses.
4. WebView diisolasi di `BrowserScreen`, tidak dicampur dengan event loop pill.
5. Ekspresi kalkulator diproses parser terbatas, bukan eksekusi kode.
6. Data pengguna disimpan lewat repository lokal dengan batas ukuran.
7. GitHub Actions menjalankan unit test sebelum artefak APK diunggah.
8. Kunci tanda tangan pengembangan disimpan sebagai GitHub Secrets, tidak pernah di-commit ke repositori.

## Hal yang perlu diuji di perangkat

- Rotasi layar ketika pill berada di sisi kanan/kiri.
- Keyboard saat mengedit catatan dan alamat browser.
- Mematikan izin overlay dari Setelan ketika service masih berjalan.
- Membuka/menutup workspace berulang kali.
- Timer tetap berjalan saat berganti tab dan setelah service dibuat ulang.
- WebView pada koneksi lambat atau ketika halaman gagal dimuat.


## Mega Update 0.3.0
- `data/AeroPreferences.kt`: persistent floating mode, opacity, scale, auto-hide, and tap behavior.
- `overlay/PillOverlay.kt`: adaptive pill/bubble/side geometry and alpha.
- `miniapps/settings/SettingsScreen.kt`: live floating customization controls.
- `miniapps/calculator/CalculatorScreen.kt`: on-screen keypad and quick math actions.
