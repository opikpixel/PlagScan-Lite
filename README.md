# PlagiScan Lite — Sistem Deteksi Kemiripan & Analisis Teks Dokumen

**Proyek UAS Mata Kuliah Algoritma dan Struktur Data (Kelompok 6)**  
Program Studi Teknik Informatika — UIN Sunan Gunung Djati Bandung

**PlagiScan Lite** adalah aplikasi berbasis **CLI (*Command Line Interface*)** yang dibangun dengan **Java** dan **Apache Maven** untuk membaca dokumen multi-format (`.txt`, `.pdf`, `.doc`, `.docx`), mengekstrak serta membersihkan token teks, menyaring kata umum (*stopwords*), menyusun kamus frekuensi kata terurut alfabetis, menghitung tingkat kemiripan antar dokumen, memeringkat pasangan dokumen, dan mencatat riwayat pemeriksaan sesi—sepenuhnya menggunakan struktur data dan algoritma fundamental **tanpa AI atau model bahasa eksternal**.

Contributor :
1. Fathan Syahqila Hariel
2. Ibham Wiradinata
3. Kusnul Kotimah
4. Lutfi Alhamsyah
5. M. Adnan Syarif Ashidik
6. Marcell Putra Pratama

---

## 1. Struktur Repository

Seluruh kode sumber aplikasi CLI utama berada di dalam proyek Maven `PlagiScan-Lite/` dengan *package* `com.plagiscan`:

```text
PlagScan-Lite/
├── .mvn/wrapper/
│   └── maven-wrapper.properties              # Konfigurasi versi Apache Maven 3.9.11 untuk wrapper
├── dokumen_uji/
│   ├── contoh.doc                            # Dokumen uji MS Word lama (42 token, topik Quick Sort)
│   ├── contoh.docx                           # Dokumen uji MS Word OOXML (44 token, parafrase Struktur Data)
│   ├── contoh.pdf                            # Dokumen uji PDF (41 token, parafrase Quick Sort)
│   └── contoh.txt                            # Dokumen uji teks polos (45 token, topik Struktur Data)
├── src/
│   ├── main/java/com/plagiscan/
│   │   ├── PlagiScanLite.java                # Program utama CLI, menu navigasi, & state global bersama
│   │   ├── DocumentReader.java               # Utilitas pembaca dokumen multi-format via Apache Tika
│   │   ├── PlagiScanMenu1.java               # Menu 1: Ekstraksi teks & tokenisasi (Mesin Karakter/Kata)
│   │   ├── CekKemiripan.java                 # Menu 2: Perbandingan kemiripan 2 dokumen (Jaccard Similarity)
│   │   ├── FilterStopwords.java              # Menu 3: Filter kata umum (Stopwords) & kata unik (HashSet)
│   │   ├── KamusBST.java                     # Menu 4: Kamus frekuensi kata terurut A-Z (BST & Rekursi)
│   │   ├── PeringkatKemiripan.java           # Menu 5: Peringkat kemiripan seluruh dokumen (Quick Sort & Binary Search)
│   │   └── RiwayatPemeriksaan.java           # Menu 6: Riwayat pemeriksaan dokumen selama sesi (Stack LIFO)
│   └── test/java/                            # Direktori pengujian unit (JUnit)
├── mvnw                                      # Skrip Maven Wrapper untuk Linux / macOS
├── mvnw.cmd                                  # Skrip Maven Wrapper untuk Windows
├── pom.xml                                   # Konfigurasi build Maven & dependencies (Apache Tika 3.3.3)
└── README.md                                 # Dokumentasi proyek pada sub-direktori Maven
```

---

## 2. Pemetaan Fitur, Daftar Menu, & Penjelasan Menu

### Tabel Pemetaan Menu ke Kelas & Struktur Data

