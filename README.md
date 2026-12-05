# Buzinice - Sistem Inventaris Toko & Kasir Sederhana

Buzinice adalah aplikasi desktop (JavaFX) untuk mengelola **produk/inventaris**, melakukan
**transaksi kasir** (pembayaran penuh maupun sebagian), melihat **riwayat invoice**, dan mengatur
**profil toko**. Data disimpan dalam file CSV di folder `data/`. Tersedia juga versi terminal
(`ConsoleApp`) yang memakai `Scanner`.

Dibuat untuk mata kuliah Pemrograman Berorientasi Objek.

## Fitur

- **Dashboard**: jumlah produk, jumlah invoice, pemasukan lunas, invoice belum lunas, dan tabel
  pemantauan stok (HABIS / HAMPIR HABIS / AMAN) dengan pencarian dan pengurutan.
- **Produk**: tambah, ubah, hapus, cari, dan urutkan produk. Produk yang sudah tercatat di invoice
  tidak dapat dihapus supaya riwayat tetap utuh.
- **Kasir**: keranjang belanja, diskon persen, pembayaran penuh atau sebagian (sisa tagihan tercatat).
- **Riwayat**: cari invoice, lihat detail, koreksi pembayaran, hapus invoice (stok dikembalikan).
- **Profil**: ubah nama penjual, username/ID, nama toko, dan alamat.

## Struktur Proyek (MVC)

```
src/main/java/com/mycompany/buzinice/
├── App.java                  # entry point GUI JavaFX
├── ConsoleApp.java           # entry point versi terminal (Scanner)
├── model/                    # MODEL: data & logika bisnis (tanpa JavaFX)
│   ├── Pengguna.java         #   superclass
│   ├── Penjual.java          #   subclass dari Pengguna (inheritance)
│   ├── Toko.java
│   ├── Produk.java
│   ├── UrutanProduk.java     #   enum pilihan pengurutan produk
│   ├── ItemTransaksi.java
│   ├── Transaksi.java        #   keranjang, diskon, stok, pembayaran
│   ├── DataToko.java         #   kumpulan produk & transaksi + aturan bisnis
│   └── PenyimpananCsv.java   #   baca/tulis file CSV
├── view/                     # VIEW: antarmuka JavaFX, tanpa logika bisnis
│   ├── MainView.java, DashboardView.java, ProdukView.java,
│   │   KasirView.java, RiwayatView.java, ProfilView.java
│   └── KomponenUmum.java     #   komponen/format yang dipakai bersama
└── controller/               # CONTROLLER: event handling, penghubung Model-View
    ├── MainController.java, DashboardController.java, ProdukController.java,
    │   KasirController.java, RiwayatController.java, ProfilController.java
    └── Validasi.java         #   validasi input form (try-catch di controller)
src/test/java/...             # unit test JUnit 5 (model + validasi)
data/                         # file CSV (produk, profil, transaksi, detail_transaksi)
```

## Konsep PBO yang diterapkan

| Materi | Penerapan |
|---|---|
| Scanner & control flow | `ConsoleApp` (menu `while` + `switch`, `if/else`) |
| Class & object | Class dipisah per tanggung jawab; objek dibuat di `App`, `MainController`, `ConsoleApp` |
| Encapsulation | Field `private`, akses lewat getter/setter yang memvalidasi nilai |
| Inheritance | `Penjual extends Pengguna` (`getPeran()` di-override) |
| MVC | Paket `model`, `view`, `controller` terpisah |
| Validasi & exception | `Alert` untuk input kosong/salah format; `try-catch` di controller |

## Cara Menjalankan

Prasyarat: **JDK 11 atau lebih baru** dan **Maven** (sudah termasuk di NetBeans).

**Lewat NetBeans**: buka proyek, klik kanan proyek > *Run* (memakai `javafx:run`).
Jika dependensi belum terunduh: klik kanan proyek > *Build with Dependencies*.

**Lewat terminal** (dari folder yang berisi `pom.xml`):

```bash
mvn javafx:run
```

Versi terminal (Scanner) dapat dijalankan dengan menjalankan class `ConsoleApp` (di NetBeans:
klik kanan `ConsoleApp.java` > *Run File*).

> Jalankan dari folder proyek (yang berisi `pom.xml`) karena aplikasi membaca folder `data/`
> relatif terhadap direktori kerja.

## Cara Menjalankan Pengujian

```bash
mvn test
```

Di NetBeans: klik kanan proyek > *Test*. Pengujian mencakup skenario normal, kasus batas, dan
exception pada `Produk`, `Transaksi`, `DataToko`, `PenyimpananCsv`, dan `Validasi`.

## Format Data (folder `data/`)

| File | Isi |
|---|---|
| `produk.csv` | kode, nama, harga, stok |
| `profil.csv` | profil penjual dan toko |
| `transaksi.csv` | satu baris per invoice |
| `detail_transaksi.csv` | item tiap invoice (nama & harga saat transaksi) |
