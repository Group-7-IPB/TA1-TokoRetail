# Sistem Manajemen Toko Retail (TR) — Aplikasi Konsol Java

Aplikasi konsol untuk membantu kasir Toko Retail (TR) Bandung dalam mengelola produk,
memproses transaksi penjualan, dan melihat laporan penjualan harian.

**Anggota Tim:**
1. Aqila Ghassani (2902724266)
2. Andeno Rizkyan Putra (2702367800)
3. Bennet Edbert Laos (2902735710)
4. Malik Yus Fajriansyah (2902742470)
5. Muchammad Ainnur Fadil (2502108495)
6. Zazha Trisialitha (2902713804)

---

## 1. Cara Menjalankan

**Kebutuhan:** JDK 8 atau lebih baru (sudah diuji di JDK 21). Tidak ada library tambahan.

### Opsi A — Double-click `run.bat` (Windows)
Script akan meng-compile semua file di `src\` lalu menjalankan program.

### Opsi B — Command Prompt / Terminal
```bat
cd TokoRetail
javac -d out src\*.java
java -cp out Main
```

### Opsi C — IDE (IntelliJ / NetBeans / VS Code / Eclipse)
Buka folder `TokoRetail`, tandai folder `src` sebagai *Source Root*, lalu jalankan `Main.java`.

### Menjalankan test case otomatis
```bat
run_tests.bat
```
atau manual satu per satu:
```bat
java -cp out Main < test\TC03_transaksi_tunai_diskon.txt
```

---

## 2. Struktur Folder

```
TokoRetail/
├── src/                          # Source code Java
│   ├── Main.java                 # Titik masuk program
│   ├── AplikasiToko.java         # Menu konsol & alur interaksi (UI)
│   ├── Toko.java                 # Penyimpanan data produk & transaksi + laporan
│   ├── Produk.java               # Model produk
│   ├── Transaksi.java            # Model transaksi + hitung diskon + struk
│   ├── ItemTransaksi.java        # Satu baris item dalam transaksi
│   ├── Pembayaran.java           # Kelas abstrak metode pembayaran
│   ├── PembayaranTunai.java      # Subclass: pembayaran tunai
│   ├── PembayaranTransfer.java   # Subclass: pembayaran transfer bank
│   ├── InputHelper.java          # Pembungkus Scanner + validasi input (try-catch)
│   ├── FormatUtil.java           # Format Rupiah, tanggal, garis
│   └── *Exception.java           # 4 custom exception
├── test/                         # File input test case (TC01 - TC07)
├── docs/                         # Contoh output hasil test case
├── run.bat                       # Compile + jalankan program
├── run_tests.bat                 # Jalankan semua test case
└── README.md
```

---

## 3. Fitur

| No | Fitur | Menu |
|----|-------|------|
| **1. Manajemen Produk** | | |
| 1a | Menyimpan data produk (ID, nama, kategori, harga, stok) | otomatis (17 data awal) + menu 3 |
| 1b | Menampilkan semua produk | 1 |
| 1c | Mencari produk berdasarkan nama atau kategori | 2 |
| 1d | Memperbarui stok setelah transaksi (otomatis) + restock manual | 5, 4 |
| **2. Pemrosesan Transaksi** | | |
| 2a | Transaksi baru dengan banyak item (bisa tambah / hapus item) | 5 |
| 2b | Hitung total + diskon otomatis | 5 |
| 2c | Pembayaran tunai (hitung kembalian) / transfer (no. referensi) | 5 |
| 2d | Cetak struk ke konsol + cetak ulang struk dari riwayat | 5, 6 |
| **3. Laporan & Analitik** | | |
| 3a | Ringkasan penjualan harian (total pendapatan, jumlah transaksi, dll.) | 7 |
| 3b | Produk dengan stok menipis (stok < 10) | 8 |
| 3c | 3 produk terlaris berdasarkan unit terjual | 9 |

### Aturan Bisnis
- **Diskon:** subtotal ≥ Rp100.000 → diskon 5%; subtotal ≥ Rp200.000 → diskon 10%.
- **Stok menipis:** stok < 10 unit.
- **Stok dikurangi hanya setelah pembayaran berhasil.** Jika transaksi/pembayaran dibatalkan, stok tidak berubah.
- Jumlah item di keranjang tidak boleh melebihi stok (produk yang sama digabung).
- Pembayaran tunai ditolak jika uang kurang dari total; transfer ditolak jika belum dikonfirmasi.

---

## 4. Desain Kelas (OOP)

### Diagram hubungan kelas

```
Main ──> AplikasiToko ──> Toko ──1..*──> Produk
              │             └──0..*──> Transaksi ──1..*──> ItemTransaksi ──> Produk
              │                            └──1──> Pembayaran (abstract)
              │                                       ├── PembayaranTunai
              │                                       └── PembayaranTransfer
              └──> InputHelper (Scanner)

