# PlagiScan Lite — Sistem Deteksi Kemiripan & Analisis Teks Dokumen

Proyek UAS Algoritma dan Struktur Data — **Kelompok 6**
Program Studi Teknik Informatika — UIN Sunan Gunung Djati Bandung

Aplikasi Java berbasis CLI untuk membaca dokumen (TXT, PDF, DOC, DOCX), membersihkan teks,
menghitung kemiripan antar dokumen, mengurutkan peringkat kemiripan, mencatat riwayat
pemeriksaan, dan menelusuri jaringan kemiripan dokumen.

---

## Menu & Struktur Data

| Menu | Fitur | Class | Struktur Data / Algoritma |
|---|---|---|---|
| 1 | Ekstraksi & Pembersihan Teks | `PlagiScanMenu1` + `DocumentReader` | Mesin Karakter & Mesin Kata, Apache Tika |
| 2 | Cek Kemiripan 2 Dokumen | `CekKemiripan` | HashMap, Jaccard Similarity |
| 3 | Filter Stopwords & Kata Unik | `FilterStopwords` | Set / HashSet |
| 4 | Kamus Frekuensi Kata | `KamusBST` | Binary Search Tree & Rekursi |
| 5 | Peringkat Kemiripan | `PeringkatKemiripan` | Quick Sort & Binary Search |
| 6 | Riwayat Pemeriksaan | `RiwayatPemeriksaan` | Stack (LIFO) |
| 7 | Jaringan Kemiripan (tambahan) | `BFS` | Graf (Adjacency List), Queue, BFS |

**Alur data:**
```
Dokumen ─► DocumentReader (Apache Tika) ─► Menu 1 (Mesin Kata) ─► databaseDokumen
                                                                      │
          ┌───────────────────────────┬───────────────────────────────┤
          ▼                           ▼                               ▼
   Menu 2 (Jaccard) ──push──► Menu 6 (Stack)          Menu 5 (Quick Sort)    Menu 7 (BFS)
          ▲                                                  │               │
          └──────────── hitungKemiripan() dipakai juga oleh ─┴───────────────┘
```

---

## Kebutuhan

- **JDK 17 atau lebih baru** (dikembangkan dengan Eclipse Temurin 25). Cek: `java -version`
- **Maven tidak wajib dipasang**: proyek ini menyertakan **Maven Wrapper** (`mvnw` / `mvnw.cmd`)
  yang otomatis mengunduh Maven 3.9.11 saat pertama kali dipakai.
- Koneksi internet saat build pertama (untuk mengunduh Maven & Apache Tika).

---

## Cara Clone & Membuka Proyek

```bash
git clone https://github.com/opikpixel/Group-6-Program-UAS-Alstruk-.git
cd Group-6-Program-UAS-Alstruk-
```

Di VS Code: **File → Open Folder** → pilih folder yang berisi `pom.xml`.
Tunggu sampai ekstensi Java selesai memuat proyek (pojok kanan bawah).

---

## Cara Build & Menjalankan

Jalankan dari **folder utama proyek** (folder yang berisi `pom.xml`).

**Windows (Command Prompt / PowerShell / terminal VS Code):**
```
mvnw.cmd clean compile
mvnw.cmd exec:java
```

**Linux / macOS / Git Bash:**
```
./mvnw clean compile
./mvnw exec:java
```

Jika Maven sudah terpasang di komputer, boleh juga memakai `mvn clean compile` dan `mvn exec:java`.

Build pertama memakan waktu beberapa menit karena mengunduh library ke folder
`~/.m2` (Windows: `C:\Users\<nama>\.m2`). Build berikutnya cepat.

**Tanda berhasil:** muncul `BUILD SUCCESS`, lalu menu PLAGISCAN LITE tampil.

> Catatan: setelah memakai Apache Tika, program **harus dijalankan lewat Maven**.
> `javac` biasa tidak bisa, karena library Tika diatur oleh Maven.

