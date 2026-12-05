package com.mycompany.buzinice;

import com.mycompany.buzinice.controller.MainController;
import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Entry point GUI JavaFX untuk aplikasi kasir Buzinice. */
public class App extends Application {
    private static final String JUDUL_JENDELA = "Buzinice - Aplikasi Kasir Toko";
    private static final double LEBAR_AWAL = 1050;
    private static final double TINGGI_AWAL = 680;
    private static final double LEBAR_MINIMUM = 850;
    private static final double TINGGI_MINIMUM = 560;

    private DataToko data;

    /**
     * Memuat data toko dan menampilkan antarmuka utama.
     *
     * @param stage jendela utama JavaFX
     */
    @Override
    public void start(Stage stage) {
        data = DataToko.muat();
        MainView view = new MainView();
        new MainController(data, view);
        stage.setTitle(JUDUL_JENDELA);
        stage.setMinWidth(LEBAR_MINIMUM);
        stage.setMinHeight(TINGGI_MINIMUM);
        stage.setScene(new Scene(view.getRoot(), LEBAR_AWAL, TINGGI_AWAL));
        stage.show();
    }

    /**
     * Menyimpan data ketika aplikasi ditutup.
     *
     * @throws Exception jika proses penutupan JavaFX mengalami kegagalan
     */
    @Override
    public void stop() throws Exception {
        if (data != null) {
            data.simpan();
        }
        super.stop();
    }

    /**
     * Memulai aplikasi JavaFX.
     *
     * @param args argumen command line
     */
    public static void main(String[] args) {
        launch(args);
    }
}