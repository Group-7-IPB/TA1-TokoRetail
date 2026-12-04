import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Kumpulan method bantu untuk format tampilan (Rupiah, tanggal, garis).
 * Kelas utilitas: semua method static, constructor dibuat private.
 */
public final class FormatUtil {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private FormatUtil() {
        // tidak perlu dibuat objeknya
    }

    /** Contoh: 15000 -> "Rp15.000" */
    public static String rupiah(double nilai) {
        return "Rp" + String.format(LOCALE_ID, "%,.0f", nilai);
    }

    public static String waktu(LocalDateTime waktu) {
        return waktu.format(FORMAT_WAKTU);
    }

    public static String tanggal(LocalDateTime waktu) {
        return waktu.format(FORMAT_TANGGAL);
    }

    /** Membuat garis dari karakter yang diulang, contoh garis('=', 5) -> "=====". */
    public static String garis(char karakter, int panjang) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        return sb.toString();
    }

    /** Menaruh teks di tengah dengan lebar tertentu. */
    public static String tengah(String teks, int lebar) {
        int spasi = Math.max((lebar - teks.length()) / 2, 0);
        return garis(' ', spasi) + teks;
    }
}
