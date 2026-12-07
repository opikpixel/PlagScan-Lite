package com.plagiscan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * ============================================================================
 * MENU 5 - PERINGKAT KEMIRIPAN ANTAR MAHASISWA
 * ============================================================================
 * Sesuai README       : quickSort(), partition(), List<HasilKemiripan> & Quick Sort
 * Sesuai RPS          : Quick Sort & Binary Search
 * Sesuai Alg. Deskr.  : Nomor 4 - Algoritma Pengurutan Peringkat Kemiripan
 *                       (Quick Sort Descending)
 *
 * Membutuhkan: CekKemiripan.java (Menu 2) -> hitungKemiripan() (Jaccard)
 *
 * Dipanggil dari parent (PlagiScanLite.java):
 *   case 5 -> PeringkatKemiripan.jalankan(databaseDokumen, daftarSkor, stopwords, input);
 * ============================================================================
 */
public class PeringkatKemiripan {

    /** Satu elemen daftarSkor: hasil perbandingan sepasang dokumen. */
    public static class HasilKemiripan {
        String dokumenA;
        String dokumenB;
        double persen;

        HasilKemiripan(String dokumenA, String dokumenB, double persen) {
            this.dokumenA = dokumenA;
            this.dokumenB = dokumenB;
            this.persen = persen;
        }
    }

    // ========================================================================
    // PROSEDUR UTAMA MENU 5 (dipanggil parent)
    // ========================================================================
    public static void jalankan(HashMap<String, String> databaseDokumen,
                                List<HasilKemiripan> daftarSkor,
                                Set<String> stopwords,
                                Scanner input) {
        System.out.println();
        System.out.println("====== [5] PERINGKAT KEMIRIPAN ANTAR MAHASISWA ======");

        if (databaseDokumen.size() < 2) {
            System.out.println("Minimal harus ada 2 dokumen. Masukkan dokumen dulu lewat Menu 1.");
            return;
        }

        // Langkah 1: pasangkan setiap kombinasi dua dokumen unik (i, j)
        //            dan hitung skor kemiripannya ke dalam daftarSkor
        daftarSkor.clear();
        List<String> namaDokumen = new ArrayList<>(databaseDokumen.keySet());
        for (int i = 0; i < namaDokumen.size(); i++) {
            for (int j = i + 1; j < namaDokumen.size(); j++) {
                String dokA = namaDokumen.get(i);
                String dokB = namaDokumen.get(j);
                // Skor Jaccard dihitung oleh Menu 2 (CekKemiripan.hitungKemiripan)
                double skor = CekKemiripan.hitungKemiripan(
                        databaseDokumen.get(dokA), databaseDokumen.get(dokB), stopwords);
                daftarSkor.add(new HasilKemiripan(dokA, dokB, skor));
            }
        }

        // Langkah 2: urutkan daftarSkor dengan Quick Sort (descending)
        quickSort(daftarSkor, 0, daftarSkor.size() - 1);

        // Langkah 3: tampilkan daftarSkor dari indeks 0 hingga akhir
        System.out.println("Peringkat kemiripan seluruh pasangan dokumen:");
        tampilkanDaftar(daftarSkor, daftarSkor.size());

        // Tambahan (RPS): Binary Search untuk menyaring pasangan >= batas
        System.out.print("\nTampilkan pasangan dengan kemiripan minimal berapa persen? (0-100): ");
        double batas = bacaPersen(input);
        int jumlah = binarySearch(daftarSkor, batas);

        System.out.printf("%nDitemukan %d pasangan dengan kemiripan >= %.2f%%%n", jumlah, batas);
        if (jumlah > 0) {
            tampilkanDaftar(daftarSkor, jumlah);
        }
    }

    // ========================================================================
    // QUICK SORT DESCENDING (Algoritma Deskriptif nomor 4, langkah 2)
    // ========================================================================
    public static void quickSort(List<HasilKemiripan> daftarSkor, int low, int high) {
        if (low < high) {
            int pivot = partition(daftarSkor, low, high);
            quickSort(daftarSkor, low, pivot - 1);    // sub-daftar kiri
            quickSort(daftarSkor, pivot + 1, high);   // sub-daftar kanan
        }
    }

    public static int partition(List<HasilKemiripan> daftarSkor, int low, int high) {
        // Tetapkan elemen paling kanan (high) sebagai nilai pivot
        double pivot = daftarSkor.get(high).persen;
        int i = low - 1;

        // Geser seluruh elemen yang persentasenya >= pivot ke sisi kiri penunjuk i
        for (int j = low; j < high; j++) {
            if (daftarSkor.get(j).persen >= pivot) {
                i++;
                tukar(daftarSkor, i, j);
            }
        }

        // Tukar posisi elemen pivot ke posisi i + 1, kembalikan sebagai titik bagi
        tukar(daftarSkor, i + 1, high);
        return i + 1;
    }

    private static void tukar(List<HasilKemiripan> daftarSkor, int a, int b) {
        HasilKemiripan temp = daftarSkor.get(a);
        daftarSkor.set(a, daftarSkor.get(b));
        daftarSkor.set(b, temp);
    }

    // ========================================================================
    // BINARY SEARCH (RPS Menu 5)
    // daftarSkor sudah terurut descending, cari posisi pertama yang < batas.
    // Posisi itu = jumlah pasangan yang kemiripannya >= batas.
    // ========================================================================
    public static int binarySearch(List<HasilKemiripan> daftarSkor, double batas) {
        int low = 0;
        int high = daftarSkor.size();

        while (low < high) {
            int mid = (low + high) / 2;
            if (daftarSkor.get(mid).persen >= batas) {
                low = mid + 1;   // masih memenuhi, cari ke kanan
            } else {
                high = mid;      // di bawah batas, cari ke kiri
            }
        }
        return low;
    }

    // ========================================================================
    // TAMPILAN & INPUT
    // ========================================================================
    private static void tampilkanDaftar(List<HasilKemiripan> daftarSkor, int jumlah) {
        String garis = "+------+----------------------+----------------------+------------+------------------+";
        System.out.println(garis);
        System.out.println("| Rank | Dokumen A            | Dokumen B            | Kemiripan  | Status           |");
        System.out.println(garis);
        for (int i = 0; i < jumlah; i++) {
            HasilKemiripan h = daftarSkor.get(i);
            System.out.printf("| %-4d | %-20s | %-20s | %8.2f %% | %-16s |%n",
                    i + 1, potong(h.dokumenA), potong(h.dokumenB), h.persen, status(h.persen));
        }
        System.out.println(garis);
    }

    private static String status(double persen) {
        // Disamakan dengan klasifikasi Menu 2 (CekKemiripan)
        if (persen >= 70) return "Kemiripan Tinggi";
        if (persen >= 40) return "Kemiripan Sedang";
        return "Kemiripan Rendah";
    }

    private static String potong(String s) {
        return s.length() > 20 ? s.substring(0, 17) + "..." : s;
    }

    private static double bacaPersen(Scanner input) {
        while (true) {
            String baris = input.nextLine().trim().replace(",", ".");
            try {
                double n = Double.parseDouble(baris);
                if (n >= 0 && n <= 100) return n;
            } catch (NumberFormatException e) {
                // input bukan angka, minta ulang
            }
            System.out.print("Masukkan angka 0-100: ");
        }
    }
}