| Menu | Nama Fitur | File / Kelas Java | Struktur Data & Algoritma Utama |
| :---: | :--- | :--- | :--- |
| **1** | Ekstraksi & Pembersihan Teks Dokumen | `PlagiScanMenu1.java`, `DocumentReader.java` | Mesin Abstrak (`MesinKarakter` & Mesin Kata), `HashMap<String, String>`, Apache Tika |
| **2** | Cek Kemiripan 2 Dokumen | `CekKemiripan.java` | `HashMap<String, String>`, `HashSet<String>` (Intersection & Union / *Jaccard Similarity*) |
| **3** | Filter Kata Umum (*Stopwords*) & Kata Unik | `FilterStopwords.java` | `HashSet<String>` (`retainAll` untuk irisan & `removeAll` untuk selisih himpunan) |
| **4** | Kamus Frekuensi Kata Terurut | `KamusBST.java` | Binary Search Tree (`NodeBST`), Rekursi (`insertRec`, `inOrderRec`, `cariKataRec`, `hitungTinggiRec`) |
| **5** | Peringkat Kemiripan Antar Mahasiswa | `PeringkatKemiripan.java` | `List<HasilKemiripan>`, Quick Sort (*Descending*) & Binary Search |
| **6** | Riwayat Pemeriksaan Dokumen | `RiwayatPemeriksaan.java` | `Stack<String>` (*LIFO — Last In, First Out*) |

### Penjelasan Cara Kerja Setiap Menu

1. **Menu 1 — Ekstraksi & Pembersihan Teks Dokumen (`PlagiScanMenu1` & `DocumentReader`)**
   * Menerima tiga sumber masukan: daftar file di `dokumen_uji/`, path file lokal (`.txt`, `.pdf`, `.doc`, `.docx`), atau ketik teks langsung di terminal.
   * File dokumen diparsing menjadi teks mentah oleh `DocumentReader` (menggunakan Apache Tika), lalu dinormalisasi ke huruf kecil dan dipecah kata demi kata oleh `MesinKarakter` (`start()`, `getCC()`, `eop()`, `inc()`, `adv()`) tanpa tanda baca.
   * Teks hasil pembacaan disimpan ke variabel global `databaseDokumen` (`LinkedHashMap<String, String>`) agar bisa diolah oleh Menu 2–5.

2. **Menu 2 — Cek Kemiripan 2 Dokumen (`CekKemiripan`)**
   * Pengguna memilih 2 dokumen berbeda yang tersimpan di `databaseDokumen`.
   * Teks masing-masing dokumen ditokenisasi lewat `PlagiScanMenu1.ekstrakToken()`, disaring terhadap `stopwords`, lalu kata uniknya dipetakan ke `HashMap` dan `HashSet` untuk menghitung $|A \cap B|$ dan $|A \cup B|$ dengan rumus *Jaccard Similarity*:
     $$\text{Kemiripan (\%)} = \frac{|A \cap B|}{|A \cup B|} \times 100\%$$
   * Hasil diklasifikasikan menjadi **Kemiripan Tinggi** ($\ge 70\%$), **Kemiripan Sedang** ($40\%\text{–}69.99\%$), atau **Kemiripan Rendah** ($< 40\%$), lalu otomatis dicatat ke `riwayatCek` (Menu 6).

3. **Menu 3 — Filter Kata Umum (*Stopwords*) & Kata Unik (`FilterStopwords`)**
   * Menginisialisasi himpunan `stopwords` dengan `133` kata umum akademik Bahasa Indonesia dan Bahasa Inggris (`STOPWORDS_BAWAAN`).
   * Menggunakan operasi himpunan `HashSet`: membentuk himpunan kata unik dokumen $U$, mendeteksi stopwords di dokumen via `retainAll(stopwords)` ($U \cap S$), dan membuang stopwords via `removeAll(stopwords)` ($U \setminus S$) untuk menghasilkan himpunan kata unik penting.
   * Menyediakan sub-menu interaktif untuk memfilter dokumen, melihat daftar stopwords aktif, menambah/menghapus kata stopwords, serta mereset atau mengosongkan daftar stopwords.

4. **Menu 4 — Kamus Frekuensi Kata Terurut (`KamusBST`)**
   * Membangun pohon pencarian biner (**Binary Search Tree**) dari token satu dokumen atau gabungan seluruh dokumen di `databaseDokumen` (sambil melewati token yang ada di `stopwords`).
   * Setiap kata disisipkan secara rekursif (`insertRec`): kata baru membuat `NodeBST` baru, sedangkan kata yang sudah ada menaikkan nilai `frekuensi`.
   * Traversal *In-Order* rekursif (`inOrderRec`: *left → root → right*) menghasilkan kamus kata yang otomatis terurut alfabetis (A–Z) beserta frekuensi, proporsi (%), statistik node unik, dan tinggi pohon (`hitungTinggi()`). Dilengkapi pula fitur pencarian frekuensi kata secara rekursif (`cariKata()`) beserta jumlah perbandingan node BST.

