/**
 * Custom exception: dilempar ketika ID transaksi yang dicari tidak ada
 * (misalnya saat mencetak ulang struk).
 */
public class TransaksiTidakDitemukanException extends Exception {

    private static final long serialVersionUID = 1L;

    public TransaksiTidakDitemukanException(String idTransaksi) {
        super("Transaksi dengan ID '" + idTransaksi + "' tidak ditemukan.");
    }
}
