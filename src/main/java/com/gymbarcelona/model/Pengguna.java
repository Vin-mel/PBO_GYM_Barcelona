package com.gymbarcelona.model;

public record Pengguna(int idPengguna, String username, String passwordHash,
                       HakAkses peran, boolean aktif) { }
