package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Produk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProdukTest {

    @Test
    void membuatProdukDenganStokNol() {
        Produk produk = new Produk(
                "P004", "Matcha Cookies", 10000, 0
        );

        assertEquals("Matcha Cookies", produk.getNama());
        assertEquals(10000, produk.getHarga());
        assertEquals(0, produk.getStok());
        assertTrue(produk.isStokMenipis());
    }

    @Test
    void menambahDanMengurangiStok() {
        Produk produk = new Produk(
                "P003", "Matcha Cheesecake", 25000, 4
        );

        produk.tambahStok(3);
        produk.kurangiStok(2);

        assertEquals(5, produk.getStok());
    }

    @Test
    void menolakHargaNegatifDanStokNegatif() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Produk("P001", "Matcha Latte", -1, 10)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Produk("P004", "Matcha Cookies", 10000, -1)
                )
        );
    }

    @Test
    void menolakPenguranganStokMelebihiPersediaan() {
        Produk produk = new Produk(
                "P003", "Matcha Cheesecake", 25000, 4
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> produk.kurangiStok(5)
        );

        assertEquals(4, produk.getStok());
    }

    @Test
    void kondisiStokSesuaiBatas() {
        assertEquals(Produk.KONDISI_HABIS, new Produk("P1", "A", 1000, 0).getKondisiStok());
        assertEquals(Produk.KONDISI_MENIPIS,
                new Produk("P2", "B", 1000, Produk.BATAS_STOK_MENIPIS).getKondisiStok());
        assertEquals(Produk.KONDISI_AMAN,
                new Produk("P3", "C", 1000, Produk.BATAS_STOK_MENIPIS + 1).getKondisiStok());
    }

    @Test
    void menolakKodeKosongDanHargaNol() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new Produk(" ", "A", 1000, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> new Produk("P1", "A", 0, 1))
        );
    }
}
