package com.mycompany.buzinice.model;

import java.io.Serializable;

/**
 * Menyimpan profil dan informasi dasar toko.
 */
public class Toko implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String TEKS_KOSONG = "";

    private String namaToko;
    private String kategori;
    private String deskripsi = TEKS_KOSONG;
    private String alamat = TEKS_KOSONG;
    private String infoPembayaran = TEKS_KOSONG;

    /**
     * Membuat profil toko.
     * @param namaToko nama toko
     * @param kategori kategori toko
     * @throws IllegalArgumentException jika nama atau kategori kosong
     */
    public Toko(String namaToko, String kategori) {
        setNamaToko(namaToko);
        setKategori(kategori);
    }

    /** @return nama toko */
    public String getNamaToko() { return namaToko; }

    /**
     * Mengubah nama toko.
     * @param namaToko nama baru
     * @throws IllegalArgumentException jika nama kosong
     */
    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.isBlank()) throw new IllegalArgumentException("Nama toko tidak boleh kosong.");
        this.namaToko = namaToko.trim();
    }

    /** @return kategori toko */
    public String getKategori() { return kategori; }

    /**
     * Mengubah kategori toko.
     * @param kategori kategori baru
     * @throws IllegalArgumentException jika kategori kosong
     */
    public void setKategori(String kategori) {
        if (kategori == null || kategori.isBlank()) throw new IllegalArgumentException("Kategori tidak boleh kosong.");
        this.kategori = kategori.trim();
    }

    /** @return deskripsi toko */
    public String getDeskripsi() { return deskripsi; }
    /** @param deskripsi deskripsi baru */
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi == null ? TEKS_KOSONG : deskripsi.trim(); }

    /** @return alamat toko */
    public String getAlamat() { return alamat; }
    /** @param alamat alamat baru */
    public void setAlamat(String alamat) { this.alamat = alamat == null ? TEKS_KOSONG : alamat.trim(); }

    /** @return informasi pembayaran toko */
    public String getInfoPembayaran() { return infoPembayaran; }
    /** @param infoPembayaran informasi pembayaran */
    public void setInfoPembayaran(String infoPembayaran) {
        this.infoPembayaran = infoPembayaran == null ? TEKS_KOSONG : infoPembayaran.trim();
    }
}
