package com.mycompany.buzinice.view;

import com.mycompany.buzinice.model.ItemTransaksi;
import com.mycompany.buzinice.model.Produk;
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

/** Halaman kasir untuk membuat invoice dan menerima pembayaran penuh atau sebagian. */
public class KasirView {
    private static final String STYLE_TOTAL = "-fx-font-size: 17px; -fx-font-weight: bold;";
    private static final String JUMLAH_AWAL = "1";
    private static final String DISKON_AWAL = "0";
    private static final double JARAK_BARIS = 8;
    private static final double JARAK_RINGKASAN = 5;

    private final ComboBox<Produk> produk = new ComboBox<>();
    private final TextField jumlah = new TextField(JUMLAH_AWAL);
    private final TextField pelanggan = new TextField();
    private final TextField diskonPersen = new TextField(DISKON_AWAL);
    private final TextField pembayaran = new TextField();
    private final Button tambah = new Button("Tambah ke Keranjang");
    private final Button hapusItem = new Button("Hapus Item");
    private final Button checkout = new Button("Simpan Invoice");
    private final TableView<ItemTransaksi> keranjang = new TableView<>();
    private final Label subtotal = new Label("Subtotal: Rp0");
    private final Label diskon = new Label("Diskon: Rp0");
    private final Label total = new Label("Total Tagihan: Rp0");
    private final VBox root = new VBox(KomponenUmum.JARAK);

    /** Membuat halaman kasir. */
    public KasirView() {
        pelanggan.setPromptText("Nama pelanggan (opsional)");
        produk.setPromptText("Pilih produk");
        jumlah.setPromptText("Jumlah");
        diskonPersen.setPromptText("Diskon %");
        pembayaran.setPromptText("Nominal dibayar");

        keranjang.getColumns().add(KomponenUmum.<ItemTransaksi>buatKolom("Produk",
                ItemTransaksi::getNamaProduk));
        keranjang.getColumns().add(KomponenUmum.<ItemTransaksi>buatKolom("Jumlah",
                i -> String.valueOf(i.getJumlah())));
        keranjang.getColumns().add(KomponenUmum.<ItemTransaksi>buatKolom("Harga Satuan",
                i -> KomponenUmum.rupiah(i.getHargaSatuan())));
        keranjang.getColumns().add(KomponenUmum.<ItemTransaksi>buatKolom("Subtotal",
                i -> KomponenUmum.rupiah(i.getSubtotal())));
        keranjang.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        GridPane input = new GridPane();
        input.setHgap(JARAK_BARIS);
        input.setVgap(JARAK_BARIS);
        input.addRow(0, new Label("Pelanggan"), pelanggan);
        input.addRow(1, new Label("Produk"), produk, new Label("Jumlah"), jumlah, tambah);
        input.addRow(2, new Label("Diskon (%)"), diskonPersen);

        total.setStyle(STYLE_TOTAL);
        VBox ringkasan = new VBox(JARAK_RINGKASAN, subtotal, diskon, total);
        HBox bayar = new HBox(JARAK_BARIS, new Label("Dibayar (Rp)"), pembayaran, checkout);

        root.setPadding(new Insets(KomponenUmum.PADDING));
        VBox.setVgrow(keranjang, Priority.ALWAYS);
        root.getChildren().addAll(KomponenUmum.buatJudul("Kasir"), input,
                new Label("Keranjang Belanja"), keranjang, hapusItem, ringkasan, bayar,
                new Label("Pembayaran boleh sebagian. Sisa tagihan akan tercatat sebagai BELUM LUNAS."));
    }

    /** @return komponen akar halaman */
    public Parent getRoot() {
        return root;
    }

    /** @return pilihan produk */
    public ComboBox<Produk> getProdukComboBox() {
        return produk;
    }

    /** @return kolom jumlah beli */
    public TextField getJumlahField() {
        return jumlah;
    }

    /** @return kolom nama pelanggan */
    public TextField getPelangganField() {
        return pelanggan;
    }

    /** @return kolom diskon persen */
    public TextField getDiskonPersenField() {
        return diskonPersen;
    }

    /** @return kolom nominal pembayaran */
    public TextField getPembayaranField() {
        return pembayaran;
    }

    /** @return tombol tambah ke keranjang */
    public Button getTambahButton() {
        return tambah;
    }

    /** @return tombol simpan invoice */
    public Button getCheckoutButton() {
        return checkout;
    }

    /** @return tombol hapus item keranjang */
    public Button getHapusItemButton() {
        return hapusItem;
    }

    /** @return tabel keranjang */
    public TableView<ItemTransaksi> getKeranjangTable() {
        return keranjang;
    }

    /** @return label subtotal */
    public Label getSubtotalLabel() {
        return subtotal;
    }

    /** @return label diskon */
    public Label getDiskonLabel() {
        return diskon;
    }

    /** @return label total tagihan */
    public Label getTotalLabel() {
        return total;
    }
}
