import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Kelas Transaksi menyimpan daftar item yang dibeli, menghitung total & diskon,
 * menyimpan informasi pembayaran, dan membuat struk.
 */
public class Transaksi {

    // Aturan diskon (berdasarkan subtotal belanja)
    public static final double BATAS_DISKON_BESAR = 200_000;
    public static final double BATAS_DISKON_KECIL = 100_000;
    public static final double PERSEN_DISKON_BESAR = 10;
    public static final double PERSEN_DISKON_KECIL = 5;

    private static final int LEBAR_STRUK = 44;
    private static int penghitungId = 0; // dipakai untuk membuat ID unik

    private String idTransaksi;          // diisi saat transaksi selesai
    private LocalDateTime waktu;         // diisi saat transaksi selesai
    private ArrayList<ItemTransaksi> daftarItem;
    private Pembayaran pembayaran;

    public Transaksi() {
        this.daftarItem = new ArrayList<>();
    }

    // ===================== Getter =====================

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public ArrayList<ItemTransaksi> getDaftarItem() {
        return daftarItem;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public boolean isKosong() {
        return daftarItem.isEmpty();
    }

    // ===================== Kelola keranjang =====================

    /**
     * Menambah produk ke keranjang. Jika produk sudah ada, jumlahnya digabung.
     * Stok dicek terhadap total jumlah di keranjang.
     */
    public void tambahItem(Produk produk, int jumlah) throws StokTidakCukupException {
        ItemTransaksi itemLama = cariItem(produk.getId());
        int sudahDiKeranjang = (itemLama == null) ? 0 : itemLama.getJumlah();
        int totalDiminta = sudahDiKeranjang + jumlah;

        if (totalDiminta > produk.getStok()) {
            throw new StokTidakCukupException(produk.getNama(), produk.getStok(), totalDiminta);
        }

        if (itemLama != null) {
            itemLama.tambahJumlah(jumlah);
        } else {
            daftarItem.add(new ItemTransaksi(produk, jumlah));
        }
    }

    /** Menghapus item dari keranjang berdasarkan ID produk. */
    public void hapusItem(String idProduk) throws ProdukTidakDitemukanException {
        ItemTransaksi item = cariItem(idProduk);
        if (item == null) {
            throw new ProdukTidakDitemukanException(
                    "Produk dengan ID '" + idProduk + "' tidak ada di keranjang.");
        }
        daftarItem.remove(item);
    }

    /** Mencari item di keranjang (null jika tidak ada). */
    private ItemTransaksi cariItem(String idProduk) {
        for (ItemTransaksi item : daftarItem) {
            if (item.getProduk().getId().equalsIgnoreCase(idProduk)) {
                return item;
            }
        }
        return null;
    }

    // ===================== Perhitungan =====================

    public double hitungSubtotal() {
        double subtotal = 0;
        for (ItemTransaksi item : daftarItem) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    /** Persentase diskon sesuai syarat subtotal. */
    public double getPersenDiskon() {
        double subtotal = hitungSubtotal();
        if (subtotal >= BATAS_DISKON_BESAR) {
            return PERSEN_DISKON_BESAR;
        } else if (subtotal >= BATAS_DISKON_KECIL) {
            return PERSEN_DISKON_KECIL;
        }
        return 0;
    }

    public double hitungDiskon() {
        return hitungSubtotal() * getPersenDiskon() / 100;
    }

    public double hitungTotal() {
        return hitungSubtotal() - hitungDiskon();
    }

    /** Total unit barang dalam transaksi. */
    public int hitungTotalUnit() {
        int total = 0;
        for (ItemTransaksi item : daftarItem) {
            total += item.getJumlah();
        }
        return total;
    }

    // ===================== Penyelesaian transaksi =====================

    /**
     * Menyelesaikan transaksi: cek ulang stok, kurangi stok tiap produk,
     * simpan data pembayaran, lalu beri ID dan waktu transaksi.
     */
    public void selesaikan(Pembayaran pembayaran) throws StokTidakCukupException {
        // 1) Validasi semua stok dulu agar tidak ada pengurangan setengah jalan
        for (ItemTransaksi item : daftarItem) {
            Produk p = item.getProduk();
            if (item.getJumlah() > p.getStok()) {
                throw new StokTidakCukupException(p.getNama(), p.getStok(), item.getJumlah());
            }
        }
        // 2) Kurangi stok (sekaligus menambah jumlah terjual)
        for (ItemTransaksi item : daftarItem) {
            item.getProduk().kurangiStok(item.getJumlah());
        }
        this.pembayaran = pembayaran;
        penghitungId++;
        this.idTransaksi = String.format("TRX-%04d", penghitungId);
        this.waktu = LocalDateTime.now();
    }

    // ===================== Struk =====================

    /** Membuat teks struk/nota transaksi untuk dicetak ke konsol. */
    public String buatStruk(String namaToko, String alamatToko) {
        StringBuilder sb = new StringBuilder();
        String garisTebal = FormatUtil.garis('=', LEBAR_STRUK);
        String garisTipis = FormatUtil.garis('-', LEBAR_STRUK);

        sb.append(garisTebal).append('\n');
        sb.append(FormatUtil.tengah(namaToko, LEBAR_STRUK)).append('\n');
        sb.append(FormatUtil.tengah(alamatToko, LEBAR_STRUK)).append('\n');
        sb.append(garisTebal).append('\n');
        sb.append("No. Transaksi : ").append(idTransaksi).append('\n');
        sb.append("Tanggal       : ").append(FormatUtil.waktu(waktu)).append('\n');
        sb.append(garisTipis).append('\n');

        // Rincian item
        for (ItemTransaksi item : daftarItem) {
            sb.append(item.getProduk().getNama()).append('\n');
            String qtyHarga = "  " + item.getJumlah() + " x " + FormatUtil.rupiah(item.getHargaSatuan());
            sb.append(barisKiriKanan(qtyHarga, FormatUtil.rupiah(item.getSubtotal()))).append('\n');
        }

        sb.append(garisTipis).append('\n');
        sb.append(barisKiriKanan("Subtotal", FormatUtil.rupiah(hitungSubtotal()))).append('\n');
        String labelDiskon = String.format("Diskon (%.0f%%)", getPersenDiskon());
        sb.append(barisKiriKanan(labelDiskon, "-" + FormatUtil.rupiah(hitungDiskon()))).append('\n');
        sb.append(barisKiriKanan("TOTAL", FormatUtil.rupiah(hitungTotal()))).append('\n');
        sb.append(garisTipis).append('\n');

        // Detail pembayaran (polimorfisme: tiap metode punya detail berbeda)
        sb.append(barisKiriKanan("Metode Bayar", pembayaran.getNamaMetode())).append('\n');
        for (String[] baris : pembayaran.getDetailStruk()) {
            sb.append(barisKiriKanan(baris[0], baris[1])).append('\n');
        }

        sb.append(garisTebal).append('\n');
        sb.append(FormatUtil.tengah("Terima kasih atas kunjungan Anda!", LEBAR_STRUK)).append('\n');
        sb.append(garisTebal);
        return sb.toString();
    }

    /** Membuat satu baris dengan teks kiri dan teks kanan rata kanan. */
    private String barisKiriKanan(String kiri, String kanan) {
        int lebarKanan = LEBAR_STRUK - kiri.length();
        return kiri + String.format("%" + Math.max(lebarKanan, 1) + "s", kanan);
    }

    /** Ringkasan satu baris untuk riwayat transaksi. */
    @Override
    public String toString() {
        return String.format("%-9s | %-19s | %4d unit | %13s | %s",
                idTransaksi, FormatUtil.waktu(waktu), hitungTotalUnit(),
                FormatUtil.rupiah(hitungTotal()), pembayaran.getNamaMetode());
    }
}
