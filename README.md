# Sisi Riyad

Aplikasi obrolan berdua yang berjalan **tanpa internet**: chat tersimpan di perangkat, dan pesan bisa dikirim antar dua HP lewat jaringan lokal (Wi-Fi/hotspot) atau SMS.

## Cara pakai

1. Unduh `index.html` (klik file di repo, lalu **Download raw**), atau kirim tautan ini ke pasanganmu.
2. Buka filenya di browser (Chrome, Safari, Firefox) di HP. Tidak butuh kuota untuk membuka, membaca, dan menulis pesan.
3. Isi namamu dan nama pasangan saat pertama kali dibuka.

## Tiga cara pesan sampai ke pasangan

**1. Langsung antar HP (tanpa internet, tanpa kuota)**
Kedua HP tersambung ke Wi-Fi atau hotspot yang sama (hotspot dari salah satu HP juga boleh, tidak perlu ada internet).

- HP A: tekan ikon 🔗 → **Buat kode undangan baru** → **Salin kode**.
- Kirim kode itu ke HP B lewat SMS atau Bluetooth (isinya teks, bukan internet).
- HP B: ikon 🔗 → tempel kode di kotak **1** → **Proses kode** → kode balasan muncul di kotak **2** → kirim balik ke HP A.
- HP A: tempel kode balasan → **Proses kode**. Status berubah jadi **Tersambung**.

Setelah tersambung, pesan terkirim seketika antar HP (`✓` terkirim, `✓✓` diterima). Kalau belum tersambung, pesan tetap tersimpan dan otomatis dikirim begitu sambungan terbentuk.

**2. SMS (butuh sinyal, tanpa data)**
Ikon 🔗 → isi nomor pasangan → **Buka SMS dengan pesan terakhir**. Aplikasi SMS bawaan HP terbuka dengan isi pesan sudah terisi. Ini satu-satunya jalur yang tetap bekerja walaupun kedua HP berjauhan dan tidak ada internet.

**3. Tukar file chat**
**Ekspor chat** menghasilkan satu file `.sisi.json`. Kirim ke pasangan, dia menekan **Impor chat** — pesan tergabung tanpa duplikat. Cocok untuk arsip atau saat hanya sesekali bertukar kabar.

## Fitur lain

- Tombol **tulis sebagai** untuk mencatat pesan dari sisi pasangan (berguna kalau chat dipakai di satu HP bersama).
- Tahan sebuah pesan untuk menghapusnya.
- Pengaturan: nama, nama pasangan, tanggal jadian (menampilkan "Bersama N hari"), nomor pasangan untuk SMS.

## Batasan yang perlu diketahui

- Pesan langsung antar HP hanya bekerja kalau kedua HP berada di jaringan lokal yang sama. Kalau kalian berjauhan dan tidak ada internet sama sekali, tidak ada aplikasi yang bisa mengirim pesan — jalur yang tersedia hanya SMS (butuh sinyal seluler).
- Data tersimpan di browser (localStorage). Menghapus data situs/browser akan menghapus riwayat chat, jadi ekspor dulu sebagai cadangan.
- File ini tidak memuat kode pihak ketiga, tidak ada iklan, tidak ada pelacakan, dan tidak ada permintaan jaringan ke server mana pun.
