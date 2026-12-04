import java.util.InputMismatchException;
import java.util.Locale;
import java.util.Scanner;

/**
 * Pembungkus Scanner untuk membaca input konsol dengan aman.
 * Setiap input angka dibungkus try-catch (InputMismatchException)
 * dan pengguna diminta mengulang jika input tidak valid.
 */
public class InputHelper {

    private Scanner scanner;

    public InputHelper() {
        this.scanner = new Scanner(System.in);
        // Pakai Locale.US agar desimal selalu memakai titik (.)
        this.scanner.useLocale(Locale.US);
    }

    /** Membaca bilangan bulat; ulangi jika input bukan angka. */
    public int bacaInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int nilai = scanner.nextInt();
                scanner.nextLine(); // buang sisa baris (Enter)
                return nilai;
            } catch (InputMismatchException e) {
                System.out.println("[!] Input harus berupa angka bulat. Silakan coba lagi.");
                scanner.nextLine(); // buang input yang salah
            }
        }
    }

    /** Membaca bilangan bulat di rentang [min, max]. */
    public int bacaIntRentang(String prompt, int min, int max) {
        while (true) {
            int nilai = bacaInt(prompt);
            if (nilai >= min && nilai <= max) {
                return nilai;
            }
            System.out.println("[!] Pilihan harus antara " + min + " sampai " + max + ".");
        }
    }

    /** Membaca bilangan bulat dengan nilai minimum. */
    public int bacaIntMinimal(String prompt, int min) {
        while (true) {
            int nilai = bacaInt(prompt);
            if (nilai >= min) {
                return nilai;
            }
            System.out.println("[!] Nilai minimal adalah " + min + ".");
        }
    }

    /** Membaca bilangan desimal dengan nilai minimum. */
    public double bacaDoubleMinimal(String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            try {
                double nilai = scanner.nextDouble();
                scanner.nextLine();
                if (nilai >= min) {
                    return nilai;
                }
                System.out.println("[!] Nilai minimal adalah " + FormatUtil.rupiah(min) + ".");
            } catch (InputMismatchException e) {
                System.out.println("[!] Input harus berupa angka (tanpa titik ribuan). Contoh: 50000");
                scanner.nextLine();
            }
        }
    }

    /** Membaca teks yang tidak boleh kosong. */
    public String bacaTeks(String prompt) {
        while (true) {
            System.out.print(prompt);
            String teks = scanner.nextLine().trim();
            if (!teks.isEmpty()) {
                return teks;
            }
            System.out.println("[!] Input tidak boleh kosong.");
        }
    }

    /** Membaca jawaban y/n. */
    public boolean bacaYaTidak(String prompt) {
        while (true) {
            String jawaban = bacaTeks(prompt).toLowerCase();
            if (jawaban.equals("y") || jawaban.equals("ya")) {
                return true;
            } else if (jawaban.equals("n") || jawaban.equals("tidak")) {
                return false;
            }
            System.out.println("[!] Jawab dengan y atau n.");
        }
    }

    /** Menutup Scanner (sumber daya). */
    public void tutup() {
        scanner.close();
    }
}
