/**
 * Satu baris item di dalam transaksi (produk + jumlah yang dibeli).
 * Harga satuan disimpan saat item dibuat, sehingga struk tetap benar
 * walaupun harga produk diubah di kemudian hari.
 */
public class ItemTransaksi {

    private Produk produk;
    private int jumlah;
    private double hargaSatuan;

    public ItemTransaksi(Produk produk, int jumlah) {
        this.produk = produk;
        this.jumlah = jumlah;
        this.hargaSatuan = produk.getHarga();
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    /** Menambah jumlah jika produk yang sama dimasukkan lagi ke keranjang. */
    public void tambahJumlah(int tambahan) {
        this.jumlah += tambahan;
    }

    /** Subtotal = harga satuan x jumlah. */
    public double getSubtotal() {
        return hargaSatuan * jumlah;
    }

    @Override
    public String toString() {
        return String.format("%-5s %-24s %3d x %10s = %12s",
                produk.getId(), produk.getNama(), jumlah,
                FormatUtil.rupiah(hargaSatuan), FormatUtil.rupiah(getSubtotal()));
    }
}