5. **Menu 5 — Peringkat Kemiripan Antar Mahasiswa (`PeringkatKemiripan`)**
   * Membentuk seluruh kombinasi pasangan unik dokumen $\binom{n}{2}$ dari `databaseDokumen`, lalu menghitung skor *Jaccard Similarity* tiap pasangan menggunakan `CekKemiripan.hitungKemiripan()`.
   * Daftar skor diurutkan secara menurun (*descending*) menggunakan **Quick Sort** (`quickSort()` dan `partition()`).
   * Pengguna dapat memasukkan ambang batas kemiripan ($0\text{–}100\%$), lalu **Binary Search** (`binarySearch()`) menentukan jumlah pasangan teratas yang memenuhi batas minimal tersebut.

6. **Menu 6 — Riwayat Pemeriksaan Dokumen (`RiwayatPemeriksaan`)**
   * Mengelola `Stack<String>` (`riwayatCek`) yang terhubung langsung dengan Menu 2.
   * Setiap pemeriksaan 2 dokumen di Menu 2 mendorong (*push*) catatan hasil perbandingan ke puncak stack.
   * Saat Menu 6 dibuka, riwayat ditampilkan dari indeks teratas ke terbawah sesuai prinsip **LIFO** (*Last In, First Out*) sehingga pemeriksaan terbaru tampil paling atas.

---

## 3. Pembagian Tugas Anggota

Agar kode tetap selaras saat di-*merge*, gunakan kontrak nama *class*, *method*, dan tipe data berikut:

| Modul / Fitur | Class / Method Target | Struktur Data Utama | Penanggung Jawab |
| :---- | :---- | :---- | :---- |
| **Menu 1:** Input & Tokenisasi Teks | `PlagiScanMenu1.ekstrakToken()`, `menuEkstraksi()`, `DocumentReader.bacaDokumen()` | Mesin Abstrak (`MesinKarakter`) & `HashMap<String, String>` | *FATHAN SYAHQILA HARIEL* |
| **Menu 2:** Cek Kemiripan 2 Dokumen | `CekKemiripan.hitungKemiripan()`, `menuCekKemiripan()` | `HashMap<String, String>` & `HashSet<String>` (Intersection & Union) | *MARCELL PUTRA PRATAMA* |
| **Menu 3:** Filter Stopwords & Kata Unik | `FilterStopwords.menuKataUnik()`, `analisisToken()`, `filterKataUnik()` | `HashSet<String>` (`retainAll` & `removeAll`) | *LUTFI ALHAMSYAH* |
| **Menu 4:** Kamus Frekuensi Kata | `KamusBST.insert()`, `insertRec()`, `inOrderRec()`, `cariKata()` | Binary Search Tree (BST) & Rekursi | *IBHAM WIRADINATA* |
| **Menu 5:** Peringkat Kemiripan | `PeringkatKemiripan.jalankan()`, `quickSort()`, `partition()`, `binarySearch()` | `List<HasilKemiripan>`, Quick Sort & Binary Search | *KUSNUL KOTIMAH* |
| **Menu 6:** Riwayat Pemeriksaan | `RiwayatPemeriksaan.menuRiwayatStack()`, `tambahRiwayat()` | `Stack<String>` (LIFO) | *M. ADNAN SYARIF ASHIDIK* |

---

## 4. Cara Menjalankan

Aplikasi **wajib dijalankan dari direktori `PlagiScan-Lite/`** menggunakan Maven Wrapper (`./mvnw` atau `mvnw.cmd`) agar seluruh dependensi Apache Tika ikut dimuat ke *classpath*.

### 1. Clone Repositori & Masuk ke Folder Proyek

```bash
git clone https://github.com/opikpixel/PlagScan-Lite.git
cd PlagScan-Lite/PlagiScan-Lite
```

*(Catatan: jika Anda sudah berada di root repositori hasil clone, cukup jalankan `cd PlagiScan-Lite`.)*

### 2. Kompilasi & Jalankan di Linux / macOS / Git Bash

```bash
chmod +x mvnw
./mvnw clean compile
./mvnw exec:java
```

### 3. Kompilasi & Jalankan di Windows (CMD / PowerShell)

