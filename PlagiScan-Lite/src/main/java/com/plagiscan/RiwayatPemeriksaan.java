package com.plagiscan;

import java.util.Stack;

/**
 * ============================================================
 * MENU 6 - RIWAYAT PEMERIKSAAN DOKUMEN
 * ============================================================
 * Struktur Data : Stack
 * Prinsip       : LIFO (Last In, First Out)
 * Fungsi        : Menyimpan dan menampilkan riwayat pemeriksaan
 * ============================================================
 */

public class RiwayatPemeriksaan {

    // Stack untuk menyimpan riwayat pemeriksaan dokumen
    private Stack<String> riwayatCek;

    // Constructor
    public RiwayatPemeriksaan() {
        riwayatCek = new Stack<>();
    }

    // ========================================================
    // METHOD 1: MENAMBAHKAN RIWAYAT (PUSH)
    // ========================================================
    public void tambahRiwayat(String hasil) {

        riwayatCek.push(hasil);

        System.out.println("Riwayat pemeriksaan berhasil disimpan.");
    }

    // ========================================================
    // METHOD 2: MENAMPILKAN RIWAYAT PEMERIKSAAN
    // ========================================================
    public void menuRiwayatStack() {

        System.out.println("\n==============================================");
        System.out.println("        RIWAYAT PEMERIKSAAN DOKUMEN");
        System.out.println("==============================================");

        // Memeriksa apakah Stack kosong
        if (riwayatCek.isEmpty()) {

            System.out.println("Belum ada riwayat pemeriksaan dokumen.");
            System.out.println("Silakan lakukan pemeriksaan terlebih dahulu.");

        } else {

            System.out.println("Daftar Riwayat Pemeriksaan:");
            System.out.println("----------------------------------------------");

            int nomor = 1;

            // Menampilkan riwayat dari terbaru ke terlama
            for (int i = riwayatCek.size() - 1; i >= 0; i--) {

                System.out.println("Riwayat ke-" + nomor);
                System.out.println(riwayatCek.get(i));

                System.out.println("----------------------------------------------");

                nomor++;
            }

            System.out.println("Total pemeriksaan: " + riwayatCek.size());
        }
    }

    // ========================================================
    // METHOD TAMBAHAN: AKSES STACK (untuk integrasi)
    // Program utama memberikan Stack ini ke Menu 2, sehingga
    // setiap hasil cek kemiripan langsung masuk ke riwayat.
    // ========================================================
    public Stack<String> getRiwayatCek() {
        return riwayatCek;
    }

    // ========================================================
    // METHOD 3: MENGHITUNG JUMLAH RIWAYAT
    // ========================================================
    public int jumlahRiwayat() {

        return riwayatCek.size();
    }
}
