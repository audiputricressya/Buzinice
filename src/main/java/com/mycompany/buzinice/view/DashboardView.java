package com.mycompany.buzinice.view;

import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.model.UrutanProduk;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Dashboard berisi ringkasan usaha dan pemantauan stok produk. */
public class DashboardView {
    private static final String STYLE_ANGKA_KARTU = "-fx-font-size: 20px; -fx-font-weight: bold;";
    private static final String STYLE_KARTU = "-fx-background-color: #f3f6fa; -fx-background-radius: 8;";
    private static final double JARAK_KARTU = 7;
    private static final double JARAK_BARIS = 8;
    private static final double PADDING_KARTU = 14;
    private static final double LEBAR_MINIMUM_KARTU = 150;

    private final Label totalProduk = new Label("0");
    private final Label totalTransaksi = new Label("0");
    private final Label totalPendapatan = new Label("Rp0");
    private final Label belumLunas = new Label("0");
    private final TextField pencarian = new TextField();
    private final ComboBox<UrutanProduk> pengurutan = new ComboBox<>();
    private final TableView<Produk> tabelProduk = new TableView<>();
    private final VBox root = new VBox(KomponenUmum.JARAK);

    /** Membuat halaman dashboard. */
    public DashboardView() {
        HBox ringkasan = new HBox(KomponenUmum.JARAK,
                buatKartu("Jenis Produk", totalProduk),
                buatKartu("Jumlah Invoice", totalTransaksi),
                buatKartu("Pemasukan Lunas", totalPendapatan),
                buatKartu("Invoice Belum Lunas", belumLunas));

        pencarian.setPromptText("Cari kode atau nama produk...");
        pengurutan.getItems().addAll(UrutanProduk.values());
        pengurutan.setValue(UrutanProduk.NAMA_A_Z);

        tabelProduk.getColumns().add(KomponenUmum.<Produk>buatKolom("Kode", Produk::getKode));
        tabelProduk.getColumns().add(KomponenUmum.<Produk>buatKolom("Nama Produk", Produk::getNama));
        tabelProduk.getColumns().add(KomponenUmum.<Produk>buatKolom("Harga",
                p -> KomponenUmum.rupiah(p.getHarga())));
        tabelProduk.getColumns().add(KomponenUmum.<Produk>buatKolom("Stok",
                p -> String.valueOf(p.getStok())));
        tabelProduk.getColumns().add(KomponenUmum.<Produk>buatKolom("Kondisi Stok",
                Produk::getKondisiStok));
        tabelProduk.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelProduk.setPlaceholder(new Label("Belum ada produk."));
        KomponenUmum.aturWarnaBarisStok(tabelProduk);

        root.setPadding(new Insets(KomponenUmum.PADDING));
        VBox.setVgrow(tabelProduk, Priority.ALWAYS);
        root.getChildren().addAll(KomponenUmum.buatJudul("Dashboard"), ringkasan,
                new Label("Pemantauan Stok Produk"),
                new HBox(JARAK_BARIS, pencarian, new Label("Urutkan:"), pengurutan), tabelProduk);
    }

    private VBox buatKartu(String judul, Label nilai) {
        nilai.setStyle(STYLE_ANGKA_KARTU);
        VBox kartu = new VBox(JARAK_KARTU, new Label(judul), nilai);
        kartu.setPadding(new Insets(PADDING_KARTU));
        kartu.setMinWidth(LEBAR_MINIMUM_KARTU);
        kartu.setStyle(STYLE_KARTU);
        return kartu;
    }

    /** @return komponen akar halaman */
    public Parent getRoot() {
        return root;
    }

    /** @return label jumlah jenis produk */
    public Label getTotalProdukLabel() {
        return totalProduk;
    }

    /** @return label jumlah invoice */
    public Label getTotalTransaksiLabel() {
        return totalTransaksi;
    }

    /** @return label total pemasukan lunas */
    public Label getTotalPendapatanLabel() {
        return totalPendapatan;
    }

    /** @return label jumlah invoice belum lunas */
    public Label getBelumLunasLabel() {
        return belumLunas;
    }

    /** @return kolom pencarian produk */
    public TextField getPencarianField() {
        return pencarian;
    }

    /** @return pilihan pengurutan produk */
    public ComboBox<UrutanProduk> getPengurutanCombo() {
        return pengurutan;
    }

    /** @return tabel produk */
    public TableView<Produk> getTabelProduk() {
        return tabelProduk;
    }
}
