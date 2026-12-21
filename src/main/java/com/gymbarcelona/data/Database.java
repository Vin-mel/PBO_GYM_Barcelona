package com.gymbarcelona.data;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Membuka dan menyiapkan database SQLite lokal untuk aplikasi. */
public final class Database {
    private static final String DB_FILE = "gym-barcelona.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private Database() { }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }

    public static void initialize() throws Exception {
        Path databasePath = Path.of(DB_FILE).toAbsolutePath();
        Path parent = databasePath.getParent();
        if (parent != null) Files.createDirectories(parent);

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pengguna (
                    id_pengguna INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password_hash VARCHAR(255) NOT NULL,
                    peran TEXT NOT NULL CHECK (peran IN ('KASIR', 'OWNER')),
                    aktif INTEGER NOT NULL DEFAULT 1 CHECK (aktif IN (0, 1))
                )
                """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tarif_keanggotaan (
                    id_tarif INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_pengguna INTEGER NOT NULL,
                    is_harian INTEGER NOT NULL CHECK (is_harian IN (0, 1)),
                    is_bulanan INTEGER NOT NULL CHECK (is_bulanan IN (0, 1)),
                    kategori_anggota TEXT NOT NULL
                        CHECK (kategori_anggota IN ('LAKI_LAKI', 'PEREMPUAN', 'SEMUA')),
                    nominal DECIMAL(15,2) NOT NULL CHECK (nominal >= 0),
                    status_aktif INTEGER NOT NULL DEFAULT 1 CHECK (status_aktif IN (0, 1)),
                    CHECK ((is_harian = 1 AND is_bulanan = 0) OR
                           (is_harian = 0 AND is_bulanan = 1)),
                    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
                )
                """);

            // Satu tarif aktif saja untuk setiap jenis dan kategori.
            statement.executeUpdate("""
                CREATE UNIQUE INDEX IF NOT EXISTS uq_tarif_aktif
                ON tarif_keanggotaan(is_harian, is_bulanan, kategori_anggota)
                WHERE status_aktif = 1
                """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS keanggotaan (
                    id_keanggotaan INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_tarif INTEGER NOT NULL,
                    id_pengguna INTEGER NOT NULL,
                    nama_anggota VARCHAR(100) NOT NULL,
                    tanggal_masuk TEXT NOT NULL,
                    tanggal_berakhir TEXT NOT NULL,
                    FOREIGN KEY (id_tarif) REFERENCES tarif_keanggotaan(id_tarif),
                    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
                )
                """);

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS pembayaran (
                    id_pembayaran INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_tarif INTEGER NOT NULL,
                    id_keanggotaan INTEGER NULL,
                    id_pengguna INTEGER NOT NULL,
                    nama_pembayar VARCHAR(100) NOT NULL,
                    tanggal_pembayaran TEXT NOT NULL,
                    nominal DECIMAL(15,2) NOT NULL CHECK (nominal >= 0),
                    FOREIGN KEY (id_tarif) REFERENCES tarif_keanggotaan(id_tarif),
                    FOREIGN KEY (id_keanggotaan) REFERENCES keanggotaan(id_keanggotaan),
                    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
                )
                """);

            // Tambahan dari rancangan awal: diperlukan agar dashboard menghitung check-in,
            // bukan sekadar menghitung transaksi pembayaran.
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS kunjungan (
                    id_kunjungan INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_keanggotaan INTEGER NULL,
                    nama_pengunjung VARCHAR(100) NOT NULL,
                    jenis_kunjungan TEXT NOT NULL CHECK (jenis_kunjungan IN ('ANGGOTA', 'HARIAN')),
                    id_pembayaran INTEGER NULL UNIQUE,
                    id_pengguna INTEGER NOT NULL,
                    tanggal_kunjungan TEXT NOT NULL,
                    CHECK (
                        (jenis_kunjungan = 'ANGGOTA' AND id_keanggotaan IS NOT NULL) OR
                        (jenis_kunjungan = 'HARIAN' AND id_keanggotaan IS NULL AND id_pembayaran IS NOT NULL)
                    ),
                    FOREIGN KEY (id_keanggotaan) REFERENCES keanggotaan(id_keanggotaan),
                    FOREIGN KEY (id_pembayaran) REFERENCES pembayaran(id_pembayaran),
                    FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
                )
                """);

            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_keanggotaan_berakhir ON keanggotaan(tanggal_berakhir)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_pembayaran_tanggal ON pembayaran(tanggal_pembayaran)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_kunjungan_tanggal ON kunjungan(tanggal_kunjungan)");

            seedInitialData(connection);
        }
    }

    private static void seedInitialData(Connection connection) throws SQLException {
        try (var query = connection.prepareStatement("SELECT COUNT(*) FROM pengguna");
             var result = query.executeQuery()) {
            if (result.next() && result.getInt(1) == 0) {
                try (var insert = connection.prepareStatement(
                        "INSERT INTO pengguna(username, password_hash, peran, aktif) VALUES (?, ?, ?, 1)")) {
                    insert.setString(1, "owner");
                    insert.setString(2, BCrypt.hashpw("owner123", BCrypt.gensalt()));
                    insert.setString(3, "OWNER");
                    insert.executeUpdate();

                    insert.setString(1, "kasir01");
                    insert.setString(2, BCrypt.hashpw("kasir123", BCrypt.gensalt()));
                    insert.setString(3, "KASIR");
                    insert.executeUpdate();
                }
            }
        }

        try (var query = connection.prepareStatement("SELECT COUNT(*) FROM tarif_keanggotaan");
             var result = query.executeQuery()) {
            if (result.next() && result.getInt(1) == 0) {
                int ownerId;
                try (var owner = connection.prepareStatement("SELECT id_pengguna FROM pengguna WHERE username = 'owner'");
                     var ownerResult = owner.executeQuery()) {
                    if (!ownerResult.next()) return;
                    ownerId = ownerResult.getInt(1);
                }
                try (var insert = connection.prepareStatement("""
                    INSERT INTO tarif_keanggotaan
                    (id_pengguna, is_harian, is_bulanan, kategori_anggota, nominal, status_aktif)
                    VALUES (?, ?, ?, ?, ?, 1)
                    """)) {
                    addTariff(insert, ownerId, true, false, "SEMUA", 15000);
                    addTariff(insert, ownerId, false, true, "LAKI_LAKI", 175000);
                    addTariff(insert, ownerId, false, true, "PEREMPUAN", 140000);
                    addTariff(insert, ownerId, false, true, "SEMUA", 160000);
                }
            }
        }
    }

    private static void addTariff(java.sql.PreparedStatement insert, int ownerId,
                                  boolean daily, boolean monthly, String category, double amount)
            throws SQLException {
        insert.setInt(1, ownerId);
        insert.setInt(2, daily ? 1 : 0);
        insert.setInt(3, monthly ? 1 : 0);
        insert.setString(4, category);
        insert.setBigDecimal(5, java.math.BigDecimal.valueOf(amount));
        insert.executeUpdate();
    }
}
