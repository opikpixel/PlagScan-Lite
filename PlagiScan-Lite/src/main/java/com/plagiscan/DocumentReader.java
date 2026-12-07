package com.plagiscan;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;

/**
 * ============================================================================
 * DOCUMENT READER - Pembaca dokumen berbasis Apache Tika
 * ============================================================================
 * Tugas class ini HANYA membaca dokumen dan mengembalikan isi teksnya (String).
 * Pembersihan teks dan tokenisasi tetap tanggung jawab Menu 1
 * (Mesin Karakter & Mesin Kata di PlagiScanMenu1).
 *
 * Alur: lokasi file -> cek file -> Apache Tika -> String teks
 *
 * Format yang didukung: .txt, .pdf, .doc, .docx
 * File asli hanya DIBACA, tidak pernah diubah atau ditimpa.
 * ============================================================================
 */
public final class DocumentReader {

    /** Folder khusus dokumen uji (relatif terhadap folder utama proyek). */
    public static final String FOLDER_DOKUMEN_UJI = "dokumen_uji";

    /** Ekstensi file yang boleh dibaca. */
    public static final Set<String> FORMAT_DIDUKUNG = Set.of("txt", "pdf", "doc", "docx");

    /** Satu objek Tika dipakai bersama (membuatnya cukup berat). */
    private static final Tika TIKA = buatTika();

    private DocumentReader() {
        // class utilitas: tidak perlu dibuat objeknya
    }

    private static Tika buatTika() {
        Tika tika = new Tika();
        // Bawaan Tika memotong teks di 100.000 karakter; -1 = ambil seluruh teks
        tika.setMaxStringLength(-1);
        return tika;
    }

    /** Exception khusus agar pesan error mudah dipahami pengguna. */
    public static class DokumenException extends Exception {
        private static final long serialVersionUID = 1L;

        public DokumenException(String pesan) {
            super(pesan);
        }

        public DokumenException(String pesan, Throwable penyebab) {
            super(pesan, penyebab);
        }
    }

    // ========================================================================
    // MEMBACA DOKUMEN
    // ========================================================================

    /** Membaca dokumen dari lokasi berupa teks (path yang diketik pengguna). */
    public static String bacaDokumen(String lokasi) throws DokumenException {
        if (lokasi == null || lokasi.trim().isEmpty()) {
            throw new DokumenException("Lokasi file tidak boleh kosong.");
        }

        // Hapus tanda kutip jika path disalin dari File Explorer ("C:\...\a.pdf")
        String bersih = lokasi.trim().replace("\"", "");

        Path path;
        try {
            path = Path.of(bersih);
        } catch (InvalidPathException e) {
            throw new DokumenException("Format lokasi file tidak valid: " + bersih);
        }
        return bacaDokumen(path);
    }

    /** Membaca dokumen dan mengembalikan seluruh isi teksnya. */
    public static String bacaDokumen(Path path) throws DokumenException {
        if (!Files.exists(path)) {
            throw new DokumenException("File tidak ditemukan: " + path.toAbsolutePath());
        }
        if (!Files.isRegularFile(path)) {
            throw new DokumenException("Lokasi tersebut bukan file: " + path.toAbsolutePath());
        }
        if (!Files.isReadable(path)) {
            throw new DokumenException("File tidak dapat dibaca (periksa izin akses): " + path.getFileName());
        }

        String ekstensi = ambilEkstensi(path);
        if (!FORMAT_DIDUKUNG.contains(ekstensi)) {
            throw new DokumenException("Format \"." + ekstensi + "\" tidak didukung. "
                    + "Format yang didukung: .txt, .pdf, .doc, .docx");
        }

        String teks;
        try {
            teks = TIKA.parseToString(path);
        } catch (IOException e) {
            throw new DokumenException("Gagal membaca file " + path.getFileName() + ": " + e.getMessage(), e);
        } catch (TikaException e) {
            throw new DokumenException("Dokumen " + path.getFileName()
                    + " rusak, terenkripsi, atau isinya tidak sesuai ekstensi.", e);
        } catch (RuntimeException e) {
            throw new DokumenException("Terjadi kesalahan saat mengekstrak " + path.getFileName()
                    + ": " + e.getMessage(), e);
        }

        if (teks == null || teks.trim().isEmpty()) {
            throw new DokumenException("Dokumen " + path.getFileName() + " tidak berisi teks yang bisa dibaca "
                    + "(mungkin kosong, atau PDF hasil scan/gambar).");
        }
        return teks.trim();
    }

    // ========================================================================
    // FUNGSI BANTU
    // ========================================================================

    /** Mengambil ekstensi file dalam huruf kecil, contoh: "Laporan.PDF" -> "pdf". */
    public static String ambilEkstensi(Path path) {
        String nama = path.getFileName().toString();
        int titik = nama.lastIndexOf('.');
        if (titik < 0 || titik == nama.length() - 1) {
            return "";
        }
        return nama.substring(titik + 1).toLowerCase(Locale.ROOT);
    }

    /** Daftar dokumen berformat didukung di folder dokumen_uji, urut nama. */
    public static List<Path> daftarDokumenUji() {
        List<Path> hasil = new ArrayList<>();
        Path folder = Path.of(FOLDER_DOKUMEN_UJI);
        if (!Files.isDirectory(folder)) {
            return hasil;
        }
        try (DirectoryStream<Path> isi = Files.newDirectoryStream(folder)) {
            for (Path p : isi) {
                if (Files.isRegularFile(p) && FORMAT_DIDUKUNG.contains(ambilEkstensi(p))) {
                    hasil.add(p);
                }
            }
        } catch (IOException e) {
            return hasil;
        }
        hasil.sort((a, b) -> a.getFileName().toString().compareToIgnoreCase(b.getFileName().toString()));
        return hasil;
    }
}
