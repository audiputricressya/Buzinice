package com.mycompany.buzinice.model;

import com.mycompany.buzinice.model.Produk;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Membaca dan menulis data toko ke beberapa file CSV.
 * Dipisahkan dari {@link DataToko} agar DataToko hanya mengurus logika bisnis.
 */
public class PenyimpananCsv {
    private static final Path FOLDER_DEFAULT = Paths.get("data");
    private static final String NAMA_FILE_PRODUK = "produk.csv";
    private static final String NAMA_FILE_PROFIL = "profil.csv";
    private static final String NAMA_FILE_TRANSAKSI = "transaksi.csv";
    private static final String NAMA_FILE_ITEM = "detail_transaksi.csv";

    private static final String HEADER_PRODUK = "kode,nama,harga,stok";
    private static final String HEADER_PROFIL =
            "nama_penjual,kontak,nama_toko,kategori,deskripsi,alamat,info_pembayaran";
    private static final String HEADER_TRANSAKSI = "no_invoice,tanggal,nama_pelanggan,jenis,"
            + "metode_pembayaran,diskon,diskon_persen,ongkos_kirim,catatan,status,"
            + "jumlah_dibayar,total,sisa_tagihan";
    private static final String HEADER_ITEM =
            "no_invoice,kode_produk,jumlah,nama_produk,harga_satuan,subtotal";

    private static final int KOLOM_PROFIL = 7;
    private static final int KOLOM_PRODUK = 4;
    private static final int KOLOM_TRANSAKSI = 13;
    private static final int KOLOM_ITEM = 6;
    private static final int BARIS_PERTAMA_DATA = 1;

    private final Path folder;

    /** Membuat penyimpanan pada folder "data" di direktori kerja. */
    public PenyimpananCsv() {
        this(FOLDER_DEFAULT);
    }

    /**
     * Membuat penyimpanan pada folder tertentu.
     *
     * @param folder folder tempat file CSV disimpan
     */
    public PenyimpananCsv(Path folder) {
        this.folder = folder;
    }

    /**
     * Memuat seluruh file CSV ke dalam objek data. Kesalahan pada satu file
     * tidak menghentikan pemuatan file lain.
     *
     * @param data objek yang akan diisi
     */
    public void muat(DataToko data) {
        jalankan("profil", () -> muatProfil(data));
        jalankan("produk", () -> muatProduk(data));
        jalankan("transaksi", () -> muatTransaksi(data));
    }

    /**
     * Menyimpan profil, produk, transaksi, dan detail transaksi ke file CSV.
     *
     * @param data data yang disimpan
     * @throws IOException jika file tidak dapat ditulis
     */
    public void simpan(DataToko data) throws IOException {
        Files.createDirectories(folder);
        simpanProfil(data);
        simpanProduk(data);
        simpanTransaksi(data);
        simpanDetailTransaksi(data);
    }

    // ---------------------------------------------------------------- profil

    private void muatProfil(DataToko data) throws IOException {
        List<String[]> rows = bacaCsv(folder.resolve(NAMA_FILE_PROFIL));
        if (rows.size() <= BARIS_PERTAMA_DATA) {
            return;
        }
        String[] r = rows.get(BARIS_PERTAMA_DATA);
        if (r.length < KOLOM_PROFIL) {
            return;
        }
        Penjual penjual = data.getPenjual();
        penjual.setNama(r[0]);
        penjual.setKontak(r[1]);
        penjual.getToko().setNamaToko(r[2]);
        penjual.getToko().setKategori(r[3]);
        penjual.getToko().setDeskripsi(r[4]);
        penjual.getToko().setAlamat(r[5]);
        penjual.getToko().setInfoPembayaran(r[6]);
    }

