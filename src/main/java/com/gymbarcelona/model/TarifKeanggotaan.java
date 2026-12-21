package com.gymbarcelona.model;

import java.math.BigDecimal;

public record TarifKeanggotaan(int idTarif, int idPengguna, boolean isHarian,
                               boolean isBulanan, KategoriAnggota kategoriAnggota,
                               BigDecimal nominal, boolean statusAktif) {
    public TarifKeanggotaan {
        if (isHarian == isBulanan) {
            throw new IllegalArgumentException("Tepat satu dari isHarian/isBulanan harus TRUE.");
        }
        if (nominal == null || nominal.signum() < 0) {
            throw new IllegalArgumentException("Nominal tarif tidak valid.");
        }
    }
}
