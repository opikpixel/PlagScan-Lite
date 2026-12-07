# PlagiScan Lite — Sistem Deteksi Kemiripan & Analisis Teks Dokumen

**Proyek UAS Mata Kuliah Algoritma dan Struktur Data (Kelompok 6\)**  
Program Studi Teknik Informatika — UIN Sunan Gunung Djati Bandung

Contributor :
1. Fathan Syahqilla Hariel
2. Ibham Wiradinata
3. Kusnul Kotimah
4. Lutfi Alhamsyah
5. M. Adnan Syarif Ashidik
6. Marcell Putra Pratama

---

## Deskripsi Proyek

**PlagiScan Lite** adalah aplikasi berbasis CLI (*Command Line Interface*) menggunakan bahasa **Java** untuk menganalisis teks dokumen tugas mahasiswa, memfilter kata umum, menyusun kamus frekuensi kata, menghitung tingkat kemiripan antar dokumen, serta melacak riwayat pemeriksaan.

Seluruh fitur dibangun dengan mengimplementasikan struktur data dan algoritma inti mata kuliah **Algoritma dan Struktur Data**:

1. **Mesin Abstrak (Mesin Karakter & Mesin Kata)** — Ekstraksi dan tokenisasi teks tanpa tanda baca.  
2. **Hash Table (`HashMap`)** — Penyimpanan dan pencarian cepat isi dokumen berdasarkan nama file.  
3. **Himpunan (`Set` / `HashSet`)** — Filtering *stopwords* serta perhitungan irisan (*intersection*) dan gabungan (*union*) untuk *Jaccard Similarity*.  
4. **Binary Search Tree (`BST`) & Rekursi** — Penyusunan kamus frekuensi kemunculan kata secara terurut alfabetis (*In-Order Traversal*).  
5. **Sorting (`Quick Sort`)** — Pengurutan peringkat kemiripan seluruh pasangan dokumen dari tertinggi ke terendah.  
6. **Stack (`LIFO`)** — Pencatatan riwayat pemeriksaan dokumen terbaru selama sesi berjalan.  


---

## Struktur Repositori

```
Group-6-Program-UAS-Alstruk-/
├── PlagiScanLite.java   # Program utama, menu CLI, Mesin Kata, BST, Set, Quick Sort, & Stack
├── BFS.java             # Modul algoritma Breadth-First Search (Graf)
└── README.md            # Dokumentasi proyek, pembagian tugas, dan spesifikasi algoritma
```

---

## Pembagian Modul & Spesifikasi Input/Output

Agar kode tetap selaras saat di-*merge*, gunakan kontrak nama *class*, *method*, dan tipe data berikut:

| Modul / Fitur | Class / Method Target | Struktur Data Utama | Penanggung Jawab |
| :---- | :---- | :---- | :---- |
| **Menu 1:** Input & Tokenisasi Teks | `MesinKata.start()`, `ekstrakSemuaKata()`, `menuInputDokumen()` | Mesin Abstrak & `HashMap<String, String>` | *FATHAN SYAHQILA HARIEL* |
| **Menu 2:** Cek Kemiripan 2 Dokumen | `hitungKemiripan(String t1, String t2)` | `HashSet<String>` (Intersection & Union) | *MARCELL PUTRA PRATAMA* |
| **Menu 3:** Filter Stopwords & Kata Unik | `menuKataUnik()` | `HashSet<String>` (`removeAll`) | *(Isi Nama)* |
| **Menu 4:** Kamus Frekuensi Kata | `KamusBST.insert()`, `inOrderRec()` | Binary Search Tree (BST) & Rekursi | *(Isi Nama)* |
| **Menu 5:** Peringkat Kemiripan | `quickSort()`, `partition()` | `List<HasilKemiripan>` & Quick Sort | *(Isi Nama)* |
| **Menu 6:** Riwayat Pemeriksaan | `menuRiwayatStack()` | `Stack<String>` (LIFO) | *M. ADNAN SYARIF ASHIDIK* |

---

## Cara Menjalankan Program

Pastikan **JDK (Java Development Kit)** sudah terpasang di perangkat:

```sh
# 1. Clone repositori
git clone https://github.com/opikpixel/group-6-program-uas-alstruk-.git
cd group-6-program-uas-alstruk-

# 2. Compile seluruh file Java
javac PlagiScanLite.java BFS.java

# 3. Jalankan program utama
java PlagiScanLite
```

---

## Aturan Kolaborasi Git (Kelompok 6\)

1. **Jangan langsung push ke `main`** jika belum dites kompilasinya (`javac`). Buat branch per fitur (contoh: `git checkout -b fitur-bst`).  
2. **Jangan ubah nama variabel global** di `PlagiScanLite.java` (`databaseDokumen`, `riwayatCek`, `daftarSkor`, `stopwords`).  
3. Selalu lakukan `git pull origin main` sebelum mulai mengerjakan bagian masing-masing.
