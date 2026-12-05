package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Produk;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Mengelola data inti toko: profil penjual, produk, dan transaksi.
 * Penyimpanan ke CSV didelegasikan ke {@link PenyimpananCsv}.
 */
public class DataToko {
    private static final String FORMAT_KODE_PRODUK = "P%03d";
    private static final String FORMAT_INVOICE = "INV-%s-%03d";
    private static final String AWALAN_INVOICE = "INV-";
    private static final String POLA_KODE_PRODUK = "P\\d+";
    private static final String PEMISAH_INVOICE = "-";

    private final Penjual penjual = new Penjual("Pemilik Toko", "Toko Saya", "Umum");
    private final List<Produk> daftarProduk = new ArrayList<>();
    private final List<Transaksi> daftarTransaksi = new ArrayList<>();
    private final PenyimpananCsv penyimpanan;

    /** Membuat data kosong yang menyimpan ke folder "data". */
    public DataToko() {
        this(new PenyimpananCsv());
    }

    /**
     * Membuat data kosong dengan penyimpanan tertentu.
     *
     * @param penyimpanan objek yang mengelola file CSV
     */
    public DataToko(PenyimpananCsv penyimpanan) {
        this.penyimpanan = penyimpanan;
    }

    /**
     * Memuat data dari folder "data". Jika file belum ada, aplikasi mulai dengan data kosong.
     *
     * @return data toko hasil pemuatan
     */
    public static DataToko muat() {
        return muat(new PenyimpananCsv());
    }

    /**
     * Memuat data dari penyimpanan tertentu.
     *
     * @param penyimpanan sumber data CSV
     * @return data toko hasil pemuatan
     */
    public static DataToko muat(PenyimpananCsv penyimpanan) {
        DataToko data = new DataToko(penyimpanan);
        penyimpanan.muat(data);
        return data;
    }

    /**
     * Menyimpan seluruh data ke file CSV.
     *
     * @return true jika berhasil, false jika terjadi kesalahan I/O
     */
    public boolean simpan() {
        try {
            penyimpanan.simpan(this);
            return true;
        } catch (IOException exception) {
            System.err.println("Gagal menyimpan database CSV: " + exception.getMessage());
            return false;
        }
    }

    /** @return penjual pemilik toko */
    public Penjual getPenjual() {
        return penjual;
    }

    /** @return daftar produk (tidak dapat diubah langsung) */
    public List<Produk> getDaftarProduk() {
        return Collections.unmodifiableList(daftarProduk);
    }

