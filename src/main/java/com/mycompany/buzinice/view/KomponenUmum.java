package com.mycompany.buzinice.view;

import com.mycompany.buzinice.model.Produk;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

/**
 * Kumpulan komponen dan format yang dipakai bersama oleh semua View
 * agar tidak ada kode yang ditulis berulang.
 */
public final class KomponenUmum {
    private static final String STYLE_JUDUL = "-fx-font-size: 22px; -fx-font-weight: bold;";
    private static final String WARNA_STOK_HABIS = "-fx-background-color: #ffd6d6;";
    private static final String WARNA_STOK_MENIPIS = "-fx-background-color: #fff0c2;";
    private static final String TANPA_STYLE = "";
    private static final String AWALAN_RUPIAH = "Rp";

    /** Jarak standar antar komponen pada layout. */
    public static final double JARAK = 12;
    /** Padding standar halaman. */
    public static final double PADDING = 18;

    private KomponenUmum() {
    }

    /**
     * Membuat label judul halaman.
     *
     * @param teks teks judul
     * @return label judul
     */
    public static Label buatJudul(String teks) {
        Label judul = new Label(teks);
        judul.setStyle(STYLE_JUDUL);
        return judul;
    }

    /**
     * Membuat kolom tabel bertipe teks.
     *
     * @param <T> tipe data pada baris tabel
     * @param judul judul kolom
     * @param pengambilNilai fungsi yang mengambil teks dari satu baris
     * @return kolom tabel
     */
    public static <T> TableColumn<T, String> buatKolom(String judul, Function<T, String> pengambilNilai) {
        TableColumn<T, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(sel -> new SimpleStringProperty(pengambilNilai.apply(sel.getValue())));
        return kolom;
    }

    /**
     * Memberi warna baris tabel produk sesuai kondisi stok.
     *
     * @param tabel tabel produk
     */
    public static void aturWarnaBarisStok(TableView<Produk> tabel) {
        tabel.setRowFactory(tv -> new TableRow<Produk>() {
            @Override
            protected void updateItem(Produk produk, boolean kosong) {
                super.updateItem(produk, kosong);
                if (kosong || produk == null) {
                    setStyle(TANPA_STYLE);
                } else if (produk.getStok() == 0) {
                    setStyle(WARNA_STOK_HABIS);
                } else if (produk.isStokMenipis()) {
                    setStyle(WARNA_STOK_MENIPIS);
                } else {
                    setStyle(TANPA_STYLE);
                }
            }
        });
    }

    /**
     * Memformat angka menjadi teks rupiah sederhana.
     *
     * @param nominal jumlah uang
     * @return teks seperti "Rp25000"
     */
    public static String rupiah(long nominal) {
        return AWALAN_RUPIAH + nominal;
    }

    /**
     * Menampilkan dialog pesan dan menunggu pengguna menutupnya.
     *
     * @param jenis jenis dialog (INFORMATION, WARNING, ERROR)
     * @param pesan isi pesan
     */
    public static void tampilkanPesan(Alert.AlertType jenis, String pesan) {
        new Alert(jenis, pesan).showAndWait();
    }
}
