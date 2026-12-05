package com.mycompany.buzinice.controller;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.view.DashboardView;
import com.mycompany.buzinice.view.KasirView;
import com.mycompany.buzinice.view.MainView;
import com.mycompany.buzinice.view.ProdukView;
import com.mycompany.buzinice.view.ProfilView;
import com.mycompany.buzinice.view.RiwayatView;

/** Mengatur navigasi utama dan menghubungkan seluruh halaman dengan controller. */
public class MainController {
    private final MainView view;
    private final DashboardController dashboardController;
    private final ProdukController produkController;
    private final KasirController kasirController;
    private final RiwayatController riwayatController;
    private final ProfilController profilController;
    private final ProdukView produkView = new ProdukView();
    private final KasirView kasirView = new KasirView();
    private final RiwayatView riwayatView = new RiwayatView();
    private final ProfilView profilView = new ProfilView();

    /**
     * Membuat semua halaman beserta controller-nya lalu menampilkan dashboard.
     *
     * @param data sumber data toko
     * @param view tampilan utama
     */
    public MainController(DataToko data, MainView view) {
        this.view = view;
        dashboardController = new DashboardController(data, new DashboardView());
        produkController = new ProdukController(data, produkView);
        kasirController = new KasirController(data, kasirView);
        riwayatController = new RiwayatController(data, riwayatView);
        profilController = new ProfilController(data, profilView);

        view.getDashboardButton().setOnAction(e -> tampilkanDashboard());
        view.getProdukButton().setOnAction(e -> {
            produkController.refresh();
            view.setPage(produkView.getRoot());
        });
        view.getKasirButton().setOnAction(e -> {
            kasirController.refresh();
            view.setPage(kasirView.getRoot());
        });
        view.getRiwayatButton().setOnAction(e -> {
            riwayatController.refresh();
            view.setPage(riwayatView.getRoot());
        });
        view.getProfilButton().setOnAction(e -> {
            profilController.refresh();
            view.setPage(profilView.getRoot());
        });
        tampilkanDashboard();
    }

    /** Menyegarkan dan menampilkan halaman dashboard. */
    public void tampilkanDashboard() {
        dashboardController.refresh();
        view.setPage(dashboardController.getView().getRoot());
    }
}
