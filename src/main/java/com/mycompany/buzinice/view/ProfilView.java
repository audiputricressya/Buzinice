package com.mycompany.buzinice.view;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Form pengaturan identitas penjual dan informasi toko. */
public class ProfilView {
    private static final double JARAK_FORM = 12;
    private static final double PADDING_HALAMAN = 22;
    private static final double LEBAR_MAKSIMUM = 650;
    private static final double LEBAR_LABEL = 120;

    private final TextField namaPenjual = new TextField();
    private final TextField username = new TextField();
    private final TextField namaToko = new TextField();
    private final TextField alamatToko = new TextField();
    private final Button simpan = new Button("Simpan Profil");
    private final VBox root = new VBox(KomponenUmum.JARAK);

    /** Membuat halaman profil. */
    public ProfilView() {
        namaPenjual.setPromptText("Nama penjual");
        username.setPromptText("Username / ID");
        namaToko.setPromptText("Nama toko");
        alamatToko.setPromptText("Alamat toko");

        GridPane form = new GridPane();
        form.setHgap(JARAK_FORM);
        form.setVgap(JARAK_FORM);
        form.addRow(0, new Label("Nama Penjual"), namaPenjual);
        form.addRow(1, new Label("Username / ID"), username);
        form.addRow(2, new Label("Nama Toko"), namaToko);
        form.addRow(3, new Label("Alamat Toko"), alamatToko);
        ColumnConstraints kolomLabel = new ColumnConstraints();
        kolomLabel.setMinWidth(LEBAR_LABEL);
        ColumnConstraints kolomInput = new ColumnConstraints();
        kolomInput.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(kolomLabel, kolomInput);

        root.setPadding(new Insets(PADDING_HALAMAN));
        root.setMaxWidth(LEBAR_MAKSIMUM);
        root.getChildren().addAll(KomponenUmum.buatJudul("Profil Toko"),
                new Label("Perbarui informasi pemilik dan identitas toko."), form, simpan);
    }

    /** @return komponen akar halaman */
    public Parent getRoot() {
        return root;
    }

    /** @return kolom nama penjual */
    public TextField getNamaPenjualField() {
        return namaPenjual;
    }

    /** @return kolom username / ID */
    public TextField getUsernameField() {
        return username;
    }

    /** @return kolom nama toko */
    public TextField getNamaTokoField() {
        return namaToko;
    }

    /** @return kolom alamat toko */
    public TextField getAlamatTokoField() {
        return alamatToko;
    }

    /** @return tombol simpan profil */
    public Button getSimpanButton() {
        return simpan;
    }
}
