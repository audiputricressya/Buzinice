package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.model.Transaksi;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransaksiTest {

    @Test
    void transaksiNormalDenganUangPas() {
        Produk produk = new Produk(
                "P003", "Matcha Cheesecake", 25000, 4
        );

        Transaksi transaksi = new Transaksi("INV-20261204-003");
        transaksi.setNamaPelanggan("yu");
        transaksi.tambahItem(produk, 1);

        long kembalian = transaksi.bayar(25000);

        assertEquals(0, kembalian);
        assertTrue(transaksi.isLunas());
        assertEquals(Transaksi.Status.SELESAI, transaksi.getStatus());
        assertEquals(3, produk.getStok());
        assertEquals(25000, transaksi.getTotal());
    }

    @Test
    void transaksiMengembalikanKembalian() {
        Produk produk = new Produk(
                "P001", "Matcha Latte", 18000, 10
        );

        Transaksi transaksi = new Transaksi("INV-20261204-004");
        transaksi.tambahItem(produk, 1);

        assertEquals(2000, transaksi.bayar(20000));
        assertEquals(9, produk.getStok());
    }

    @Test
    void menolakPembayaranKurangTanpaMengurangiStok() {
        Produk produk = new Produk(
                "P003", "Matcha Cheesecake", 25000, 4
        );

        Transaksi transaksi = new Transaksi("INV-20261204-005");
        transaksi.tambahItem(produk, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> transaksi.bayar(20000)
        );

        assertEquals(4, produk.getStok());
        assertFalse(transaksi.isLunas());
    }

    @Test
    void menolakPembayaranNegatif() {
        Produk produk = new Produk(
                "P001", "Matcha Latte", 18000, 10
        );

        Transaksi transaksi = new Transaksi("INV-20261204-006");
        transaksi.tambahItem(produk, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> transaksi.bayar(-1)
        );

        assertEquals(10, produk.getStok());
    }

    @Test
    void menolakJumlahMelebihiStokDanJumlahNol() {
        Produk produk = new Produk(
                "P004", "Matcha Cookies", 10000, 0
        );

        Transaksi transaksi = new Transaksi("INV-20261204-007");

        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> transaksi.tambahItem(produk, 1)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> transaksi.tambahItem(produk, 0)
                )
        );
    }

    @Test
    void diskonDanOngkirDihitungDenganBenar() {
        Produk produk = new Produk(
                "P002", "Matcha Salted Caramel", 17000, 14
        );

        Transaksi transaksi = new Transaksi("INV-20261204-008");
        transaksi.tambahItem(produk, 1);
        transaksi.setDiskon(1000);
        transaksi.setOngkosKirim(2000);

        assertEquals(18000, transaksi.getTotal());
    }

    @Test
    void menolakNilaiDiskonDanOngkirNegatif() {
        Transaksi transaksi = new Transaksi("INV-20261204-009");

        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> transaksi.setDiskon(-1)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> transaksi.setOngkosKirim(-1)
                )
        );
    }

    @Test
    void pembayaranSebagianMenyimpanInvoiceBelumLunasDanMengurangiStok() {
        Produk produk = new Produk(
                "P003", "Matcha Cheesecake", 25000, 4
        );

        Transaksi transaksi = new Transaksi("INV-20261204-003");
        transaksi.setNamaPelanggan("yu");
        transaksi.tambahItem(produk, 1);

        transaksi.proses();
        transaksi.catatPembayaran(12500);

        assertEquals(25000, transaksi.getTotal());
        assertEquals(12500, transaksi.getJumlahDibayar());
        assertEquals(12500, transaksi.getSisaTagihan());
        assertFalse(transaksi.isLunas());
        assertEquals(Transaksi.Status.DIPROSES, transaksi.getStatus());
        assertEquals(3, produk.getStok());
    }

    @Test
    void pembayaranTambahanMengubahStatusMenjadiLunas() {
        Produk produk = new Produk(
                "P003", "Matcha Cheesecake", 25000, 4
        );

        Transaksi transaksi = new Transaksi("INV-20261204-003");
        transaksi.tambahItem(produk, 1);
        transaksi.proses();

        transaksi.catatPembayaran(12500);
        transaksi.catatPembayaran(12500);

        assertTrue(transaksi.isLunas());
        assertEquals(Transaksi.Status.SELESAI, transaksi.getStatus());
        assertEquals(0, transaksi.getSisaTagihan());
    }

    @Test
    void prosesTanpaItemDitolak() {
        Transaksi transaksi = new Transaksi("INV-KOSONG");

        assertThrows(IllegalStateException.class, transaksi::proses);
    }

    @Test
    void pembayaranNegatifTidakMengurangiStok() {
        Produk produk = new Produk("P001", "Matcha Latte", 18000, 10);
        Transaksi transaksi = new Transaksi("INV-NEG");
        transaksi.tambahItem(produk, 1);

        assertThrows(IllegalArgumentException.class, () -> transaksi.catatPembayaran(-5));

        assertEquals(10, produk.getStok());
        assertEquals(Transaksi.Status.MENUNGGU, transaksi.getStatus());
    }

    @Test
    void diskonPersenDihitungDanDibatasi() {
        Produk produk = new Produk("P001", "Matcha Latte", 20000, 10);
        Transaksi transaksi = new Transaksi("INV-DISKON");
        transaksi.tambahItem(produk, 1);
        transaksi.setDiskonPersen(10);

        assertEquals(2000, transaksi.getTotalDiskonPersen());
        assertEquals(18000, transaksi.getTotal());
        assertThrows(IllegalArgumentException.class, () -> transaksi.setDiskonPersen(101));
        assertThrows(IllegalArgumentException.class, () -> transaksi.setDiskonPersen(-1));
    }

    @Test
    void diskonNominalMelebihiSubtotalDitolakSebelumStokBerkurang() {
        Produk produk = new Produk("P001", "Matcha Latte", 10000, 10);
        Transaksi transaksi = new Transaksi("INV-DISKON2");
        transaksi.tambahItem(produk, 1);
        transaksi.setDiskon(20000);

        assertThrows(IllegalStateException.class, transaksi::proses);
        assertEquals(10, produk.getStok());
    }

    @Test
    void koreksiPembayaranMengubahStatus() {
        Produk produk = new Produk("P001", "Matcha Latte", 10000, 10);
        Transaksi transaksi = new Transaksi("INV-KOREKSI");
        transaksi.tambahItem(produk, 1);
        transaksi.catatPembayaran(10000);
        assertTrue(transaksi.isLunas());

        transaksi.koreksiPembayaran(4000);

        assertFalse(transaksi.isLunas());
        assertEquals(6000, transaksi.getSisaTagihan());
        assertEquals(Transaksi.Status.DIPROSES, transaksi.getStatus());
    }

    @Test
    void hargaItemTidakBerubahWalauHargaProdukDiedit() {
        Produk produk = new Produk("P001", "Matcha Latte", 10000, 10);
        Transaksi transaksi = new Transaksi("INV-HARGA");
        transaksi.tambahItem(produk, 2);

        produk.setHarga(99000);

        assertEquals(20000, transaksi.getTotal());
    }
}
