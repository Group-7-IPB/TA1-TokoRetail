/**
 * Kelas abstrak untuk metode pembayaran.
 * Subclass: PembayaranTunai dan PembayaranTransfer (konsep inheritance & polimorfisme).
 */
public abstract class Pembayaran {

    private double jumlahTagihan;

    protected Pembayaran(double jumlahTagihan) {
        this.jumlahTagihan = jumlahTagihan;
    }

    public double getJumlahTagihan() {
        return jumlahTagihan;
    }

    /** Nama metode pembayaran, misal "Tunai" atau "Transfer". */
    public abstract String getNamaMetode();

    /**
     * Baris-baris detail pembayaran untuk struk.
     * Setiap elemen berisi {label, nilai}.
     */
    public abstract String[][] getDetailStruk();
}
