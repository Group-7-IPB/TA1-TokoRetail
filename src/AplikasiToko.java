import java.util.ArrayList;
import java.util.NoSuchElementException;

/**
 * Kelas AplikasiToko mengatur tampilan menu konsol dan alur interaksi
 * dengan pengguna (kasir). Logika data ada di kelas Toko & Transaksi.
 */
public class AplikasiToko {

    private static final String[] DAFTAR_KATEGORI = {"Makanan", "Minuman", "Alat Kebersihan", "Elektronik"};
    private static final String[] DAFTAR_BANK = {"BCA", "Mandiri", "BNI", "BRI"};
    private static final int JUMLAH_TERLARIS = 3;
    private static final int LEBAR = 78;

    private Toko toko;
    private InputHelper input;

    public AplikasiToko() {
        this.toko = new Toko("TOKO RETAIL (TR) BANDUNG", "Jl. Asia Afrika No. 1, Bandung");
        this.toko.muatDataAwal();
        this.input = new InputHelper();
    }

    /** Loop utama program: tampilkan menu berulang sampai pengguna memilih keluar. */
    public void jalankan() {
        System.out.println(FormatUtil.garis('=', LEBAR));
        System.out.println(FormatUtil.tengah("SISTEM MANAJEMEN " + toko.getNama(), LEBAR));
        System.out.println(FormatUtil.garis('=', LEBAR));
        try {
            boolean berjalan = true;
            while (berjalan) {
                tampilkanMenuUtama();
                int pilihan = input.bacaInt("Pilih menu: ");
                berjalan = prosesPilihan(pilihan);
            }
        } catch (NoSuchElementException e) {
            // Terjadi jika input berakhir (misal Ctrl+D / file input habis)
            System.out.println("\n[!] Input berakhir. Program dihentikan.");
        } finally {
            input.tutup(); // tutup Scanner apa pun yang terjadi
            System.out.println("Terima kasih telah menggunakan sistem TR. Sampai jumpa!");
        }
    }

    private void tampilkanMenuUtama() {
        System.out.println();
        System.out.println("=================== MENU UTAMA ===================");
        System.out.println(" [Manajemen Produk]");
        System.out.println("   1. Tampilkan semua produk");
        System.out.println("   2. Cari produk (nama / kategori)");
        System.out.println("   3. Tambah produk baru");
        System.out.println("   4. Tambah stok produk (restock)");
        System.out.println(" [Transaksi]");
        System.out.println("   5. Transaksi penjualan baru");
        System.out.println("   6. Riwayat transaksi & cetak ulang struk");
        System.out.println(" [Laporan & Analitik]");
        System.out.println("   7. Ringkasan penjualan harian");
        System.out.println("   8. Produk dengan stok menipis (< " + Produk.BATAS_STOK_MENIPIS + ")");
        System.out.println("   9. " + JUMLAH_TERLARIS + " produk terlaris");
        System.out.println("   0. Keluar");
        System.out.println("==================================================");
    }

    /** Menjalankan menu sesuai pilihan. Mengembalikan false jika pengguna keluar. */
    private boolean prosesPilihan(int pilihan) {
        switch (pilihan) {
            case 1: menuTampilkanProduk(); break;
            case 2: menuCariProduk(); break;
            case 3: menuTambahProduk(); break;
            case 4: menuRestock(); break;
            case 5: menuTransaksiBaru(); break;
            case 6: menuRiwayatTransaksi(); break;
            case 7: menuRingkasanHarian(); break;
            case 8: menuStokMenipis(); break;
            case 9: menuProdukTerlaris(); break;
            case 0: return false;
            default: System.out.println("[!] Menu tidak tersedia. Pilih 0 - 9.");
        }
        return true;
    }

    // =====================================================================
    // 1. MANAJEMEN PRODUK
    // =====================================================================

    private void menuTampilkanProduk() {
        judul("DAFTAR SEMUA PRODUK");
        cetakTabelProduk(toko.getDaftarProduk());
    }

    private void menuCariProduk() {
        judul("CARI PRODUK");
        System.out.println("1. Berdasarkan nama");
        System.out.println("2. Berdasarkan kategori");
        int cara = input.bacaIntRentang("Pilih cara pencarian: ", 1, 2);
        String kataKunci = input.bacaTeks("Masukkan kata kunci: ");

        ArrayList<Produk> hasil;
        if (cara == 1) {
            hasil = toko.cariProdukByNama(kataKunci);
        } else {
            hasil = toko.cariProdukByKategori(kataKunci);
        }
        System.out.println("Ditemukan " + hasil.size() + " produk untuk kata kunci \"" + kataKunci + "\":");
        cetakTabelProduk(hasil);
    }

