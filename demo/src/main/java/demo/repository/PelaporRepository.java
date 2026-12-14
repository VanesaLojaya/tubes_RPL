package demo.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import demo.PelaporanDTO;
import demo.PelaporanDTO.BencanaItem;
import demo.PelaporanDTO.BeritaItem;
import demo.PelaporanDTO.KelurahanItem;
import demo.PelaporanDTO.LaporanItem;
import demo.PelaporanDTO.PagedResult;
import demo.PelaporanDTO.UpdateItem;

@Repository
public class PelaporRepository {

    private static final String BASE_SELECT_LAPORAN =
            "SELECT l.Id_Laporan, l.Email, p.Nama AS Nama_Pelapor, " +
            "l.Id_Bencana, b.Nama_Bencana, l.Id_Kelurahan, k.Nama_Subwilayah AS Kelurahan, " +
            "w.Nama_Wilayah AS Wilayah, pr.Nama_Provinsi AS Provinsi, " +
            "l.Waktu_Kejadian, l.Waktu_Laporan, l.Status_Verifikasi, " +
            "l.Status_Penanganan, l.Deskripsi_Laporan, l.Alasan_Penolakan, l.foto " +
            "FROM Laporan l " +
            "LEFT JOIN Pelapor p ON l.Email = p.Email " +
            "JOIN Bencana b ON l.Id_Bencana = b.Id_Bencana " +
            "JOIN Kelurahan k ON l.Id_Kelurahan = k.Id_Kelurahan " +
            "LEFT JOIN Kecamatan kc ON k.Id_Kecamatan = kc.Id_Kecamatan " +
            "LEFT JOIN Wilayah w ON kc.Id_Wilayah = w.Id_Wilayah " +
            "LEFT JOIN Provinsi pr ON w.Id_Provinsi = pr.Id_Provinsi ";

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
                rs.getString("Nama_Pelapor"),
                rs.getInt("Id_Bencana"),
                rs.getString("Nama_Bencana"),
                rs.getString("Id_Kelurahan"),
                rs.getString("Kelurahan"),
                rs.getString("Wilayah"),
                rs.getString("Provinsi"),
                tKejadian != null ? tKejadian.toLocalDateTime() : null,
                tLaporan != null ? tLaporan.toLocalDateTime() : null,
                rs.getString("Status_Verifikasi"),
                rs.getString("Status_Penanganan"),
                rs.getString("Deskripsi_Laporan"),
                rs.getString("Alasan_Penolakan"),
                rs.getString("foto")
        );
    }

    // ==========================================================================================================================================================
    // menampilkan seluruh laporann

    public PagedResult<LaporanItem> cariLaporanDinamis(
        Integer idBencana, String lokasi, String tahunBulan, String keyword,
        String sortBy, int page, int size) {

        StringBuilder baseWhere = new StringBuilder(
            " FROM Laporan l " +
            " LEFT JOIN Pelapor p ON l.Email = p.Email " +
            " JOIN Bencana b ON l.Id_Bencana = b.Id_Bencana " +
            " JOIN Kelurahan k ON l.Id_Kelurahan = k.Id_Kelurahan " +
            " LEFT JOIN Kecamatan kc ON k.Id_Kecamatan = kc.Id_Kecamatan " +
            " LEFT JOIN Wilayah w ON kc.Id_Wilayah = w.Id_Wilayah " +
            " LEFT JOIN Provinsi pr ON w.Id_Provinsi = pr.Id_Provinsi " +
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

        Integer totalData = jdbc.queryForObject("SELECT COUNT(*) " + baseWhere, params, Integer.class);
        int total = (totalData != null) ? totalData : 0;
        int totalPages = (int) Math.ceil((double) total / size);

        String orderClause = switch (sortBy != null ? sortBy : "terbaru") {
            case "terlama" -> " ORDER BY l.Waktu_Kejadian ASC ";
            case "jenis"   -> " ORDER BY b.Nama_Bencana ASC, l.Waktu_Kejadian DESC ";
            default        -> " ORDER BY l.Waktu_Kejadian DESC ";
        };

        int safePage = Math.max(1, page);
        params.addValue("offset", (safePage - 1) * size);
        params.addValue("size", size);

        String dataSql = "SELECT l.Id_Laporan, l.Email, p.Nama AS Nama_Pelapor, " +
                         "l.Id_Bencana, b.Nama_Bencana, l.Id_Kelurahan, k.Nama_Subwilayah AS Kelurahan, " +
                         "w.Nama_Wilayah AS Wilayah, pr.Nama_Provinsi AS Provinsi, " +
                         "l.Waktu_Kejadian, l.Waktu_Laporan, l.Status_Verifikasi, " +
                         "l.Status_Penanganan, l.Deskripsi_Laporan, l.Alasan_Penolakan, l.foto " +
                         baseWhere + orderClause + " OFFSET :offset ROWS FETCH NEXT :size ROWS ONLY";

        List<LaporanItem> items = jdbc.query(dataSql, params, laporanMapper);
        return new PagedResult<>(items, safePage, Math.max(1, totalPages), total);
    }

    // ===========================================================================================================================================================
    // untuk page arsip hanya laporan valid

    public List<LaporanItem> getArsipTerverifikasi() {
        String sql = BASE_SELECT_LAPORAN + " WHERE l.Status_Verifikasi = 'Valid' ORDER BY l.Waktu_Kejadian DESC";
        return jdbc.query(sql, new MapSqlParameterSource(), laporanMapper);
    }

    // ============================================================================================================================================================
    // laporan by pelapor itu sendiri

    public List<LaporanItem> getLaporanByPelapor(String email) {
        String sql = BASE_SELECT_LAPORAN + " WHERE l.Email = :email ORDER BY l.Waktu_Laporan DESC";
        return jdbc.query(sql, new MapSqlParameterSource("email", email), laporanMapper);
    }

    public LaporanItem getLaporanTerbaruByPelapor(String email) {
        List<LaporanItem> list = getLaporanByPelapor(email);
        return list.isEmpty() ? null : list.get(0);
    }

    //==============================================================================================================================================================
    // 

    public List<LaporanItem> getNotifikasiPelapor(String email) {
        String sql = BASE_SELECT_LAPORAN + " WHERE l.Email = :email AND l.Status_Verifikasi <> 'Menunggu Verifikasi' " +
                     " ORDER BY l.Waktu_Laporan DESC";
        
                     return jdbc.query(sql, new MapSqlParameterSource("email", email), laporanMapper);
    }

    // =============================================================================================================================================================
    // Menampilkan semua berita 

    public List<BeritaItem> getBeritaTerbaru(String idWilayah, String keyword) {
        StringBuilder sql = new StringBuilder(
            "SELECT br.Id_Berita, br.Judul_Berita, br.Id_Wilayah, " +
            "w.Nama_Wilayah AS Wilayah, pr.Nama_Provinsi AS Provinsi " +
            "FROM Berita br " +
            "LEFT JOIN Wilayah w ON br.Id_Wilayah = w.Id_Wilayah " +
            "LEFT JOIN Provinsi pr ON w.Id_Provinsi = pr.Id_Provinsi WHERE 1=1 "
        );
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (idWilayah != null && !idWilayah.isBlank()) {
            sql.append(" AND (br.Id_Wilayah = :idWilayah OR w.Nama_Wilayah = :idWilayah) ");
            params.addValue("idWilayah", idWilayah.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND br.Judul_Berita LIKE :kw ");
            params.addValue("kw", "%" + keyword.trim() + "%");
        }
        sql.append(" ORDER BY br.Id_Berita DESC");

        return jdbc.query(sql.toString(), params, (rs, rowNum) -> new BeritaItem(
                rs.getInt("Id_Berita"), rs.getString("Judul_Berita"), rs.getString("Id_Wilayah"),
                rs.getString("Wilayah"), rs.getString("Provinsi"), null ));
    }

    public BeritaItem getDetailBerita(int idBerita) {
        String sql = "SELECT br.Id_Berita, br.Judul_Berita, br.Id_Wilayah, " +
                    "w.Nama_Wilayah AS Wilayah, pr.Nama_Provinsi AS Provinsi " +
                    "FROM Berita br " +
                    "LEFT JOIN Wilayah w ON br.Id_Wilayah = w.Id_Wilayah " +
                    "LEFT JOIN Provinsi pr ON w.Id_Provinsi = pr.Id_Provinsi " +
                    "WHERE br.Id_Berita = :idBerita";
        List<BeritaItem> list = jdbc.query(sql, new MapSqlParameterSource("idBerita", idBerita),
                (rs, rowNum) -> new BeritaItem(
                        rs.getInt("Id_Berita"), rs.getString("Judul_Berita"), rs.getString("Id_Wilayah"),
                        rs.getString("Wilayah"), rs.getString("Provinsi"), null));
        
        return list.isEmpty() ? null : list.get(0);
    }

    // =============================================================================================================================================================
    // dropdown bencana, wilayahn
    public List<BencanaItem> getDaftarBencana() {
        return jdbc.query("SELECT Id_Bencana, Nama_Bencana FROM Bencana ORDER BY Nama_Bencana ASC",
                (rs, rowNum) -> new BencanaItem(rs.getInt("Id_Bencana"), rs.getString("Nama_Bencana")));
    }

    public List<BencanaItem> getDaftarBencanaAlam() {
    return jdbc.query("SELECT Id_Bencana, Nama_Bencana FROM Bencana WHERE Nama_Bencana NOT LIKE '%MBG%' ORDER BY Nama_Bencana ASC",
            (rs, rowNum) -> new BencanaItem(rs.getInt("Id_Bencana"), rs.getString("Nama_Bencana")));
    }

    public List<String> getDaftarNamaBencana() {
        return jdbc.queryForList("SELECT DISTINCT Nama_Bencana FROM Bencana ORDER BY Nama_Bencana ASC",
                                new MapSqlParameterSource(), String.class);
    }

    public List<String> getDaftarProvinsi() {
        return jdbc.queryForList("SELECT DISTINCT Nama_Provinsi FROM Provinsi ORDER BY Nama_Provinsi ASC",
                                new MapSqlParameterSource(), String.class);
    }

    public List<String> getDaftarWilayah() {
        return jdbc.queryForList("SELECT DISTINCT Nama_Wilayah FROM Wilayah ORDER BY Nama_Wilayah ASC",
                                new MapSqlParameterSource(), String.class);
    }

    public List<PelaporanDTO.KelurahanWilayahOption> getDaftarKelurahanDenganKabupaten() {
        String sql = "SELECT DISTINCT k.Nama_Subwilayah, w.Nama_Wilayah " +
                    "FROM Kelurahan k " +
                    "JOIN Kecamatan kc ON k.Id_Kecamatan = kc.Id_Kecamatan " +
                    "JOIN Wilayah w ON kc.Id_Wilayah = w.Id_Wilayah " +
                    "ORDER BY k.Nama_Subwilayah ASC";
        
                    return jdbc.query(sql, (rs, rowNum) -> new PelaporanDTO.KelurahanWilayahOption(
                            rs.getString("Nama_Subwilayah").trim(), rs.getString("Nama_Wilayah").trim()
                    ));
    }

    public List<KelurahanItem> searchKelurahan(String keyword) {
        
        String sql = "SELECT TOP 30 Id_Kelurahan, Nama_Subwilayah, Jenis_Subwilayah " +
                     "FROM Kelurahan WHERE Nama_Subwilayah LIKE :kw ORDER BY Nama_Subwilayah ASC";
                    
        String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        
        return jdbc.query(sql, new MapSqlParameterSource("kw", kw),
                (rs, rowNum) -> new KelurahanItem(
                        rs.getString("Id_Kelurahan").trim(), rs.getString("Nama_Subwilayah").trim(),
                        rs.getString("Jenis_Subwilayah") != null ? rs.getString("Jenis_Subwilayah").trim() : ""
        ));
    }

    @Transactional
    public void simpanLaporanDariForm(String email, String jenisAtauKategori, String inputKelurahan,
                                    LocalDateTime waktuKejadian, String deskripsiLengkap, String namaFoto,
                                    int korbanLuka, int korbanHilang, int korbanMeninggal) {
        int idBencana = resolveIdBencana(jenisAtauKategori);
        String idKelurahan = resolveIdKelurahan(inputKelurahan);

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.getJdbcOperations().update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Data_Korban (Korban_Luka, Korban_Menghilang, Korban_Jiwa) VALUES (?, ?, ?)",Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, korbanLuka);
            ps.setInt(2, korbanHilang);
            ps.setInt(3, korbanMeninggal);
            return ps;
        }, keyHolder);

        Integer idData = keyHolder.getKey() != null ? keyHolder.getKey().intValue() : null;

        String sql = "INSERT INTO Laporan (Email, Id_Bencana, Id_Kelurahan, Id_Data, Waktu_Kejadian, Waktu_Laporan, " +
                    "Status_Verifikasi, Status_Penanganan, Deskripsi_Laporan, foto) " +
                    "VALUES (:email, :idBencana, :idKelurahan, :idData, :waktuKejadian, SYSDATETIME(), " +
                    "'Menunggu Verifikasi', 'Belum ditangani', :deskripsi, :foto)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("email", email) .addValue("idBencana", idBencana)
                .addValue("idKelurahan", idKelurahan) .addValue("idData", idData)
                .addValue("waktuKejadian", Timestamp.valueOf(waktuKejadian))
                .addValue("deskripsi", deskripsiLengkap) .addValue("foto", namaFoto);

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

        Integer fallback = jdbc.queryForObject(
                "SELECT TOP 1 Id_Bencana FROM Bencana ORDER BY Id_Bencana ASC",
                new MapSqlParameterSource(),
                Integer.class
        );
        
        return fallback != null ? fallback : 1;
    }

    private String resolveIdKelurahan(String input) {
        
        if (input != null && !input.isBlank()) {
            // Mengubah format JS "lebak_gede" menjadi "lebak gede" agar cocok dengan DB
            String bersih = input.replace("_", " ").trim();
            List<String> exact = jdbc.queryForList(
                    "SELECT TOP 1 Id_Kelurahan FROM Kelurahan WHERE Id_Kelurahan = :raw OR Nama_Subwilayah LIKE :kw",
                    new MapSqlParameterSource()
                            .addValue("raw", input.trim())
                            .addValue("kw", "%" + bersih + "%"),
                    String.class
            );
            if (!exact.isEmpty()) return exact.get(0);
        }
        return jdbc.queryForObject("SELECT TOP 1 Id_Kelurahan FROM Kelurahan ORDER BY Id_Kelurahan ASC",
                                new MapSqlParameterSource(),String.class
        );
    }

    public LaporanItem getDetailLaporan(int idLaporan) {
        String sql = BASE_SELECT_LAPORAN + " WHERE l.Id_Laporan = :idLaporan";
        List<LaporanItem> list = jdbc.query(sql, new MapSqlParameterSource("idLaporan", idLaporan), laporanMapper);
        
        return list.isEmpty() ? null : list.get(0);
    }

    @Transactional
    public void tambahUpdateLaporan(int idLaporan, String email, int luka, int hilang, int meninggal,
                                    String deskripsiUpdate) {
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.getJdbcOperations().update(con -> {
            PreparedStatement ps = con.prepareStatement("INSERT INTO Data_Korban (Korban_Luka, Korban_Menghilang, Korban_Jiwa)"+
            "VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, luka);
            ps.setInt(2, hilang);
            ps.setInt(3, meninggal);
            
            return ps;
        }, keyHolder);

        Integer idData = keyHolder.getKey() != null ? keyHolder.getKey().intValue() : null;

        String sql = "INSERT INTO Update_Laporan (Id_Laporan, Id_Data, Email, Deskripsi_Update, Waktu_Update) " +
                     "VALUES (:idLaporan, :idData, :email, :deskripsiUpdate, SYSDATETIME())";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idLaporan", idLaporan)
                .addValue("idData", idData)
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

        return jdbc.query(sql, new MapSqlParameterSource("idLaporan", idLaporan), 
                    (rs, rowNum) -> {Timestamp tUpdate = rs.getTimestamp("Waktu_Update");
            
        return new UpdateItem(
            rs.getInt("id_UpdateLaporan"),
            rs.getString("Email"),
            rs.getString("Deskripsi_Update"),
            tUpdate != null ? tUpdate.toLocalDateTime() : null,
            rs.getString("Nama_Instansi")
            );
        });
    }

    // ===========================================================================
    //  Dropdoqn wilayah

    public List<PelaporanDTO.ProvinsiItem> GetSemuaProvinsi(){

        String sql = "SELECT * from Provinsi ORDER BY Nama_Provinsi ASC";
        
        return jdbc.query(sql, (rs, rowNum) -> new PelaporanDTO.ProvinsiItem(
                rs.getString("Id_Provinsi").trim(),
                rs.getString("Nama_Provinsi").trim()
        ));
    }

    public List<PelaporanDTO.WilayahItem> GetWilayahByProvinsi(String idProvinsi) {
        String sql = "SELECT Id_Wilayah, Nama_Wilayah, Jenis_Wilayah FROM Wilayah " +
                    "WHERE Id_Provinsi = :idProvinsi ORDER BY Nama_Wilayah ASC";
    
        return jdbc.query(sql, new MapSqlParameterSource("idProvinsi", idProvinsi.trim()),
                (rs, rowNum) -> new PelaporanDTO.WilayahItem(
                        rs.getString("Id_Wilayah").trim(),
                        rs.getString("Nama_Wilayah").trim(),
                        rs.getString("Jenis_Wilayah") != null ? rs.getString("Jenis_Wilayah").trim() : ""
                ));
    }

    public List<PelaporanDTO.KecamatanItem> GetKecamatanByWilayah(String idWilayah) {
        String sql = "SELECT Id_Kecamatan, Nama_Kecamatan FROM Kecamatan " +
                     "WHERE Id_Wilayah = :idWilayah ORDER BY Nama_Kecamatan ASC";
        return jdbc.query(sql, new MapSqlParameterSource("idWilayah", idWilayah.trim()),
                (rs, rowNum) -> new PelaporanDTO.KecamatanItem(
                        rs.getString("Id_Kecamatan").trim(),
                        rs.getString("Nama_Kecamatan").trim()
                ));
    }

    public List<PelaporanDTO.KelurahanItem> GetKelurahanByKecamatan(String idKecamatan) {
        String sql = "SELECT Id_Kelurahan, Nama_Subwilayah, Jenis_Subwilayah " +
                     "FROM Kelurahan WHERE Id_Kecamatan = :idKecamatan ORDER BY Nama_Subwilayah ASC";
        return jdbc.query(sql, new MapSqlParameterSource("idKecamatan", idKecamatan.trim()),
                (rs, rowNum) -> new PelaporanDTO.KelurahanItem(
                        rs.getString("Id_Kelurahan").trim(),
                        rs.getString("Nama_Subwilayah").trim(),
                        rs.getString("Jenis_Subwilayah") != null ? rs.getString("Jenis_Subwilayah").trim() : ""
                ));
    }

    public List<PelaporanDTO.WilayahProvinsiOption> getDaftarWilayahDenganProvinsi() {
        String sql = "SELECT DISTINCT w.Nama_Wilayah, pr.Nama_Provinsi " +
                    "FROM Wilayah w JOIN Provinsi pr ON w.Id_Provinsi = pr.Id_Provinsi " +
                    "ORDER BY w.Nama_Wilayah ASC";
        
        return jdbc.query(sql, (rs, rowNum) -> new PelaporanDTO.WilayahProvinsiOption(
                rs.getString("Nama_Wilayah").trim(),
                rs.getString("Nama_Provinsi").trim()
        ));
    }

    public List<LaporanItem> cariArsipDinamis(
        Integer bulan, Integer tahun, String provinsi,
        String wilayah, String kelurahan, String bencana) {

        StringBuilder sql = new StringBuilder(
            BASE_SELECT_LAPORAN + " WHERE l.Status_Verifikasi = 'Valid' "
        );
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (bulan != null) {
            sql.append(" AND MONTH(l.Waktu_Kejadian) = :bulan ");
            params.addValue("bulan", bulan);
        }
        if (tahun != null) {
            sql.append(" AND YEAR(l.Waktu_Kejadian) = :tahun ");
            params.addValue("tahun", tahun);
        }
        if (provinsi != null && !provinsi.isBlank() && !"all".equalsIgnoreCase(provinsi)) {
            sql.append(" AND pr.Nama_Provinsi = :provinsi ");
            params.addValue("provinsi", provinsi.trim());
        }
        if (wilayah != null && !wilayah.isBlank() && !"all".equalsIgnoreCase(wilayah)) {
            sql.append(" AND w.Nama_Wilayah = :wilayah ");
            params.addValue("wilayah", wilayah.trim());
        }
        if (kelurahan != null && !kelurahan.isBlank() && !"all".equalsIgnoreCase(kelurahan)) {
            sql.append(" AND k.Nama_Subwilayah = :kelurahan ");
            params.addValue("kelurahan", kelurahan.trim());
        }
        if (bencana != null && !bencana.isBlank() && !"all".equalsIgnoreCase(bencana)) {
            sql.append(" AND b.Nama_Bencana = :bencana ");
            params.addValue("bencana", bencana.trim());
        }

        sql.append(" ORDER BY l.Waktu_Kejadian DESC ");
        return jdbc.query(sql.toString(), params, laporanMapper);
    }
}