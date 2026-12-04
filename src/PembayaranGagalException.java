/**
 * Custom exception: dilempar ketika pembayaran gagal
 * (uang tunai kurang atau transfer belum dikonfirmasi).
 */
public class PembayaranGagalException extends Exception {

    private static final long serialVersionUID = 1L;

    public PembayaranGagalException(String pesan) {
        super(pesan);
    }
}
