package com.mycompany.buzinice.controller;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.view.DashboardView;
import com.mycompany.buzinice.view.KomponenUmum;
import javafx.collections.FXCollections;

/** Menyediakan ringkasan, pencarian, pengurutan, dan pemantauan stok dashboard. */
public class DashboardController {
    private final DataToko data;
    private final DashboardView view;

    /**
     * Menghubungkan dashboard dengan data toko.
     *
     * @param data sumber data toko
     * @param view tampilan dashboard
     */
    public DashboardController(DataToko data, DashboardView view) {
        this.data = data;
        this.view = view;
        view.getPencarianField().textProperty().addListener((o, lama, baru) -> refreshProduk());
        view.getPengurutanCombo().valueProperty().addListener((o, lama, baru) -> refreshProduk());
        refresh();
    }

    /** Memperbarui kartu ringkasan dan tabel produk. */
    public void refresh() {
        view.getTotalProdukLabel().setText(String.valueOf(data.getDaftarProduk().size()));
        view.getTotalTransaksiLabel().setText(String.valueOf(data.getDaftarTransaksi().size()));
        view.getTotalPendapatanLabel().setText(KomponenUmum.rupiah(data.hitungTotalPemasukan()));
        view.getBelumLunasLabel().setText(String.valueOf(data.hitungJumlahBelumLunas()));
        refreshProduk();
    }

    private void refreshProduk() {
        view.getTabelProduk().setItems(FXCollections.observableArrayList(
                data.cariProduk(view.getPencarianField().getText(),
                        view.getPengurutanCombo().getValue())));
    }

    /** @return tampilan dashboard */
    public DashboardView getView() {
        return view;
    }
}
