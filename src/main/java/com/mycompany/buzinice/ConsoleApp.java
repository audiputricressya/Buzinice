package com.mycompany.buzinice;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.model.Pengguna;
import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.model.Transaksi;
import java.util.Scanner;

/**
 * Simulasi kasir sederhana berbasis terminal untuk demonstrasi dasar Java dan OOP
 * (Scanner, control flow, class/object, encapsulation, inheritance).
 * Data pada versi console hanya berada di memori dan tidak disimpan ke CSV.
 */
public class ConsoleApp {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final String GARIS = "----------------------------------------";
    private static final String NAMA_PENJUAL = "Audi";
    private static final String NAMA_TOKO = "Buzinice Store";
    private static final String KATEGORI_TOKO = "Toko Umum";

    private static final int MENU_LIHAT_PRODUK = 1;
    private static final int MENU_TAMBAH_STOK = 2;
    private static final int MENU_TRANSAKSI = 3;
    private static final int MENU_INFO_TOKO = 4;
    private static final int MENU_KELUAR = 0;

    /**
     * Menjalankan menu kasir console.
     *
     * @param args argumen command line
     */
    public static void main(String[] args) {
        DataToko data = siapkanData();
        Pengguna pengguna = data.getPenjual(); // Polimorfisme: superclass merujuk subclass.

        System.out.println("=== BUZINICE CONSOLE CASHIER ===");
        System.out.println("Login: " + pengguna.getNama() + " (" + pengguna.getPeran() + ")");
        boolean berjalan = true;
        while (berjalan) {
            tampilkanMenu();
            if (!INPUT.hasNextInt()) {
                System.out.println("Input harus berupa angka.");
                INPUT.nextLine();
                continue;
            }
            int pilihan = INPUT.nextInt();
            INPUT.nextLine();
            berjalan = prosesMenu(pilihan, data);
        }
    }

    private static DataToko siapkanData() {
        DataToko data = new DataToko();
        data.getPenjual().setNama(NAMA_PENJUAL);
        data.getPenjual().getToko().setNamaToko(NAMA_TOKO);
        data.getPenjual().getToko().setKategori(KATEGORI_TOKO);
        data.tambahProduk(new Produk("P001", "Buku Tulis", 5000, 20));
        data.tambahProduk(new Produk("P002", "Pulpen", 3000, 15));
        data.tambahProduk(new Produk("P003", "Penghapus", 2000, 0));
        return data;
    }

    private static void tampilkanMenu() {
        System.out.println("\n" + GARIS);
        System.out.println(MENU_LIHAT_PRODUK + ". Lihat produk");
        System.out.println(MENU_TAMBAH_STOK + ". Tambah stok");
        System.out.println(MENU_TRANSAKSI + ". Transaksi penjualan");
        System.out.println(MENU_INFO_TOKO + ". Informasi toko");
        System.out.println(MENU_KELUAR + ". Keluar");
        System.out.print("Pilih menu: ");
    }

    /** @return true jika program masih berjalan, false jika pengguna memilih keluar */
    private static boolean prosesMenu(int pilihan, DataToko data) {
        switch (pilihan) {
            case MENU_LIHAT_PRODUK:
                tampilkanProduk(data);
                break;
            case MENU_TAMBAH_STOK:
                tambahStok(data);
                break;
            case MENU_TRANSAKSI:
                transaksi(data);
                break;
            case MENU_INFO_TOKO:
                System.out.println("Toko: " + data.getPenjual().getToko().getNamaToko()
                        + " | Kategori: " + data.getPenjual().getToko().getKategori());
                break;
            case MENU_KELUAR:
                System.out.println("Terima kasih telah menggunakan Buzinice.");
                return false;
            default:
                System.out.println("Menu tidak tersedia.");
                break;
        }
        return true;
    }

    private static void tampilkanProduk(DataToko data) {
        System.out.println("\nDAFTAR PRODUK");
        for (Produk produk : data.getDaftarProduk()) {
            System.out.printf("%s | %s | Rp%d | Stok: %d%n", produk.getKode(),
                    produk.getNama(), produk.getHarga(), produk.getStok());
        }
    }

    private static Produk cariProduk(DataToko data, String kode) {
        for (Produk produk : data.getDaftarProduk()) {
            if (produk.getKode().equalsIgnoreCase(kode.trim())) {
                return produk;
            }
        }
        return null;
    }

    private static void tambahStok(DataToko data) {
        tampilkanProduk(data);
        System.out.print("Masukkan kode produk: ");
        Produk produk = cariProduk(data, INPUT.nextLine());
        if (produk == null) {
            System.out.println("Produk tidak ditemukan.");
            return;
        }
        System.out.print("Jumlah stok tambahan: ");
        if (!INPUT.hasNextInt()) {
            System.out.println("Jumlah harus berupa angka.");
            INPUT.nextLine();
            return;
        }
        int jumlah = INPUT.nextInt();
        INPUT.nextLine();
        try {
            produk.tambahStok(jumlah);
            System.out.println("Stok berhasil diperbarui.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Gagal: " + exception.getMessage());
        }
    }

    private static void transaksi(DataToko data) {
        tampilkanProduk(data);
        System.out.print("Kode produk: ");
        Produk terpilih = cariProduk(data, INPUT.nextLine());
        if (terpilih == null) {
            System.out.println("Produk tidak ditemukan.");
            return;
        }
        if (terpilih.getStok() == 0) {
            System.out.println("Produk sedang habis.");
            return;
        }
        System.out.print("Jumlah beli: ");
        if (!INPUT.hasNextInt()) {
            System.out.println("Jumlah harus berupa angka.");
            INPUT.nextLine();
            return;
        }
        int jumlah = INPUT.nextInt();
        INPUT.nextLine();
        prosesPembayaran(data, terpilih, jumlah);
    }

    private static void prosesPembayaran(DataToko data, Produk produk, int jumlah) {
        try {
            Transaksi transaksi = new Transaksi(data.buatNomorInvoice());
            transaksi.tambahItem(produk, jumlah);
            System.out.println("Total: Rp" + transaksi.getTotal());
            System.out.print("Uang dibayar: Rp");
            if (!INPUT.hasNextLong()) {
                System.out.println("Nominal harus berupa angka.");
                INPUT.nextLine();
                return;
            }
            long uang = INPUT.nextLong();
            INPUT.nextLine();
            long kembalian = transaksi.bayar(uang);
            data.tambahTransaksi(transaksi);
            System.out.println("Transaksi berhasil. Kembalian: Rp" + kembalian);
            System.out.println("Sisa stok: " + produk.getStok());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Transaksi gagal: " + exception.getMessage());
        }
    }
}
