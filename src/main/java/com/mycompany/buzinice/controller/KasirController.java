package com.mycompany.buzinice.controller;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.model.ItemTransaksi;
import com.mycompany.buzinice.model.Produk;
import com.mycompany.buzinice.model.Transaksi;
import com.mycompany.buzinice.view.KasirView;
import com.mycompany.buzinice.view.KomponenUmum;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;

/** Mengelola keranjang dan penyimpanan invoice dengan pembayaran parsial. */
public class KasirController {
    private static final int KLIK_HAPUS_ITEM = 2;
    private static final String JUMLAH_AWAL = "1";
    private static final String DISKON_AWAL = "0";

    private final DataToko data;
    private final KasirView view;
    private Transaksi transaksi;

    /**
     * Menghubungkan halaman kasir dengan data toko.
     *
     * @param data sumber data toko
     * @param view tampilan kasir
     */
    public KasirController(DataToko data, KasirView view) {
        this.data = data;
        this.view = view;
        this.transaksi = buatTransaksiBaru();
        view.getTambahButton().setOnAction(e -> tambahItem());
        view.getCheckoutButton().setOnAction(e -> checkout());
        view.getHapusItemButton().setOnAction(e -> hapusItemTerpilih());
        view.getDiskonPersenField().textProperty().addListener((o, lama, baru) -> perbaruiTotal());
        view.getKeranjangTable().setOnMouseClicked(e -> {
            if (e.getClickCount() == KLIK_HAPUS_ITEM) {
                hapusItemTerpilih();
            }
        });
        refresh();
    }

    /** Memuat ulang daftar produk, isi keranjang, dan total. */
    public void refresh() {
        view.getProdukComboBox().setItems(FXCollections.observableArrayList(data.getProdukTersedia()));
        view.getKeranjangTable().setItems(FXCollections.observableArrayList(transaksi.getDaftarItem()));
        perbaruiTotal();
    }

    private void tambahItem() {
        try {
            Produk produk = view.getProdukComboBox().getValue();
            int jumlah = Validasi.bilanganInt(view.getJumlahField().getText(), "Jumlah");
            transaksi.tambahItem(produk, jumlah);
            refresh();
            view.getJumlahField().setText(JUMLAH_AWAL);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void hapusItemTerpilih() {
        ItemTransaksi item = view.getKeranjangTable().getSelectionModel().getSelectedItem();
        if (item == null) {
            return;
        }
        transaksi.hapusItem(item);
        refresh();
    }

    private void perbaruiTotal() {
        view.getSubtotalLabel().setText("Subtotal: " + KomponenUmum.rupiah(transaksi.getSubtotal()));
        try {
            int persen = Validasi.bilanganIntOpsional(view.getDiskonPersenField().getText(), "Diskon");
            transaksi.setDiskonPersen(persen);
            view.getDiskonLabel().setText("Diskon (" + persen + "%): "
                    + KomponenUmum.rupiah(transaksi.getTotalDiskonPersen()));
            view.getTotalLabel().setText("Total Tagihan: " + KomponenUmum.rupiah(transaksi.getTotal()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.getDiskonLabel().setText("Diskon: input persen 0-100");
            view.getTotalLabel().setText("Total Tagihan: -");
        }
    }

    private void checkout() {
        try {
            transaksi.setNamaPelanggan(view.getPelangganField().getText());
            transaksi.setDiskonPersen(Validasi.bilanganIntOpsional(
                    view.getDiskonPersenField().getText(), "Diskon"));
            long dibayar = Validasi.bilanganLongOpsional(view.getPembayaranField().getText(), "Pembayaran");
            // Seluruh input divalidasi sebelum stok dikurangi (catatPembayaran memproses invoice).
            transaksi.catatPembayaran(dibayar);
            data.tambahTransaksi(transaksi);
            boolean tersimpan = data.simpan();
            tampilkanRingkasan(tersimpan);
            mulaiTransaksiBaru();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void tampilkanRingkasan(boolean tersimpan) {
        long kembalian = Math.max(0, transaksi.getJumlahDibayar() - transaksi.getTotal());
        String status = transaksi.isLunas() ? "LUNAS" : "BELUM LUNAS";
        String pesan = "Invoice: " + transaksi.getNoInvoice()
                + "\nPelanggan: " + transaksi.getNamaPelanggan()
                + "\nTotal: " + KomponenUmum.rupiah(transaksi.getTotal())
                + "\nDibayar: " + KomponenUmum.rupiah(transaksi.getJumlahDibayar())
                + "\nSisa tagihan: " + KomponenUmum.rupiah(transaksi.getSisaTagihan())
                + "\nKembalian: " + KomponenUmum.rupiah(kembalian)
                + "\nStatus: " + status;
        if (!tersimpan) {
            pesan += "\nPeringatan: penyimpanan lokal gagal; data masih ada selama aplikasi terbuka.";
        }
        KomponenUmum.tampilkanPesan(tersimpan ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING, pesan);
    }

    private void mulaiTransaksiBaru() {
        transaksi = buatTransaksiBaru();
        view.getPelangganField().clear();
        view.getPembayaranField().clear();
        view.getDiskonPersenField().setText(DISKON_AWAL);
        refresh();
    }

    private Transaksi buatTransaksiBaru() {
        return new Transaksi(data.buatNomorInvoice());
    }

    private void tampilkanError(String pesan) {
        KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, pesan);
    }
}
