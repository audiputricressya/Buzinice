package com.mycompany.buzinice.controller;

import com.mycompany.buzinice.model.DataToko;
import com.mycompany.buzinice.model.ItemTransaksi;
import com.mycompany.buzinice.model.Transaksi;
import com.mycompany.buzinice.view.KomponenUmum;
import com.mycompany.buzinice.view.RiwayatView;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

/** Mengelola pencarian, detail invoice, koreksi pembayaran, dan penghapusan invoice. */
public class RiwayatController {
    private static final int KLIK_LIHAT_DETAIL = 2;
    private static final double LEBAR_DIALOG_DETAIL = 480;

    private final DataToko data;
    private final RiwayatView view;

    /**
     * Menghubungkan halaman riwayat dengan data toko.
     *
     * @param data sumber data toko
     * @param view tampilan riwayat
     */
    public RiwayatController(DataToko data, RiwayatView view) {
        this.data = data;
        this.view = view;
        view.getPencarianField().textProperty().addListener((o, lama, baru) -> refresh());
        view.getDetailButton().setOnAction(e -> tampilkanDetail());
        view.getPembayaranButton().setOnAction(e -> koreksiPembayaran());
        view.getHapusButton().setOnAction(e -> hapus());
        view.getTabel().setOnMouseClicked(e -> {
            if (e.getClickCount() == KLIK_LIHAT_DETAIL) {
                tampilkanDetail();
            }
        });
        refresh();
    }

    /** Memuat ulang tabel invoice sesuai kata kunci pencarian. */
    public void refresh() {
        view.getTabel().setItems(FXCollections.observableArrayList(
                data.cariTransaksi(view.getPencarianField().getText())));
    }

    private Transaksi pilihInvoice() {
        Transaksi terpilih = view.getTabel().getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.WARNING, "Pilih invoice terlebih dahulu.");
        }
        return terpilih;
    }

    private void tampilkanDetail() {
        Transaksi terpilih = pilihInvoice();
        if (terpilih == null) {
            return;
        }
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Detail Invoice");
        dialog.setHeaderText(terpilih.getNoInvoice());
        dialog.setContentText(susunDetail(terpilih));
        dialog.getDialogPane().setPrefWidth(LEBAR_DIALOG_DETAIL);
        dialog.showAndWait();
    }

    private String susunDetail(Transaksi t) {
        StringBuilder teks = new StringBuilder();
        teks.append("Invoice: ").append(t.getNoInvoice()).append('\n')
                .append("Tanggal: ").append(t.getTanggal()).append('\n')
                .append("Pelanggan: ").append(t.getNamaPelanggan()).append("\n\n");
        for (ItemTransaksi item : t.getDaftarItem()) {
            teks.append(item.getNamaProduk()).append("  x").append(item.getJumlah())
                    .append("  @ ").append(KomponenUmum.rupiah(item.getHargaSatuan()))
                    .append("  = ").append(KomponenUmum.rupiah(item.getSubtotal())).append('\n');
        }
        teks.append("\nSubtotal: ").append(KomponenUmum.rupiah(t.getSubtotal()))
                .append("\nDiskon: ").append(t.getDiskonPersen()).append("% (")
                .append(KomponenUmum.rupiah(t.getTotalDiskonPersen())).append(')')
                .append("\nTotal: ").append(KomponenUmum.rupiah(t.getTotal()))
                .append("\nDibayar: ").append(KomponenUmum.rupiah(t.getJumlahDibayar()))
                .append("\nSisa: ").append(KomponenUmum.rupiah(t.getSisaTagihan()))
                .append("\nStatus: ").append(t.isLunas() ? "LUNAS" : "BELUM LUNAS");
        return teks.toString();
    }

    private void koreksiPembayaran() {
        Transaksi terpilih = pilihInvoice();
        if (terpilih == null) {
            return;
        }
        if (terpilih.getStatus() == Transaksi.Status.MENUNGGU) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.WARNING, "Invoice belum diproses.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(String.valueOf(terpilih.getJumlahDibayar()));
        dialog.setTitle("Koreksi Pembayaran");
        dialog.setHeaderText("Ubah total nominal yang sudah dibayar");
        dialog.setContentText("Nominal dibayar (Rp):");
        dialog.showAndWait().ifPresent(teks -> terapkanKoreksi(terpilih, teks));
    }

    private void terapkanKoreksi(Transaksi transaksi, String teksNominal) {
        try {
            transaksi.koreksiPembayaran(Validasi.bilanganLong(teksNominal, "Nominal"));
            if (!data.simpan()) {
                throw new IllegalStateException("Gagal menyimpan perubahan.");
            }
            refresh();
            KomponenUmum.tampilkanPesan(Alert.AlertType.INFORMATION, "Pembayaran diperbarui. Status: "
                    + (transaksi.isLunas() ? "LUNAS" : "BELUM LUNAS"));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, ex.getMessage());
        }
    }

    private void hapus() {
        Transaksi terpilih = pilihInvoice();
        if (terpilih == null) {
            return;
        }
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Hapus invoice " + terpilih.getNoInvoice() + "? Stok barang akan dikembalikan.");
        konfirmasi.setHeaderText("Konfirmasi Hapus Invoice");
        if (konfirmasi.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            data.hapusTransaksi(terpilih);
            if (!data.simpan()) {
                KomponenUmum.tampilkanPesan(Alert.AlertType.ERROR, "Gagal menyimpan penghapusan.");
            }
            refresh();
        }
    }
}