```bat
mvnw.cmd clean compile
mvnw.cmd exec:java
```

> **Catatan:** Pada eksekusi pertama, Maven Wrapper akan mengunduh Apache Maven `3.9.11` dan dependensi proyek ke cache lokal (`~/.m2` atau `C:\Users\<nama>\.m2`). Setelah terunduh, proses *build* dan eksekusi berikutnya berjalan jauh lebih cepat.

---

## 5. Hasil Benchmark / Analisis Performa

Pengujian dilakukan menggunakan dataset `PlagiScan-Lite/dokumen_uji/` (`contoh.doc`: 42 token, `contoh.docx`: 44 token, `contoh.pdf`: 41 token, `contoh.txt`: 45 token — total **172 token**) pada lingkungan **OpenJDK 21.0.13.1** (target *bytecode* Java 17) dengan pengukuran `System.nanoTime()`.

*Notasi:* $L$ = panjang teks (karakter), $T$ = jumlah token dokumen, $V$ = jumlah kata unik, $h$ = tinggi pohon BST ($O(\log V)$ rata-rata, $O(V)$ terburuk), $k$ = jumlah dokumen ($m = \binom{k}{2}$ pasangan), $R$ = jumlah entri riwayat.

| Modul / Proses | Algoritma / Struktur Data | Kompleksitas Waktu (Big-O) | Kompleksitas Ruang | Waktu Eksekusi Riil (`dokumen_uji/`) |
| :--- | :--- | :--- | :--- | :--- |
| **Menu 1 — Ekstraksi File** (`DocumentReader.bacaDokumen`) | Apache Tika Parsing (`.doc`, `.docx`, `.pdf`, `.txt`) | $O(L)$ | $O(L)$ | **Cold** (4 dok + init parser): `928.301 ms` (`doc`: `276.382 ms`, `docx`: `288.071 ms`, `pdf`: `331.626 ms`, `txt`: `32.222 ms`)<br>**Warm** (4 dok): `40.520 ms` |
| **Menu 1 — Tokenisasi** (`PlagiScanMenu1.ekstrakToken`) | Mesin Karakter (`START`, `CC`, `INC`, `ADV`, `EOP`) | $O(L)$ | $O(T)$ | **Cold** (172 token): `1.788 ms` (`doc`: `1.503 ms`, `docx`: `0.113 ms`, `pdf`: `0.090 ms`, `txt`: `0.082 ms`)<br>**Warm** (172 token): `0.290 ms` |
| **Menu 2 — Cek Kemiripan** (`CekKemiripan.hitungKemiripan`) | `HashMap` + `HashSet` (*Jaccard Similarity*) | $O(T_1 + T_2)$ | $O(V_1 + V_2)$ | `contoh.txt` vs `contoh.docx` (`91.67%`): `0.989 ms`<br>`contoh.doc` vs `contoh.pdf` (`81.48%`): `0.160 ms` |
| **Menu 3 — Filter Stopwords** (`FilterStopwords.analisisToken`) | `HashSet` (`retainAll` & `removeAll`) | $O(T + V)$ | $O(V)$ | `contoh.txt` (45 token → 23 unik bersih): `0.588 ms`<br>Gabungan 4 dokumen (172 token → 47 unik bersih): `0.099 ms` |
| **Menu 4 — Kamus BST** (`KamusBST`: Insert, In-Order, Search) | Binary Search Tree & Rekursi | Insert/Search: $O(h)$ per kata<br>In-Order: $O(V)$ | $O(V)$ | `contoh.txt` (23 node, tinggi `8`): Insert `1.766 ms`, In-Order `0.723 ms`, Search `"data"` (`2` cmp) `0.484 ms`<br>4 dokumen (47 node, tinggi `13`): Insert `0.110 ms`, In-Order `0.012 ms`, Search `"algoritma"` (`1` cmp) `0.003 ms` |
| **Menu 5 — Peringkat Kemiripan** (`PeringkatKemiripan`) | Pairing + Quick Sort + Binary Search | Pairing: $O(k^2 \cdot \bar{T})$<br>Quick Sort: $O(m \log m)$ rata-rata, $O(m^2)$ terburuk<br>Binary Search: $O(\log m)$ | $O(m + \log m)$ | Pairing 6 pasang (`4` dok): `1.497 ms`<br>Quick Sort (`6` elemen): `0.639 ms`<br>Binary Search ($\ge 40\%$, `2` hasil): `0.002 ms`<br>**Total Menu 5**: `2.138 ms` |
| **Menu 6 — Riwayat Pemeriksaan** (`RiwayatPemeriksaan`) | `Stack<String>` (LIFO) | Push: $O(1)$<br>Tampil seluruh riwayat: $O(R)$ | $O(R)$ | Push `2` entri: `0.008 ms`<br>Traversal LIFO `2` entri: `0.020 ms` |

