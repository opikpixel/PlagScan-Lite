package com.plagiscan;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * ============================================================================
 * MENU 3 - FILTER KATA UMUM (STOPWORDS) & KATA UNIK
 * ============================================================================
 * Sesuai README       : menuKataUnik(), HashSet<String> (removeAll)
 * Sesuai RPS          : Struktur Data Himpunan (Set / HashSet)
 *
 * Membutuhkan: PlagiScanMenu1.java (Menu 1) -> ekstrakToken() (Mesin Kata)
 *
 * Dipanggil dari parent (PlagiScanLite.java):
 *   case 3 -> FilterStopwords.jalankan(databaseDokumen, stopwords, input);
 * ============================================================================
 */
public class FilterStopwords {

    private static final int BATAS_TAMPIL_AWAL = 100;
    private static final int KOLOM_KATA_UNIK = 4;
    private static final int KOLOM_STOPWORDS = 5;
    private static final int LEBAR_SEL_KATA = 18;

    /** Kamus kata umum (stopwords) akademik Bahasa Indonesia dan Bahasa Inggris. */
    private static final List<String> STOPWORDS_BAWAAN = Arrays.asList(
            // Bahasa Indonesia
            "ada", "adalah", "agar", "akan", "antara", "apa", "apabila", "atau",
            "bagai", "bagaimana", "bagi", "bahkan", "bahwa", "belum", "berdasarkan",
            "bisa", "bukan", "cara", "dalam", "dan", "dapat", "dari", "dengan", "di",
            "hal", "hanya", "harus", "hingga", "ia", "ialah", "ini", "itu", "jadi",
            "jika", "juga", "kami", "karena", "ke", "kemudian", "kepada", "ketika",
            "kita", "lagi", "lain", "lalu", "lebih", "maka", "masih", "maupun",
            "melalui", "memang", "menjadi", "merupakan", "misalnya", "namun", "oleh",
            "pada", "paling", "para", "pun", "saat", "saja", "saling", "sama",
            "sampai", "sangat", "sebagai", "sebab", "sebuah", "secara", "sedang",
            "sedangkan", "sehingga", "sejak", "sekali", "selain", "selama", "seluruh",
            "semua", "seperti", "sering", "serta", "setelah", "setiap", "suatu",
            "sudah", "supaya", "tanpa", "telah", "tentang", "terhadap", "tersebut",
            "tetapi", "tidak", "untuk", "yaitu", "yakni", "yang",
            // Bahasa Inggris
            "a", "an", "and", "are", "as", "at", "be", "by", "for", "from", "has",
            "have", "in", "into", "is", "it", "its", "not", "of", "on", "or", "such",
            "that", "the", "their", "then", "there", "these", "they", "this", "to",
            "was", "were", "will", "with"
    );

    private static boolean sudahInisialisasiBawaan = false;

    /** Hasil operasi himpunan pada token dokumen terhadap kamus stopwords. */
    public static class HasilFilter {
        public final int totalTokenAwal;
        public final int totalTokenStopword;
        public final int totalTokenBersih;
        public final HashSet<String> semuaKataUnik;
        public final HashSet<String> stopwordsTerdeteksi;
        public final HashSet<String> kataUnikBersih;

        public HasilFilter(
                int totalTokenAwal,
                int totalTokenStopword,
                int totalTokenBersih,
                HashSet<String> semuaKataUnik,
                HashSet<String> stopwordsTerdeteksi,
                HashSet<String> kataUnikBersih
        ) {
            this.totalTokenAwal = totalTokenAwal;
            this.totalTokenStopword = totalTokenStopword;
            this.totalTokenBersih = totalTokenBersih;
            this.semuaKataUnik = semuaKataUnik;
            this.stopwordsTerdeteksi = stopwordsTerdeteksi;
            this.kataUnikBersih = kataUnikBersih;
        }
    }