    /** @return daftar transaksi (tidak dapat diubah langsung) */
    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    /**
     * Menambah produk baru.
     *
     * @param produk produk yang ditambahkan
     * @throws IllegalArgumentException jika produk null atau kodenya sudah dipakai
     */
    public void tambahProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh null.");
        }
        boolean kodeSudahAda = daftarProduk.stream()
                .anyMatch(item -> item.getKode().equalsIgnoreCase(produk.getKode()));
        if (kodeSudahAda) {
            throw new IllegalArgumentException("Kode produk sudah digunakan.");
        }
        daftarProduk.add(produk);
    }

    /**
     * Menghapus produk. Produk yang sudah tercatat pada invoice tidak boleh dihapus
     * agar riwayat transaksi tetap utuh setelah aplikasi dibuka kembali.
     *
     * @param produk produk yang dihapus
     * @throws IllegalStateException jika produk sudah dipakai pada invoice
     */
    public void hapusProduk(Produk produk) {
        if (isProdukDipakaiTransaksi(produk)) {
            throw new IllegalStateException(
                    "Produk sudah tercatat pada invoice dan tidak dapat dihapus.");
        }
        daftarProduk.remove(produk);
    }

    private boolean isProdukDipakaiTransaksi(Produk produk) {
        for (Transaksi transaksi : daftarTransaksi) {
            for (ItemTransaksi item : transaksi.getDaftarItem()) {
                if (item.getProduk().getKode().equals(produk.getKode())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** @return kode produk berikutnya, misalnya P005 */
    public String buatKodeProduk() {
        int terbesar = 0;
        for (Produk produk : daftarProduk) {
            String kode = produk.getKode();
            if (kode.matches(POLA_KODE_PRODUK)) {
                terbesar = Math.max(terbesar, Integer.parseInt(kode.substring(1)));
            }
        }
        return String.format(FORMAT_KODE_PRODUK, terbesar + 1);
    }

    /**
     * Mencari produk berdasarkan nama atau kode.
     *
     * @param kata kata kunci; kosong berarti semua produk
     * @return produk yang cocok
     */
    public List<Produk> cariProduk(String kata) {
        String kunci = kata == null ? "" : kata.trim().toLowerCase(Locale.ROOT);
        List<Produk> hasil = new ArrayList<>();
        for (Produk produk : daftarProduk) {
            if (kunci.isEmpty()
                    || produk.getNama().toLowerCase(Locale.ROOT).contains(kunci)
                    || produk.getKode().toLowerCase(Locale.ROOT).contains(kunci)) {
                hasil.add(produk);
            }
        }
        return hasil;
    }

    /**
     * Mencari produk lalu mengurutkannya.
     *
     * @param kata kata kunci pencarian
     * @param urutan jenis pengurutan; null berarti Nama A-Z
     * @return daftar produk terurut
     */
    public List<Produk> cariProduk(String kata, UrutanProduk urutan) {
        UrutanProduk dipakai = urutan == null ? UrutanProduk.NAMA_A_Z : urutan;
        List<Produk> hasil = cariProduk(kata);
        hasil.sort(dipakai.getPembanding());
        return hasil;
    }

    /** @return produk yang masih memiliki stok */
    public List<Produk> getProdukTersedia() {
        return daftarProduk.stream().filter(produk -> produk.getStok() > 0)
                .collect(Collectors.toList());
    }

    /**
     * Menambah transaksi.
     *
     * @param transaksi transaksi baru
     * @throws IllegalArgumentException jika null atau nomor invoice sudah dipakai
     */
    public void tambahTransaksi(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null.");
        }
        boolean invoiceSudahAda = daftarTransaksi.stream()
                .anyMatch(item -> item.getNoInvoice().equals(transaksi.getNoInvoice()));
        if (invoiceSudahAda) {
            throw new IllegalArgumentException("Nomor invoice sudah digunakan.");
        }
        daftarTransaksi.add(transaksi);
    }

    /**
     * Menghapus transaksi dan mengembalikan stok jika transaksi sudah diproses.
     *
     * @param transaksi transaksi yang dihapus
     */
    public void hapusTransaksi(Transaksi transaksi) {
        if (transaksi == null || !daftarTransaksi.contains(transaksi)) {
            return;
        }
        if (transaksi.getStatus() != Transaksi.Status.MENUNGGU) {
            for (ItemTransaksi item : transaksi.getDaftarItem()) {
                item.getProduk().tambahStok(item.getJumlah());
            }
        }
        daftarTransaksi.remove(transaksi);
    }

    /** @return nomor invoice berikutnya untuk hari ini, misalnya INV-20261205-001 */
    public String buatNomorInvoice() {
        String tanggalHariIni = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String awalan = AWALAN_INVOICE + tanggalHariIni + PEMISAH_INVOICE;
        int nomorTerbesar = 0;
        for (Transaksi item : daftarTransaksi) {
            String nomor = item.getNoInvoice();
            if (nomor.startsWith(awalan)) {
                nomorTerbesar = Math.max(nomorTerbesar, ambilUrutan(nomor, awalan));
            }
        }
        return String.format(FORMAT_INVOICE, tanggalHariIni, nomorTerbesar + 1);
    }

    private static int ambilUrutan(String nomor, String awalan) {
        try {
            return Integer.parseInt(nomor.substring(awalan.length()));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * Mencari transaksi berdasarkan nomor invoice atau nama pelanggan, terbaru di atas.
     *
     * @param kata kata kunci; kosong berarti semua transaksi
     * @return transaksi yang cocok
     */
    public List<Transaksi> cariTransaksi(String kata) {
        String kunci = kata == null ? "" : kata.trim().toLowerCase(Locale.ROOT);
        return daftarTransaksi.stream()
                .filter(item -> kunci.isEmpty()
                        || item.getNoInvoice().toLowerCase(Locale.ROOT).contains(kunci)
                        || item.getNamaPelanggan().toLowerCase(Locale.ROOT).contains(kunci))
                .sorted(Comparator.comparing(Transaksi::getTanggal).reversed())
                .collect(Collectors.toList());
    }

    /** @return total pemasukan dari seluruh invoice yang sudah lunas */
    public long hitungTotalPemasukan() {
        return daftarTransaksi.stream().filter(Transaksi::isLunas)
                .mapToLong(Transaksi::getTotal).sum();
    }

    /** @return jumlah invoice yang belum lunas */
    public int hitungJumlahBelumLunas() {
        return (int) daftarTransaksi.stream().filter(item -> !item.isLunas()).count();
    }
}
