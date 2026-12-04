import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Kelas Toko menyimpan seluruh data (produk & transaksi) dan
 * menyediakan operasi pencarian serta laporan.
 */
public class Toko {

    private String nama;
    private String alamat;
    private ArrayList<Produk> daftarProduk;
    private ArrayList<Transaksi> daftarTransaksi;
    private int penghitungIdProduk;

    public Toko(String nama, String alamat) {
        this.nama = nama;
        this.alamat = alamat;
        this.daftarProduk = new ArrayList<>();
        this.daftarTransaksi = new ArrayList<>();
        this.penghitungIdProduk = 0;
    }

    public String getNama() {
        return nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public ArrayList<Produk> getDaftarProduk() {
        return daftarProduk;
    }

    public ArrayList<Transaksi> getDaftarTransaksi() {
        return daftarTransaksi;
    }

    // ===================== Manajemen Produk =====================

    /** Menambah produk baru dengan ID otomatis (P001, P002, ...). */
    public Produk tambahProduk(String nama, String kategori, double harga, int stok) {
        penghitungIdProduk++;
        String id = String.format("P%03d", penghitungIdProduk);
        Produk produkBaru = new Produk(id, nama, kategori, harga, stok);
        daftarProduk.add(produkBaru);
        return produkBaru;
    }

    /** Mencari produk berdasarkan ID; lempar exception jika tidak ada. */
    public Produk cariProdukById(String id) throws ProdukTidakDitemukanException {
        for (Produk p : daftarProduk) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Produk dengan ID '" + id + "' tidak ditemukan.");
    }

    /** Mencari produk yang namanya mengandung kata kunci (tidak case-sensitive). */
    public ArrayList<Produk> cariProdukByNama(String kataKunci) {
        ArrayList<Produk> hasil = new ArrayList<>();
        for (Produk p : daftarProduk) {
            if (p.getNama().toLowerCase().contains(kataKunci.toLowerCase())) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    /** Mencari produk yang kategorinya mengandung kata kunci. */
    public ArrayList<Produk> cariProdukByKategori(String kataKunci) {
        ArrayList<Produk> hasil = new ArrayList<>();
        for (Produk p : daftarProduk) {
            if (p.getKategori().toLowerCase().contains(kataKunci.toLowerCase())) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    // ===================== Transaksi =====================

    public void simpanTransaksi(Transaksi transaksi) {
        daftarTransaksi.add(transaksi);
    }

    public Transaksi cariTransaksi(String idTransaksi) throws TransaksiTidakDitemukanException {
        for (Transaksi t : daftarTransaksi) {
            if (t.getIdTransaksi().equalsIgnoreCase(idTransaksi)) {
                return t;
            }
        }
        throw new TransaksiTidakDitemukanException(idTransaksi);
    }

    // ===================== Laporan =====================

    /** Daftar transaksi yang terjadi hari ini. */
    public ArrayList<Transaksi> getTransaksiHariIni() {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        LocalDate hariIni = LocalDate.now();
        for (Transaksi t : daftarTransaksi) {
            if (t.getWaktu().toLocalDate().equals(hariIni)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /** Produk dengan stok < 10 unit. */
    public ArrayList<Produk> getProdukStokMenipis() {
        ArrayList<Produk> hasil = new ArrayList<>();
        for (Produk p : daftarProduk) {
            if (p.isStokMenipis()) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    /**
     * N produk terlaris berdasarkan jumlah unit terjual.
     * Produk yang belum pernah terjual tidak ikut dihitung.
     */
    public ArrayList<Produk> getProdukTerlaris(int n) {
        ArrayList<Produk> terjual = new ArrayList<>();
        for (Produk p : daftarProduk) {
            if (p.getJumlahTerjual() > 0) {
                terjual.add(p);
            }
        }
        // Urutkan menurun berdasarkan jumlah terjual
        terjual.sort((a, b) -> Integer.compare(b.getJumlahTerjual(), a.getJumlahTerjual()));

        ArrayList<Produk> hasil = new ArrayList<>();
        for (int i = 0; i < terjual.size() && i < n; i++) {
            hasil.add(terjual.get(i));
        }
        return hasil;
    }

    /** Mengisi data produk awal agar aplikasi bisa langsung dicoba. */
    public void muatDataAwal() {
        // Makanan
        tambahProduk("Mie Instan Goreng", "Makanan", 3500, 120);
        tambahProduk("Beras Premium 5kg", "Makanan", 78000, 25);
        tambahProduk("Gula Pasir 1kg", "Makanan", 17500, 40);
        tambahProduk("Minyak Goreng 2L", "Makanan", 38000, 8);
        tambahProduk("Roti Tawar", "Makanan", 16000, 15);
        // Minuman
        tambahProduk("Air Mineral 600ml", "Minuman", 4000, 200);
        tambahProduk("Teh Kemasan 350ml", "Minuman", 5000, 60);
        tambahProduk("Kopi Sachet (isi 10)", "Minuman", 15000, 30);
        tambahProduk("Susu UHT 1L", "Minuman", 19500, 6);
        // Alat Kebersihan
        tambahProduk("Sabun Cuci Piring 800ml", "Alat Kebersihan", 14000, 35);
        tambahProduk("Deterjen Bubuk 1kg", "Alat Kebersihan", 22000, 20);
        tambahProduk("Pembersih Lantai 1L", "Alat Kebersihan", 18500, 5);
        tambahProduk("Sapu Ijuk", "Alat Kebersihan", 25000, 12);
        // Elektronik
        tambahProduk("Lampu LED 10W", "Elektronik", 32000, 18);
        tambahProduk("Baterai AA (isi 4)", "Elektronik", 24000, 9);
        tambahProduk("Kabel Roll 5m", "Elektronik", 65000, 7);
        tambahProduk("Setrika Listrik", "Elektronik", 175000, 4);
    }
}
