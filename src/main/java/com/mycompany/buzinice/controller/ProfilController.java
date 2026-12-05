package com.mycompany.buzinice.controller;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.model.Penjual;
import com.mycompany.buzinice.view.KomponenUmum;
import com.mycompany.buzinice.view.ProfilView;
import javafx.scene.control.Alert;

/** Membaca dan menyimpan profil penjual serta toko melalui getter dan setter model. */
public class ProfilController {
    private final DataToko data;
    private final ProfilView view;

    /**
     * Menghubungkan form profil dengan objek Penjual dan Toko.
     *
     * @param data sumber data toko
     * @param view tampilan profil
     */
    public ProfilController(DataToko data, ProfilView view) {
        this.data = data;
        this.view = view;
        view.getSimpanButton().setOnAction(e -> simpan());
        refresh();
    }

    /** Mengisi form dari data profil saat ini. */
    public void refresh() {
        Penjual penjual = data.getPenjual();
        view.getNamaPenjualField().setText(penjual.getNama());
        view.getUsernameField().setText(penjual.getKontak());
        view.getNamaTokoField().setText(penjual.getToko().getNamaToko());
        view.getAlamatTokoField().setText(penjual.getToko().getAlamat());
    }

    private void simpan() {
        try {
            String nama = Validasi.teksWajib(view.getNamaPenjualField().getText(), "Nama penjual");
            String username = Validasi.teksWajib(view.getUsernameField().getText(), "Username / ID");
            String namaToko = Validasi.teksWajib(view.getNamaTokoField().getText(), "Nama toko");
            String alamat = Validasi.teksWajib(view.getAlamatTokoField().getText(), "Alamat toko");
            Penjual penjual = data.getPenjual();
            penjual.setNama(nama);
            penjual.setKontak(username);
            penjual.getToko().setNamaToko(namaToko);
            penjual.getToko().setAlamat(alamat);
            if (!data.simpan()) {
                throw new IllegalStateException("Profil gagal disimpan ke penyimpanan lokal.");
            }
            KomponenUmum.tampilkanPesan(Alert.AlertType.INFORMATION, "Profil berhasil disimpan.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, ex.getMessage());
        }
    }
}
