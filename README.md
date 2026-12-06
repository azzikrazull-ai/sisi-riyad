# Sisi Riyad

Aplikasi obrolan berdua yang bekerja **tanpa internet**. Semua pesan disimpan di perangkat masing-masing, tidak ada server dan tidak ada akun.

## Cara pakai

1. Unduh `index.html` (klik file di repo, lalu tombol **Download raw**).
2. Kirim file itu ke pasanganmu lewat WhatsApp, Telegram, email, atau USB — satu file saja sudah cukup.
3. Buka filenya di browser (Chrome, Safari, Firefox) di HP atau laptop. Tidak perlu koneksi internet.
4. Isi namamu dan nama pasangan saat pertama kali dibuka, lalu mulai menulis.

Aplikasi tetap bisa dibuka walau HP sedang mode pesawat. Bisa juga dipasang sebagai ikon di layar utama lewat menu browser → **Tambahkan ke layar utama**.

## Fitur

- Tulis pesan sebagai dirimu, atau tekan tombol **tulis sebagai** untuk mencatat pesan dari pasangan.
- Pesan tersimpan otomatis di perangkat (localStorage), lengkap dengan pemisah tanggal dan jam.
- Tahan sebuah pesan untuk menghapusnya.
- **Pengaturan**: nama, nama pasangan, tanggal jadian (menampilkan hitungan hari bersama).
- **Ekspor chat** menghasilkan satu file `.sisi.json`. Kirim ke pasanganmu, lalu dia menekan **Impor chat** — pesan tergabung otomatis tanpa duplikat.

## Catatan

- Kode, gaya, dan seluruh datanya ada di dalam satu file HTML; tidak ada permintaan jaringan sama sekali.
- Karena data tersimpan di browser, menghapus data situs / "clear browsing data" akan menghapus riwayat chat. Ekspor dulu sebagai cadangan.
- Ganti nama file boleh, tapi hindari mengubah isi file kalau tidak perlu.