---

## Dokumen Uji

Folder `dokumen_uji/` berisi contoh untuk keempat format:

| File | Isi |
|---|---|
| `contoh.txt`  | Teks tentang struktur data |
| `contoh.docx` | Parafrase dari `contoh.txt` (kemiripan tinggi) |
| `contoh.pdf`  | Teks tentang quick sort |
| `contoh.doc`  | Parafrase dari `contoh.pdf` (kemiripan tinggi) |

Di Menu 1 pilih **1. Pilih dokumen dari folder dokumen_uji/**. Untuk menambah dokumen uji,
cukup salin file `.txt/.pdf/.doc/.docx` ke folder ini. File asli hanya dibaca, tidak diubah.

**Skenario uji cepat:** Menu 1 (muat keempat dokumen) → Menu 5 (peringkat) →
Menu 2 (cek dua dokumen) → Menu 6 (riwayat) → Menu 7 (threshold 40, BFS).

---

## Struktur Folder

```
PlagiScan-Lite/
├── pom.xml                      konfigurasi Maven + dependency (Apache Tika 3.3.3)
├── mvnw, mvnw.cmd               Maven Wrapper (tidak perlu pasang Maven)
├── .mvn/wrapper/                pengaturan versi Maven untuk wrapper
├── README.md
├── .gitignore                   target/ dan file IDE tidak ikut di-upload
├── .gitattributes               menjaga format akhir baris skrip
├── dokumen_uji/                 contoh.txt, contoh.pdf, contoh.doc, contoh.docx
└── src/
    ├── main/java/com/plagiscan/
    │   ├── PlagiScanLite.java        program utama (menu)
    │   ├── DocumentReader.java       pembaca dokumen (Apache Tika)
    │   ├── PlagiScanMenu1.java       Menu 1
    │   ├── CekKemiripan.java         Menu 2
    │   ├── FilterStopwords.java      Menu 3
    │   ├── KamusBST.java             Menu 4
    │   ├── PeringkatKemiripan.java   Menu 5
    │   ├── RiwayatPemeriksaan.java   Menu 6
    │   └── BFS.java                  Menu 7
    └── test/java/                    tempat kode pengujian
```

---

## Aturan Kolaborasi Git (Kelompok 6)

1. Sebelum mulai bekerja: `git pull origin main`
2. Kerjakan di branch sendiri: `git checkout -b fitur-namamenu`
3. Semua file Java diletakkan di `src/main/java/com/plagiscan/` dan diawali `package com.plagiscan;`
4. Sebelum push, pastikan `mvnw.cmd clean compile` menghasilkan `BUILD SUCCESS`.
5. Jangan ubah nama variabel global di `PlagiScanLite.java`
   (`databaseDokumen`, `stopwords`, `daftarSkor`, `riwayatCek`).
6. Jangan upload folder `target/` atau file `.class` (sudah diatur `.gitignore`).
7. Setiap menu menerima `Scanner input` dari program utama — **jangan membuat Scanner baru
   dan jangan memanggil `close()`**, karena akan merusak input menu lain.

---

## Mengatasi Error

| Pesan | Solusi |
|---|---|
| `JAVA_HOME not found` / `java is not recognized` | Pasang JDK 17+ dan atur `JAVA_HOME` ke folder JDK. |
| `Could not resolve dependencies` | Periksa internet, lalu ulangi build. |
| `release version 17 not supported` | Maven memakai JDK lama. Atur `JAVA_HOME` ke JDK 17 atau lebih baru. |
| Folder `dokumen_uji/` kosong di Menu 1 | Jalankan perintah dari folder yang berisi `pom.xml`. |
| `library Apache Tika tidak ditemukan` | Program dijalankan tanpa Maven. Gunakan `mvnw.cmd exec:java`. |
| `WARNING: ... sun.misc.Unsafe ...` | Hanya peringatan dari Maven di JDK baru, boleh diabaikan. |