    private void simpanProfil(DataToko data) throws IOException {
        Penjual penjual = data.getPenjual();
        Toko toko = penjual.getToko();
        String row = String.join(",", csv(penjual.getNama()), csv(penjual.getKontak()),
                csv(toko.getNamaToko()), csv(toko.getKategori()), csv(toko.getDeskripsi()),
                csv(toko.getAlamat()), csv(toko.getInfoPembayaran()));
        tulisCsv(folder.resolve(NAMA_FILE_PROFIL), HEADER_PROFIL, List.of(row));
    }

    // ---------------------------------------------------------------- produk

    private void muatProduk(DataToko data) throws IOException {
        List<String[]> rows = bacaCsv(folder.resolve(NAMA_FILE_PRODUK));
        for (int i = BARIS_PERTAMA_DATA; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (r.length < KOLOM_PRODUK) {
                continue;
            }
            try {
                data.tambahProduk(new Produk(r[0], r[1], Long.parseLong(r[2].trim()),
                        Integer.parseInt(r[3].trim())));
            } catch (RuntimeException ex) {
                System.err.println("Baris produk CSV dilewati: " + ex.getMessage());
            }
        }
    }

    private void simpanProduk(DataToko data) throws IOException {
        List<String> rows = new ArrayList<>();
        for (Produk p : data.getDaftarProduk()) {
            rows.add(String.join(",", csv(p.getKode()), csv(p.getNama()),
                    Long.toString(p.getHarga()), Integer.toString(p.getStok())));
        }
        tulisCsv(folder.resolve(NAMA_FILE_PRODUK), HEADER_PRODUK, rows);
    }

    // ------------------------------------------------------------- transaksi

    private void muatTransaksi(DataToko data) throws IOException {
        Map<String, Transaksi> transaksiMap = new LinkedHashMap<>();
        Map<String, Transaksi.Status> statusMap = new HashMap<>();
        Map<String, Long> pembayaranMap = new HashMap<>();

        List<String[]> rows = bacaCsv(folder.resolve(NAMA_FILE_TRANSAKSI));
        for (int i = BARIS_PERTAMA_DATA; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (r.length < KOLOM_TRANSAKSI) {
                continue;
            }
            try {
                Transaksi transaksi = bacaBarisTransaksi(r);
                transaksiMap.put(transaksi.getNoInvoice(), transaksi);
                statusMap.put(transaksi.getNoInvoice(), Transaksi.Status.valueOf(r[9]));
                pembayaranMap.put(transaksi.getNoInvoice(), Long.parseLong(r[10].trim()));
            } catch (RuntimeException ex) {
                System.err.println("Baris transaksi CSV dilewati: " + ex.getMessage());
            }
        }

        muatItemTransaksi(data, transaksiMap);

        // Status dan pembayaran dipulihkan setelah item agar total invoice sudah benar.
        for (Transaksi transaksi : transaksiMap.values()) {
            try {
                transaksi.pulihkanPembayaran(statusMap.get(transaksi.getNoInvoice()),
                        pembayaranMap.get(transaksi.getNoInvoice()));
                data.tambahTransaksi(transaksi);
            } catch (RuntimeException ex) {
                System.err.println("Invoice CSV dilewati: " + ex.getMessage());
            }
        }
    }

    private Transaksi bacaBarisTransaksi(String[] r) {
        Transaksi transaksi = new Transaksi(r[0]);
        transaksi.setTanggal(LocalDateTime.parse(r[1]));
        transaksi.setNamaPelanggan(r[2]);
        transaksi.setJenis(Transaksi.Jenis.valueOf(r[3]));
        transaksi.setMetodePembayaran(r[4]);
        transaksi.setDiskon(Long.parseLong(r[5].trim()));
        transaksi.setDiskonPersen(Integer.parseInt(r[6].trim()));
        transaksi.setOngkosKirim(Long.parseLong(r[7].trim()));
        transaksi.setCatatan(r[8]);
        return transaksi;
    }

