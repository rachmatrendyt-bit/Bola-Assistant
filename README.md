# Bola Assistant

Starter project Android native (Java) untuk aplikasi asisten sederhana.

## Fitur dalam versi awal
- Tombol senter ON/OFF (menggunakan CameraManager).
- Tombol volume naik/turun.
- Membuka pengaturan Wi-Fi, Bluetooth, dan akses Jangan Ganggu.
- Membuka panel notifikasi melalui Accessibility Service setelah pengguna mengaktifkannya.
- Tombol mengambang sederhana setelah izin overlay diberikan.
- Input suara Bahasa Indonesia melalui layanan speech recognition Android, dengan beberapa perintah dasar.

## Batasan Android
- Aplikasi biasa tidak boleh menyalakan/mematikan Wi-Fi secara langsung pada Android modern; tombol membuka halaman pengaturan.
- Bluetooth juga diarahkan ke pengaturan agar pengguna mengonfirmasi perubahan.
- Jangan Ganggu membutuhkan akses kebijakan notifikasi dan versi ini membuka halaman izinnya.
- Tombol mengambang dan panel notifikasi memerlukan izin khusus yang harus diaktifkan pengguna.
- Versi awal belum berjalan sebagai hotword/listening background. Pengguna menekan tombol mikrofon untuk berbicara.

## Membuat APK
1. Buka folder proyek ini di Android Studio versi terbaru.
2. Tunggu Gradle sync dan instal Android SDK Platform 35 bila diminta.
3. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK debug akan muncul di `app/build/outputs/apk/debug/app-debug.apk`.

Target: Android 8.0+ (minSdk 26), compile/target SDK 35.
