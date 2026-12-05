package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Produk;
import java.util.Comparator;

/**
 * Pilihan pengurutan daftar produk. Menggantikan teks pengurutan yang sebelumnya
 * ditulis ganda di DashboardController dan ProdukController.
 */
public enum UrutanProduk {
    NAMA_A_Z("Nama A-Z", Comparator.comparing(Produk::getNama, String.CASE_INSENSITIVE_ORDER)),
    NAMA_Z_A("Nama Z-A", Comparator.comparing(Produk::getNama, String.CASE_INSENSITIVE_ORDER).reversed()),
    STOK_TERENDAH("Stok Terendah", Comparator.comparingInt(Produk::getStok)),
    STOK_TERTINGGI("Stok Tertinggi", Comparator.comparingInt(Produk::getStok).reversed()),
    HARGA_TERENDAH("Harga Terendah", Comparator.comparingLong(Produk::getHarga)),
    HARGA_TERTINGGI("Harga Tertinggi", Comparator.comparingLong(Produk::getHarga).reversed());

    private final String label;
    private final Comparator<Produk> pembanding;

    UrutanProduk(String label, Comparator<Produk> pembanding) {
        this.label = label;
        this.pembanding = pembanding;
    }

    /** @return pembanding yang dipakai untuk mengurutkan produk */
    public Comparator<Produk> getPembanding() {
        return pembanding;
    }

    /** @return label yang tampil pada ComboBox */
    @Override
    public String toString() {
        return label;
    }
}
