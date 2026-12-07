package com.plagiscan;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Menu 1 PlagiScan Lite: Ekstraksi dan Pembersihan Teks Dokumen.
 * Mengimplementasikan konsep Mesin Karakter (START, CC, INC, ADV, EOP)
 * dan Mesin Kata untuk menghasilkan daftar token lowercase tanpa tanda baca.
 */
public class PlagiScanMenu1 {

    /** Mesin Karakter: membaca teks satu karakter demi satu karakter. */
    private static class MesinKarakter {
        private final String pita;
        private int indeks;
        private char cc;

        MesinKarakter(String teks) {
            // Penanda akhir internal berbeda dari tanda titik dokumen.
            this.pita = teks + '\0';
            start();
        }

        // START: menginisialisasi posisi dan mengambil karakter pertama.
        private void start() {
            indeks = 0;
            cc = pita.charAt(indeks);
        }

        // CC: karakter yang sedang dibaca.
        private char getCC() {
            return cc;
        }

        // EOP: true jika sudah mencapai penanda akhir pita.
        private boolean eop() {
            return cc == '\0';
        }

        // INC: maju tepat satu karakter.
        private void inc() {
            if (!eop()) {
                indeks++;
                cc = pita.charAt(indeks);
            }
        }

        // ADV: melewati seluruh karakter pemisah sampai karakter berikutnya.
        private void adv() {
            while (!eop() && isPemisah(cc)) {
                inc();
            }
        }
    }

    /**
     * Memecah teks menjadi token lowercase tanpa tanda baca.
     * Metode ini dapat dipanggil langsung oleh modul anggota kelompok lain.
     */
    public static List<String> ekstrakToken(String teks) {
        List<String> hasil = new ArrayList<>();
        if (teks == null || teks.isEmpty()) {
            return hasil;
        }

        String teksNormal = teks.toLowerCase(Locale.ROOT);
        MesinKarakter mesin = new MesinKarakter(teksNormal);

        // Lewati pemisah di awal teks.
        mesin.adv();

        // Ambil kata demi kata sampai EOP.
        while (!mesin.eop()) {
            StringBuilder kata = new StringBuilder();

            while (!mesin.eop() && !isPemisah(mesin.getCC())) {
                kata.append(mesin.getCC());
                mesin.inc();
            }

            if (kata.length() > 0) {
                hasil.add(kata.toString());
            }

            // Lewati pemisah sebelum kata berikutnya.
            mesin.adv();
        }

        return hasil;
    }

    /** Pemisah: whitespace atau karakter selain huruf dan angka. */
    private static boolean isPemisah(char karakter) {
        return Character.isWhitespace(karakter) || !Character.isLetterOrDigit(karakter);
    }

    /** Menggabungkan token menjadi teks bersih yang dipisahkan satu spasi. */
    public static String bersihkanTeks(String teks) {
        return String.join(" ", ekstrakToken(teks));
    }

    /** Batas tampilan agar dokumen panjang (misal PDF puluhan halaman) tidak membanjiri layar. */
    private static final int MAKS_TAMPIL_TOKEN = 50;
    private static final int MAKS_TAMPIL_KARAKTER = 1000;

    private static void tampilkanHasil(String namaFile, String teksAsli) {
        List<String> token = ekstrakToken(teksAsli);
        String teksBersih = bersihkanTeks(teksAsli);

        System.out.println("\n========== HASIL MENU 1: EKSTRAKSI TEKS ==========");
        System.out.println("Nama dokumen       : " + namaFile);
        System.out.println("Jumlah token       : " + token.size());
        System.out.println("\nTeks setelah dibersihkan:");
        if (teksBersih.length() > MAKS_TAMPIL_KARAKTER) {
            System.out.println(teksBersih.substring(0, MAKS_TAMPIL_KARAKTER) + " ...");
        } else {
            System.out.println(teksBersih);
        }
        System.out.println("\nDaftar token:");

        if (token.isEmpty()) {
            System.out.println("Tidak ada kata yang dapat diekstraksi.");
        } else {
            int batas = Math.min(token.size(), MAKS_TAMPIL_TOKEN);
            for (int i = 0; i < batas; i++) {
                System.out.printf("%d. %s%n", i + 1, token.get(i));
            }
            if (token.size() > batas) {
                System.out.println("... (" + (token.size() - batas) + " token lainnya tidak ditampilkan)");
            }
        }
        System.out.println("==================================================");
    }

