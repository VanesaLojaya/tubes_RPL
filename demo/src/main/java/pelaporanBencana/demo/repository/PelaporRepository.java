package pelaporanBencana.demo.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import pelaporanBencana.demo.PelaporDTO.BencanaItem;
import pelaporanBencana.demo.PelaporDTO.BeritaItem;
import pelaporanBencana.demo.PelaporDTO.KelurahanItem;
import pelaporanBencana.demo.PelaporDTO.LaporanItem;
import pelaporanBencana.demo.PelaporDTO.PagedResult;
import pelaporanBencana.demo.PelaporDTO.UpdateItem;

@Repository
public class PelaporRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public PelaporRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<LaporanItem> laporanMapper = (rs, rowNum) -> mapLaporan(rs);

    private LaporanItem mapLaporan(ResultSet rs) throws SQLException {
        Timestamp tKejadian = rs.getTimestamp("Waktu_Kejadian");
        Timestamp tLaporan = rs.getTimestamp("Waktu_Laporan");
        return new LaporanItem(
                rs.getInt("Id_Laporan"),
                rs.getString("Email"),
                rs.getString("Email"),
                rs.getInt("Id_Bencana"),
                rs.getString("Nama_Bencana"),
                rs.getString("Id_Kelurahan"),
                rs.getString("Kelurahan"),
                tKejadian != null ? tKejadian.toLocalDateTime() : null,
                tLaporan != null ? tLaporan.toLocalDateTime() : null,
                rs.getString("Status_Verifikasi"),
                rs.getString("Status_Penanganan"),
                rs.getString("Deskripsi_Laporan"),
                rs.getString("Alasan_Penolakan"),
                rs.getString("foto")
        );
    }

    // ================= 1. DYNAMIC QUERY LAPORAN + SORTING + PAGINATION =================

    public PagedResult<LaporanItem> cariLaporanDinamis(
            Integer idBencana,
            String lokasi,
            String tahunBulan,
            String keyword,
            String sortBy,
            int page,
            int size) {

        StringBuilder baseWhere = new StringBuilder(
            " FROM Laporan l " +
            " JOIN Bencana b ON l.Id_Bencana = b.Id_Bencana " +
            " JOIN Kelurahan k ON l.Id_Kelurahan = k.Id_Kelurahan " +
            " WHERE l.Status_Verifikasi <> 'Ditolak' "
        );
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (idBencana != null) {
            baseWhere.append(" AND l.Id_Bencana = :idBencana ");
            params.addValue("idBencana", idBencana);
        }

        if (lokasi != null && !lokasi.isBlank()) {
            baseWhere.append(" AND (k.Nama_Subwilayah LIKE :lokasiNama OR l.Id_Kelurahan LIKE :lokasiKode) ");
            params.addValue("lokasiNama", "%" + lokasi.trim() + "%");
            params.addValue("lokasiKode", lokasi.trim() + "%");
        }

        if (tahunBulan != null && tahunBulan.matches("\\d{4}-\\d{2}")) {
            String[] parts = tahunBulan.split("-");
            baseWhere.append(" AND YEAR(l.Waktu_Kejadian) = :tahun AND MONTH(l.Waktu_Kejadian) = :bulan ");
            params.addValue("tahun", Integer.parseInt(parts[0]));
            params.addValue("bulan", Integer.parseInt(parts[1]));
        }

        if (keyword != null && !keyword.isBlank()) {
            baseWhere.append(" AND (l.Deskripsi_Laporan LIKE :kw OR b.Nama_Bencana LIKE :kw OR k.Nama_Subwilayah LIKE :kw) ");
            params.addValue("kw", "%" + keyword.trim() + "%");
        }

        String countSql = "SELECT COUNT(*) " + baseWhere;
        Integer totalData = jdbc.queryForObject(countSql, params, Integer.class);
        int total = (totalData != null) ? totalData : 0;
        int totalPages = (int) Math.ceil((double) total / size);

        String orderClause = switch (sortBy != null ? sortBy : "terbaru") {
            case "terlama" -> " ORDER BY l.Waktu_Kejadian ASC ";
            case "jenis"   -> " ORDER BY b.Nama_Bencana ASC, l.Waktu_Kejadian DESC ";
            default        -> " ORDER BY l.Waktu_Kejadian DESC ";
        };

        int safePage = Math.max(1, page);
        int offset = (safePage - 1) * size;
        params.addValue("offset", offset);
        params.addValue("size", size);

        String dataSql = "SELECT l.Id_Laporan, l.Email, l.Id_Bencana, b.Nama_Bencana, " +
                         "l.Id_Kelurahan, k.Nama_Subwilayah AS Kelurahan, " +
                         "l.Waktu_Kejadian, l.Waktu_Laporan, l.Status_Verifikasi, " +
                         "l.Status_Penanganan, l.Deskripsi_Laporan, l.Alasan_Penolakan, l.foto " +
                         baseWhere + orderClause +
                         " OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY";

        List<LaporanItem> items = jdbc.query(dataSql, params, laporanMapper);
        return new PagedResult<>(items, safePage, Math.max(1, totalPages), total);
    }

    // ================= 2. PROFIL, RIWAYAT & LAPORAN TERBARU USER =================

    public List<LaporanItem> getLaporanByPelapor(String email) {
        String sql = "SELECT l.Id_Laporan, l.Email, l.Id_Bencana, b.Nama_Bencana, " +
                     "l.Id_Kelurahan, k.Nama_Subwilayah AS Kelurahan, " +
                     "l.Waktu_Kejadian, l.Waktu_Laporan, l.Status_Verifikasi, " +
                     "l.Status_Penanganan, l.Deskripsi_Laporan, l.Alasan_Penolakan, l.foto " +
                     "FROM Laporan l " +
                     "JOIN Bencana b ON l.Id_Bencana = b.Id_Bencana " +
                     "JOIN Kelurahan k ON l.Id_Kelurahan = k.Id_Kelurahan " +
                     "WHERE l.Email = :email ORDER BY l.Waktu_Laporan DESC";
        return jdbc.query(sql, new MapSqlParameterSource("email", email), laporanMapper);
    }

    public LaporanItem getLaporanTerbaruByPelapor(String email) {
        List<LaporanItem> list = getLaporanByPelapor(email);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<LaporanItem> getNotifikasiPelapor(String email) {
        String sql = "SELECT TOP 5 l.Id_Laporan, l.Email, l.Id_Bencana, b.Nama_Bencana, " +
                     "l.Id_Kelurahan, k.Nama_Subwilayah AS Kelurahan, " +
                     "l.Waktu_Kejadian, l.Waktu_Laporan, l.Status_Verifikasi, " +
                     "l.Status_Penanganan, l.Deskripsi_Laporan, l.Alasan_Penolakan, l.foto " +
                     "FROM Laporan l " +
                     "JOIN Bencana b ON l.Id_Bencana = b.Id_Bencana " +
                     "JOIN Kelurahan k ON l.Id_Kelurahan = k.Id_Kelurahan " +
                     "WHERE l.Email = :email AND l.Status_Verifikasi <> 'Menunggu Verifikasi' " +
                     "ORDER BY l.Waktu_Laporan DESC";
        return jdbc.query(sql, new MapSqlParameterSource("email", email), laporanMapper);
    }

    public List<BeritaItem> getBeritaTerbaru(String idWilayah, String keyword) {
        StringBuilder sql = new StringBuilder(
            "SELECT TOP 10 Id_Berita, Judul_Berita, Id_Wilayah, Isi_Berita FROM Berita WHERE 1=1 "
        );
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (idWilayah != null && !idWilayah.isBlank()) {
            sql.append(" AND Id_Wilayah = :idWilayah ");
            params.addValue("idWilayah", idWilayah.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (Judul_Berita LIKE :kw OR Isi_Berita LIKE :kw) ");
            params.addValue("kw", "%" + keyword.trim() + "%");
        }
        sql.append(" ORDER BY Id_Berita DESC");

        return jdbc.query(sql.toString(), params, (rs, rowNum) -> new BeritaItem(
                rs.getInt("Id_Berita"),
                rs.getString("Judul_Berita"),
                rs.getString("Id_Wilayah"),
                rs.getString("Isi_Berita")
        ));
    }

    // ================= 3. SIMPAN, DETAIL, EDIT & RECAP LAPORAN =================

    public List<BencanaItem> getDaftarBencana() {
        String sql = "SELECT Id_Bencana, Nama_Bencana FROM Bencana ORDER BY Nama_Bencana ASC";
        return jdbc.query(sql, (rs, rowNum) -> new BencanaItem(
                rs.getInt("Id_Bencana"),
                rs.getString("Nama_Bencana")
        ));
    }

    public List<KelurahanItem> searchKelurahan(String keyword) {
        String sql = "SELECT TOP 30 Id_Kelurahan, CONCAT(Jenis_Subwilayah, ' ', Nama_Subwilayah) AS Nama_Kelurahan " +
                     "FROM Kelurahan WHERE Nama_Subwilayah LIKE :kw ORDER BY Nama_Subwilayah ASC";
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        return jdbc.query(sql, new MapSqlParameterSource("kw", kw), (rs, rowNum) -> new KelurahanItem(
                rs.getString("Id_Kelurahan"),
                rs.getString("Nama_Kelurahan")
        ));
    }

    public void simpanLaporanDariForm(String email, String jenisAtauKategori, String inputKelurahan,
                                      LocalDateTime waktuKejadian, String deskripsiLengkap, String namaFoto) {
        int idBencana = resolveIdBencana(jenisAtauKategori);
        String idKelurahan = resolveIdKelurahan(inputKelurahan);

        String sql = "INSERT INTO Laporan (Email, Id_Bencana, Id_Kelurahan, Waktu_Kejadian, Waktu_Laporan, " +
                     "Status_Verifikasi, Status_Penanganan, Deskripsi_Laporan, foto) " +
                     "VALUES (:email, :idBencana, :idKelurahan, :waktuKejadian, SYSDATETIME(), " +
                     "'Menunggu Verifikasi', 'Belum ditangani', :deskripsi, :foto)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("email", email)
                .addValue("idBencana", idBencana)
                .addValue("idKelurahan", idKelurahan)
                .addValue("waktuKejadian", Timestamp.valueOf(waktuKejadian))
                .addValue("deskripsi", deskripsiLengkap)
                .addValue("foto", namaFoto);

        jdbc.update(sql, params);
    }

    private int resolveIdBencana(String jenis) {
        if (jenis != null && jenis.matches("\\d+")) {
            return Integer.parseInt(jenis);
        }
        String keyword = (jenis == null) ? "" : jenis.replace("_", " ").trim();
        List<Integer> ids = jdbc.queryForList(
                "SELECT TOP 1 Id_Bencana FROM Bencana WHERE Nama_Bencana LIKE :kw",
                new MapSqlParameterSource("kw", "%" + keyword + "%"),
                Integer.class
        );
        if (!ids.isEmpty()) return ids.get(0);

        // Fallback ke Id_Bencana pertama yang tersedia di database
        Integer fallback = jdbc.queryForObject(
                "SELECT TOP 1 Id_Bencana FROM Bencana ORDER BY Id_Bencana ASC",
                new MapSqlParameterSource(),
                Integer.class
        );
        return fallback != null ? fallback : 1;
    }

    private String resolveIdKelurahan(String input) {
        if (input != null && !input.isBlank()) {
            List<String> exact = jdbc.queryForList(
                    "SELECT TOP 1 Id_Kelurahan FROM Kelurahan WHERE Id_Kelurahan = :val OR Nama_Subwilayah LIKE :kw",
                    new MapSqlParameterSource()
                            .addValue("val", input.trim())
                            .addValue("kw", "%" + input.trim() + "%"),
                    String.class
            );
            if (!exact.isEmpty()) return exact.get(0);
        }
        // Fallback ke Id_Kelurahan pertama yang tersedia
        return jdbc.queryForObject(
                "SELECT TOP 1 Id_Kelurahan FROM Kelurahan ORDER BY Id_Kelurahan ASC",
                new MapSqlParameterSource(),
                String.class
        );
    }

    public LaporanItem getDetailLaporan(int idLaporan) {
        String sql = "SELECT l.Id_Laporan, l.Email, l.Id_Bencana, b.Nama_Bencana, " +
                     "l.Id_Kelurahan, k.Nama_Subwilayah AS Kelurahan, " +
                     "l.Waktu_Kejadian, l.Waktu_Laporan, l.Status_Verifikasi, " +
                     "l.Status_Penanganan, l.Deskripsi_Laporan, l.Alasan_Penolakan, l.foto " +
                     "FROM Laporan l " +
                     "JOIN Bencana b ON l.Id_Bencana = b.Id_Bencana " +
                     "JOIN Kelurahan k ON l.Id_Kelurahan = k.Id_Kelurahan " +
                     "WHERE l.Id_Laporan = :idLaporan";

        List<LaporanItem> list = jdbc.query(sql, new MapSqlParameterSource("idLaporan", idLaporan), laporanMapper);
        return list.isEmpty() ? null : list.get(0);
    }

    public void tambahUpdateLaporan(int idLaporan, String email, String deskripsiUpdate) {
        String sql = "INSERT INTO Update_Laporan (Id_Laporan, Email, Deskripsi_Update, Waktu_Update) " +
                     "VALUES (:idLaporan, :email, :deskripsiUpdate, SYSDATETIME())";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idLaporan", idLaporan)
                .addValue("email", email)
                .addValue("deskripsiUpdate", deskripsiUpdate);

        jdbc.update(sql, params);
    }

    public List<UpdateItem> getRecapUpdateLaporan(int idLaporan) {
        String sql = "SELECT u.id_UpdateLaporan, u.Email, u.Deskripsi_Update, u.Waktu_Update, " +
                     "i.Nama_Instansi " +
                     "FROM Update_Laporan u " +
                     "LEFT JOIN Instansi_Pembantu i ON u.Id_Instansi = i.Id_Instansi " +
                     "WHERE u.Id_Laporan = :idLaporan ORDER BY u.Waktu_Update ASC";

        return jdbc.query(sql, new MapSqlParameterSource("idLaporan", idLaporan), (rs, rowNum) -> {
            Timestamp tUpdate = rs.getTimestamp("Waktu_Update");
            return new UpdateItem(
                    rs.getInt("id_UpdateLaporan"),
                    rs.getString("Email"),
                    rs.getString("Deskripsi_Update"),
                    tUpdate != null ? tUpdate.toLocalDateTime() : null,
                    rs.getString("Nama_Instansi")
            );
        });
    }
}