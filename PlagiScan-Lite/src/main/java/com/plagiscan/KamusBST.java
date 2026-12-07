package com.plagiscan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * ============================================================================
 * MENU 4 - KAMUS FREKUENSI KATA TERURUT (Binary Search Tree)
 * ============================================================================
 * Sesuai README       : KamusBST.insert(), inOrderRec(), BST & Rekursi
 * Sesuai RPS          : Binary Search Tree (BST) & In-Order Traversal
 *
 * Membutuhkan: PlagiScanMenu1.java (Menu 1) -> ekstrakToken() (Mesin Kata)
 *
 * Dipanggil dari parent (PlagiScanLite.java):
 *   case 4 -> KamusBST.jalankan(databaseDokumen, stopwords, input);
 * ============================================================================
 */
public class KamusBST {

    private static final int BATAS_TAMPIL_AWAL = 100;
    private static final int LEBAR_KOLOM_KATA = 24;

    /** Simpul pada Binary Search Tree yang menyimpan kata dan frekuensinya. */
    public static class NodeBST {
        String kata;
        int frekuensi;
        NodeBST left;
        NodeBST right;

        public NodeBST(String kata) {
            this.kata = kata;
            this.frekuensi = 1;
        }
    }

    /** Pasangan kata dan frekuensi hasil traversal BST secara terurut. */
    public static class EntriKata {
        public final String kata;
        public final int frekuensi;

        public EntriKata(String kata, int frekuensi) {
            this.kata = kata;
            this.frekuensi = frekuensi;
        }
    }

    /** Hasil pencarian kata di BST beserta jumlah langkah perbandingan node. */
    public static class HasilCariBST {
        public final EntriKata entri;
        public final int langkahPerbandingan;

        public HasilCariBST(EntriKata entri, int langkahPerbandingan) {
            this.entri = entri;
            this.langkahPerbandingan = langkahPerbandingan;
        }
    }

    private NodeBST root;
    private int jumlahKataUnik;
    private int totalKata;

    // ========================================================================
    // OPERASI DASAR BST (INSERT, IN-ORDER TRAVERSAL, SEARCH, TINGGI)
    // ========================================================================

    /** Memasukkan satu kata ke dalam BST; menaikkan frekuensi jika sudah ada. */
    public void insert(String kata) {
        if (kata == null || kata.isEmpty()) {
            return;
        }
        totalKata++;
        root = insertRec(root, kata);
    }

    private NodeBST insertRec(NodeBST current, String kata) {
        if (current == null) {
            jumlahKataUnik++;
            return new NodeBST(kata);
        }

        int cmp = kata.compareTo(current.kata);
        if (cmp < 0) {
            current.left = insertRec(current.left, kata);
        } else if (cmp > 0) {
            current.right = insertRec(current.right, kata);
        } else {
            current.frekuensi++;
        }
        return current;
    }

    /** Mengisi list dengan seluruh kata pada BST secara terurut alfabetis (A-Z). */
    public void inOrder(List<EntriKata> hasil) {
        if (hasil == null) {
            return;
        }
        inOrderRec(root, hasil);
    }

    private void inOrderRec(NodeBST node, List<EntriKata> hasil) {
        if (node == null) {
            return;
        }
        inOrderRec(node.left, hasil);
        hasil.add(new EntriKata(node.kata, node.frekuensi));
        inOrderRec(node.right, hasil);
    }

    /** Mengembalikan daftar entri kata terurut A-Z dari hasil in-order traversal. */
    public List<EntriKata> ambilDaftarTerurut() {
        List<EntriKata> hasil = new ArrayList<>();
        inOrder(hasil);
        return hasil;
    }

    /** Mencari kata pada BST secara rekursif beserta jumlah perbandingan node. */
    public HasilCariBST cariKata(String kata) {
        if (kata == null || kata.isEmpty()) {
            return new HasilCariBST(null, 0);
        }
        return cariKataRec(root, kata, 0);
    }

    /** Alias untuk cariKata agar kompatibel dengan penamaan search() standar. */
    public HasilCariBST search(String kata) {
        return cariKata(kata);
    }

    private HasilCariBST cariKataRec(NodeBST current, String kata, int langkah) {
        if (current == null) {
            return new HasilCariBST(null, langkah);
        }

        int langkahSekarang = langkah + 1;
        int cmp = kata.compareTo(current.kata);
        if (cmp == 0) {
            return new HasilCariBST(new EntriKata(current.kata, current.frekuensi), langkahSekarang);
        }
        if (cmp < 0) {
            return cariKataRec(current.left, kata, langkahSekarang);
        }
        return cariKataRec(current.right, kata, langkahSekarang);
    }

