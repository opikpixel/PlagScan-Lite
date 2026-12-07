
package com.plagiscan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Scanner;
import java.util.Stack;

/**
 * ============================================================================
 * PLAGISCAN LITE - Program Utama
 * Alat Deteksi Kemiripan Tugas & Analisis Teks Dokumen - Kelompok 6
 * ============================================================================
 *
 * Program utama mengatur menu dan menyimpan data bersama.
 *
 * Menu:
 *   Menu 1 -> PlagiScanMenu1
 *   Menu 2 -> CekKemiripan
 *   Menu 3 -> FilterStopwords
 *   Menu 4 -> KamusBST
 *   Menu 5 -> PeringkatKemiripan
 *   Menu 6 -> RiwayatPemeriksaan
 *
 * ============================================================================
 */
public class PlagiScanLite {

    /** Scanner utama aplikasi. */
    private static final Scanner input = new Scanner(System.in);

    // ===== VARIABEL GLOBAL =====

    static HashMap<String, String> databaseDokumen = new LinkedHashMap<>();

    static HashSet<String> stopwords = FilterStopwords.buatStopwordsBawaan();

    static List<PeringkatKemiripan.HasilKemiripan> daftarSkor =
            new ArrayList<>();

    static RiwayatPemeriksaan riwayatPemeriksaan =
            new RiwayatPemeriksaan();

    static Stack<String> riwayatCek =
            riwayatPemeriksaan.getRiwayatCek();


    public static void main(String[] args) {

        tampilkanPembukaan();

        int pilihan;

        do {
            tampilkanMenu();
            pilihan = bacaAngka();

            switch (pilihan) {

                case 1:
                    PlagiScanMenu1.menuEkstraksi(databaseDokumen, input);
                    break;

                case 2:
                    CekKemiripan.menuCekKemiripan(
                            databaseDokumen,
                            stopwords,
                            riwayatCek,
                            input
                    );
                    break;

                case 3:
                    FilterStopwords.jalankan(
                            databaseDokumen,
                            stopwords,
                            input
                    );
                    break;

                case 4:
                    KamusBST.jalankan(
                            databaseDokumen,
                            stopwords,
                            input
                    );
                    break;

                case 5:
                    PeringkatKemiripan.jalankan(
                            databaseDokumen,
                            daftarSkor,
                            stopwords,
                            input
                    );
                    break;

                case 6:
                    riwayatPemeriksaan.menuRiwayatStack();
                    break;

                case 0:
                    System.out.println(
                            "Terima kasih telah menggunakan PlagiScan Lite!"
                    );
                    break;

                default:
                    System.out.println(
                            "Pilihan tidak valid, coba lagi."
                    );
                    break;
            }

        } while (pilihan != 0);
    }


    /** Menampilkan halaman pembukaan. */
    private static void tampilkanPembukaan() {

        System.out.println("==============================================");
        System.out.println("               PLAGISCAN LITE                 ");
        System.out.println("  Alat Deteksi Kemiripan Tugas & Analisis Teks");
        System.out.println("==============================================");
    }


    /** Menampilkan menu utama aplikasi. */
    private static void tampilkanMenu() {

        System.out.println();
        System.out.println("---------------- MENU UTAMA ------------------");
        System.out.println("1. Ekstraksi & Pembersihan Teks Dokumen");
        System.out.println("2. Cek Kemiripan 2 Dokumen");
        System.out.println("3. Filter Kata Umum (Stopwords) & Kata Unik");
        System.out.println("4. Kamus Frekuensi Kata Terurut");
        System.out.println("5. Peringkat Kemiripan Antar Mahasiswa");
        System.out.println("6. Riwayat Pemeriksaan Dokumen");
        System.out.println("0. Keluar");

        System.out.print("Pilih menu: ");
    }


    /** Membaca input angka dari pengguna. */
    private static int bacaAngka() {

        while (true) {

            if (!input.hasNext()) {
                return 0;
            }

            if (input.hasNextInt()) {
                int n = input.nextInt();
                input.nextLine();
                return n;
            }

            input.nextLine();
            System.out.print("Masukkan angka: ");
        }
    }
}
