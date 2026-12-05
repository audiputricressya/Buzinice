package com.mycompany.buzinice.view;

import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.model.UrutanProduk;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Halaman CRUD produk dengan pencarian, pengurutan, dan indikator stok. */
public class ProdukView {
    private static final double JARAK_BARIS = 8;
    private static final double JARAK_FORM_VERTIKAL = 7;

    private final TableView<Produk> tabel = new TableView<>();
    private final TextField pencarian = new TextField();
    private final ComboBox<UrutanProduk> pengurutan = new ComboBox<>();
    private final TextField nama = new TextField();
    private final TextField harga = new TextField();
    private final TextField stok = new TextField();
    private final Button tambah = new Button("Tambah Produk");
    private final Button edit = new Button("Simpan Perubahan");
    private final Button hapus = new Button("Hapus");
    private final Button bersihkan = new Button("Bersihkan Form");
    private final VBox root = new VBox(KomponenUmum.JARAK);

    /** Membuat halaman manajemen produk. */
    public ProdukView() {
        pencarian.setPromptText("Cari kode atau nama produk...");
        pengurutan.getItems().addAll(UrutanProduk.values());
        pengurutan.setValue(UrutanProduk.NAMA_A_Z);

        tabel.getColumns().add(KomponenUmum.<Produk>buatKolom("Kode", Produk::getKode));
        tabel.getColumns().add(KomponenUmum.<Produk>buatKolom("Nama Produk", Produk::getNama));
        tabel.getColumns().add(KomponenUmum.<Produk>buatKolom("Harga",
                p -> KomponenUmum.rupiah(p.getHarga())));
        tabel.getColumns().add(KomponenUmum.<Produk>buatKolom("Stok", p -> String.valueOf(p.getStok())));
        tabel.getColumns().add(KomponenUmum.<Produk>buatKolom("Kondisi", Produk::getKondisiStok));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada produk. Tambahkan produk melalui form."));
        KomponenUmum.aturWarnaBarisStok(tabel);

        nama.setPromptText("Nama produk");
        harga.setPromptText("Harga (angka)");
        stok.setPromptText("Stok (angka)");
        GridPane form = new GridPane();
        form.setHgap(JARAK_BARIS);
        form.setVgap(JARAK_FORM_VERTIKAL);
        form.addRow(0, new Label("Nama"), nama, new Label("Harga"), harga, new Label("Stok"), stok);

        root.setPadding(new Insets(KomponenUmum.PADDING));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        root.getChildren().addAll(KomponenUmum.buatJudul("Manajemen Produk"),
                new HBox(JARAK_BARIS, pencarian, new Label("Urutkan:"), pengurutan), tabel,
                new Label("Form Produk"), form,
                new HBox(JARAK_BARIS, tambah, edit, hapus, bersihkan));
    }

    /** @return komponen akar halaman */
    public Parent getRoot() {
        return root;
    }

    /** @return tabel produk */
    public TableView<Produk> getTabel() {
        return tabel;
    }

    /** @return kolom input nama produk */
    public TextField getNamaField() {
        return nama;
    }

    /** @return kolom input harga produk */
    public TextField getHargaField() {
        return harga;
    }

    /** @return kolom input stok produk */
    public TextField getStokField() {
        return stok;
    }

    /** @return kolom pencarian */
    public TextField getPencarianField() {
        return pencarian;
    }

    /** @return pilihan pengurutan */
    public ComboBox<UrutanProduk> getPengurutanCombo() {
        return pengurutan;
    }

    /** @return tombol tambah produk */
    public Button getTambahButton() {
        return tambah;
    }

    /** @return tombol simpan perubahan */
    public Button getEditButton() {
        return edit;
    }

    /** @return tombol hapus produk */
    public Button getHapusButton() {
        return hapus;
    }

    /** @return tombol bersihkan form */
    public Button getBersihkanButton() {
        return bersihkan;
    }
}