    /** Membuat HashSet stopwords baru berisi kamus bawaan. */
    public static HashSet<String> buatStopwordsBawaan() {
        sudahInisialisasiBawaan = true;
        return new HashSet<>(STOPWORDS_BAWAAN);
    }

    /** Memuat seluruh stopwords bawaan ke dalam Set target. */
    public static void muatStopwordsBawaan(Set<String> stopwords) {
        if (stopwords != null) {
            stopwords.addAll(STOPWORDS_BAWAAN);
        }
        sudahInisialisasiBawaan = true;
    }

    /** Mengekstrak kata unik non-stopword dari teks menggunakan operasi removeAll. */
    public static HashSet<String> filterKataUnik(String teks, Set<String> stopwords) {
        HashSet<String> kataUnik = new HashSet<>(PlagiScanMenu1.ekstrakToken(teks));
        if (stopwords != null) {
            kataUnik.removeAll(stopwords);
        }
        return kataUnik;
    }

    /** Menganalisis token dengan operasi himpunan retainAll (irisan) dan removeAll (selisih). */
    public static HasilFilter analisisToken(List<String> tokens, Set<String> stopwords) {
        int totalAwal = 0;
        int totalStop = 0;
        HashSet<String> semuaKataUnik = new HashSet<>();

        if (tokens != null) {
            for (String kata : tokens) {
                if (kata == null || kata.isEmpty()) {
                    continue;
                }
                totalAwal++;
                semuaKataUnik.add(kata);
                if (stopwords != null && stopwords.contains(kata)) {
                    totalStop++;
                }
            }
        }

        HashSet<String> stopwordsTerdeteksi = new HashSet<>(semuaKataUnik);
        if (stopwords != null) {
            stopwordsTerdeteksi.retainAll(stopwords);
        } else {
            stopwordsTerdeteksi.clear();
        }

        HashSet<String> kataUnikBersih = new HashSet<>(semuaKataUnik);
        if (stopwords != null) {
            kataUnikBersih.removeAll(stopwords);
        }

        int totalBersih = Math.max(0, totalAwal - totalStop);
        return new HasilFilter(
                totalAwal,
                totalStop,
                totalBersih,
                semuaKataUnik,
                stopwordsTerdeteksi,
                kataUnikBersih
        );
    }

    // ========================================================================
    // PROSEDUR UTAMA MENU 3 (dipanggil dari PlagiScanLite)
    // ========================================================================

    /** Alias seragam dengan modul lain untuk memanggil Menu 3. */
    public static void jalankan(
            HashMap<String, String> databaseDokumen,
            Set<String> stopwords,
            Scanner input
    ) {
        menuKataUnik(databaseDokumen, stopwords, input);
    }

    /** Menjalankan menu interaktif Filter Stopwords & Kata Unik di terminal. */
    public static void menuKataUnik(
            HashMap<String, String> databaseDokumen,
            Set<String> stopwords,
            Scanner input
    ) {
        if (stopwords == null) {
            System.out.println("Himpunan stopwords belum diinisialisasi.");
            return;
        }
        if (!sudahInisialisasiBawaan && stopwords.isEmpty()) {
            muatStopwordsBawaan(stopwords);
        }

        while (true) {
            int jumlahDok = (databaseDokumen == null) ? 0 : databaseDokumen.size();
            System.out.println();
            System.out.println("====== [3] FILTER KATA UMUM (STOPWORDS) & KATA UNIK ======");
            System.out.println("Stopwords aktif: " + stopwords.size() + " kata | Dokumen tersimpan: " + jumlahDok + " dokumen");
            System.out.println("1. Filter & Tampilkan Kata Unik Dokumen");
            System.out.println("2. Lihat Daftar Stopwords Aktif");
            System.out.println("3. Tambah Kata ke Daftar Stopwords");
            System.out.println("4. Hapus Kata dari Daftar Stopwords");
            System.out.println("5. Reset / Kosongkan Daftar Stopwords");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilih aksi (0-5): ");

            if (!input.hasNextLine()) {
                break;
            }
            String pilihan = input.nextLine().trim();

            switch (pilihan) {
                case "1" -> jalankanFilterDokumen(databaseDokumen, stopwords, input);
                case "2" -> tampilkanDaftarStopwords(stopwords);
                case "3" -> tambahStopwords(stopwords, input);
                case "4" -> hapusStopwords(stopwords, input);
                case "5" -> resetAtauKosongkanStopwords(stopwords, input);
                case "0" -> {
                    return;
                }
                default -> System.out.println("Pilihan tidak valid. Masukkan angka 0-5.");
            }
        }
    }