---

## 6. Contoh Output

Berikut adalah cuplikan output terminal asli hasil eksekusi `./mvnw -q exec:java` terhadap dataset `dokumen_uji/`:

### Menu Utama & Menu 1 (Ekstraksi & Pembersihan Teks — `contoh.txt`)

```text
==============================================
               PLAGISCAN LITE                 
  Alat Deteksi Kemiripan Tugas & Analisis Teks
==============================================

---------------- MENU UTAMA ------------------
1. Ekstraksi & Pembersihan Teks Dokumen
2. Cek Kemiripan 2 Dokumen
3. Filter Kata Umum (Stopwords) & Kata Unik
4. Kamus Frekuensi Kata Terurut
5. Peringkat Kemiripan Antar Mahasiswa
6. Riwayat Pemeriksaan Dokumen
0. Keluar
Pilih menu: 1

====== [1] EKSTRAKSI & PEMBERSIHAN TEKS DOKUMEN ======
1. Pilih dokumen dari folder dokumen_uji/
2. Masukkan lokasi file sendiri (.txt / .pdf / .doc / .docx)
3. Ketik teks langsung
Pilih cara input (1-3): 1

Dokumen di folder dokumen_uji/:
1. contoh.doc
2. contoh.docx
3. contoh.pdf
4. contoh.txt
Pilih nomor dokumen: 4

========== HASIL MENU 1: EKSTRAKSI TEKS ==========
Nama dokumen       : contoh.txt
Jumlah token       : 45

Teks setelah dibersihkan:
struktur data adalah cara menyimpan dan mengatur data di dalam komputer agar dapat digunakan secara efisien contoh struktur data yang sering dipakai adalah array linked list stack queue tree dan graph pemilihan struktur data yang tepat membuat algoritma menjadi lebih cepat dan program lebih sederhana

Daftar token:
1. struktur
2. data
3. adalah
4. cara
5. menyimpan
...
44. lebih
45. sederhana
==================================================
Dokumen disimpan ke database: contoh.txt  (total dokumen: 4)
```

### Menu 2 (Cek Kemiripan 2 Dokumen — *Jaccard Similarity*)

```text
====== [2] CEK KEMIRIPAN DOKUMEN (TERMINAL) ======
Daftar dokumen tersimpan:
1. contoh.doc
2. contoh.docx
3. contoh.pdf
4. contoh.txt
Pilih nomor dokumen pertama: 4
Pilih nomor dokumen kedua: 2

==================================================
Dokumen 1  : contoh.txt
Dokumen 2  : contoh.docx
Kemiripan  : 91.67%
Status     : Kemiripan Tinggi
==================================================
```

### Menu 3 (Filter Stopwords & Kata Unik — `HashSet`)

```text
====== [3] FILTER KATA UMUM (STOPWORDS) & KATA UNIK ======
Stopwords aktif: 133 kata | Dokumen tersimpan: 4 dokumen
1. Filter & Tampilkan Kata Unik Dokumen
2. Lihat Daftar Stopwords Aktif
3. Tambah Kata ke Daftar Stopwords
4. Hapus Kata dari Daftar Stopwords
5. Reset / Kosongkan Daftar Stopwords
0. Kembali ke Menu Utama
Pilih aksi (0-5): 1

Pilih sumber dokumen untuk difilter:
1. contoh.doc
2. contoh.docx
3. contoh.pdf
4. contoh.txt
0. Semua dokumen (gabungan seluruh dokumen)
Pilih sumber dokumen (0-4): 4

------------------------------------------------------------------
Sumber Dokumen              : contoh.txt
Total Token                 : 45 token -> 28 token bersih (17 token stopwords terfilter)
Kata Unik Awal |U|          : 35 kata unik
Stopwords Terdeteksi |U∩S|  : 12 kata (retainAll)
Kata Unik Bersih |U\S|      : 23 kata unik (removeAll | reduksi 34.29%)
------------------------------------------------------------------
Stopwords yang dibuang (12): adalah, agar, cara, dalam, dan, dapat, di, lebih, menjadi, secara, sering, yang

Daftar Kata Unik Bersih (Terurut A-Z):
+--------------------+--------------------+--------------------+--------------------+
| 1. algoritma       | 2. array           | 3. cepat           | 4. contoh          |
| 5. data            | 6. digunakan       | 7. dipakai         | 8. efisien         |
| 9. graph           | 10. komputer       | 11. linked         | 12. list           |
| 13. membuat        | 14. mengatur       | 15. menyimpan      | 16. pemilihan      |
| 17. program        | 18. queue          | 19. sederhana      | 20. stack          |
| 21. struktur       | 22. tepat          | 23. tree           |                    |
+--------------------+--------------------+--------------------+--------------------+
```

