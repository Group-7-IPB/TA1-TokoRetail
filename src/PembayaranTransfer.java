/**
 * Pembayaran via transfer bank. Sistem membuat nomor referensi unik.
 */
public class PembayaranTransfer extends Pembayaran {

    private static int penghitungReferensi = 0;

    private String namaBank;
    private String nomorReferensi;

    public PembayaranTransfer(double jumlahTagihan, String namaBank) {
        super(jumlahTagihan);
        this.namaBank = namaBank;
        penghitungReferensi++;
        this.nomorReferensi = String.format("TF-%s-%05d", namaBank.toUpperCase(), penghitungReferensi);
    }

    public String getNamaBank() {
        return namaBank;
    }

    public String getNomorReferensi() {
        return nomorReferensi;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer";
    }

    @Override
    public String[][] getDetailStruk() {
        return new String[][] {
            {"Bank", namaBank},
            {"No. Referensi", nomorReferensi},
            {"Jumlah Transfer", FormatUtil.rupiah(getJumlahTagihan())}
        };
    }
}