    // ========================================================================
    // PROSEDUR MENU 1 (dipanggil dari PlagiScanLite)
    // Dokumen -> DocumentReader (Apache Tika) -> teks -> Mesin Kata -> token
    // Teks asli disimpan ke databaseDokumen agar bisa dipakai Menu 2-7.
    // ========================================================================
    public static void menuEkstraksi(HashMap<String, String> databaseDokumen, Scanner input) {
        System.out.println();
        System.out.println("====== [1] EKSTRAKSI & PEMBERSIHAN TEKS DOKUMEN ======");
        System.out.println("1. Pilih dokumen dari folder " + DocumentReader.FOLDER_DOKUMEN_UJI + "/");
        System.out.println("2. Masukkan lokasi file sendiri (.txt / .pdf / .doc / .docx)");
        System.out.println("3. Ketik teks langsung");
        System.out.print("Pilih cara input (1-3): ");
        String pilihan = input.nextLine().trim();

        String namaDokumen;
        String teks;

        switch (pilihan) {
            case "1" -> {
                List<Path> daftar = DocumentReader.daftarDokumenUji();
                if (daftar.isEmpty()) {
                    System.out.println("Folder " + DocumentReader.FOLDER_DOKUMEN_UJI
                            + "/ kosong atau tidak ditemukan. Jalankan program dari folder utama proyek.");
                    return;
                }
                System.out.println("\nDokumen di folder " + DocumentReader.FOLDER_DOKUMEN_UJI + "/:");
                for (int i = 0; i < daftar.size(); i++) {
                    System.out.println((i + 1) + ". " + daftar.get(i).getFileName());
                }
                System.out.print("Pilih nomor dokumen: ");
                int nomor = bacaNomor(input.nextLine(), daftar.size());
                if (nomor == -1) {
                    System.out.println("Nomor dokumen tidak valid.");
                    return;
                }
                Path path = daftar.get(nomor - 1);
                namaDokumen = path.getFileName().toString();
                teks = bacaLewatDocumentReader(path.toString());
            }
            case "2" -> {
                System.out.print("Masukkan lokasi file: ");
                String lokasi = input.nextLine();
                teks = bacaLewatDocumentReader(lokasi);
                if (teks == null) {
                    return;
                }
                namaDokumen = Path.of(lokasi.trim().replace("\"", "")).getFileName().toString();
            }
            case "3" -> {
                System.out.print("Masukkan nama dokumen (contoh: tugas_andi.txt): ");
                namaDokumen = input.nextLine().trim();
                if (namaDokumen.isEmpty()) {
                    System.out.println("Nama dokumen tidak boleh kosong.");
                    return;
                }
                System.out.print("Masukkan isi teks dokumen: ");
                teks = input.nextLine();
                if (teks.trim().isEmpty()) {
                    System.out.println("Isi dokumen tidak boleh kosong.");
                    return;
                }
            }
            default -> {
                System.out.println("Pilihan tidak valid.");
                return;
            }
        }

        if (teks == null) {
            return; // pesan error sudah ditampilkan
        }

        boolean sudahAda = databaseDokumen.containsKey(namaDokumen);
        databaseDokumen.put(namaDokumen, teks);
        tampilkanHasil(namaDokumen, teks);
        System.out.println((sudahAda ? "Dokumen diperbarui di database: " : "Dokumen disimpan ke database: ")
                + namaDokumen + "  (total dokumen: " + databaseDokumen.size() + ")");
    }

    /** Memanggil DocumentReader; mengembalikan null (dan menampilkan pesan) jika gagal. */
    private static String bacaLewatDocumentReader(String lokasi) {
        try {
            return DocumentReader.bacaDokumen(lokasi);
        } catch (DocumentReader.DokumenException e) {
            System.out.println("Gagal: " + e.getMessage());
        } catch (LinkageError e) {
            // Terjadi jika program dijalankan tanpa Maven sehingga library Tika tidak ikut
            System.out.println("Gagal: library Apache Tika tidak ditemukan. "
                    + "Jalankan program lewat Maven (mvn exec:java).");
        }
        return null;
    }

    /** Mengubah input menjadi nomor 1..maks; -1 jika tidak valid. */
    private static int bacaNomor(String baris, int maks) {
        try {
            int n = Integer.parseInt(baris.trim());
            return (n >= 1 && n <= maks) ? n : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
