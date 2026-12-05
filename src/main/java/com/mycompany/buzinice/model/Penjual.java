package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Pengguna;

/**
 * Pengguna yang bertugas sebagai penjual dan memiliki satu profil toko.
 */
public class Penjual extends Pengguna {
    private static final long serialVersionUID = 1L;
    private static final String PERAN_PENJUAL = "Penjual";
    private final Toko toko;

    /**
     * Membuat penjual beserta toko miliknya.
     * @param nama nama penjual
     * @param namaToko nama toko
     * @param kategoriToko kategori toko
     */
    public Penjual(String nama, String namaToko, String kategoriToko) {
        super(nama);
        this.toko = new Toko(namaToko, kategoriToko);
    }

    /** @return toko yang dimiliki penjual */
    public Toko getToko() { return toko; }

    /** @return peran Penjual */
    @Override public String getPeran() { return PERAN_PENJUAL; }
}
