# AeroWind (AeroPill)

**Awal petualangan.** AeroWind adalah ruang kerja mini Android yang bisa muncul di atas aplikasi lain. AeroPill tetap menjadi nama fondasi dan identitas paket agar pembaruan dapat mempertahankan identitas aplikasi.

## Apa yang baru di 0.2.0 Alpha 01

- Pengelola overlay dipisah dari service utama agar lifecycle lebih terkontrol.
- Pill bisa digeser, menempel ke tepi layar, menyimpan posisi, dan menyusut otomatis.
- Workspace punya 9 mini-app yang dibuat internal, bukan jendela dari aplikasi pihak ketiga.
- Browser WebView dengan navigasi, bookmark, riwayat, dan pengamanan skema URL.
- Kalkulator memakai parser ekspresi sendiri, bukan `eval`, dengan prioritas operator, tanda kurung, pangkat, dan modulus.
- Catatan mendukung banyak dokumen dan simpan otomatis lokal.
- Timer fokus menyimpan waktu akhir agar bisa dipulihkan setelah service dibuat ulang; stopwatch menyimpan waktu dasar dan putaran.
- Konverter satuan untuk panjang, massa, volume, suhu, data, dan waktu.
- Papan klip manual, alat transformasi teks, pengaturan overlay, serta diagnostik dan log kejadian.
- GitHub Actions menjalankan unit test, membangun APK debug, dan mengunggah checksum.

## Mini-app

| Mini-app | Fungsi |
|---|---|
| Web | Browser, tombol kembali/maju/muat ulang, bookmark, riwayat |
| Hitung | Parser matematika aman, validasi ekspresi, salin hasil |
| Catatan | Multi-catatan, edit, hapus, simpan otomatis |
| Waktu | Timer fokus, preset, jeda, lanjut, stopwatch, putaran |
| Konversi | Panjang, massa, volume, suhu, data desimal/biner, waktu |
| Klip | Tempel dan salin teks secara manual |
| Teks | Huruf besar/kecil, judul, rapikan spasi, balik teks, hitung kata |
| Setelan | Auto-hide, edge snap, haptics, tinggi panel |
| Sistem | Izin, versi Android, memori proses, log diagnostik |

## Teknologi dan kompatibilitas

- Android 8.0 (API 26) ke atas.
- Kotlin + Android Views, tanpa pustaka runtime pihak ketiga.
- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17.
- `applicationId` dipertahankan sebagai `com.avolu.aeropill` agar identitas paket tetap.
- `targetSdk` 34 untuk menjaga perilaku tata letak sistem tetap konsisten sambil menyiapkan penanganan inset layar penuh.
- Build debug memakai kunci pengembangan tetap dari GitHub Secrets setelah dikonfigurasi; tanpa secret, Gradle memakai kunci debug bawaan.
- `versionCode` 2, `versionName` `0.2.0-alpha01`.
- Build debug memakai suffix `.debug`, sehingga APK debug berdampingan dengan versi release yang mungkin sudah terpasang.

## Build lewat Termux + GitHub Actions

1. Ekstrak folder `AeroWind-AeroPill-v0.2.0` ke penyimpanan Download.
2. Jalankan Termux dan masuk ke folder hasil ekstrak:

   ```bash
   cd /storage/emulated/0/Download/AeroWind-AeroPill-v0.2.0
   bash scripts/deploy.sh
   ```

3. Saat pertama kali, GitHub CLI akan meminta login. Setelah itu skrip mengarahkan `origin` ke **`https://github.com/AvoluProject/AeroPill.git`**, bukan ke repo yang salah.
4. Pada penggunaan pertama, skrip membuat kunci pengembangan lokal dan menyimpan salinannya ke GitHub Secrets. Kunci privat tidak pernah dimasukkan ke repo publik.
5. Skrip mengirim source ke branch `main`, memantau GitHub Actions, lalu mengunduh APK ke `Download/AeroWind-APKs`.

Kunci tanda tangan yang tetap membuat APK dari build berikutnya bisa memperbarui instalasi sebelumnya. Karena APK Alpha 01 yang lama dibuat dengan kunci debug sementara, perpindahan pertama ke kunci tetap mungkin memerlukan satu kali hapus-pasang. Setelah itu, pembaruan berikutnya memakai kunci yang sama.

Skrip tidak melakukan force-push. Kalau repo tujuan ternyata sudah memiliki riwayat yang bertabrakan, proses akan berhenti dengan aman agar source yang ada tidak tertimpa.

## Izin Android

AeroWind membutuhkan izin **Tampil di atas aplikasi lain** untuk membuat pill dan workspace. Izin notifikasi diminta pada Android 13+ untuk pengalaman foreground service yang lebih lengkap. Menolak izin notifikasi tidak otomatis menghilangkan kebutuhan overlay.

## Catatan batasan

- Mini-app adalah fitur internal AeroWind. Aplikasi ini tidak mengubah aplikasi pihak ketiga menjadi floating window.
- Browser memakai Android WebView dan memerlukan internet.
- Catatan, preferensi, riwayat, dan bookmark disimpan lokal dalam data aplikasi.
- Clipboard hanya dibaca saat tombol **Tempel** ditekan. Tidak ada pemantauan clipboard di latar belakang.
- APK dari workflow adalah APK debug untuk pengujian, bukan paket release Play Store.

## Struktur proyek

Lihat [`PROJECT_MAP.md`](PROJECT_MAP.md) untuk peta modul dan tanggung jawab setiap bagian.
