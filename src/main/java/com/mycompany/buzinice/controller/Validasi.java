package com.mycompany.buzinice.controller;

/**
 * Utility validasi input untuk controller aplikasi Buzinice.
 */
public class Validasi {

    private Validasi() {
    }

    /**
     * Memangkas spasi awal/akhir teks wajib dan menolak nilai kosong atau null.
     *
     * @param nilai nilai input mentah
     * @param namaField label field untuk pesan error
     * @return teks yang sudah di-trim
     * @throws IllegalArgumentException jika nilai null atau kosong setelah di-trim
     */
    public static String teksWajib(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
        return nilai.trim();
    }

    /**
     * Mengonversi teks angka bulat menjadi tipe long.
     *
     * @param nilai input angka bulat
     * @param namaField label field untuk pesan error
     * @return nilai long hasil parsing
     * @throws IllegalArgumentException jika bukan angka bulat valid atau di luar jangkauan long
     */
    public static long bilanganLong(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.");
        }
        try {
            return Long.parseLong(nilai.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.", ex);
        }
    }

    /**
     * Mengonversi teks angka bulat menjadi tipe int.
     *
     * @param nilai input angka bulat
     * @param namaField label field untuk pesan error
     * @return nilai int hasil parsing
     * @throws IllegalArgumentException jika bukan angka bulat valid atau di luar jangkauan int
     */
    public static int bilanganInt(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.");
        }
        try {
            return Integer.parseInt(nilai.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(namaField + " harus berupa angka bulat.", ex);
        }
    }

    /**
     * Mengonversi teks angka bulat opsional menjadi long (mengembalikan 0 jika kosong/null).
     *
     * @param nilai input angka opsional
     * @param namaField label field untuk pesan error
     * @return nilai long hasil parsing atau 0L jika kosong/null
     * @throws IllegalArgumentException jika terisi namun bukan angka bulat valid
     */
    public static long bilanganLongOpsional(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            return 0L;
        }
        return bilanganLong(nilai, namaField);
    }

    /**
     * Mengonversi teks angka bulat opsional menjadi int (mengembalikan 0 jika kosong/null).
     *
     * @param nilai input angka opsional
     * @param namaField label field untuk pesan error
     * @return nilai int hasil parsing atau 0 jika kosong/null
     * @throws IllegalArgumentException jika terisi namun bukan angka bulat valid
     */
    public static int bilanganIntOpsional(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            return 0;
        }
        return bilanganInt(nilai, namaField);
    }
}