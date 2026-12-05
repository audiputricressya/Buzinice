package com.mycompany.buzinice.model;

import java.io.Serializable;

/**
 * Barang yang dijual toko, termasuk harga dan jumlah stok.
 */
public class Produk implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Batas stok untuk menandai produk menipis. */
    public static final int BATAS_STOK_MENIPIS = 5;
    /** Teks kondisi untuk produk yang stoknya habis. */
    public static final String KONDISI_HABIS = "HABIS";
    /** Teks kondisi untuk produk yang stoknya menipis. */
    public static final String KONDISI_MENIPIS = "HAMPIR HABIS";
    /** Teks kondisi untuk produk yang stoknya aman. */
    public static final String KONDISI_AMAN = "AMAN";

    private static final int JUMLAH_MINIMUM_POSITIF = 1;

    private final String kode;
    private String nama;
    private long harga;
    private int stok;

    /**
     * Membuat produk baru.
     *
     * @param kode kode unik produk
     * @param nama nama produk
     * @param harga harga satuan
     * @param stok stok awal
     * @throws IllegalArgumentException jika data tidak valid
     */
    public Produk(String kode, String nama, long harga, int stok) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode produk tidak boleh kosong.");
        }
        this.kode = kode.trim();
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    /** @return kode produk */
    public String getKode() {
        return kode;
    }

    /** @return nama produk */
    public String getNama() {
        return nama;
    }

    /**
     * Mengubah nama produk.
     *
     * @param nama nama baru
     * @throws IllegalArgumentException jika nama kosong
     */
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    /** @return harga satuan */
    public long getHarga() {
        return harga;
    }

    /**
     * Mengubah harga produk.
     *
     * @param harga harga baru
     * @throws IllegalArgumentException jika harga negatif atau nol
     */
    public void setHarga(long harga) {
        if (harga < JUMLAH_MINIMUM_POSITIF) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        this.harga = harga;
    }

    /** @return jumlah stok tersedia */
    public int getStok() {
        return stok;
    }

    /**
     * Mengatur stok.
     *
     * @param stok jumlah stok baru
     * @throws IllegalArgumentException jika stok negatif
     */
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /**
     * Menambah stok.
     *
     * @param jumlah jumlah yang ditambahkan
     * @throws IllegalArgumentException jika jumlah tidak positif
     */
    public void tambahStok(int jumlah) {
        if (jumlah < JUMLAH_MINIMUM_POSITIF) {
            throw new IllegalArgumentException("Jumlah penambahan harus positif.");
        }
        this.stok = Math.addExact(this.stok, jumlah);
    }

    /**
     * Mengurangi stok.
     *
     * @param jumlah jumlah yang dikurangi
     * @throws IllegalArgumentException jika jumlah tidak positif atau stok tidak cukup
     */
    public void kurangiStok(int jumlah) {
        if (jumlah < JUMLAH_MINIMUM_POSITIF) {
            throw new IllegalArgumentException("Jumlah pengurangan harus positif.");
        }
        if (jumlah > stok) {
            throw new IllegalArgumentException("Stok " + nama + " tidak cukup. Tersedia: " + stok);
        }
        stok -= jumlah;
    }

    /** @return true jika stok berada pada atau di bawah batas stok menipis */
    public boolean isStokMenipis() {
        return stok <= BATAS_STOK_MENIPIS;
    }

    /** @return teks kondisi stok: HABIS, HAMPIR HABIS, atau AMAN */
    public String getKondisiStok() {
        if (stok == 0) {
            return KONDISI_HABIS;
        }
        return isStokMenipis() ? KONDISI_MENIPIS : KONDISI_AMAN;
    }

    /** @return representasi singkat produk */
    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