    private void menuTambahProduk() {
        judul("TAMBAH PRODUK BARU");
        String nama = input.bacaTeks("Masukkan nama produk: ");
        String kategori = pilihKategori();
        double harga = input.bacaDoubleMinimal("Masukkan harga (Rp): ", 1);
        int stok = input.bacaIntMinimal("Masukkan stok awal: ", 0);

        Produk baru = toko.tambahProduk(nama, kategori, harga, stok);
        System.out.println("[OK] Produk berhasil ditambahkan:");
        System.out.println(Produk.headerTabel());
        System.out.println(baru);
    }

    private String pilihKategori() {
        System.out.println("Kategori:");
        for (int i = 0; i < DAFTAR_KATEGORI.length; i++) {
            System.out.println("  " + (i + 1) + ". " + DAFTAR_KATEGORI[i]);
        }
        int pilihan = input.bacaIntRentang("Pilih kategori: ", 1, DAFTAR_KATEGORI.length);
        return DAFTAR_KATEGORI[pilihan - 1];
    }

    private void menuRestock() {
        judul("TAMBAH STOK PRODUK");
        String id = input.bacaTeks("Masukkan kode produk: ");
        try {
            Produk p = toko.cariProdukById(id);
            System.out.println("Produk: " + p.getNama() + " | stok saat ini: " + p.getStok());
            int jumlah = input.bacaIntMinimal("Masukkan jumlah tambahan stok: ", 1);
            p.tambahStok(jumlah);
            System.out.println("[OK] Stok " + p.getNama() + " sekarang " + p.getStok() + " unit.");
        } catch (ProdukTidakDitemukanException e) {
            System.out.println("[!] " + e.getMessage());
        }
    }

    // =====================================================================
    // 2. PEMROSESAN TRANSAKSI
    // =====================================================================

    private void menuTransaksiBaru() {
        judul("TRANSAKSI PENJUALAN BARU");
        Transaksi transaksi = new Transaksi();

        boolean lanjut = isiKeranjang(transaksi);
        if (!lanjut || transaksi.isKosong()) {
            System.out.println("[i] Transaksi dibatalkan.");
            return;
        }

        tampilkanTagihan(transaksi);
        Pembayaran pembayaran = prosesPembayaran(transaksi.hitungTotal());
        if (pembayaran == null) {
            System.out.println("[i] Transaksi dibatalkan, stok tidak berubah.");
            return;
        }

        try {
            transaksi.selesaikan(pembayaran); // stok dikurangi di sini
            toko.simpanTransaksi(transaksi);
            System.out.println("[OK] Transaksi berhasil! Berikut struknya:\n");
            System.out.println(transaksi.buatStruk(toko.getNama(), toko.getAlamat()));
        } catch (StokTidakCukupException e) {
            System.out.println("[!] Transaksi gagal: " + e.getMessage());
        }
    }

    /**
     * Loop input item ke keranjang.
     * @return true jika kasir menekan selesai (0), false jika batal (X)
     */
    private boolean isiKeranjang(Transaksi transaksi) {
        while (true) {
            System.out.println();
            tampilkanKeranjang(transaksi);
            String kode = input.bacaTeks("Masukkan kode produk (0 = selesai, H = hapus item, X = batal): ")
                    .toUpperCase();
            switch (kode) {
                case "0":
                    return true;
                case "X":
                    return false;
                case "H":
                    hapusItemKeranjang(transaksi);
                    break;
                default:
                    tambahItemKeranjang(transaksi, kode);
            }
        }
    }

    private void tambahItemKeranjang(Transaksi transaksi, String kode) {
        try {
            Produk p = toko.cariProdukById(kode);
            System.out.println("  -> " + p.getNama() + " | " + FormatUtil.rupiah(p.getHarga())
                    + " | stok: " + p.getStok());
            int jumlah = input.bacaIntMinimal("Masukkan jumlah: ", 1);
            transaksi.tambahItem(p, jumlah);
            System.out.println("[OK] " + jumlah + " x " + p.getNama() + " masuk keranjang.");
        } catch (ProdukTidakDitemukanException | StokTidakCukupException e) {
            System.out.println("[!] " + e.getMessage());
        }
    }

