/**
 * Pembayaran tunai: pelanggan menyerahkan uang, sistem menghitung kembalian.
 */
public class PembayaranTunai extends Pembayaran {

    private double uangDiterima;

    /**
     * @throws PembayaranGagalException jika uang yang diterima kurang dari tagihan
     */
    public PembayaranTunai(double jumlahTagihan, double uangDiterima) throws PembayaranGagalException {
        super(jumlahTagihan);
        if (uangDiterima < jumlahTagihan) {
            throw new PembayaranGagalException("Uang kurang " + FormatUtil.rupiah(jumlahTagihan - uangDiterima)
                    + " dari total tagihan " + FormatUtil.rupiah(jumlahTagihan) + ".");
        }
        this.uangDiterima = uangDiterima;
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public double getKembalian() {
        return uangDiterima - getJumlahTagihan();
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String[][] getDetailStruk() {
        return new String[][] {
            {"Uang Diterima", FormatUtil.rupiah(uangDiterima)},
            {"Kembalian", FormatUtil.rupiah(getKembalian())}
        };
    }
}