### Menu 4 (Kamus Frekuensi Kata Terurut — Binary Search Tree)

```text
====== [4] KAMUS FREKUENSI KATA TERURUT (BST) ======
Pilih sumber dokumen untuk membangun kamus BST:
1. contoh.doc
2. contoh.docx
3. contoh.pdf
4. contoh.txt
0. Semua dokumen (gabungan seluruh dokumen)
Pilih sumber dokumen (0-4): 4

--------------------------------------------------------------
Sumber Dokumen       : contoh.txt
Total Token Diproses : 28 (17 token stopwords dilewati)
Jumlah Kata Unik     : 23 node BST
Tinggi Pohon BST     : 8
Kata Paling Sering   : "data" (4x | 14.29%)
--------------------------------------------------------------
+------+--------------------------+------------+--------------+
| No   | Kata (Terurut A-Z)       | Frekuensi  | Proporsi (%) |
+------+--------------------------+------------+--------------+
| 1    | algoritma                |          1 |       3.57 % |
| 2    | array                    |          1 |       3.57 % |
| 3    | cepat                    |          1 |       3.57 % |
| 4    | contoh                   |          1 |       3.57 % |
| 5    | data                     |          4 |      14.29 % |
| 6    | digunakan                |          1 |       3.57 % |
| 7    | dipakai                  |          1 |       3.57 % |
| 8    | efisien                  |          1 |       3.57 % |
| 9    | graph                    |          1 |       3.57 % |
| 10   | komputer                 |          1 |       3.57 % |
| 11   | linked                   |          1 |       3.57 % |
| 12   | list                     |          1 |       3.57 % |
| 13   | membuat                  |          1 |       3.57 % |
| 14   | mengatur                 |          1 |       3.57 % |
| 15   | menyimpan                |          1 |       3.57 % |
| 16   | pemilihan                |          1 |       3.57 % |
| 17   | program                  |          1 |       3.57 % |
| 18   | queue                    |          1 |       3.57 % |
| 19   | sederhana                |          1 |       3.57 % |
| 20   | stack                    |          1 |       3.57 % |
| 21   | struktur                 |          3 |      10.71 % |
| 22   | tepat                    |          1 |       3.57 % |
| 23   | tree                     |          1 |       3.57 % |
+------+--------------------------+------------+--------------+

Cari frekuensi kata di BST (ketik kata, atau tekan Enter untuk kembali): data
Ditemukan: "data" -> Frekuensi: 4 kali (14.29%) | Ditelusuri dalam 2 perbandingan node BST.

Cari frekuensi kata di BST (ketik kata, atau tekan Enter untuk kembali): quicksort
Kata "quicksort" tidak ditemukan di dalam BST (setelah 6 perbandingan node BST).
```

### Menu 5 (Peringkat Kemiripan — *Quick Sort* & *Binary Search*)