    /** Menghitung tinggi maksimum BST secara rekursif. */
    public int hitungTinggi() {
        return hitungTinggiRec(root);
    }

    private int hitungTinggiRec(NodeBST node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(hitungTinggiRec(node.left), hitungTinggiRec(node.right));
    }

    public int getJumlahKataUnik() {
        return jumlahKataUnik;
    }

    public int getTotalKata() {
        return totalKata;
    }

    // ========================================================================
    // PROSEDUR UTAMA MENU 4 (dipanggil dari PlagiScanLite)
    // ========================================================================

    public static void jalankan(
            HashMap<String, String> databaseDokumen,
            Set<String> stopwords,
            Scanner input
    ) {
        System.out.println();
        System.out.println("====== [4] KAMUS FREKUENSI KATA TERURUT (BST) ======");

        if (databaseDokumen == null || databaseDokumen.isEmpty()) {
            System.out.println("Belum ada dokumen tersimpan. Masukkan dokumen terlebih dahulu lewat Menu 1.");
            return;
        }

        List<String> daftarDokumen = new ArrayList<>(databaseDokumen.keySet());
        System.out.println("Pilih sumber dokumen untuk membangun kamus BST:");
        for (int i = 0; i < daftarDokumen.size(); i++) {
            System.out.println((i + 1) + ". " + daftarDokumen.get(i));
        }
        System.out.println("0. Semua dokumen (gabungan seluruh dokumen)");

        int pilihanSumber = bacaPilihanSumber(input, daftarDokumen.size());
        if (pilihanSumber == -1) {
            System.out.println("Pilihan sumber dokumen tidak valid.");
            return;
        }

        KamusBST bst = new KamusBST();
        int jumlahStopwordDilewati = 0;
        String labelSumber;

        if (pilihanSumber == 0) {
            labelSumber = "Semua dokumen (" + daftarDokumen.size() + " dokumen)";
            for (String nama : daftarDokumen) {
                jumlahStopwordDilewati += masukkanTeksKeBST(bst, databaseDokumen.get(nama), stopwords);
            }
        } else {
            String namaTerpilih = daftarDokumen.get(pilihanSumber - 1);
            labelSumber = namaTerpilih;
            jumlahStopwordDilewati = masukkanTeksKeBST(bst, databaseDokumen.get(namaTerpilih), stopwords);
        }

        if (bst.getJumlahKataUnik() == 0) {
            System.out.println("Tidak ada kata yang dapat dimasukkan ke dalam BST (mungkin teks kosong atau semua kata terfilter stopwords).");
            return;
        }

        List<EntriKata> daftarKata = bst.ambilDaftarTerurut();
        EntriKata terpopuler = cariKataTerpopuler(daftarKata);

        tampilkanStatistik(bst, labelSumber, jumlahStopwordDilewati, terpopuler);
        tampilkanTabelKamus(daftarKata, bst.getTotalKata(), input);
        jalankanLoopPencarian(bst, stopwords, input);
    }

    /** Alias prosedur menu untuk pemanggilan alternatif. */
    public static void menuKamusBST(
            HashMap<String, String> databaseDokumen,
            Set<String> stopwords,
            Scanner input
    ) {
        jalankan(databaseDokumen, stopwords, input);
    }

    // ========================================================================
    // HELPER INPUT, PENGOLAHAN, DAN TAMPILAN CLI
    // ========================================================================

    private static int masukkanTeksKeBST(KamusBST bst, String teks, Set<String> stopwords) {
        if (teks == null || teks.isEmpty()) {
            return 0;
        }
        int dilewati = 0;
        List<String> tokens = PlagiScanMenu1.ekstrakToken(teks);
        for (String kata : tokens) {
            if (kata == null || kata.isEmpty()) {
                continue;
            }
            if (stopwords != null && stopwords.contains(kata)) {
                dilewati++;
                continue;
            }
            bst.insert(kata);
        }
        return dilewati;
    }

    private static EntriKata cariKataTerpopuler(List<EntriKata> daftarKata) {
        EntriKata terpopuler = daftarKata.get(0);
        for (EntriKata entri : daftarKata) {
            if (entri.frekuensi > terpopuler.frekuensi) {
                terpopuler = entri;
            }
        }
        return terpopuler;
    }

