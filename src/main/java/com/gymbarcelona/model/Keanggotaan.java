package com.gymbarcelona.model;

import java.time.LocalDate;

public record Keanggotaan(int idKeanggotaan, int idTarif, int idPengguna,
                          String namaAnggota, LocalDate tanggalMasuk,
                          LocalDate tanggalBerakhir) { }
