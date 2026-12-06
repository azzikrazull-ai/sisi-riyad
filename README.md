# Sisi Riyad

Obrolan berdua lewat **SMS**. Pesan yang kamu tulis langsung menjadi SMS siap kirim, dan balasan pasangan ditempel ke aplikasi supaya tersusun rapi sebagai chat. Tidak butuh internet, tidak butuh server, tidak butuh akun — hanya sinyal seluler untuk SMS.

## Cara pakai

1. Unduh `index.html` (klik file di repo, lalu **Download raw**), kirim ke pasanganmu, atau buka langsung di browser HP (Chrome/Safari/Firefox).
2. Saat pertama dibuka, isi namamu, nama pasangan, dan nomor HP pasangan.
3. Tulis pesan → tekan tombol kirim. Aplikasi SMS HP terbuka dengan **nomor dan isi pesan sudah terisi**; tinggal tekan kirim di sana. Pesan itu juga tercatat di chat dengan tanda **SMS**.
4. Saat balasan masuk, buka aplikasi SMS → salin balasannya → kembali ke aplikasi ini → tekan **Tempel balasan SMS** → tempel → **Masukkan ke chat**. Balasan muncul di sisi pasangan.

## Kenapa SMS

SMS berjalan di jaringan seluler, bukan internet. Jadi pesan tetap sampai walaupun tidak ada kuota, Wi-Fi, atau data sama sekali — asal ada sinyal. Inilah satu-satunya jalur yang bisa diandalkan saat kedua HP berjauhan dan tidak ada internet.

## Yang tersedia di aplikasi

- **Kirim lewat SMS** — tombol kirim di kolom tulis. Pesan otomatis disalin ke papan klip juga, jadi kalau aplikasi SMS gagal terbuka kamu tinggal menempelkannya.
- **Penghitung SMS** — kecil di sudut kolom tulis, menunjukkan pesan akan jadi berapa SMS (160 huruf untuk teks biasa, 70 untuk huruf non-Latin/emoji).
- **Tempel balasan SMS** — setiap baris yang ditempel menjadi satu gelembung chat. Baris yang diawali jam (mis. `19:40 halo`) memakai jam itu sebagai waktu pesan. Balasan yang sama dalam 5 menit terakhir tidak dimasukkan dua kali.
- **Tempel dari papan klip** — mengisi kotak balasan dengan isi papan klip.
- **Tekan sebuah pesan** untuk mengirim ulang lewat SMS, menyalin teksnya, atau menghapusnya.
- **Atur nomor** — nomor pasangan bisa diubah kapan saja lewat tombol di atas kolom tulis.
- **Ekspor/Impor chat** — satu file `.sisi.json` sebagai cadangan, atau untuk menggabungkan riwayat tanpa duplikat.
- **Pengaturan** — nama, nama pasangan, tanggal jadian (menampilkan "Bersama N hari").

## Batasan yang perlu diketahui

- SMS memakai pulsa atau paket SMS biasa, dan butuh sinyal seluler. Tanpa sinyal sama sekali, tidak ada aplikasi yang bisa mengirim pesan.
- Balasan tidak masuk otomatis: aplikasi ini tidak bisa membaca kotak masuk SMS browser. Alurnya salin → tempel, dan itu memang disengaja supaya tetap berjalan tanpa izin dan tanpa internet.
- Data tersimpan di browser (localStorage). Menghapus data situs/browser akan menghapus riwayat chat, jadi ekspor dulu sebagai cadangan.
- File ini tidak memuat kode pihak ketiga, tidak ada iklan, tidak ada pelacakan, dan tidak ada permintaan jaringan ke server mana pun.
