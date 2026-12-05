package com.mycompany.buzinice.view;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Tampilan utama yang menyediakan navigasi dan area konten lima menu aplikasi. */
public class MainView {
    private static final String STYLE_JUDUL_APLIKASI = "-fx-font-size: 20px; -fx-font-weight: bold;";
    private static final double JARAK_NAVIGASI = 10;

    private final BorderPane root = new BorderPane();
    private final StackPane content = new StackPane();
    private final Button dashboardButton = new Button("Dashboard");
    private final Button produkButton = new Button("Produk");
    private final Button kasirButton = new Button("Kasir");
    private final Button riwayatButton = new Button("Riwayat");
    private final Button profilButton = new Button("Profil");

    /** Membuat kerangka GUI utama. */
    public MainView() {
        Label title = new Label("BUZINICE | Aplikasi Kasir Toko");
        title.setStyle(STYLE_JUDUL_APLIKASI);
        HBox navigation = new HBox(JARAK_NAVIGASI, dashboardButton, produkButton, kasirButton,
                riwayatButton, profilButton);
        VBox header = new VBox(KomponenUmum.JARAK, title, navigation);
        header.setPadding(new Insets(KomponenUmum.PADDING));
        root.setTop(header);
        root.setCenter(content);
        content.setPadding(new Insets(KomponenUmum.PADDING));
    }

    /** @return komponen akar untuk ditempatkan pada Scene */
    public Parent getRoot() {
        return root;
    }

    /** @return tombol navigasi dashboard */
    public Button getDashboardButton() {
        return dashboardButton;
    }

    /** @return tombol navigasi produk */
    public Button getProdukButton() {
        return produkButton;
    }

    /** @return tombol navigasi kasir */
    public Button getKasirButton() {
        return kasirButton;
    }

    /** @return tombol navigasi riwayat */
    public Button getRiwayatButton() {
        return riwayatButton;
    }

    /** @return tombol navigasi profil */
    public Button getProfilButton() {
        return profilButton;
    }

    /**
     * Mengganti halaman yang sedang ditampilkan.
     *
     * @param page komponen halaman tujuan
     */
    public void setPage(Parent page) {
        content.getChildren().setAll(page);
    }
}