    private void hapusItemKeranjang(Transaksi transaksi) {
        String kode = input.bacaTeks("Masukkan kode produk yang akan dihapus: ");
        try {
            transaksi.hapusItem(kode);
            System.out.println("[OK] Item " + kode.toUpperCase() + " dihapus dari keranjang.");
        } catch (ProdukTidakDitemukanException e) {
            System.out.println("[!] " + e.getMessage());
        }
    }

    private void tampilkanKeranjang(Transaksi transaksi) {
        if (transaksi.isKosong()) {
            System.out.println("Keranjang masih kosong.");
            return;
        }
        System.out.println("--- Keranjang ---");
        for (ItemTransaksi item : transaksi.getDaftarItem()) {
            System.out.println(item);
        }
        System.out.println("Subtotal sementara: " + FormatUtil.rupiah(transaksi.hitungSubtotal()));
    }

    private void tampilkanTagihan(Transaksi transaksi) {
        System.out.println(FormatUtil.garis('-', 40));
        System.out.println("Subtotal      : " + FormatUtil.rupiah(transaksi.hitungSubtotal()));
        String labelDiskon = String.format("Diskon (%.0f%%)", transaksi.getPersenDiskon());
        System.out.printf("%-14s: -%s%n", labelDiskon, FormatUtil.rupiah(transaksi.hitungDiskon()));
        System.out.println("TOTAL BAYAR   : " + FormatUtil.rupiah(transaksi.hitungTotal()));
        System.out.println(FormatUtil.garis('-', 40));
        System.out.println("Info diskon: belanja >= " + FormatUtil.rupiah(Transaksi.BATAS_DISKON_KECIL)
                + " diskon 5%, >= " + FormatUtil.rupiah(Transaksi.BATAS_DISKON_BESAR) + " diskon 10%.");
    }

    /**
     * Meminta metode pembayaran sampai berhasil atau dibatalkan.
     * @return objek Pembayaran, atau null jika dibatalkan
     */
    private Pembayaran prosesPembayaran(double total) {
        while (true) {
            System.out.println("Metode pembayaran:");
            System.out.println("  1. Tunai");
            System.out.println("  2. Transfer bank");
            System.out.println("  0. Batalkan transaksi");
            int pilihan = input.bacaIntRentang("Pilih metode: ", 0, 2);
            try {
                switch (pilihan) {
                    case 1:
                        return bayarTunai(total);
                    case 2:
                        return bayarTransfer(total);
                    default:
                        return null;
                }
            } catch (PembayaranGagalException e) {
                System.out.println("[!] Pembayaran gagal: " + e.getMessage());
                System.out.println("    Silakan ulangi pembayaran.");
            }
        }
    }

    private Pembayaran bayarTunai(double total) throws PembayaranGagalException {
        double uang = input.bacaDoubleMinimal("Masukkan uang yang diterima (Rp): ", 0);
        return new PembayaranTunai(total, uang);
    }

    private Pembayaran bayarTransfer(double total) throws PembayaranGagalException {
        System.out.println("Pilih bank tujuan:");
        for (int i = 0; i < DAFTAR_BANK.length; i++) {
            System.out.println("  " + (i + 1) + ". " + DAFTAR_BANK[i]);
        }
        int pilihan = input.bacaIntRentang("Pilih bank: ", 1, DAFTAR_BANK.length);
        String bank = DAFTAR_BANK[pilihan - 1];

        System.out.println("Silakan minta pelanggan transfer " + FormatUtil.rupiah(total)
                + " ke rekening toko di " + bank + ".");
        boolean diterima = input.bacaYaTidak("Apakah transfer sudah diterima? (y/n): ");
        if (!diterima) {
            throw new PembayaranGagalException("Transfer belum dikonfirmasi diterima.");
        }
        return new PembayaranTransfer(total, bank);
    }

