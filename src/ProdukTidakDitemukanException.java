/**
 * Custom exception: dilempar ketika produk yang dicari (berdasarkan ID) tidak ada.
 */
public class ProdukTidakDitemukanException extends Exception {

    private static final long serialVersionUID = 1L;

    public ProdukTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