    // ========================================================================
    // SUB-FITUR MENU 3
    // ========================================================================

    private static void jalankanFilterDokumen(
            HashMap<String, String> databaseDokumen,
            Set<String> stopwords,
            Scanner input
    ) {
        if (databaseDokumen == null || databaseDokumen.isEmpty()) {
            System.out.println("Belum ada dokumen tersimpan. Masukkan dokumen terlebih dahulu lewat Menu 1.");
            return;
        }

        List<String> daftarDokumen = new ArrayList<>(databaseDokumen.keySet());
        System.out.println("\nPilih sumber dokumen untuk difilter:");
        for (int i = 0; i < daftarDokumen.size(); i++) {
            System.out.println((i + 1) + ". " + daftarDokumen.get(i));
        }
        System.out.println("0. Semua dokumen (gabungan seluruh dokumen)");

        int pilihanSumber = bacaPilihanRentang(input, 0, daftarDokumen.size(),
                "Pilih sumber dokumen (0-" + daftarDokumen.size() + "): ");
        if (pilihanSumber == -1) {
            System.out.println("Pilihan sumber dokumen tidak valid.");
            return;
        }

        List<String> semuaToken = new ArrayList<>();
        String labelSumber;
        if (pilihanSumber == 0) {
            labelSumber = "Semua dokumen (" + daftarDokumen.size() + " dokumen)";
            for (String nama : daftarDokumen) {
                semuaToken.addAll(PlagiScanMenu1.ekstrakToken(databaseDokumen.get(nama)));
            }
        } else {
            String namaTerpilih = daftarDokumen.get(pilihanSumber - 1);
            labelSumber = namaTerpilih;
            semuaToken.addAll(PlagiScanMenu1.ekstrakToken(databaseDokumen.get(namaTerpilih)));
        }

        HasilFilter hasil = analisisToken(semuaToken, stopwords);
        if (hasil.totalTokenAwal == 0) {
            System.out.println("Dokumen tidak memiliki kata yang dapat diproses.");
            return;
        }

        double persenReduksi = hasil.semuaKataUnik.isEmpty()
                ? 0.0
                : (hasil.stopwordsTerdeteksi.size() * 100.0) / hasil.semuaKataUnik.size();

        System.out.println();
        System.out.println("------------------------------------------------------------------");
        System.out.println("Sumber Dokumen              : " + labelSumber);
        System.out.printf("Total Token                 : %d token -> %d token bersih (%d token stopwords terfilter)%n",
                hasil.totalTokenAwal, hasil.totalTokenBersih, hasil.totalTokenStopword);
        System.out.println("Kata Unik Awal |U|          : " + hasil.semuaKataUnik.size() + " kata unik");
        System.out.println("Stopwords Terdeteksi |U∩S|  : " + hasil.stopwordsTerdeteksi.size() + " kata (retainAll)");
        System.out.printf("Kata Unik Bersih |U\\S|      : %d kata unik (removeAll | reduksi %.2f%%)%n",
                hasil.kataUnikBersih.size(), persenReduksi);
        System.out.println("------------------------------------------------------------------");

        if (!hasil.stopwordsTerdeteksi.isEmpty()) {
            List<String> listStop = new ArrayList<>(hasil.stopwordsTerdeteksi);
            Collections.sort(listStop);
            System.out.println("Stopwords yang dibuang (" + listStop.size() + "): " + String.join(", ", listStop));
        } else {
            System.out.println("Tidak ada kata yang cocok dengan daftar stopwords aktif.");
        }

        if (hasil.kataUnikBersih.isEmpty()) {
            System.out.println("Semua kata pada dokumen termasuk stopwords, tidak ada kata unik tersisa.");
            return;
        }

        List<String> listUnikBersih = new ArrayList<>(hasil.kataUnikBersih);
        Collections.sort(listUnikBersih);

        System.out.println("\nDaftar Kata Unik Bersih (Terurut A-Z):");
        int batasAwal = Math.min(listUnikBersih.size(), BATAS_TAMPIL_AWAL);
        cetakGridKata(listUnikBersih, 0, batasAwal, KOLOM_KATA_UNIK);

        if (listUnikBersih.size() > BATAS_TAMPIL_AWAL) {
            System.out.printf("Menampilkan %d dari %d kata unik bersih.%n", batasAwal, listUnikBersih.size());
            System.out.print("Tampilkan seluruh " + listUnikBersih.size() + " kata unik bersih? (y/n): ");
            if (input.hasNextLine()) {
                String jawab = input.nextLine().trim();
                if (jawab.equalsIgnoreCase("y") || jawab.equalsIgnoreCase("ya")) {
                    cetakGridKata(listUnikBersih, batasAwal, listUnikBersih.size(), KOLOM_KATA_UNIK);
                }
            }
        }
    }

