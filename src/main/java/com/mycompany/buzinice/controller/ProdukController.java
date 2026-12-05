package com.mycompany.buzinice.controller;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.view.KomponenUmum;
import com.mycompany.buzinice.view.ProdukView;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Mengatur CRUD, pencarian, dan pengurutan produk. */
public class ProdukController {
    private final DataToko data;
    private final ProdukView view;

    /**
     * Menghubungkan halaman produk dengan data toko.
     *
     * @param data sumber data toko
     * @param view tampilan produk
     */
    public ProdukController(DataToko data, ProdukView view) {
        this.data = data;
        this.view = view;
        view.getTambahButton().setOnAction(e -> tambah());
        view.getEditButton().setOnAction(e -> edit());
        view.getHapusButton().setOnAction(e -> hapus());
        view.getBersihkanButton().setOnAction(e -> bersihkan());
        view.getTabel().getSelectionModel().selectedItemProperty()
                .addListener((o, lama, terpilih) -> isiForm(terpilih));
        view.getPencarianField().textProperty().addListener((o, lama, baru) -> refresh());
        view.getPengurutanCombo().valueProperty().addListener((o, lama, baru) -> refresh());
        refresh();
    }

    /** Memuat ulang tabel produk sesuai kata kunci dan pengurutan. */
    public void refresh() {
        view.getTabel().setItems(FXCollections.observableArrayList(
                data.cariProduk(view.getPencarianField().getText(),
                        view.getPengurutanCombo().getValue())));
    }

    private void tambah() {
        try {
            Produk produk = new Produk(data.buatKodeProduk(),
                    Validasi.teksWajib(view.getNamaField().getText(), "Nama"),
                    Validasi.bilanganLong(view.getHargaField().getText(), "Harga"),
                    Validasi.bilanganInt(view.getStokField().getText(), "Stok"));
            data.tambahProduk(produk);
            simpan();
            refresh();
            bersihkan();
        } catch (IllegalArgumentException ex) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, ex.getMessage());
        }
    }

    private void edit() {
        Produk produk = view.getTabel().getSelectionModel().getSelectedItem();
        if (produk == null) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, "Pilih produk yang ingin diedit.");
            return;
        }
        try {
            String nama = Validasi.teksWajib(view.getNamaField().getText(), "Nama");
            long harga = Validasi.bilanganLong(view.getHargaField().getText(), "Harga");
            int stok = Validasi.bilanganInt(view.getStokField().getText(), "Stok");
            // Validasi seluruh nilai dulu agar produk tidak berubah sebagian jika ada yang salah.
            new Produk(produk.getKode(), nama, harga, stok);
            produk.setNama(nama);
            produk.setHarga(harga);
            produk.setStok(stok);
            simpan();
            refresh();
            KomponenUmum.tampilkanPesan(Alert.AlertType.INFORMATION, "Produk berhasil diperbarui.");
        } catch (IllegalArgumentException ex) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, ex.getMessage());
        }
    }

    private void hapus() {
        Produk produk = view.getTabel().getSelectionModel().getSelectedItem();
        if (produk == null) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, "Pilih produk yang ingin dihapus.");
            return;
        }
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION, "Hapus " + produk.getNama() + "?");
        if (konfirmasi.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            data.hapusProduk(produk);
            simpan();
            refresh();
            bersihkan();
        } catch (IllegalStateException ex) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, ex.getMessage());
        }
    }

    private void simpan() {
        if (!data.simpan()) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR,
                    "Perubahan berhasil di memori, tetapi gagal disimpan ke file.");
        }
    }

    private void isiForm(Produk produk) {
        if (produk != null) {
            view.getNamaField().setText(produk.getNama());
            view.getHargaField().setText(String.valueOf(produk.getHarga()));
            view.getStokField().setText(String.valueOf(produk.getStok()));
        }
    }

    private void bersihkan() {
        view.getTabel().getSelectionModel().clearSelection();
        view.getNamaField().clear();
        view.getHargaField().clear();
        view.getStokField().clear();
    }
}
