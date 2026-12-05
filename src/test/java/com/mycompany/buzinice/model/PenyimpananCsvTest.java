package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.model.PenyimpananCsv;
import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.model.Transaksi;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PenyimpananCsvTest {

    @TempDir
    Path folder;

    @Test
    void simpanLaluMuatMengembalikanDataYangSama() throws IOException {
        PenyimpananCsv penyimpanan = new PenyimpananCsv(folder);
        DataToko asal = new DataToko(penyimpanan);
        asal.getPenjual().setNama("Audi, \"Owner\"");
        Produk produk = new Produk("P001", "Matcha, Latte", 18000, 10);
        asal.tambahProduk(produk);
        Transaksi transaksi = new Transaksi("INV-20261204-001");
        transaksi.setNamaPelanggan("Budi");
        transaksi.tambahItem(produk, 2);
        transaksi.catatPembayaran(10000);
        asal.tambahTransaksi(transaksi);
        assertTrue(asal.simpan());

        DataToko hasil = DataToko.muat(penyimpanan);

        assertEquals("Audi, \"Owner\"", hasil.getPenjual().getNama());
        assertEquals("Matcha, Latte", hasil.getDaftarProduk().get(0).getNama());
        assertEquals(8, hasil.getDaftarProduk().get(0).getStok());
        Transaksi dimuat = hasil.getDaftarTransaksi().get(0);
        assertEquals(36000, dimuat.getTotal());
        assertEquals(10000, dimuat.getJumlahDibayar());
        assertEquals(Transaksi.Status.DIPROSES, dimuat.getStatus());
        assertFalse(dimuat.isLunas());
    }

    @Test
    void riwayatMemakaiHargaLamaMeskipunHargaProdukBerubah() throws IOException {
        PenyimpananCsv penyimpanan = new PenyimpananCsv(folder);
        DataToko asal = new DataToko(penyimpanan);
        Produk produk = new Produk("P001", "Matcha Latte", 18000, 10);
        asal.tambahProduk(produk);
        Transaksi transaksi = new Transaksi("INV-1");
        transaksi.tambahItem(produk, 1);
        transaksi.bayar(18000);
        asal.tambahTransaksi(transaksi);
        produk.setHarga(50000);
        asal.simpan();

        DataToko hasil = DataToko.muat(penyimpanan);

        assertEquals(18000, hasil.getDaftarTransaksi().get(0).getTotal());
        assertEquals(50000, hasil.getDaftarProduk().get(0).getHarga());
    }

    @Test
    void fileTidakAdaMenghasilkanDataKosongTanpaError() {
        DataToko hasil = DataToko.muat(new PenyimpananCsv(folder.resolve("tidak-ada")));

        assertTrue(hasil.getDaftarProduk().isEmpty());
        assertTrue(hasil.getDaftarTransaksi().isEmpty());
    }

    @Test
    void profilRusakTidakMenghalangiPemuatanProduk() throws IOException {
        Files.writeString(folder.resolve("profil.csv"),
                "nama_penjual,kontak,nama_toko,kategori,deskripsi,alamat,info_pembayaran\n"
                + "\"\",\"x\",\"\",\"\",\"\",\"\",\"\"\n");
        Files.writeString(folder.resolve("produk.csv"),
                "kode,nama,harga,stok\n\"P001\",\"Teh\",5000,3\n\"P002\",\"Rusak\",abc,3\n");

        DataToko hasil = DataToko.muat(new PenyimpananCsv(folder));

        assertEquals(1, hasil.getDaftarProduk().size());
        assertEquals("Teh", hasil.getDaftarProduk().get(0).getNama());
    }
}
