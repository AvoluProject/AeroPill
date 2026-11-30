# Catatan Perubahan

## 0.2.0-alpha01 - AeroWind

- Rebranding antarmuka menjadi AeroWind (AeroPill).
- Memecah service overlay monolitik menjadi coordinator, pill controller, workspace controller, notification factory, dan permission gate.
- Menambah 5 mini-app/alat baru di luar browser, kalkulator, catatan, dan quick tools awal.
- Menambah penyimpanan multi-catatan, bookmark/riwayat, unit converter, stopwatch, diagnostik, dan log lokal.
- Memperbaiki lifecycle browser, timer, drag, posisi, dan auto-hide.
- Menangani autosave tertunda saat catatan dihapus agar catatan tidak muncul kembali.
- Mengurangi penulisan status timer ke penyimpanan menjadi sekali per detik.
- Memperbaiki prioritas pangkat kalkulator dan validasi nol mutlak konverter suhu.
- Membatasi gerak pill agar tidak hilang ke luar area layar.
- Menambah unit test parser kalkulator dan konverter satuan.
- Menambahkan penandatanganan debug persisten melalui GitHub Secrets agar pembaruan APK berikutnya bisa dipasang di atas versi sebelumnya.
- Mengubah deploy script agar selalu menargetkan `AvoluProject/AeroPill`.