    private static void tampilkanDaftarStopwords(Set<String> stopwords) {
        System.out.println();
        if (stopwords.isEmpty()) {
            System.out.println("Daftar stopwords saat ini kosong (filter nonaktif).");
            return;
        }

        List<String> urut = new ArrayList<>(stopwords);
        Collections.sort(urut);
        System.out.println("Daftar Stopwords Aktif (" + urut.size() + " kata, terurut A-Z):");
        cetakGridKata(urut, 0, urut.size(), KOLOM_STOPWORDS);
    }

    private static void tambahStopwords(Set<String> stopwords, Scanner input) {
        System.out.print("\nMasukkan kata stopwords baru (pisahkan spasi/koma, Enter untuk batal): ");
        if (!input.hasNextLine()) {
            return;
        }
        String baris = input.nextLine().trim();
        if (baris.isEmpty()) {
            System.out.println("Penambahan stopwords dibatalkan.");
            return;
        }

        List<String> tokens = PlagiScanMenu1.ekstrakToken(baris);
        if (tokens.isEmpty()) {
            System.out.println("Input tidak mengandung kata yang valid.");
            return;
        }

        List<String> baruDitambah = new ArrayList<>();
        List<String> sudahAda = new ArrayList<>();
        for (String kata : tokens) {
            if (stopwords.add(kata)) {
                baruDitambah.add(kata);
            } else if (!baruDitambah.contains(kata) && !sudahAda.contains(kata)) {
                sudahAda.add(kata);
            }
        }

        if (!baruDitambah.isEmpty()) {
            System.out.println("Berhasil ditambahkan (" + baruDitambah.size() + "): " + String.join(", ", baruDitambah));
        }
        if (!sudahAda.isEmpty()) {
            System.out.println("Sudah ada sebelumnya (" + sudahAda.size() + "): " + String.join(", ", sudahAda));
        }
        System.out.println("Total stopwords aktif sekarang: " + stopwords.size() + " kata.");
    }