    private void menuRiwayatTransaksi() {
        judul("RIWAYAT TRANSAKSI");
        ArrayList<Transaksi> semua = toko.getDaftarTransaksi();
        if (semua.isEmpty()) {
            System.out.println("Belum ada transaksi.");
            return;
        }
        System.out.printf("%-9s | %-19s | %9s | %13s | %s%n", "ID", "Waktu", "Jumlah", "Total", "Metode");
        System.out.println(FormatUtil.garis('-', 70));
        for (Transaksi t : semua) {
            System.out.println(t);
        }
        System.out.println();
        String id = input.bacaTeks("Masukkan ID transaksi untuk cetak ulang struk (0 = kembali): ");
        if (id.equals("0")) {
            return;
        }
        try {
            Transaksi t = toko.cariTransaksi(id);
            System.out.println(t.buatStruk(toko.getNama(), toko.getAlamat()));
        } catch (TransaksiTidakDitemukanException e) {
            System.out.println("[!] " + e.getMessage());
        }
    }

    // =====================================================================
    // 3. LAPORAN & ANALITIK
    // =====================================================================

    private void menuRingkasanHarian() {
        judul("RINGKASAN PENJUALAN HARIAN");
        ArrayList<Transaksi> hariIni = toko.getTransaksiHariIni();

        double totalPendapatan = 0;
        double totalDiskon = 0;
        double totalTunai = 0;
        double totalTransfer = 0;
        int totalUnit = 0;

        for (Transaksi t : hariIni) {
            totalPendapatan += t.hitungTotal();
            totalDiskon += t.hitungDiskon();
            totalUnit += t.hitungTotalUnit();
            // instanceof untuk memisahkan pendapatan per metode bayar
            if (t.getPembayaran() instanceof PembayaranTunai) {
                totalTunai += t.hitungTotal();
            } else {
                totalTransfer += t.hitungTotal();
            }
        }

        System.out.println("Tanggal              : " + FormatUtil.tanggal(java.time.LocalDateTime.now()));
        System.out.println("Jumlah transaksi     : " + hariIni.size());
        System.out.println("Total unit terjual   : " + totalUnit);
        System.out.println("Total diskon         : " + FormatUtil.rupiah(totalDiskon));
        System.out.println("  - Pendapatan tunai : " + FormatUtil.rupiah(totalTunai));
        System.out.println("  - Pendapatan trf   : " + FormatUtil.rupiah(totalTransfer));
        System.out.println("TOTAL PENDAPATAN     : " + FormatUtil.rupiah(totalPendapatan));
        if (!hariIni.isEmpty()) {
            System.out.println("Rata-rata/transaksi  : " + FormatUtil.rupiah(totalPendapatan / hariIni.size()));
        }
    }

    private void menuStokMenipis() {
        judul("PRODUK DENGAN STOK MENIPIS (< " + Produk.BATAS_STOK_MENIPIS + " UNIT)");
        ArrayList<Produk> menipis = toko.getProdukStokMenipis();
        if (menipis.isEmpty()) {
            System.out.println("Semua stok aman.");
            return;
        }
        cetakTabelProduk(menipis);
        System.out.println("[i] Segera lakukan restock untuk " + menipis.size() + " produk di atas.");
    }

    private void menuProdukTerlaris() {
        judul(JUMLAH_TERLARIS + " PRODUK TERLARIS");
        ArrayList<Produk> terlaris = toko.getProdukTerlaris(JUMLAH_TERLARIS);
        if (terlaris.isEmpty()) {
            System.out.println("Belum ada produk yang terjual.");
            return;
        }
        System.out.printf("%-4s | %-5s | %-24s | %-15s | %s%n", "No", "ID", "Nama Produk", "Kategori", "Terjual");
        System.out.println(FormatUtil.garis('-', 70));
        for (int i = 0; i < terlaris.size(); i++) {
            Produk p = terlaris.get(i);
            System.out.printf("%-4d | %-5s | %-24s | %-15s | %d unit%n",
                    i + 1, p.getId(), p.getNama(), p.getKategori(), p.getJumlahTerjual());
        }
    }

    // =====================================================================
    // Helper tampilan
    // =====================================================================

    private void judul(String teks) {
        System.out.println();
        System.out.println(FormatUtil.garis('=', LEBAR));
        System.out.println(FormatUtil.tengah(teks, LEBAR));
        System.out.println(FormatUtil.garis('=', LEBAR));
    }

    private void cetakTabelProduk(ArrayList<Produk> daftar) {
        if (daftar.isEmpty()) {
            System.out.println("(tidak ada produk)");
            return;
        }
        System.out.println(Produk.headerTabel());
        System.out.println(FormatUtil.garis('-', LEBAR));
        for (Produk p : daftar) {
            System.out.println(p);
        }
    }
}