Exception ──┬── ProdukTidakDitemukanException
            ├── StokTidakCukupException
            ├── PembayaranGagalException
            └── TransaksiTidakDitemukanException
```

### Rincian kelas, field, dan tipe data

**`Produk`**
| Field | Tipe | Keterangan |
|---|---|---|
| `id` | `String` | ID produk, contoh `P001` |
| `nama` | `String` | Nama produk |
| `kategori` | `String` | Makanan / Minuman / Alat Kebersihan / Elektronik |
| `harga` | `double` | Harga satuan (Rp), harus > 0 |
| `stok` | `int` | Stok tersedia, tidak boleh negatif |
| `jumlahTerjual` | `int` | Akumulasi unit terjual (untuk laporan terlaris) |
| `BATAS_STOK_MENIPIS` | `static final int` | = 10 |

Method: getter/setter, `tambahStok()`, `kurangiStok()`, `isStokMenipis()`, `toString()`.

**`ItemTransaksi`**
| Field | Tipe | Keterangan |
|---|---|---|
| `produk` | `Produk` | Produk yang dibeli |
| `jumlah` | `int` | Jumlah unit |
| `hargaSatuan` | `double` | Harga saat dibeli (snapshot) |

Method: `getSubtotal()`, `tambahJumlah()`, `toString()`.

**`Transaksi`**
| Field | Tipe | Keterangan |
|---|---|---|
| `idTransaksi` | `String` | Contoh `TRX-0001` |
| `waktu` | `LocalDateTime` | Waktu transaksi selesai |
| `daftarItem` | `ArrayList<ItemTransaksi>` | Isi keranjang |
| `pembayaran` | `Pembayaran` | Data pembayaran |
| `penghitungId` | `static int` | Counter ID transaksi |

Method: `tambahItem()`, `hapusItem()`, `hitungSubtotal()`, `getPersenDiskon()`, `hitungDiskon()`,
`hitungTotal()`, `hitungTotalUnit()`, `selesaikan()`, `buatStruk()`, `toString()`.

**`Pembayaran`** (abstract)
| Field | Tipe | Keterangan |
|---|---|---|
| `jumlahTagihan` | `double` | Total yang harus dibayar |

Method abstract: `getNamaMetode()`, `getDetailStruk()`.

**`PembayaranTunai`** extends `Pembayaran`
| Field | Tipe | Keterangan |
|---|---|---|
| `uangDiterima` | `double` | Uang dari pelanggan |

Method: `getKembalian()`. Constructor melempar `PembayaranGagalException` jika uang kurang.

**`PembayaranTransfer`** extends `Pembayaran`
| Field | Tipe | Keterangan |
|---|---|---|
| `namaBank` | `String` | BCA / Mandiri / BNI / BRI |
| `nomorReferensi` | `String` | Dibuat otomatis, contoh `TF-BCA-00001` |

**`Toko`**
| Field | Tipe | Keterangan |
|---|---|---|
| `nama`, `alamat` | `String` | Identitas toko (untuk struk) |
| `daftarProduk` | `ArrayList<Produk>` | Semua produk |
| `daftarTransaksi` | `ArrayList<Transaksi>` | Semua transaksi selesai |
| `penghitungIdProduk` | `int` | Counter ID produk |

Method: `tambahProduk()`, `cariProdukById()`, `cariProdukByNama()`, `cariProdukByKategori()`,
`simpanTransaksi()`, `cariTransaksi()`, `getTransaksiHariIni()`, `getProdukStokMenipis()`,
`getProdukTerlaris()`, `muatDataAwal()`.

**`AplikasiToko`** — field `toko : Toko`, `input : InputHelper`. Berisi loop menu dan semua method `menuXxx()`.

**`InputHelper`** — field `scanner : Scanner`. Method `bacaInt()`, `bacaIntRentang()`, `bacaIntMinimal()`,
`bacaDoubleMinimal()`, `bacaTeks()`, `bacaYaTidak()`, `tutup()`.

**`FormatUtil`** — kelas utilitas static: `rupiah()`, `waktu()`, `tanggal()`, `garis()`, `tengah()`.

---

## 5. Pemetaan Konsep Java

| Topik | Implementasi di kode |
|---|---|
| **I/O Konsol** | `Scanner` di `InputHelper`, `System.out.println/printf` di seluruh menu; prompt jelas seperti `"Masukkan kode produk: "` |
| **Tipe data dasar** | `int` (stok, jumlah), `double` (harga, uang), `String` (nama, ID), `boolean` (konfirmasi) |
| **Kelas & Objek** | 15 kelas; objek dibuat dengan `new Produk(...)`, `new Transaksi()`, `new PembayaranTunai(...)`, dll. Semua punya constructor & `toString()` |
| **Enkapsulasi** | Semua field `private` + getter/setter; validasi di setter (`setHarga`, `setStok`) |
| **Inheritance & Polimorfisme** | `PembayaranTunai` & `PembayaranTransfer` extends `Pembayaran` (abstract); `buatStruk()` memanggil `getDetailStruk()` secara polimorfik; `instanceof` di laporan harian |
| **Seleksi** | `switch` untuk menu utama, metode bayar, & perintah keranjang (switch String); `if-else` untuk aturan diskon, validasi stok |
| **Perulangan** | `while (berjalan)` untuk menu utama, `while (true)` untuk input ulang & keranjang, `for`/for-each untuk pencarian & laporan |
| **Array** | `String[] DAFTAR_KATEGORI`, `String[] DAFTAR_BANK`, `String[][]` detail struk |
| **Koleksi (ArrayList)** | `ArrayList<Produk>`, `ArrayList<Transaksi>`, `ArrayList<ItemTransaksi>`; method `.add()`, `.remove()`, `.get()`, `.size()`, `.isEmpty()`, `.sort()` |
| **Exception handling** | `try-catch` `InputMismatchException` untuk input angka; multi-catch `ProdukTidakDitemukanException \| StokTidakCukupException`; `finally` untuk menutup `Scanner`; `NoSuchElementException` saat input berakhir |
| **Custom exception** | `ProdukTidakDitemukanException`, `StokTidakCukupException`, `PembayaranGagalException`, `TransaksiTidakDitemukanException` (dilempar dengan `throw`, dideklarasikan dengan `throws`) |
| **Konstanta** | `static final` untuk batas diskon, batas stok menipis |

---

## 6. Pengujian (Test Case)

Setiap test case berupa file input di folder `test/`. Output aktual hasil eksekusi ada di folder `docs/`.

| ID | Skenario | Input (ringkas) | Output yang diharapkan | Hasil |
|---|---|---|---|---|
| TC01 | Tampil & cari produk | Menu `1`; menu `2` → nama `mie`; menu `2` → kategori `elektronik` | Tabel 17 produk; 1 produk "Mie Instan Goreng"; 4 produk Elektronik | ✅ Lulus |
| TC02 | Input tidak valid | Menu `abc`, `99`; cara cari `5`; kata kunci kosong | Pesan `[!] Input harus berupa angka bulat`, `[!] Menu tidak tersedia`, `[!] Pilihan harus antara 1 sampai 2`, `[!] Input tidak boleh kosong`; program tidak crash | ✅ Lulus |
| TC03 | Transaksi tunai + diskon 5% + uang kurang | `P002` x2, `P001` x5 → tunai Rp100.000 lalu Rp200.000 | Subtotal Rp173.500, diskon 5% = Rp8.675, total Rp164.825; pesan "Uang kurang Rp64.825"; kembalian Rp35.175; stok P002 25→23, P001 120→115 | ✅ Lulus |
| TC04 | Transfer + diskon 10% + error keranjang | `P999`; `P017` x10; `P017` x2; hapus `P001`; transfer BCA, konfirmasi `n` lalu `y` | "Produk dengan ID 'P999' tidak ditemukan"; "Stok Setrika Listrik tidak cukup. Tersedia: 4"; "tidak ada di keranjang"; "Transfer belum dikonfirmasi"; total Rp315.000; no. ref `TF-BCA-00001` | ✅ Lulus |
| TC05 | Pembatalan transaksi | Isi keranjang lalu `X`; isi keranjang lalu metode `0` | "Transaksi dibatalkan"; stok P001 tetap 120 & P006 tetap 200 | ✅ Lulus |
| TC06 | Tambah produk & restock | Tambah "Sikat Gigi" (kategori 3 = Alat Kebersihan, Rp12.000, stok 5); restock `P018` +20; restock `P100` | Produk baru ID `P018` muncul di stok menipis; stok jadi 25 dan hilang dari daftar menipis; "Produk dengan ID 'P100' tidak ditemukan" | ✅ Lulus |
| TC07 | Laporan lengkap | 3 transaksi (Rp59.000 tunai, Rp182.700 transfer, Rp8.000 tunai) → menu 7, 8, 9, 6 | Jumlah transaksi 3, total pendapatan Rp249.700 (tunai Rp67.000, transfer Rp182.700); Susu UHT stok 0 masuk daftar menipis; terlaris: Mie Instan (14), Air Mineral (8), Susu UHT (6); cetak ulang `TRX-0002` berhasil; `TRX-9999` tidak ditemukan | ✅ Lulus |


### Contoh struk (dari TC03)
```
============================================
          TOKO RETAIL (TR) BANDUNG
       Jl. Asia Afrika No. 1, Bandung