    private static void hapusStopwords(Set<String> stopwords, Scanner input) {
        if (stopwords.isEmpty()) {
            System.out.println("\nDaftar stopwords sudah kosong.");
            return;
        }

        System.out.print("\nMasukkan kata yang ingin dihapus dari stopwords (pisahkan spasi/koma, Enter untuk batal): ");
        if (!input.hasNextLine()) {
            return;
        }
        String baris = input.nextLine().trim();
        if (baris.isEmpty()) {
            System.out.println("Penghapusan stopwords dibatalkan.");
            return;
        }

        List<String> tokens = PlagiScanMenu1.ekstrakToken(baris);
        if (tokens.isEmpty()) {
            System.out.println("Input tidak mengandung kata yang valid.");
            return;
        }

        List<String> terhapus = new ArrayList<>();
        List<String> tidakKetemu = new ArrayList<>();
        for (String kata : tokens) {
            if (stopwords.remove(kata)) {
                terhapus.add(kata);
            } else if (!terhapus.contains(kata) && !tidakKetemu.contains(kata)) {
                tidakKetemu.add(kata);
            }
        }

        if (!terhapus.isEmpty()) {
            System.out.println("Berhasil dihapus (" + terhapus.size() + "): " + String.join(", ", terhapus));
        }
        if (!tidakKetemu.isEmpty()) {
            System.out.println("Tidak ditemukan di daftar stopwords (" + tidakKetemu.size() + "): "
                    + String.join(", ", tidakKetemu));
        }
        System.out.println("Total stopwords aktif sekarang: " + stopwords.size() + " kata.");
    }

    private static void resetAtauKosongkanStopwords(Set<String> stopwords, Scanner input) {
        System.out.println("\nPengaturan Daftar Stopwords:");
        System.out.println("1. Reset ke daftar stopwords bawaan (" + STOPWORDS_BAWAAN.size() + " kata)");
        System.out.println("2. Kosongkan seluruh daftar stopwords");
        System.out.println("0. Batal");
        int pilihan = bacaPilihanRentang(input, 0, 2, "Pilih opsi (0-2): ");
        switch (pilihan) {
            case 1 -> {
                stopwords.clear();
                muatStopwordsBawaan(stopwords);
                System.out.println("Daftar stopwords di-reset ke kamus bawaan (" + stopwords.size() + " kata).");
            }
            case 2 -> {
                stopwords.clear();
                sudahInisialisasiBawaan = true;
                System.out.println("Seluruh daftar stopwords telah dikosongkan.");
            }
            case 0 -> System.out.println("Aksi dibatalkan.");
            default -> System.out.println("Pilihan tidak valid.");
        }
    }

    // ========================================================================
    // HELPER TAMPILAN & INPUT
    // ========================================================================

    private static void cetakGridKata(List<String> daftar, int mulai, int sampai, int jumlahKolom) {
        StringBuilder garis = new StringBuilder("+");
        for (int c = 0; c < jumlahKolom; c++) {
            garis.append("-".repeat(LEBAR_SEL_KATA + 2)).append("+");
        }
        String batasGaris = garis.toString();

        System.out.println(batasGaris);
        int idx = mulai;
        while (idx < sampai) {
            StringBuilder baris = new StringBuilder("|");
            for (int c = 0; c < jumlahKolom; c++) {
                if (idx < sampai) {
                    String sel = (idx + 1) + ". " + daftar.get(idx);
                    baris.append(" ").append(String.format("%-" + LEBAR_SEL_KATA + "s", potong(sel, LEBAR_SEL_KATA))).append(" |");
                    idx++;
                } else {
                    baris.append(" ").append(" ".repeat(LEBAR_SEL_KATA)).append(" |");
                }
            }
            System.out.println(baris);
        }
        System.out.println(batasGaris);
    }

    private static int bacaPilihanRentang(Scanner input, int min, int maks, String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            return -1;
        }
        String baris = input.nextLine().trim();
        try {
            int n = Integer.parseInt(baris);
            if (n >= min && n <= maks) {
                return n;
            }
        } catch (NumberFormatException ignored) {
        }
        return -1;
    }

    private static String potong(String s, int maks) {
        if (s == null) {
            return "";
        }
        return s.length() > maks ? s.substring(0, maks - 3) + "..." : s;
    }
}
