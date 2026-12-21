-- Jalankan hanya pada database lama yang tabel pembayaran.id_keanggotaan-nya NOT NULL.
-- Buat salinan file database sebelum menjalankan migrasi ini.
PRAGMA foreign_keys = OFF;
BEGIN TRANSACTION;

ALTER TABLE pembayaran RENAME TO pembayaran_lama;

CREATE TABLE pembayaran (
    id_pembayaran INTEGER PRIMARY KEY AUTOINCREMENT,
    id_tarif INTEGER NOT NULL,
    id_keanggotaan INTEGER NULL,
    id_pengguna INTEGER NOT NULL,
    nama_pembayar VARCHAR(100) NOT NULL,
    tanggal_pembayaran DATE NOT NULL,
    nominal DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (id_tarif) REFERENCES tarif_keanggotaan(id_tarif),
    FOREIGN KEY (id_keanggotaan) REFERENCES keanggotaan(id_keanggotaan),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

INSERT INTO pembayaran
(id_pembayaran, id_tarif, id_keanggotaan, id_pengguna, nama_pembayar, tanggal_pembayaran, nominal)
SELECT id_pembayaran, id_tarif, id_keanggotaan, id_pengguna, nama_pembayar, tanggal_pembayaran, nominal
FROM pembayaran_lama;

DROP TABLE pembayaran_lama;

CREATE TABLE kunjungan (
    id_kunjungan INTEGER PRIMARY KEY AUTOINCREMENT,
    id_keanggotaan INTEGER NULL,
    nama_pengunjung VARCHAR(100) NOT NULL,
    jenis_kunjungan TEXT NOT NULL CHECK (jenis_kunjungan IN ('ANGGOTA', 'HARIAN')),
    id_pembayaran INTEGER NULL UNIQUE,
    id_pengguna INTEGER NOT NULL,
    tanggal_kunjungan DATE NOT NULL,
    CHECK (
        (jenis_kunjungan = 'ANGGOTA' AND id_keanggotaan IS NOT NULL) OR
        (jenis_kunjungan = 'HARIAN' AND id_keanggotaan IS NULL AND id_pembayaran IS NOT NULL)
    ),
    FOREIGN KEY (id_keanggotaan) REFERENCES keanggotaan(id_keanggotaan),
    FOREIGN KEY (id_pembayaran) REFERENCES pembayaran(id_pembayaran),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

-- Transaksi harian lama dapat direkonstruksi sebagai kunjungan harian.
INSERT INTO kunjungan
(id_keanggotaan, nama_pengunjung, jenis_kunjungan, id_pembayaran, id_pengguna, tanggal_kunjungan)
SELECT NULL, p.nama_pembayar, 'HARIAN', p.id_pembayaran, p.id_pengguna, p.tanggal_pembayaran
FROM pembayaran p
JOIN tarif_keanggotaan t ON t.id_tarif = p.id_tarif
WHERE p.id_keanggotaan IS NULL AND t.is_harian = 1;

CREATE INDEX IF NOT EXISTS idx_kunjungan_tanggal ON kunjungan(tanggal_kunjungan);
CREATE INDEX IF NOT EXISTS idx_pembayaran_tanggal ON pembayaran(tanggal_pembayaran);

COMMIT;
PRAGMA foreign_keys = ON;
