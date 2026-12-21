package com.gymbarcelona.model;

import java.time.LocalDate;

/** Check-in anggota atau pengunjung harian; idPembayaran hanya terisi untuk kunjungan harian berbayar. */
public record Kunjungan(int idKunjungan, Integer idKeanggotaan, String namaPengunjung,
                        JenisKunjungan jenisKunjungan, Integer idPembayaran,
                        int idPengguna, LocalDate tanggalKunjungan) {
    public enum JenisKunjungan { ANGGOTA, HARIAN }
}
