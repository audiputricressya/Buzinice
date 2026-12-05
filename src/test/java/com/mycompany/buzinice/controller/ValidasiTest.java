package com.mycompany.buzinice.controller;

import com.mycompany.buzinice.controller.Validasi;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ValidasiTest {

    @Test
    void teksWajibMemangkasDanMenolakKosong() {
        assertEquals("abc", Validasi.teksWajib("  abc ", "Nama"));
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> Validasi.teksWajib("  ", "Nama")),
                () -> assertThrows(IllegalArgumentException.class, () -> Validasi.teksWajib(null, "Nama"))
        );
    }

    @Test
    void bilanganValidDiterima() {
        assertEquals(25000L, Validasi.bilanganLong(" 25000 ", "Harga"));
        assertEquals(7, Validasi.bilanganInt("7", "Stok"));
        assertEquals(0, Validasi.bilanganLongOpsional("", "Bayar"));
        assertEquals(0, Validasi.bilanganIntOpsional(null, "Diskon"));
    }

    @Test
    void bilanganTidakValidMenghasilkanPesanJelas() {
        IllegalArgumentException salah = assertThrows(IllegalArgumentException.class,
                () -> Validasi.bilanganInt("abc", "Stok"));
        assertEquals("Stok harus berupa angka bulat.", salah.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Validasi.bilanganLong("12.5", "Harga"));
        assertThrows(IllegalArgumentException.class, () -> Validasi.bilanganInt("99999999999", "Stok"));
    }
}