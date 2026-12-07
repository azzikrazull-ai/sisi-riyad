# Sisi Riyad

Chat berdua lewat **SMS**, di dalam aplikasi sendiri. Pesan yang kamu tulis langsung terkirim sebagai SMS dari aplikasi ini — tanpa pindah ke aplikasi pesan bawaan, tanpa internet, tanpa server, tanpa akun. Balasan pasangan masuk sendiri ke chat.

## Pasang di HP (APK, cara utama)

1. Di HP, buka tautan unduhan APK:
   `https://github.com/azzikrazull-ai/sisi-riyad/releases/latest/download/sisi-riyad.apk`
   (atau buka halaman **Releases** repo ini lalu ketuk `sisi-riyad.apk`).
2. Ketuk file hasil unduhan. Android akan memperingatkan karena aplikasi ini bukan dari Play Store — pilih **Setel/Install anyway**, dan kalau diminta izinkan **Instal aplikasi dari sumber ini** untuk aplikasi browser/file manager yang kamu pakai.
3. Buka aplikasi **Sisi Riyad**, isi namamu, nama pasangan, dan nomor HP pasangan.

   Kalau ikon aplikasi tidak muncul di daftar aplikasi: buka **Setelan → Aplikasi**, cari **Sisi Riyad**, lalu tekan **Buka**. Versi terbaru (1.1) memakai ikon PNG biasa supaya tampil di semua launcher.
4. Tekan tombol kirim sekali. Android akan meminta izin **SMS** — izinkan (dipakai untuk kirim SMS dan membaca balasan).
5. Kirim file APK yang sama ke pasanganmu lewat WhatsApp/Bluetooth supaya kalian memakai aplikasi yang sama. Nomor HP di aplikasi masing-masing harus nomor pasangannya.

## Cara pakai sehari-hari

- **Kirim** — tulis pesan, tekan tombol panah. SMS langsung terkirim dari dalam aplikasi; gelembung pesan diberi tanda **TERKIRIM**. Kamu tetap di halaman chat, tidak dilempar ke aplikasi SMS.
- **Balasan masuk otomatis** — setiap kali aplikasi dibuka kembali, SMS dari nomor pasangan diambil dan disusun sebagai chat. Bisa juga dipaksa lewat tombol **Muat SMS masuk**.
- **Tempel balasan SMS** — cadangan kalau HP membatasi pembacaan kotak masuk: salin balasan dari aplikasi SMS, tempel di sini. Satu baris = satu gelembung; baris berawalan jam (`19:40 halo`) memakai jam itu.
- **Penghitung SMS** — di sudut kolom tulis: `1 SMS · 55/160` (160 huruf untuk teks biasa, 70 untuk emoji/non-Latin).
- **Tekan sebuah pesan** untuk mengirim ulang lewat SMS, menyalin teksnya, atau menghapusnya.
- **Atur nomor**, **Ekspor/Impor chat** (`.sisi.json`), dan **Pengaturan** (nama, tanggal jadian → "Bersama N hari").

## Versi browser (tanpa install)

`index.html` tetap bisa dibuka langsung di browser HP. Karena halaman web tidak boleh mengirim SMS sendiri, di versi ini tombol kirim membuka aplikasi SMS dengan nomor dan isi pesan sudah terisi (pesan juga disalin ke papan klip). Balasan ditempel lewat **Tempel balasan SMS**. Cocok kalau tidak mau memasang APK.

Aplikasi ini juga bisa dipasang dari browser sebagai PWA: buka `index.html`, lalu ketuk ikon **Pasang aplikasi** di header (Chrome/Edge Android). Lihat `pasang.html` untuk panduan pemasangan APK dan troubleshooting Play Protect.

## Batasan yang perlu diketahui

- SMS memakai pulsa atau paket SMS dan butuh sinyal seluler. Tanpa sinyal sama sekali, tidak ada aplikasi yang bisa mengirim pesan.
- SMS yang dikirim lewat aplikasi ini **dikirim langsung** oleh aplikasi, jadi tidak muncul di riwayat aplikasi pesan bawaan. Riwayatnya ada di aplikasi ini — ekspor berkala kalau ingin cadangan.
- Membaca kotak masuk butuh izin **Baca SMS**. Di sebagian HP/versi Android, aplikasi yang bukan aplikasi SMS bawaan dibatasi saat membaca kotak masuk; kalau tombol **Muat SMS masuk** bilang tidak bisa membaca, pakai **Tempel balasan SMS**.
- Data chat disimpan di perangkat — di APK lewat penyimpanan aplikasi Android (`SharedPreferences`), di versi browser lewat `localStorage`. Menghapus data aplikasi / uninstall akan menghapus riwayat — ekspor dulu.
- Kalau aplikasi terbuka lalu langsung tertutup, versi 1.1 menampilkan pesan galat di layar. Salin pesannya untuk pelacakan.
- Tidak ada iklan, pelacakan, akun, atau permintaan jaringan ke server mana pun.

## Membangun ulang APK

Kode sumber Android ada di `android/` (WebView + jembatan `SEND_SMS`/`READ_SMS` di `MainActivity.java`; tampilan diambil dari `../index.html` saat build).

Kebutuhan: JDK 17 dan Android SDK dengan `platforms;android-34` + `build-tools;34.0.0`.

```bash
export JAVA_HOME=/path/ke/jdk17
export ANDROID_SDK_ROOT=/path/ke/android-sdk
bash android/build.sh      # menghasilkan sisi-riyad.apk di root repo
```

Ikon launcher berupa PNG di `android/res/mipmap-*`; buat ulang dengan `python3 android/tools/make_icons.py` (tanpa pustaka luar). Setiap rilis baru: naikkan `--version-code` dan `--version-name` di `android/build.sh` supaya bisa dipasang menimpa versi lama.

`android/debug.keystore` sengaja disertakan: itu kunci tanda tangan debug (kata sandi `android`), bukan rahasia, supaya APK hasil build baru bisa dipasang menimpa versi lama tanpa uninstall.
