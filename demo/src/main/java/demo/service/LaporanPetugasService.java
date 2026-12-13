package demo.service;

import demo.model.LaporanEdit;
import demo.model.Option;
import java.sql.Types;
import java.util.List;
import java.util.Map;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Perubahan yang dilakukan petugas pada satu laporan. Pesan IllegalArgumentException ditampilkan ke petugas. */
@Service
public class LaporanPetugasService {

    private static final List<String> PENANGANAN = List.of("Belum ditangani", "Sedang ditangani", "Selesai");
    private static final int MAKS_JUMLAH = 1_000_000;

    private final JdbcTemplate jdbc;

    public LaporanPetugasService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public LaporanEdit ambil(int id) {
        String sql = """
            SELECT l.Status_Verifikasi, l.Alasan_Penolakan, l.Status_Penanganan, l.Id_Instansi,
                   t.Jumlah_Pakaian, t.Jumlah_Obat, t.Jumlah_Makanan,
                   d.Korban_Luka, d.Korban_Menghilang, d.Korban_Jiwa
            FROM Laporan l
            LEFT JOIN Pertolongan t ON t.Id_Pertolongan = l.Id_Pertolongan
            LEFT JOIN Data_Korban d ON d.Id_Data = l.Id_Data
            WHERE l.Id_Laporan = ?
            """;
        List<LaporanEdit> hasil = jdbc.query(sql, (rs, n) -> {
            String alasan = rs.getString("Alasan_Penolakan");
            Object instansi = rs.getObject("Id_Instansi");
            return new LaporanEdit(
                rs.getString("Status_Verifikasi"),
                alasan == null ? "" : alasan,
                rs.getString("Status_Penanganan"),
                instansi == null ? "" : instansi.toString(),
                rs.getInt("Jumlah_Pakaian"), rs.getInt("Jumlah_Obat"), rs.getInt("Jumlah_Makanan"),   // NULL dibaca sebagai 0
                rs.getInt("Korban_Luka"), rs.getInt("Korban_Menghilang"), rs.getInt("Korban_Jiwa"));
        }, id);
        if (hasil.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Laporan tidak ditemukan");
        return hasil.get(0);
    }

    public List<Option> opsiInstansi() {
        return jdbc.query("SELECT Id_Instansi, Nama_Instansi FROM Instansi_Pembantu ORDER BY Nama_Instansi",
            (rs, n) -> new Option(String.valueOf(rs.getInt(1)), rs.getString(2)));
    }

    // Hak akses
    /** Petugas hanya boleh membuka atau mengubah laporan di wilayahnya sendiri. Selain itu dianggap tidak ada (404). */
    public void pastikanDiWilayah(int idLaporan, String idWilayah) {
        Integer n = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM Laporan l
            JOIN Kelurahan kel ON kel.Id_Kelurahan = l.Id_Kelurahan
            JOIN Kecamatan kec ON kec.Id_Kecamatan = kel.Id_Kecamatan
            WHERE l.Id_Laporan = ? AND kec.Id_Wilayah = ?
            """, Integer.class, idLaporan, idWilayah);
        if (n == null || n == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Laporan tidak ditemukan");
        }
    }

    /** Keputusan verifikasi hanya bisa disimpan SATU KALI: setelah Valid atau Tidak Valid, laporan terkunci. */
    @Transactional
    public void simpanVerifikasi(int id, String status, String alasan, String idPetugas) {
        boolean valid = "Valid".equals(status);
        boolean tolak = "Tidak Valid".equals(status);
        if (!valid && !tolak) throw new IllegalArgumentException("Pilih status validitas: Valid atau Tidak Valid.");

        String teks = alasan == null ? "" : alasan.trim();
        if (tolak && teks.isEmpty()) throw new IllegalArgumentException("Tulis alasan penolakan kalau laporan tidak valid.");
        if (teks.length() > 2000) throw new IllegalArgumentException("Alasan penolakan maksimal 2000 karakter.");

        // Syarat "Status_Verifikasi masih Menunggu" ada di dalam UPDATE itu sendiri, jadi dua petugas yang menyimpan
        // bersamaan pun tidak bisa menimpa satu sama lain: hanya yang pertama yang berhasil.
        int n = jdbc.update(
            "UPDATE Laporan SET Status_Verifikasi = ?, Alasan_Penolakan = ?, Id_Petugas_Verifier = ? "
                + "WHERE Id_Laporan = ? AND Status_Verifikasi = 'Menunggu Verifikasi'",
            status,
            new SqlParameterValue(Types.VARCHAR, tolak ? teks : null),
            new SqlParameterValue(Types.CHAR, idPetugas),
            id);

        if (n == 0) {
            Integer ada = jdbc.queryForObject("SELECT COUNT(*) FROM Laporan WHERE Id_Laporan = ?", Integer.class, id);
            if (ada == null || ada == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Laporan tidak ditemukan");
            throw new IllegalArgumentException("Laporan ini sudah diverifikasi dan tidak bisa diubah lagi.");
        }
    }

    // --- Keterangan laporan: penanganan, instansi, pertolongan, korban ---

    @Transactional
    public void simpanKeterangan(int id, String penanganan, Integer idInstansi,
                                 int pakaian, int obat, int makanan, int luka, int hilang, int jiwa) {
        if (!PENANGANAN.contains(penanganan)) throw new IllegalArgumentException("Status penanganan tidak dikenal.");
        for (int v : new int[] {pakaian, obat, makanan, luka, hilang, jiwa}) {
            if (v < 0 || v > MAKS_JUMLAH) {
                throw new IllegalArgumentException("Jumlah harus antara 0 dan " + MAKS_JUMLAH + ".");
            }
        }
        if (idInstansi != null) {
            Integer ada = jdbc.queryForObject("SELECT COUNT(*) FROM Instansi_Pembantu WHERE Id_Instansi = ?", Integer.class, idInstansi);
            if (ada == null || ada == 0) throw new IllegalArgumentException("Instansi pembantu tidak ditemukan.");
        }

        Map<String, Object> sekarang;
        try {
            sekarang = jdbc.queryForMap("SELECT Id_Pertolongan, Id_Data FROM Laporan WHERE Id_Laporan = ?", id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Laporan tidak ditemukan");
        }
        Integer idPertolongan = (Integer) sekarang.get("Id_Pertolongan");
        Integer idData = (Integer) sekarang.get("Id_Data");

        // Pertolongan: ubah baris yang ada; kalau belum ada, buat baru hanya jika ada jumlah yang diisi
        if (idPertolongan != null) {
            jdbc.update("UPDATE Pertolongan SET Jumlah_Pakaian = ?, Jumlah_Obat = ?, Jumlah_Makanan = ? WHERE Id_Pertolongan = ?",
                pakaian, obat, makanan, idPertolongan);
        } else if (pakaian + obat + makanan > 0) {
            idPertolongan = jdbc.queryForObject(
                "INSERT INTO Pertolongan (Jumlah_Pakaian, Jumlah_Obat, Jumlah_Makanan) OUTPUT INSERTED.Id_Pertolongan VALUES (?, ?, ?)",
                Integer.class, pakaian, obat, makanan);
        }

        if (idData != null) {
            jdbc.update("UPDATE Data_Korban SET Korban_Luka = ?, Korban_Menghilang = ?, Korban_Jiwa = ? WHERE Id_Data = ?",
                luka, hilang, jiwa, idData);
        } else if (luka + hilang + jiwa > 0) {
            idData = jdbc.queryForObject(
                "INSERT INTO Data_Korban (Korban_Luka, Korban_Menghilang, Korban_Jiwa) OUTPUT INSERTED.Id_Data VALUES (?, ?, ?)",
                Integer.class, luka, hilang, jiwa);
        }

        // Laporan menunjuk ke semuanya. SqlParameterValue dipakai supaya NULL punya tipe (SQL Server rewel soal ini).
        jdbc.update(
            "UPDATE Laporan SET Status_Penanganan = ?, Id_Instansi = ?, Id_Pertolongan = ?, Id_Data = ? WHERE Id_Laporan = ?",
            penanganan,
            new SqlParameterValue(Types.INTEGER, idInstansi),
            new SqlParameterValue(Types.INTEGER, idPertolongan),
            new SqlParameterValue(Types.INTEGER, idData),
            id);
    }
}