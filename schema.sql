PRAGMA foreign_keys = ON;

CREATE TABLE pengguna (
    id_pengguna INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    peran TEXT NOT NULL CHECK (peran IN ('KASIR', 'OWNER')),
    aktif BOOLEAN NOT NULL DEFAULT 1
);

CREATE TABLE tarif_keanggotaan (
    id_tarif INTEGER PRIMARY KEY AUTOINCREMENT,
    id_pengguna INTEGER NOT NULL,
    is_harian BOOLEAN NOT NULL,
    is_bulanan BOOLEAN NOT NULL,
    kategori_anggota TEXT NOT NULL CHECK (kategori_anggota IN ('LAKI_LAKI', 'PEREMPUAN', 'SEMUA')),
    nominal DECIMAL(15,2) NOT NULL CHECK (nominal >= 0),
    status_aktif BOOLEAN NOT NULL DEFAULT 1,
    CHECK ((is_harian = 1 AND is_bulanan = 0) OR (is_harian = 0 AND is_bulanan = 1)),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

CREATE UNIQUE INDEX uq_tarif_aktif
ON tarif_keanggotaan(is_harian, is_bulanan, kategori_anggota)
WHERE status_aktif = 1;

CREATE TABLE keanggotaan (
    id_keanggotaan INTEGER PRIMARY KEY AUTOINCREMENT,
    id_tarif INTEGER NOT NULL,
    id_pengguna INTEGER NOT NULL,
    nama_anggota VARCHAR(100) NOT NULL,
    tanggal_masuk DATE NOT NULL,
    tanggal_berakhir DATE NOT NULL,
    FOREIGN KEY (id_tarif) REFERENCES tarif_keanggotaan(id_tarif),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

CREATE TABLE pembayaran (
    id_pembayaran INTEGER PRIMARY KEY AUTOINCREMENT,
    id_tarif INTEGER NOT NULL,
    id_keanggotaan INTEGER NULL,
    id_pengguna INTEGER NOT NULL,
    nama_pembayar VARCHAR(100) NOT NULL,
    tanggal_pembayaran DATE NOT NULL,
    nominal DECIMAL(15,2) NOT NULL CHECK (nominal >= 0),
    FOREIGN KEY (id_tarif) REFERENCES tarif_keanggotaan(id_tarif),
    FOREIGN KEY (id_keanggotaan) REFERENCES keanggotaan(id_keanggotaan),
    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
);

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