```text
====== [5] PERINGKAT KEMIRIPAN ANTAR MAHASISWA ======
Peringkat kemiripan seluruh pasangan dokumen:
+------+----------------------+----------------------+------------+------------------+
| Rank | Dokumen A            | Dokumen B            | Kemiripan  | Status           |
+------+----------------------+----------------------+------------+------------------+
| 1    | contoh.docx          | contoh.txt           |    91.67 % | Kemiripan Tinggi |
| 2    | contoh.doc           | contoh.pdf           |    81.48 % | Kemiripan Tinggi |
| 3    | contoh.docx          | contoh.pdf           |     6.82 % | Kemiripan Rendah |
| 4    | contoh.pdf           | contoh.txt           |     6.82 % | Kemiripan Rendah |
| 5    | contoh.doc           | contoh.txt           |     6.67 % | Kemiripan Rendah |
| 6    | contoh.doc           | contoh.docx          |     6.67 % | Kemiripan Rendah |
+------+----------------------+----------------------+------------+------------------+

Tampilkan pasangan dengan kemiripan minimal berapa persen? (0-100): 40

Ditemukan 2 pasangan dengan kemiripan >= 40.00%
+------+----------------------+----------------------+------------+------------------+
| Rank | Dokumen A            | Dokumen B            | Kemiripan  | Status           |
+------+----------------------+----------------------+------------+------------------+
| 1    | contoh.docx          | contoh.txt           |    91.67 % | Kemiripan Tinggi |
| 2    | contoh.doc           | contoh.pdf           |    81.48 % | Kemiripan Tinggi |
+------+----------------------+----------------------+------------+------------------+
```

### Menu 6 (Riwayat Pemeriksaan — *Stack LIFO*)

```text
==============================================
        RIWAYAT PEMERIKSAAN DOKUMEN
==============================================
Daftar Riwayat Pemeriksaan:
----------------------------------------------
Riwayat ke-1
contoh.doc vs contoh.pdf -> 81.48% (Kemiripan Tinggi)
----------------------------------------------
Riwayat ke-2
contoh.txt vs contoh.docx -> 91.67% (Kemiripan Tinggi)
----------------------------------------------
Total pemeriksaan: 2
```

---

## 7. Requirements

* **Java Development Kit (JDK)**: Minimum **JDK 17** (`maven.compiler.release` = `17`; teruji pada OpenJDK `21.0.13.1` dan kompatibel hingga JDK 25).
* **Build Tool**: **Apache Maven** atau **Maven Wrapper** (`mvnw` / `mvnw.cmd`) yang otomatis menyiapkan **Apache Maven `3.9.11`**.
* **Koneksi Internet**: Diperlukan pada *build* pertama untuk mengunduh Maven serta pustaka dependensi ke repositori lokal (`~/.m2`).
* **Dependencies Utama (`PlagiScan-Lite/pom.xml`)**:
  * `org.apache.tika:tika-core:3.3.3` — Inti deteksi tipe file dan ekstraksi teks.
  * `org.apache.tika:tika-parsers-standard-package:3.3.3` — Paket parser dokumen standar, mencakup:
    * **Apache PDFBox** (`org.apache.pdfbox:pdfbox:3.0.8`, `fontbox:3.0.8`, `pdfbox-io:3.0.8`, `pdfbox-tools:3.0.8`, `xmpbox:3.0.8`) untuk ekstraksi dokumen `.pdf`.
    * **Apache POI** (`org.apache.poi:poi:5.5.1`, `poi-scratchpad:5.5.1`, `poi-ooxml:5.5.1`, `poi-ooxml-full:5.5.1`) untuk ekstraksi dokumen `.doc` dan `.docx`.
  * `org.slf4j:slf4j-nop:2.0.20` — *Logging binding* SLF4J untuk menekan output log internal saat berjalan di terminal.
* **Plugin Build (`pom.xml`)**:
  * `org.apache.maven.plugins:maven-compiler-plugin:3.15.0`
  * `org.codehaus.mojo:exec-maven-plugin:3.6.4` (`mainClass`: `com.plagiscan.PlagiScanLite`)

---

## Aturan Kolaborasi Git (Kelompok 6)

1. **Jangan langsung push ke `main`** jika belum dites kompilasinya (`./mvnw clean compile`). Buat branch per fitur (contoh: `git checkout -b fitur-bst`).
2. **Jangan ubah nama variabel global** di `PlagiScanLite.java` (`databaseDokumen`, `stopwords`, `daftarSkor`, `riwayatCek`).
3. Setiap menu menerima `Scanner input` dari `PlagiScanLite.java` — **jangan membuat `Scanner` baru dan jangan memanggil `close()`** agar pembacaan input menu lain tidak terganggu.
4. Selalu lakukan `git pull origin main` sebelum mulai mengerjakan bagian masing-masing.
