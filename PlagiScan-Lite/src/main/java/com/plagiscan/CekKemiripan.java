package com.plagiscan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * MENU 2 - CEK KEMIRIPAN 2 DOKUMEN (Jaccard Similarity)
 * Membutuhkan: PlagiScanMenu1.java (Menu 1) -> ekstrakToken() (Mesin Kata)
 *
 * Dipanggil dari parent (PlagiScanLite.java):
 *   case 2 -> CekKemiripan.menuCekKemiripan(databaseDokumen, stopwords, riwayatCek, input);
 */
public class CekKemiripan {

    // Menghitung Jaccard Similarity (%) berbasis Hash Table
    public static double hitungKemiripan(String teks1, String teks2, Set<String> stopwords) {
        if (teks1 == null || teks2 == null) {
            return 0.0;
        }

        List<String> token1 = PlagiScanMenu1.ekstrakToken(teks1);
        List<String> token2 = PlagiScanMenu1.ekstrakToken(teks2);

        HashMap<String, String> table1 = new HashMap<>();
        HashMap<String, String> table2 = new HashMap<>();
        List<String> unik1 = new ArrayList<>();
        List<String> unik2 = new ArrayList<>();

        for (String kata : token1) {
            if (kata == null || kata.isEmpty()) {
                continue;
            }
            if (stopwords != null && stopwords.contains(kata)) {
                continue;
            }
            if (!table1.containsKey(kata)) {
                table1.put(kata, "1");
                unik1.add(kata);
            }
        }

        for (String kata : token2) {
            if (kata == null || kata.isEmpty()) {
                continue;
            }
            if (stopwords != null && stopwords.contains(kata)) {
                continue;
            }
            if (!table2.containsKey(kata)) {
                table2.put(kata, "1");
                unik2.add(kata);
            }
        }

        if (unik1.isEmpty() && unik2.isEmpty()) {
            return 0.0;
        }

        int irisan = 0;
        Set<String> gabungan = new HashSet<>(unik1);

        for (String kata : unik2) {
            if (table1.containsKey(kata)) {
                irisan++;
            }
            gabungan.add(kata);
        }

        if (gabungan.isEmpty()) {
            return 0.0;
        }

        return ((double) irisan / gabungan.size()) * 100.0;
    }

    // Overload utama: cocok jika PlagiScanLite menyimpan daftar nama dokumen
    public static void menuCekKemiripan(
            HashMap<String, String> databaseDokumen,
            List<String> daftarNamaDokumen,
            Set<String> stopwords,
            List<String> riwayatCek,
            Scanner input
    ) {
        System.out.println();
        System.out.println("====== [2] CEK KEMIRIPAN DOKUMEN (TERMINAL) ======");

        if (databaseDokumen == null || daftarNamaDokumen == null || daftarNamaDokumen.size() < 2) {
            System.out.println("Minimal harus ada 2 dokumen yang tersimpan terlebih dahulu.");
            return;
        }

        List<String> dokumenValid = new ArrayList<>();
        for (String nama : daftarNamaDokumen) {
            if (nama != null && databaseDokumen.containsKey(nama) && !dokumenValid.contains(nama)) {
                dokumenValid.add(nama);
            }
        }

        jalankanPilihanDanHitung(databaseDokumen, dokumenValid, stopwords, riwayatCek, input);
    }

    // Overload alternatif: daftar nama dokumen diambil langsung dari keySet()
    public static void menuCekKemiripan(
            HashMap<String, String> databaseDokumen,
            Set<String> stopwords,
            List<String> riwayatCek,
            Scanner input
    ) {
        System.out.println();
        System.out.println("====== [2] CEK KEMIRIPAN DOKUMEN (TERMINAL) ======");

        if (databaseDokumen == null) {
            System.out.println("databaseDokumen belum diinisialisasi.");
            return;
        }

        List<String> dokumenValid = new ArrayList<>();
        for (String nama : databaseDokumen.keySet()) {
            if (nama != null && !dokumenValid.contains(nama)) {
                dokumenValid.add(nama);
            }
        }

        jalankanPilihanDanHitung(databaseDokumen, dokumenValid, stopwords, riwayatCek, input);
    }

    private static void jalankanPilihanDanHitung(
            HashMap<String, String> databaseDokumen,
            List<String> dokumenValid,
            Set<String> stopwords,
            List<String> riwayatCek,
            Scanner input
    ) {
        if (dokumenValid.size() < 2) {
            System.out.println("Minimal butuh 2 dokumen valid tersimpan untuk mengecek kemiripan.");
            return;
        }

        System.out.println("Daftar dokumen tersimpan:");
        for (int i = 0; i < dokumenValid.size(); i++) {
            System.out.println((i + 1) + ". " + dokumenValid.get(i));
        }

        int idx1 = bacaPilihanDokumen(input, dokumenValid.size(), "Pilih nomor dokumen pertama: ");
        if (idx1 == -1) {
            System.out.println("Input nomor dokumen pertama tidak valid.");
            return;
        }

        int idx2 = bacaPilihanDokumen(input, dokumenValid.size(), "Pilih nomor dokumen kedua: ");
        if (idx2 == -1) {
            System.out.println("Input nomor dokumen kedua tidak valid.");
            return;
        }

        if (idx1 == idx2) {
            System.out.println("Dokumen pertama dan kedua tidak boleh sama.");
            return;
        }

        String nama1 = dokumenValid.get(idx1);
        String nama2 = dokumenValid.get(idx2);
        String isi1 = databaseDokumen.get(nama1);
        String isi2 = databaseDokumen.get(nama2);

        if (isi1 == null || isi2 == null) {
            System.out.println("Isi salah satu dokumen kosong atau tidak ditemukan.");
            return;
        }

        double skor = hitungKemiripan(isi1, isi2, stopwords);
        String kategori = klasifikasiKemiripan(skor);

        System.out.println();
        System.out.println("==================================================");
        System.out.println("Dokumen 1  : " + nama1);
        System.out.println("Dokumen 2  : " + nama2);
        System.out.printf("Kemiripan  : %.2f%%%n", skor);
        System.out.println("Status     : " + kategori);
        System.out.println("==================================================");

        if (riwayatCek != null) {
            riwayatCek.add(String.format("%s vs %s -> %.2f%% (%s)", nama1, nama2, skor, kategori));
        }
    }

    private static String klasifikasiKemiripan(double skor) {
        if (skor >= 70.0) {
            return "Kemiripan Tinggi";
        } else if (skor >= 40.0) {
            return "Kemiripan Sedang";
        }
        return "Kemiripan Rendah";
    }

    private static int bacaPilihanDokumen(Scanner input, int jumlahDokumen, String prompt) {
        System.out.print(prompt);
        String baris = input.nextLine().trim();
        try {
            int nomor = Integer.parseInt(baris);
            if (nomor >= 1 && nomor <= jumlahDokumen) {
                return nomor - 1;
            }
        } catch (NumberFormatException ignored) {
        }
        return -1;
    }
}