    private static void tampilkanStatistik(
            KamusBST bst,
            String labelSumber,
            int jumlahStopwordDilewati,
            EntriKata terpopuler
    ) {
        double proporsiPopuler = (terpopuler.frekuensi * 100.0) / Math.max(1, bst.getTotalKata());
        System.out.println();
        System.out.println("--------------------------------------------------------------");
        System.out.println("Sumber Dokumen       : " + labelSumber);
        System.out.print("Total Token Diproses : " + bst.getTotalKata());
        if (jumlahStopwordDilewati > 0) {
            System.out.print(" (" + jumlahStopwordDilewati + " token stopwords dilewati)");
        }
        System.out.println();
        System.out.println("Jumlah Kata Unik     : " + bst.getJumlahKataUnik() + " node BST");
        System.out.println("Tinggi Pohon BST     : " + bst.hitungTinggi());
        System.out.printf("Kata Paling Sering   : \"%s\" (%dx | %.2f%%)%n",
                terpopuler.kata, terpopuler.frekuensi, proporsiPopuler);
        System.out.println("--------------------------------------------------------------");
    }

    private static void tampilkanTabelKamus(List<EntriKata> daftarKata, int totalKata, Scanner input) {
        int batasAwal = Math.min(daftarKata.size(), BATAS_TAMPIL_AWAL);
        cetakRentangTabel(daftarKata, 0, batasAwal, totalKata);

        if (daftarKata.size() > BATAS_TAMPIL_AWAL) {
            System.out.printf("Menampilkan %d dari %d kata unik.%n", batasAwal, daftarKata.size());
            System.out.print("Tampilkan seluruh " + daftarKata.size() + " kata unik? (y/n): ");
            if (input.hasNextLine()) {
                String jawab = input.nextLine().trim();
                if (jawab.equalsIgnoreCase("y") || jawab.equalsIgnoreCase("ya")) {
                    cetakRentangTabel(daftarKata, batasAwal, daftarKata.size(), totalKata);
                }
            }
        }
    }

    private static void cetakRentangTabel(
            List<EntriKata> daftarKata,
            int mulai,
            int sampai,
            int totalKata
    ) {
        String garis = "+------+--------------------------+------------+--------------+";
        System.out.println(garis);
        System.out.println("| No   | Kata (Terurut A-Z)       | Frekuensi  | Proporsi (%) |");
        System.out.println(garis);
        int pembagi = Math.max(1, totalKata);
        for (int i = mulai; i < sampai; i++) {
            EntriKata e = daftarKata.get(i);
            double proporsi = (e.frekuensi * 100.0) / pembagi;
            System.out.printf("| %-4d | %-24s | %10d | %10.2f %% |%n",
                    i + 1, potong(e.kata, LEBAR_KOLOM_KATA), e.frekuensi, proporsi);
        }
        System.out.println(garis);
    }

    private static void jalankanLoopPencarian(KamusBST bst, Set<String> stopwords, Scanner input) {
        int pembagi = Math.max(1, bst.getTotalKata());
        while (true) {
            System.out.print("\nCari frekuensi kata di BST (ketik kata, atau tekan Enter untuk kembali): ");
            if (!input.hasNextLine()) {
                break;
            }
            String baris = input.nextLine().trim();
            if (baris.isEmpty()) {
                break;
            }

            List<String> tokenCari = PlagiScanMenu1.ekstrakToken(baris);
            if (tokenCari.isEmpty()) {
                System.out.println("Input tidak mengandung kata yang valid.");
                continue;
            }

            String kataCari = tokenCari.get(0);
            HasilCariBST hasil = bst.cariKata(kataCari);
            if (hasil.entri != null) {
                double proporsi = (hasil.entri.frekuensi * 100.0) / pembagi;
                System.out.printf("Ditemukan: \"%s\" -> Frekuensi: %d kali (%.2f%%) | Ditelusuri dalam %d perbandingan node BST.%n",
                        hasil.entri.kata, hasil.entri.frekuensi, proporsi, hasil.langkahPerbandingan);
            } else {
                String infoStopword = (stopwords != null && stopwords.contains(kataCari))
                        ? " (kata termasuk daftar stopwords)"
                        : "";
                System.out.printf("Kata \"%s\" tidak ditemukan di dalam BST%s (setelah %d perbandingan node BST).%n",
                        kataCari, infoStopword, hasil.langkahPerbandingan);
            }
        }
    }

    private static int bacaPilihanSumber(Scanner input, int jumlahDokumen) {
        System.out.print("Pilih sumber dokumen (0-" + jumlahDokumen + "): ");
        if (!input.hasNextLine()) {
            return -1;
        }
        String baris = input.nextLine().trim();
        try {
            int pilihan = Integer.parseInt(baris);
            if (pilihan >= 0 && pilihan <= jumlahDokumen) {
                return pilihan;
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
