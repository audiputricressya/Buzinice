package com.mycompany.buzinice.view;

import com.mycompany.buzinice.model.Transaksi;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Menampilkan invoice dan menyediakan detail, koreksi pembayaran, serta hapus transaksi. */
public class RiwayatView {
    private static final String WARNA_LUNAS = "-fx-background-color: #e1f4e5;";
    private static final String WARNA_BELUM_LUNAS = "-fx-background-color: #fff0c2;";
    private static final String TANPA_STYLE = "";
    private static final String TEKS_LUNAS = "LUNAS";
    private static final String TEKS_BELUM_LUNAS = "BELUM LUNAS";
    private static final double JARAK_TOMBOL = 8;

    private final TableView<Transaksi> tabel = new TableView<>();
    private final TextField pencarian = new TextField();
    private final Button detail = new Button("Lihat Detail Invoice");
    private final Button pembayaran = new Button("Koreksi Pembayaran");
    private final Button hapus = new Button("Hapus Invoice");
    private final VBox root = new VBox(KomponenUmum.JARAK);

    /** Membuat halaman riwayat invoice. */
    public RiwayatView() {
        pencarian.setPromptText("Cari nomor invoice atau nama pelanggan...");

        tabel.getColumns().add(KomponenUmum.<Transaksi>buatKolom("Invoice", Transaksi::getNoInvoice));
        tabel.getColumns().add(KomponenUmum.<Transaksi>buatKolom("Tanggal",
                t -> t.getTanggal().toString()));
        tabel.getColumns().add(KomponenUmum.<Transaksi>buatKolom("Pelanggan",
                Transaksi::getNamaPelanggan));
        tabel.getColumns().add(KomponenUmum.<Transaksi>buatKolom("Total",
                t -> KomponenUmum.rupiah(t.getTotal())));
        tabel.getColumns().add(KomponenUmum.<Transaksi>buatKolom("Dibayar",
                t -> KomponenUmum.rupiah(t.getJumlahDibayar())));
        tabel.getColumns().add(KomponenUmum.<Transaksi>buatKolom("Sisa",
                t -> KomponenUmum.rupiah(t.getSisaTagihan())));
        tabel.getColumns().add(KomponenUmum.<Transaksi>buatKolom("Pembayaran",
                t -> t.isLunas() ? TEKS_LUNAS : TEKS_BELUM_LUNAS));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Belum ada invoice."));
        tabel.setRowFactory(tv -> new TableRow<Transaksi>() {
            @Override
            protected void updateItem(Transaksi transaksi, boolean kosong) {
                super.updateItem(transaksi, kosong);
                if (kosong || transaksi == null) {
                    setStyle(TANPA_STYLE);
                } else {
                    setStyle(transaksi.isLunas() ? WARNA_LUNAS : WARNA_BELUM_LUNAS);
                }
            }
        });

        root.setPadding(new Insets(KomponenUmum.PADDING));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        root.getChildren().addAll(KomponenUmum.buatJudul("Riwayat Invoice"), pencarian, tabel,
                new HBox(JARAK_TOMBOL, detail, pembayaran, hapus));
    }

    /** @return komponen akar halaman */
    public Parent getRoot() {
        return root;
    }

    /** @return tabel invoice */
    public TableView<Transaksi> getTabel() {
        return tabel;
    }

    /** @return kolom pencarian */
    public TextField getPencarianField() {
        return pencarian;
    }

    /** @return tombol lihat detail */
    public Button getDetailButton() {
        return detail;
    }

    /** @return tombol koreksi pembayaran */
    public Button getPembayaranButton() {
        return pembayaran;
    }

    /** @return tombol hapus invoice */
    public Button getHapusButton() {
        return hapus;
    }
}
