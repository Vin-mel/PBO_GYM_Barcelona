package com.gymbarcelona.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** idKeanggotaan bernilai null untuk pembayaran pengunjung harian. */
public record Pembayaran(int idPembayaran, int idTarif, Integer idKeanggotaan,
                         int idPengguna, String namaPembayar,
                         LocalDate tanggalPembayaran, BigDecimal nominal) { }
