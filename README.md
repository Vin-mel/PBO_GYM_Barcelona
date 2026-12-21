# Gym Barcelona — JavaFX (versi pembenaran)

Proyek dasar JavaFX berdasarkan ERD, class diagram, dan 10 rancangan UI yang dikirim. ZIP sumber yang tersedia berisi gambar UI, bukan source code Java yang sudah ada, sehingga proyek ini merupakan implementasi dasar baru yang mengikuti rancangan tersebut.

## Pembetulan yang diterapkan

1. `pembayaran.id_keanggotaan` dibuat **nullable**. Pembayaran bulanan menyimpan ID keanggotaan, sedangkan pembayaran pengunjung harian menggunakan `NULL`.
2. Tabel dan record `kunjungan` ditambahkan. Ini diperlukan agar angka **Kunjungan hari ini** menghitung check-in anggota bulanan maupun pengunjung harian, bukan hanya jumlah transaksi.
3. Registrasi anggota dan pembayaran pertama dijalankan dalam satu transaksi database.
4. Perpanjangan anggota dan pencatatan pembayaran perpanjangan dijalankan dalam satu transaksi database.
5. Pembayaran harian dan pencatatan kunjungan hariannya dijalankan dalam satu transaksi database.
6. Tarif harus tepat salah satu: harian atau bulanan. Ketika tarif baru dibuat untuk jenis dan kategori yang sama, tarif aktif sebelumnya otomatis dinonaktifkan.
7. Nominal uang disimpan sebagai `DECIMAL(15,2)` / `BigDecimal`, bukan `DOUBLE`.
8. Password disimpan sebagai hash BCrypt. Kode ID seperti `AG-00001`, `TR-00001`, `PY-00001`, dan `USR-00001` dibentuk untuk tampilan dari primary key integer.

## Teknologi

- Java 21
- JavaFX Controls 21
- SQLite
- JDBC
- BCrypt
- Maven

## Menjalankan aplikasi

Pastikan Java 21 dan Maven sudah terpasang. Dari folder proyek, jalankan:

```bash
mvn clean javafx:run
```

Database `gym-barcelona.db` akan dibuat otomatis pada folder kerja aplikasi saat pertama dijalankan.

Untuk database SQLite lama yang sudah memiliki tabel `pembayaran` dengan `id_keanggotaan NOT NULL`, lihat `migration_sqlite.sql`. **Cadangkan database terlebih dahulu** sebelum menjalankan migrasi. Migrasi membangun ulang tabel pembayaran agar FK dapat NULL dan merekonstruksi kunjungan harian dari transaksi lama yang dapat dikenali.

## Akun demo pertama

| Peran | Username | Password |
|---|---|---|
| Owner | `owner` | `owner123` |
| Kasir | `kasir01` | `kasir123` |

Ganti password demo sebelum aplikasi digunakan secara nyata. Akun demo hanya dibuat ketika tabel pengguna masih kosong.

## Alur yang sudah tersedia

- Login berbasis peran Owner/Kasir.
- Dashboard: anggota aktif, keanggotaan berakhir, jumlah kunjungan hari ini, dan pendapatan hari ini.
- Registrasi anggota bulanan sekaligus pembayaran pertama.
- Perpanjangan keanggotaan satu bulan sekaligus pencatatan pembayaran.
- Pembayaran pengunjung harian tanpa `id_keanggotaan`, sekaligus mencatat kunjungan.
- Check-in anggota bulanan tanpa membuat pembayaran baru.
- Pengelolaan tarif oleh Owner.
- Pengelolaan akun oleh Owner.
- Riwayat pembayaran dan kunjungan.

## Catatan penting

Ini adalah **starter application yang menjalankan alur inti**, bukan salinan piksel demi piksel seluruh rancangan UI. Fitur pencarian/filter lanjutan, edit data anggota, penghapusan, laporan/ekspor, notifikasi, serta pengaturan password belum dibuat. Tabel `kunjungan` adalah tambahan yang direkomendasikan untuk mendukung kebutuhan metrik kunjungan dashboard.

Jika ingin memakai MySQL, struktur tabel dan service JDBC dapat dipindahkan; konfigurasi koneksi pada `data/Database.java` perlu diganti.