============================================
No. Transaksi : TRX-0001
Tanggal       : 04-12-2026 19:31:12
--------------------------------------------
Beras Premium 5kg
  2 x Rp78.000                     Rp156.000
Mie Instan Goreng
  5 x Rp3.500                       Rp17.500
--------------------------------------------
Subtotal                           Rp173.500
Diskon (5%)                         -Rp8.675
TOTAL                              Rp164.825
--------------------------------------------
Metode Bayar                           Tunai
Uang Diterima                      Rp200.000
Kembalian                           Rp35.175
============================================
     Terima kasih atas kunjungan Anda!
============================================
```

---

## 7. Screenshot Program

### Tampilan Menu Utama
![Menu Utama](md-image/PHOTO-2026-12-06-11-55-57.jpg)

### Menu 1 — Tampilkan Semua Produk
![Tampilkan Semua Produk](md-image/PHOTO-2026-12-06-11-57-11.jpg)

### Menu 2 — Cari Produk (Berdasarkan Nama)
![Cari Produk Berdasarkan Nama](md-image/PHOTO-2026-12-06-11-58-33.jpg)

### Menu 2 — Cari Produk (Berdasarkan Kategori)
![Cari Produk Berdasarkan Kategori](md-image/PHOTO-2026-12-06-12-00-19.jpg)

### Menu 3 — Tambah Produk Baru
![Tambah Produk Baru](md-image/PHOTO-2026-12-06-12-03-00.jpg)

### Menu 4 — Tambah Stok Produk (Restock)
![Tambah Stok Produk](md-image/PHOTO-2026-12-06-12-04-48.jpg)

### Menu 5 — Transaksi Penjualan Baru (Transfer Bank & Diskon 5%)
![Transaksi Penjualan Baru - Input Keranjang](md-image/PHOTO-2026-12-06-12-09-39.jpg)

![Transaksi Penjualan Baru - Pembayaran Transfer dan Struk TRX-0001](md-image/PHOTO-2026-12-06-12-10-39.jpg)

### Menu 5 — Transaksi Penjualan Baru (Pembayaran Tunai)
![Transaksi Penjualan Baru - Pembayaran Tunai](md-image/PHOTO-2026-12-06-12-12-31.jpg)

![Struk Pembayaran Tunai TRX-0002](md-image/PHOTO-2026-12-06-12-12-55.jpg)

### Menu 6 — Riwayat Transaksi & Cetak Ulang Struk
![Riwayat Transaksi dan Cetak Ulang Struk](md-image/PHOTO-2026-12-06-12-14-19.jpg)

### Menu 7 — Ringkasan Penjualan Harian
![Ringkasan Penjualan Harian](md-image/PHOTO-2026-12-06-12-14-51.jpg)

### Menu 8 — Produk dengan Stok Menipis (< 10 Unit)
![Produk dengan Stok Menipis](md-image/PHOTO-2026-12-06-12-15-21.jpg)

### Menu 9 — 3 Produk Terlaris
![3 Produk Terlaris](md-image/PHOTO-2026-12-06-12-15-45.jpg)

### Menu 0 — Keluar
![Keluar dari Aplikasi](md-image/PHOTO-2026-12-06-12-16-33.jpg)



