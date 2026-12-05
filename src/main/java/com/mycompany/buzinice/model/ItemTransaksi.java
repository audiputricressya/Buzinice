package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Produk;
import java.io.Serializable;

/**
 * Satu baris produk di dalam keranjang transaksi.
 */
public class ItemTransaksi implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Produk produk;
    private final String namaProduk;
    private final long hargaSatuan;
    private int jumlah;

    /**
     * Membuat item transaksi dengan nama dan harga produk saat ini.
     *
     * @param produk produk yang dibeli
     * @param jumlah jumlah pembelian
     * @throws IllegalArgumentException jika produk null atau jumlah tidak positif
     */
    public ItemTransaksi(Produk produk, int jumlah) {
        this(produk, jumlah, produk == null ? null : produk.getNama(),
                produk == null ? 0 : produk.getHarga());
    }

    /**
     * Membuat item transaksi dengan nama dan harga yang dicatat pada saat transaksi.
     * Dipakai ketika memuat riwayat dari CSV agar harga lama tidak berubah.
     *
     * @param produk produk yang dibeli
     * @param jumlah jumlah pembelian
     * @param namaProduk nama produk saat transaksi
     * @param hargaSatuan harga satuan saat transaksi
     * @throws IllegalArgumentException jika produk null, jumlah tidak positif, atau harga tidak valid
     */
    public ItemTransaksi(Produk produk, int jumlah, String namaProduk, long hargaSatuan) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh null.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        if (namaProduk == null || namaProduk.isBlank()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong.");
        }
        if (hargaSatuan <= 0) {
            throw new IllegalArgumentException("Harga satuan harus lebih dari 0.");
        }
        this.produk = produk;
        this.namaProduk = namaProduk;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
    }

    /**
     * Menambahkan kuantitas item.
     *
     * @param tambahan jumlah tambahan
     * @throws IllegalArgumentException jika tambahan tidak positif
     */
    public void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus positif.");
        }
        jumlah = Math.addExact(jumlah, tambahan);
    }

    /** @return produk yang dirujuk */
    public Produk getProduk() {
        return produk;
    }

    /** @return nama produk saat item dibuat */
    public String getNamaProduk() {
        return namaProduk;
    }

    /** @return harga satuan saat item dibuat */
    public long getHargaSatuan() {
        return hargaSatuan;
    }

    /** @return jumlah produk */
    public int getJumlah() {
        return jumlah;
    }

    /** @return subtotal item */
    public long getSubtotal() {
        return Math.multiplyExact(hargaSatuan, jumlah);
    }
}
