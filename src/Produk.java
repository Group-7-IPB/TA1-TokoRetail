/**
 * Kelas Produk merepresentasikan satu barang yang dijual di Toko Retail (TR).
 * Semua field bersifat private (enkapsulasi) dan diakses lewat getter/setter.
 */
public class Produk {

    /** Batas stok dianggap "menipis" (stok < 10 unit). */
    public static final int BATAS_STOK_MENIPIS = 10;

    private String id;          // contoh: "P001"
    private String nama;        // nama produk
    private String kategori;    // Makanan, Minuman, Alat Kebersihan, Elektronik
    private double harga;       // harga satuan dalam Rupiah
    private int stok;           // jumlah unit tersedia
    private int jumlahTerjual;  // akumulasi unit terjual (untuk laporan terlaris)

    public Produk(String id, String nama, String kategori, double harga, int stok) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        setHarga(harga);
        setStok(stok);
        this.jumlahTerjual = 0;
    }

    // ===================== Getter & Setter =====================

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        // Validasi sederhana: harga tidak boleh nol/negatif
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public int getJumlahTerjual() {
        return jumlahTerjual;
    }

    // ===================== Perilaku (behavior) =====================

    /** Menambah stok (dipakai saat restock barang). */
    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah restock harus lebih dari 0.");
        }
        this.stok += jumlah;
    }

    /**
     * Mengurangi stok setelah transaksi penjualan berhasil.
     * Melempar StokTidakCukupException jika stok tidak mencukupi.
     */
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah > stok) {
            throw new StokTidakCukupException(nama, stok, jumlah);
        }
        this.stok -= jumlah;
        this.jumlahTerjual += jumlah; // sekaligus catat unit terjual
    }

    /** true jika stok di bawah batas menipis. */
    public boolean isStokMenipis() {
        return stok < BATAS_STOK_MENIPIS;
    }

    /** Header tabel yang sejajar dengan format toString(). */
    public static String headerTabel() {
        return String.format("%-5s | %-24s | %-15s | %12s | %5s",
                "ID", "Nama Produk", "Kategori", "Harga", "Stok");
    }

    @Override
    public String toString() {
        return String.format("%-5s | %-24s | %-15s | %12s | %5d",
                id, nama, kategori, FormatUtil.rupiah(harga), stok);
    }
}