    private void muatItemTransaksi(DataToko data, Map<String, Transaksi> transaksiMap)
            throws IOException {
        Map<String, Produk> produkMap = new HashMap<>();
        for (Produk produk : data.getDaftarProduk()) {
            produkMap.put(produk.getKode(), produk);
        }
        List<String[]> rows = bacaCsv(folder.resolve(NAMA_FILE_ITEM));
        for (int i = BARIS_PERTAMA_DATA; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (r.length < KOLOM_ITEM) {
                continue;
            }
            try {
                Transaksi transaksi = transaksiMap.get(r[0]);
                Produk produk = produkMap.get(r[1]);
                if (transaksi != null && produk != null) {
                    // Nama dan harga diambil dari CSV agar riwayat tidak berubah saat harga produk diedit.
                    transaksi.pulihkanItem(produk, Integer.parseInt(r[2].trim()), r[3],
                            Long.parseLong(r[4].trim()));
                }
            } catch (RuntimeException ex) {
                System.err.println("Baris detail transaksi CSV dilewati: " + ex.getMessage());
            }
        }
    }

    private void simpanTransaksi(DataToko data) throws IOException {
        List<String> rows = new ArrayList<>();
        for (Transaksi tr : data.getDaftarTransaksi()) {
            rows.add(String.join(",", csv(tr.getNoInvoice()), csv(tr.getTanggal().toString()),
                    csv(tr.getNamaPelanggan()), csv(tr.getJenis().name()),
                    csv(tr.getMetodePembayaran()), Long.toString(tr.getDiskon()),
                    Integer.toString(tr.getDiskonPersen()), Long.toString(tr.getOngkosKirim()),
                    csv(tr.getCatatan()), csv(tr.getStatus().name()),
                    Long.toString(tr.getJumlahDibayar()), Long.toString(tr.getTotal()),
                    Long.toString(tr.getSisaTagihan())));
        }
        tulisCsv(folder.resolve(NAMA_FILE_TRANSAKSI), HEADER_TRANSAKSI, rows);
    }

    private void simpanDetailTransaksi(DataToko data) throws IOException {
        List<String> rows = new ArrayList<>();
        for (Transaksi tr : data.getDaftarTransaksi()) {
            for (ItemTransaksi item : tr.getDaftarItem()) {
                rows.add(String.join(",", csv(tr.getNoInvoice()), csv(item.getProduk().getKode()),
                        Integer.toString(item.getJumlah()), csv(item.getNamaProduk()),
                        Long.toString(item.getHargaSatuan()), Long.toString(item.getSubtotal())));
            }
        }
        tulisCsv(folder.resolve(NAMA_FILE_ITEM), HEADER_ITEM, rows);
    }

    // ------------------------------------------------------------ util CSV

    /** Satu langkah pemuatan yang boleh melempar exception. */
    private interface LangkahMuat {
        void jalankan() throws IOException;
    }

    private static void jalankan(String nama, LangkahMuat langkah) {
        try {
            langkah.jalankan();
        } catch (IOException | RuntimeException ex) {
            System.err.println("Gagal membaca data " + nama + ": " + ex.getMessage());
        }
    }

    private static List<String[]> bacaCsv(Path file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) {
            return rows;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    rows.add(pecahBaris(line));
                }
            }
        }
        return rows;
    }

    private static String[] pecahBaris(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean dalamKutip = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (dalamKutip && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    dalamKutip = !dalamKutip;
                }
            } else if (c == ',' && !dalamKutip) {
                fields.add(value.toString());
                value.setLength(0);
            } else {
                value.append(c);
            }
        }
        fields.add(value.toString());
        return fields.toArray(new String[0]);
    }

    private static String csv(String value) {
        String aman = value == null ? "" : value.replaceAll("[\\r\\n]+", " ");
        return "\"" + aman.replace("\"", "\"\"") + "\"";
    }

    private static void tulisCsv(Path file, String header, List<String> rows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(header);
            writer.newLine();
            for (String row : rows) {
                writer.write(row);
                writer.newLine();
            }
        }
    }
}
