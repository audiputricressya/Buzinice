package com.mycompany.buzinice.model;

import java.io.Serializable;

/**
 * Mewakili pengguna umum aplikasi.
 */
public class Pengguna implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String PERAN_DEFAULT = "Pengguna";

    private String nama;
    private String kontak = "";

    /**
     * Membuat pengguna.
     * @param nama nama pengguna
     * @throws IllegalArgumentException jika nama kosong
     */
    public Pengguna(String nama) { setNama(nama); }

    /** @return nama pengguna */
    public String getNama() { return nama; }

    /**
     * Mengubah nama pengguna.
     * @param nama nama baru
     * @throws IllegalArgumentException jika nama kosong
     */
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        this.nama = nama.trim();
    }

    /** @return kontak pengguna */
    public String getKontak() { return kontak; }

    /** @param kontak kontak baru; null akan diubah menjadi teks kosong */
    public void setKontak(String kontak) { this.kontak = kontak == null ? "" : kontak.trim(); }

    /** @return peran pengguna */
    public String getPeran() { return PERAN_DEFAULT; }
}
