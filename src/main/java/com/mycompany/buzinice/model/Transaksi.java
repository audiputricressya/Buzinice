package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Produk;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menangani keranjang, perhitungan invoice, stok, dan pembayaran transaksi.
 */
public class Transaksi implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String PELANGGAN_UMUM = "Pelanggan Umum";
    private static final String METODE_DEFAULT = "Tunai";
    private static final int PERSEN_MAKSIMUM = 100;
    private static final double PEMBAGI_PERSEN = 100.0;

    /** Jenis transaksi. */
    public enum Jenis { OFFLINE, ONLINE }

    /** Tahapan status transaksi. */
    public enum Status { MENUNGGU, DIPROSES, SELESAI }

    private final String noInvoice;
    private LocalDateTime tanggal;
    private String namaPelanggan = PELANGGAN_UMUM;
    private Jenis jenis = Jenis.OFFLINE;
    private String metodePembayaran = METODE_DEFAULT;
    private Status status = Status.MENUNGGU;
    private long diskon;
    private int diskonPersen;
    private long jumlahDibayar;
    private long ongkosKirim;
    private String catatan = "";
    private final List<ItemTransaksi> daftarItem = new ArrayList<>();

    /**
     * Membuat transaksi baru.
     *
     * @param noInvoice nomor invoice
     * @throws IllegalArgumentException jika nomor invoice kosong
     */
    public Transaksi(String noInvoice) {
        if (noInvoice == null || noInvoice.isBlank()) {
            throw new IllegalArgumentException("Nomor invoice wajib diisi.");
        }
        this.noInvoice = noInvoice.trim();
        this.tanggal = LocalDateTime.now();
    }

    /**
     * Menambahkan produk ke keranjang setelah memeriksa stok.
     *
     * @param produk produk yang dibeli
     * @param jumlah jumlah pembelian
     * @throws IllegalArgumentException jika produk null, jumlah tidak positif, atau stok kurang
     * @throws IllegalStateException jika invoice sudah diproses
     */
    public void tambahItem(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk belum dipilih.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        if (status != Status.MENUNGGU) {
            throw new IllegalStateException("Invoice sudah diproses.");
        }
        ItemTransaksi existing = cariItem(produk);
        int jumlahDalamKeranjang = existing == null ? 0 : existing.getJumlah();
        if (jumlahDalamKeranjang + jumlah > produk.getStok()) {
            throw new IllegalArgumentException("Stok " + produk.getNama() + " tidak cukup.");
        }
        if (existing == null) {
            daftarItem.add(new ItemTransaksi(produk, jumlah));
        } else {
            existing.tambahJumlah(jumlah);
        }
    }

    /**
     * Menghapus item dari keranjang sebelum transaksi diproses.
     *
     * @param item item yang dihapus
     * @throws IllegalStateException jika invoice sudah diproses
     */
    public void hapusItem(ItemTransaksi item) {
        if (status != Status.MENUNGGU) {
            throw new IllegalStateException("Invoice sudah diproses.");
        }
        daftarItem.remove(item);
    }

    private ItemTransaksi cariItem(Produk produk) {
        for (ItemTransaksi item : daftarItem) {
            if (item.getProduk().getKode().equals(produk.getKode())) {
                return item;
            }
        }
        return null;
    }

    /** @return subtotal sebelum diskon */
    public long getSubtotal() {
        long total = 0;
        for (ItemTransaksi item : daftarItem) {
            total = Math.addExact(total, item.getSubtotal());
        }
        return total;
    }

    /** @return nominal potongan dari diskon persentase */
    public long getTotalDiskonPersen() {
        return Math.round(getSubtotal() * (diskonPersen / PEMBAGI_PERSEN));
    }

    /**
     * Menghitung total tagihan setelah seluruh diskon dan biaya tambahan.
     *
     * @return total tagihan
     * @throws IllegalStateException jika total diskon melebihi subtotal
     */
    public long getTotal() {
        long potongan = Math.addExact(diskon, getTotalDiskonPersen());
        if (potongan > getSubtotal()) {
            throw new IllegalStateException("Total diskon melebihi subtotal.");
        }
        return Math.addExact(Math.subtractExact(getSubtotal(), potongan), ongkosKirim);
    }

    /**
     * Memproses transaksi dan mengurangi stok tepat satu kali.
     *
     * @throws IllegalStateException jika sudah diproses, keranjang kosong, atau diskon berlebih
     * @throws IllegalArgumentException jika stok produk tidak mencukupi
     */
    public void proses() {
        if (status != Status.MENUNGGU) {
            throw new IllegalStateException("Transaksi sudah diproses.");
        }
        if (daftarItem.isEmpty()) {
            throw new IllegalStateException("Keranjang masih kosong.");
        }
        getTotal(); // memvalidasi diskon sebelum stok diubah
        for (ItemTransaksi item : daftarItem) {
            if (item.getJumlah() > item.getProduk().getStok()) {
                throw new IllegalArgumentException("Stok " + item.getNamaProduk() + " tidak cukup.");
            }
        }
        for (ItemTransaksi item : daftarItem) {
            item.getProduk().kurangiStok(item.getJumlah());
        }
        tanggal = LocalDateTime.now();
        status = Status.DIPROSES;
    }

    /**
     * Mencatat pembayaran penuh atau sebagian. Transaksi tetap tersimpan sebagai belum lunas
     * jika pembayaran lebih kecil daripada total tagihan.
     *
     * @param nominal nominal yang dibayarkan
     * @return kembalian (0 jika belum lunas)
     * @throws IllegalArgumentException jika nominal negatif
     * @throws IllegalStateException jika invoice sudah lunas atau tidak dapat diproses
     */
    public long catatPembayaran(long nominal) {
        if (nominal < 0) {
            throw new IllegalArgumentException("Pembayaran tidak boleh negatif.");
        }
        if (status == Status.SELESAI) {
            throw new IllegalStateException("Invoice sudah lunas.");
        }
        if (status == Status.MENUNGGU) {
            proses();
        }
        jumlahDibayar = Math.addExact(jumlahDibayar, nominal);
        if (jumlahDibayar >= getTotal()) {
            status = Status.SELESAI;
        }
        return Math.max(0, jumlahDibayar - getTotal());
    }

    /**
     * Pembayaran penuh sekaligus (dipakai ConsoleApp).
     *
     * @param uangDibayar uang yang diberikan pembeli
     * @return kembalian
     * @throws IllegalArgumentException jika uang kurang dari total
     */
    public long bayar(long uangDibayar) {
        if (uangDibayar < getTotal()) {
            throw new IllegalArgumentException("Uang pembayaran kurang.");
        }
        return catatPembayaran(uangDibayar);
    }

    /**
     * Mengubah jumlah pembayaran tersimpan untuk koreksi administrasi riwayat.
     *
     * @param nominal total nominal yang sudah dibayar
     * @throws IllegalArgumentException jika nominal negatif
     * @throws IllegalStateException jika invoice belum diproses
     */
    public void koreksiPembayaran(long nominal) {
        if (nominal < 0) {
            throw new IllegalArgumentException("Pembayaran tidak boleh negatif.");
        }
        if (status == Status.MENUNGGU) {
            throw new IllegalStateException("Invoice belum diproses.");
        }
        jumlahDibayar = nominal;
        status = jumlahDibayar >= getTotal() ? Status.SELESAI : Status.DIPROSES;
    }

    /**
     * Memulihkan item invoice dari CSV tanpa mengubah stok produk, memakai
     * nama dan harga yang tercatat saat transaksi.
     *
     * @param produk produk yang tercatat pada invoice
     * @param jumlah jumlah produk pada invoice
     * @param namaProduk nama produk saat transaksi
     * @param hargaSatuan harga satuan saat transaksi
     * @throws IllegalArgumentException jika data tidak valid
     */
    public void pulihkanItem(Produk produk, int jumlah, String namaProduk, long hargaSatuan) {
        daftarItem.add(new ItemTransaksi(produk, jumlah, namaProduk, hargaSatuan));
    }

    /**
     * Memulihkan item invoice dengan nama dan harga produk saat ini.
     *
     * @param produk produk yang tercatat pada invoice
     * @param jumlah jumlah produk pada invoice
     * @throws IllegalArgumentException jika produk null atau jumlah tidak valid
     */
    public void pulihkanItem(Produk produk, int jumlah) {
        daftarItem.add(new ItemTransaksi(produk, jumlah));
    }

    /**
     * Memulihkan status dan nominal pembayaran invoice dari CSV.
     * Harus dipanggil setelah semua item dipulihkan agar total sudah benar.
     *
     * @param statusTersimpan status transaksi yang tersimpan
     * @param nominalDibayar jumlah uang yang telah dibayarkan
     * @throws IllegalArgumentException jika status null atau pembayaran negatif
     */
    public void pulihkanPembayaran(Status statusTersimpan, long nominalDibayar) {
        if (statusTersimpan == null) {
            throw new IllegalArgumentException("Status wajib diisi.");
        }
        if (nominalDibayar < 0) {
            throw new IllegalArgumentException("Pembayaran tidak boleh negatif.");
        }
        this.jumlahDibayar = nominalDibayar;
        if (statusTersimpan == Status.MENUNGGU) {
            this.status = Status.MENUNGGU;
        } else {
            this.status = nominalDibayar >= getTotal() ? Status.SELESAI : Status.DIPROSES;
        }
    }

    /** @return nomor invoice */
    public String getNoInvoice() {
        return noInvoice;
    }

    /** @return tanggal transaksi */
    public LocalDateTime getTanggal() {
        return tanggal;
    }

    /**
     * Mengatur tanggal saat memuat ulang data transaksi dari CSV.
     *
     * @param tanggal tanggal transaksi
     * @throws IllegalArgumentException jika tanggal null
     */
    public void setTanggal(LocalDateTime tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal transaksi wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    /** @return daftar item (tidak dapat diubah langsung) */
    public List<ItemTransaksi> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }

    /** @return nama pelanggan */
    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    /**
     * Mengatur nama pelanggan; kosong berarti Pelanggan Umum.
     *
     * @param namaPelanggan nama pelanggan
     */
    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan == null || namaPelanggan.isBlank()
                ? PELANGGAN_UMUM : namaPelanggan.trim();
    }

    /** @return jenis transaksi */
    public Jenis getJenis() {
        return jenis;
    }

    /**
     * Mengatur jenis transaksi.
     *
     * @param jenis jenis transaksi
     * @throws IllegalArgumentException jika jenis null
     */
    public void setJenis(Jenis jenis) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis transaksi wajib diisi.");
        }
        this.jenis = jenis;
    }

    /** @return metode pembayaran */
    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    /**
     * Mengatur metode pembayaran.
     *
     * @param metodePembayaran metode pembayaran
     * @throws IllegalArgumentException jika kosong
     */
    public void setMetodePembayaran(String metodePembayaran) {
        if (metodePembayaran == null || metodePembayaran.isBlank()) {
            throw new IllegalArgumentException("Metode pembayaran wajib diisi.");
        }
        this.metodePembayaran = metodePembayaran.trim();
    }

    /** @return true jika invoice sudah lunas */
    public boolean isLunas() {
        return status == Status.SELESAI;
    }

    /** @return status transaksi */
    public Status getStatus() {
        return status;
    }

    /** @return diskon nominal tambahan */
    public long getDiskon() {
        return diskon;
    }

    /**
     * Mengatur diskon nominal.
     *
     * @param diskon diskon nominal
     * @throws IllegalArgumentException jika negatif
     */
    public void setDiskon(long diskon) {
        if (diskon < 0) {
            throw new IllegalArgumentException("Diskon tidak boleh negatif.");
        }
        this.diskon = diskon;
    }

    /** @return diskon dalam persen */
    public int getDiskonPersen() {
        return diskonPersen;
    }

    /**
     * Mengatur diskon persen.
     *
     * @param persen diskon 0 sampai 100
     * @throws IllegalArgumentException jika di luar 0 sampai 100
     */
    public void setDiskonPersen(int persen) {
        if (persen < 0 || persen > PERSEN_MAKSIMUM) {
            throw new IllegalArgumentException("Diskon harus antara 0 sampai 100 persen.");
        }
        this.diskonPersen = persen;
    }

    /** @return total uang yang sudah dibayar */
    public long getJumlahDibayar() {
        return jumlahDibayar;
    }

    /** @return sisa tagihan (tidak pernah negatif) */
    public long getSisaTagihan() {
        return Math.max(0, getTotal() - jumlahDibayar);
    }

    /** @return ongkos kirim */
    public long getOngkosKirim() {
        return ongkosKirim;
    }

    /**
     * Mengatur ongkos kirim.
     *
     * @param ongkosKirim ongkos kirim
     * @throws IllegalArgumentException jika negatif
     */
    public void setOngkosKirim(long ongkosKirim) {
        if (ongkosKirim < 0) {
            throw new IllegalArgumentException("Ongkos kirim tidak boleh negatif.");
        }
        this.ongkosKirim = ongkosKirim;
    }

    /** @return catatan transaksi */
    public String getCatatan() {
        return catatan;
    }

    /**
     * Mengatur catatan transaksi.
     *
     * @param catatan catatan; null menjadi teks kosong
     */
    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan.trim();
    }
}
