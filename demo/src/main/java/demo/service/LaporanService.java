package demo.service;

import demo.model.LaporanDetail;
import demo.model.LaporanRingkas;
import demo.model.UpdatePelapor;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LaporanService {
    public static final int PER_PAGE = 6; // 2 kolom x 3 baris per page

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("d MMMM yyyy", ID);
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");

    // Laporan -> Bencana, dan Laporan -> Kelurahan -> Kecamatan -> Wilayah -> Provinsi
    private static final String DARI = """
        FROM Laporan l
        JOIN Bencana b     ON b.Id_Bencana = l.Id_Bencana
        JOIN Kelurahan kel ON kel.Id_Kelurahan = l.Id_Kelurahan
        JOIN Kecamatan kec ON kec.Id_Kecamatan = kel.Id_Kecamatan
        JOIN Wilayah w     ON w.Id_Wilayah = kec.Id_Wilayah
        LEFT JOIN Provinsi pr ON pr.Id_Provinsi = w.Id_Provinsi
        """;
    private final JdbcTemplate jdbc;

    public LaporanService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int amountOfPages() {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM Laporan", Integer.class);
        int n = total == null ? 0 : total;
        return Math.max(1, (int) Math.ceil(n / (double) PER_PAGE));
    }

    /** Laporan terbaru dulu (berdasarkan Waktu_Laporan). Ganti ke l.Waktu_Kejadian kalau mau urut kejadian. */
    public List<LaporanRingkas> list(int page) {
        String sql = """
            SELECT l.Id_Laporan, b.Nama_Bencana, w.Jenis_Wilayah, w.Nama_Wilayah, pr.Nama_Provinsi,
                   l.Waktu_Kejadian, l.Status_Verifikasi, l.Status_Penanganan, l.Foto_Url
            """ + DARI + """
            ORDER BY l.Waktu_Laporan DESC, l.Id_Laporan DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        return jdbc.query(sql, (rs, n) -> {
            String wilayah = labelWilayah(rs.getString("Jenis_Wilayah"), rs.getString("Nama_Wilayah"));
            String provinsi = rs.getString("Nama_Provinsi");
            LocalDateTime kejadian = rs.getObject("Waktu_Kejadian", LocalDateTime.class);
            String verifikasi = rs.getString("Status_Verifikasi");
            String penanganan = rs.getString("Status_Penanganan");

            return new LaporanRingkas(
                rs.getInt("Id_Laporan"),
                rs.getString("Nama_Bencana") + " di " + wilayah,
                provinsi == null ? wilayah : wilayah + ", " + provinsi,
                kejadian.format(TANGGAL),
                kejadian.format(JAM),
                rs.getString("Foto_Url"),
                !"Selesai".equals(penanganan),
                labelVerifikasi(verifikasi),
                "Valid".equals(verifikasi),
                penanganan);
        }, (page - 1) * PER_PAGE, PER_PAGE);
    }

    public LaporanDetail detail(int id) {
        String sql = """
        SELECT l.Id_Laporan, b.Nama_Bencana, b.Jenis_Bencana,
            kel.Jenis_Subwilayah, kel.Nama_Subwilayah, kec.Nama_Kecamatan,
            w.Jenis_Wilayah, w.Nama_Wilayah, pr.Nama_Provinsi,
            l.Waktu_Kejadian, l.Status_Penanganan, l.Deskripsi_Laporan, l.Foto_Url,
            i.Nama_Instansi,
            l.Id_Data, d.Korban_Luka, d.Korban_Menghilang, d.Korban_Jiwa,
            l.Id_Pertolongan, t.Jumlah_Pakaian, t.Jumlah_Obat, t.Jumlah_Makanan,
            l.Status_Verifikasi
        """ + DARI + """
            LEFT JOIN Instansi_Pembantu i ON i.Id_Instansi = l.Id_Instansi
            LEFT JOIN Data_Korban d       ON d.Id_Data = l.Id_Data
            LEFT JOIN Pertolongan t       ON t.Id_Pertolongan = l.Id_Pertolongan
            WHERE l.Id_Laporan = ?
            """;

        List<LaporanDetail> result = jdbc.query(sql, (rs, n) -> {
            String wilayah = labelWilayah(rs.getString("Jenis_Wilayah"), rs.getString("Nama_Wilayah"));
            String provinsi = rs.getString("Nama_Provinsi");
            LocalDateTime kejadian = rs.getObject("Waktu_Kejadian", LocalDateTime.class);

            String lokasi = rs.getString("Jenis_Subwilayah") + " " + rs.getString("Nama_Subwilayah")
                + ", Kecamatan " + rs.getString("Nama_Kecamatan") + ", " + wilayah
                + (provinsi == null ? "" : ", " + provinsi);

            String korban = "Belum didata";
            if (rs.getObject("Id_Data") != null) {
                korban = rs.getInt("Korban_Luka") + " luka, " + rs.getInt("Korban_Menghilang")
                    + " menghilang, " + rs.getInt("Korban_Jiwa") + " jiwa";
            }

            String pertolongan = "Belum ada";
            if (rs.getObject("Id_Pertolongan") != null) {
                List<String> bagian = new ArrayList<>();
                if (rs.getInt("Jumlah_Pakaian") > 0) bagian.add("Pakaian (" + rs.getInt("Jumlah_Pakaian") + ")");
                if (rs.getInt("Jumlah_Obat") > 0)    bagian.add("Obat (" + rs.getInt("Jumlah_Obat") + ")");
                if (rs.getInt("Jumlah_Makanan") > 0) bagian.add("Makanan (" + rs.getInt("Jumlah_Makanan") + ")");
                pertolongan = bagian.isEmpty() ? "-" : String.join(", ", bagian);
            }

            String instansi = rs.getString("Nama_Instansi");
            String deskripsi = rs.getString("Deskripsi_Laporan");

            return new LaporanDetail(
                rs.getInt("Id_Laporan"),
                rs.getString("Nama_Bencana") + " di " + wilayah,
                rs.getString("Jenis_Bencana"),
                kejadian.format(TANGGAL),
                kejadian.format(JAM),
                lokasi,
                deskripsi == null || deskripsi.isBlank() ? "-" : deskripsi,
                rs.getString("Foto_Url"),
                rs.getString("Status_Penanganan"),
                instansi == null ? "Belum ada" : instansi,
                pertolongan,
                korban,
                rs.getString("Status_Verifikasi"));
        }, id);

        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Laporan tidak ditemukan");
        }
        return result.get(0);
    }

    public List<UpdatePelapor> updateDariPelapor(int idLaporan) {
        String sql = """
            SELECT Deskripsi_Update, Waktu_Update
            FROM Update_Laporan
            WHERE Id_Laporan = ? AND NIK IS NOT NULL
            ORDER BY Waktu_Update DESC, Id_UpdateLaporan DESC
            """;
        DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", ID);
        return jdbc.query(sql, (rs, n) -> {
            String isi = rs.getString("Deskripsi_Update");
            LocalDateTime waktu = rs.getObject("Waktu_Update", LocalDateTime.class);
            return new UpdatePelapor(isi == null || isi.isBlank() ? "-" : isi, waktu.format(format));
        }, idLaporan);
    }

    // Helper Methods 
    /** "Kota" + "Bandung" -> "Kota Bandung". Nama yang sudah diawali jenis tidak digandakan. */
    private static String labelWilayah(String jenis, String nama) {
        if (jenis != null && nama != null && !nama.toLowerCase().startsWith(jenis.toLowerCase())) {
            return jenis+" " + nama;
        }
        return nama;
    }

    private static String labelVerifikasi(String status) {
        if ("Valid".equals(status)) return "Terverifikasi";
        if ("Tidak Valid".equals(status)) return "Tidak valid";
        return "Menunggu verifikasi";
    }
}