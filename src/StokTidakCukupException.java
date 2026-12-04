/**
 * Custom exception: dilempar ketika jumlah yang diminta melebihi stok tersedia.
 */
public class StokTidakCukupException extends Exception {

    private static final long serialVersionUID = 1L;

    public StokTidakCukupException(String namaProduk, int stokTersedia, int jumlahDiminta) {
        super("Stok " + namaProduk + " tidak cukup. Tersedia: " + stokTersedia
                + " unit, diminta: " + jumlahDiminta + " unit.");
    }
}
