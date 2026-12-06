package demo.service;

import demo.model.HasilImpor;
import demo.model.JenisImpor;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImporService {

    private static final int MAKS_ERROR_DITAMPILKAN = 20;
    private static final int UKURAN_BATCH = 500;
    private static final int MAKS_NAMA = 100;

    private final JdbcTemplate jdbc;

    public ImporService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Semua baris diperiksa dulu. Kalau ada SATU saja yang bermasalah, tidak ada yang disimpan
     * (supaya tidak ada impor setengah jalan). Kalau semua benar, baru disimpan sekaligus.
     */
    @Transactional
    public HasilImpor impor(JenisImpor j, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return HasilImpor.gagal("File kosong. Pilih file CSV yang berisi data.", List.of(), 0);
        }
        String namaFile = file.getOriginalFilename();
        if (namaFile == null || !namaFile.toLowerCase().endsWith(".csv")) {
            return HasilImpor.gagal("File harus berformat .csv (di Excel: Save As -> CSV UTF-8).", List.of(), 0);
        }

        String isi = new String(file.getBytes(), StandardCharsets.UTF_8);
        if (isi.startsWith("\uFEFF")) isi = isi.substring(1);       // buang BOM dari "CSV UTF-8" Excel

        CSVFormat format = CSVFormat.DEFAULT.builder()
            .setDelimiter(deteksiPemisah(isi))
            .setHeader()                       // baris pertama = nama kolom
            .setSkipHeaderRecord(true)
            .setIgnoreHeaderCase(true)         // "id_provinsi" dianggap sama dengan "Id_Provinsi"
            .setIgnoreEmptyLines(true)
            .setTrim(true)
            .build();

        try (CSVParser parser = CSVParser.parse(isi, format)) {

            // 1. Header harus memuat semua kolom yang dibutuhkan jenis ini
            Set<String> kolomDiFile = new HashSet<>();
            if (parser.getHeaderMap() != null) {
                parser.getHeaderMap().keySet().forEach(k -> kolomDiFile.add(k.trim().toLowerCase()));
            }
            List<String> kurang = new ArrayList<>();
            for (String k : j.kolom()) {
                if (!kolomDiFile.contains(k.toLowerCase())) kurang.add(k);
            }
            if (!kurang.isEmpty()) {
                return HasilImpor.gagal("Baris pertama (header) tidak sesuai untuk tabel " + j.getLabel() + ".",
                    List.of("Kolom yang kurang: " + String.join(", ", kurang),
                            "Kolom yang dibutuhkan: " + j.getFormat()), 0);
            }

            // 2. Data pembanding dari database (diambil sekali, bukan per baris)
            Set<String> parentAda = j.punyaParent()
                ? ambilId("SELECT " + j.getKolomParent() + " FROM " + j.getTabelParent())
                : Set.of();
            Set<String> idAda = ambilId("SELECT " + j.getKolomId() + " FROM " + j.getTabel());

            // 3. Periksa setiap baris
            List<String[]> valid = new ArrayList<>();
            List<String> error = new ArrayList<>();
            int totalError = 0;
            Map<String, Integer> dilihat = new HashMap<>();   // id -> baris, untuk mendeteksi duplikat di dalam file
            int baris = 1;                                    // baris 1 = header, jadi data pertama = baris 2

            for (CSVRecord r : parser) {
                baris++;
                String parent = j.punyaParent() ? nilai(r, j.getKolomParent()) : null;
                String id = nilai(r, j.getKolomId());
                String nama = nilai(r, j.getKolomNama());
                String jenisMentah = j.punyaJenis() ? nilai(r, j.getKolomJenis()) : null;
                String jenis = j.punyaJenis() ? cocokkanJenis(j, jenisMentah) : null;

                String masalah = periksaFormat(j, parent, id, nama, jenisMentah, jenis);

                if (masalah == null && j.punyaParent() && !parentAda.contains(parent)) {
                    masalah = j.getKolomParent() + " " + parent + " tidak ditemukan di tabel " + j.getTabelParent()
                        + ". Impor tabel " + j.getTabelParent() + " lebih dulu.";
                }
                if (masalah == null && idAda.contains(id)) {
                    masalah = j.getKolomId() + " " + id + " sudah ada di database.";
                }
                if (masalah == null && dilihat.containsKey(id)) {
                    masalah = j.getKolomId() + " " + id + " muncul lebih dari sekali di file ini (juga di baris "
                        + dilihat.get(id) + ").";
                }

                if (masalah == null) {
                    dilihat.put(id, baris);
                    List<String> nilaiBaris = new ArrayList<>();
                    if (j.punyaParent()) nilaiBaris.add(parent);
                    nilaiBaris.add(id);
                    nilaiBaris.add(nama);
                    if (j.punyaJenis()) nilaiBaris.add(jenis);
                    valid.add(nilaiBaris.toArray(new String[0]));
                } else {
                    totalError++;
                    if (error.size() < MAKS_ERROR_DITAMPILKAN) error.add("Baris " + baris + ": " + masalah);
                }
            }

            if (totalError > 0) {
                return HasilImpor.gagal(
                    "Impor dibatalkan. " + totalError + " baris bermasalah, tidak ada data yang disimpan.",
                    error, totalError - error.size());
            }
            if (valid.isEmpty()) {
                return HasilImpor.gagal("File hanya berisi header, tidak ada baris data.", List.of(), 0);
            }

            // 4. Semua benar: simpan per 500 baris. Nama tabel/kolom berasal dari JenisImpor (bukan dari pengguna).
            List<String> kolom = j.kolom();
            String tanda = String.join(", ", java.util.Collections.nCopies(kolom.size(), "?"));
            String sql = "INSERT INTO " + j.getTabel() + " (" + String.join(", ", kolom) + ") VALUES (" + tanda + ")";
            jdbc.batchUpdate(sql, valid, UKURAN_BATCH, (ps, row) -> {
                for (int i = 0; i < row.length; i++) ps.setString(i + 1, row[i]);
            });

            return HasilImpor.sukses(j.getLabel(), valid.size());
        }
    }

    // ---------------- helper ----------------

    /** Excel Indonesia sering menyimpan CSV dengan titik koma (;). Pilih yang lebih banyak di baris header. */
    private static char deteksiPemisah(String isi) {
        int akhir = isi.indexOf('\n');
        String header = akhir < 0 ? isi : isi.substring(0, akhir);
        long koma = header.chars().filter(c -> c == ',').count();
        long titikKoma = header.chars().filter(c -> c == ';').count();
        return titikKoma > koma ? ';' : ',';
    }

    private Set<String> ambilId(String sql) {
        Set<String> hasil = new HashSet<>();
        for (String s : jdbc.queryForList(sql, String.class)) {
            if (s != null) hasil.add(s.trim());
        }
        return hasil;
    }

    private static String nilai(CSVRecord r, String kolom) {
        return r.isMapped(kolom) && r.isSet(kolom) ? r.get(kolom).trim() : "";
    }

    /** "kota" / "KOTA" -> "Kota". Mengembalikan null kalau bukan salah satu pilihan yang diizinkan. */
    private static String cocokkanJenis(JenisImpor j, String mentah) {
        for (String boleh : j.getJenisBoleh()) {
            if (boleh.equalsIgnoreCase(mentah)) return boleh;
        }
        return null;
    }

    /** Pemeriksaan bentuk data (kosong, panjang, nilai jenis). Mengembalikan pesan masalah, atau null kalau baik. */
    private static String periksaFormat(JenisImpor j, String parent, String id, String nama,
                                        String jenisMentah, String jenis) {
        if (j.punyaParent()) {
            if (parent.isEmpty()) return "kolom " + j.getKolomParent() + " kosong.";
            if (parent.length() != j.getPanjangParent()) return panjangSalah(j.getKolomParent(), parent, j.getPanjangParent());
        }
        if (id.isEmpty()) return "kolom " + j.getKolomId() + " kosong.";
        if (id.length() != j.getPanjangId()) return panjangSalah(j.getKolomId(), id, j.getPanjangId());
        if (nama.isEmpty()) return "kolom " + j.getKolomNama() + " kosong.";
        if (nama.length() > MAKS_NAMA) return j.getKolomNama() + " terlalu panjang (maksimal " + MAKS_NAMA + " karakter).";
        if (j.punyaJenis() && jenis == null) {
            return j.getKolomJenis() + " '" + jenisMentah + "' tidak dikenal. Pilihan: "
                + String.join(" atau ", j.getJenisBoleh()) + ".";
        }
        return null;
    }

    private static String panjangSalah(String kolom, String nilai, int panjang) {
        return kolom + " '" + nilai + "' harus " + panjang
            + " karakter. (Cek apakah angka 0 di depan hilang saat file disimpan dari Excel.)";
    }
}