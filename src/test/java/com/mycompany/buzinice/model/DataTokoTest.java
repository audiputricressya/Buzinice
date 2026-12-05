package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.model.Pengguna;
import com.mycompany.buzinice.model.Penjual;
import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.model.Transaksi;
import com.mycompany.buzinice.model.UrutanProduk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DataTokoTest {

    @Test
    void menambahProdukDanMembuatKodeBerikutnya() {
        DataToko data = new DataToko();

        data.tambahProduk(new Produk("P001", "Matcha Latte", 18000, 10));
        data.tambahProduk(new Produk("P002", "Matcha Salted Caramel", 17000, 14));
        data.tambahProduk(new Produk("P003", "Matcha Cheesecake", 25000, 4));
        data.tambahProduk(new Produk("P004", "Matcha Cookies", 10000, 0));

        assertEquals(4, data.getDaftarProduk().size());
        assertEquals("P005", data.buatKodeProduk());
        assertEquals(4, data.cariProduk("Matcha").size());
    }

    @Test
    void menolakKodeProdukDuplikat() {
        DataToko data = new DataToko();

        data.tambahProduk(new Produk("P001", "Matcha Latte", 18000, 10));

        assertThrows(
                IllegalArgumentException.class,
                () -> data.tambahProduk(
                        new Produk("P001", "Matcha Cookies", 10000, 0)
                )
        );
    }

    @Test
    void mendukungPewarisanPenggunaDanPenjual() {
        Pengguna pengguna = new Penjual(
                "Audi",
                "Buzinice Store",
                "Toko Umum"
        );

        assertEquals("Audi", pengguna.getNama());
        assertEquals("Penjual", pengguna.getPeran());
    }

    @Test
    void menghapusInvoiceMengembalikanStokProduk() {
        DataToko data = new DataToko();
        Produk produk = new Produk("P003", "Matcha Cheesecake", 25000, 4);

        data.tambahProduk(produk);

        Transaksi transaksi = new Transaksi("INV-20261204-003");
        transaksi.setNamaPelanggan("yu");
        transaksi.tambahItem(produk, 1);
        transaksi.proses();
        transaksi.catatPembayaran(12500);

        data.tambahTransaksi(transaksi);
        data.hapusTransaksi(transaksi);

        assertEquals(4, produk.getStok());
        assertTrue(data.getDaftarTransaksi().isEmpty());
    }

    @Test
    void memulihkanItemDanPembayaranTanpaMengurangiStokDuaKali() {
        Produk produk = new Produk("P003", "Matcha Cheesecake", 25000, 4);
        Transaksi transaksi = new Transaksi("INV-20261204-003");

        transaksi.pulihkanItem(produk, 1);
        transaksi.pulihkanPembayaran(Transaksi.Status.DIPROSES, 12500);

        assertEquals(25000, transaksi.getTotal());
        assertEquals(12500, transaksi.getJumlahDibayar());
        assertEquals(12500, transaksi.getSisaTagihan());
        assertEquals(4, produk.getStok());
        assertEquals(Transaksi.Status.DIPROSES, transaksi.getStatus());
    }

    @Test
    void produkYangSudahDipakaiInvoiceTidakBolehDihapus() {
        DataToko data = new DataToko();
        Produk produk = new Produk("P001", "Matcha Latte", 18000, 10);
        data.tambahProduk(produk);
        Transaksi transaksi = new Transaksi("INV-20261204-001");
        transaksi.tambahItem(produk, 1);
        transaksi.bayar(18000);
        data.tambahTransaksi(transaksi);

        assertThrows(IllegalStateException.class, () -> data.hapusProduk(produk));
        assertEquals(1, data.getDaftarProduk().size());
    }

    @Test
    void produkTanpaInvoiceBolehDihapus() {
        DataToko data = new DataToko();
        Produk produk = new Produk("P001", "Matcha Latte", 18000, 10);
        data.tambahProduk(produk);

        data.hapusProduk(produk);

        assertTrue(data.getDaftarProduk().isEmpty());
    }

    @Test
    void cariProdukDenganUrutanStokTerendah() {
        DataToko data = new DataToko();
        data.tambahProduk(new Produk("P001", "Teh", 5000, 9));
        data.tambahProduk(new Produk("P002", "Kopi", 6000, 2));
        data.tambahProduk(new Produk("P003", "Susu", 7000, 5));

        assertEquals("P002", data.cariProduk("", UrutanProduk.STOK_TERENDAH).get(0).getKode());
        assertEquals("P001", data.cariProduk("", UrutanProduk.STOK_TERTINGGI).get(0).getKode());
        assertEquals("P002", data.cariProduk("", null).get(0).getKode()); // default Nama A-Z: Kopi
    }

    @Test
    void menghitungPemasukanLunasDanInvoiceBelumLunas() {
        DataToko data = new DataToko();
        Produk produk = new Produk("P001", "Matcha Latte", 18000, 10);
        data.tambahProduk(produk);

        Transaksi lunas = new Transaksi("INV-1");
        lunas.tambahItem(produk, 1);
        lunas.bayar(18000);
        Transaksi sebagian = new Transaksi("INV-2");
        sebagian.tambahItem(produk, 1);
        sebagian.catatPembayaran(5000);
        data.tambahTransaksi(lunas);
        data.tambahTransaksi(sebagian);

        assertEquals(18000, data.hitungTotalPemasukan());
        assertEquals(1, data.hitungJumlahBelumLunas());
    }

    @Test
    void menolakInvoiceDuplikat() {
        DataToko data = new DataToko();
        data.tambahTransaksi(new Transaksi("INV-1"));

        assertThrows(IllegalArgumentException.class,
                () -> data.tambahTransaksi(new Transaksi("INV-1")));
    }

    @Test
    void nomorInvoiceBerikutnyaBertambah() {
        DataToko data = new DataToko();
        String pertama = data.buatNomorInvoice();
        data.tambahTransaksi(new Transaksi(pertama));

        assertTrue(pertama.endsWith("-001"));
        assertTrue(data.buatNomorInvoice().endsWith("-002"));
    }
}
