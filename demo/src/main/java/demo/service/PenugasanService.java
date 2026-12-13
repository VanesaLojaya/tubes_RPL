package demo.service;

import demo.model.StatusPenugasan;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Status penugasan petugas DITURUNKAN dari tabel Penugasan, bukan disimpan di kolom lain:
 * petugas sedang bertugas kalau ada baris Penugasan miliknya yang Waktu_Selesai-nya masih kosong.
 */
@Service
public class PenugasanService {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("'jam' HH:mm");
    private static final DateTimeFormatter TANGGAL_JAM = DateTimeFormatter.ofPattern("d MMMM yyyy, 'jam' HH:mm", ID);

    private final JdbcTemplate jdbc;
    private final LaporanService laporanService;

    public PenugasanService(JdbcTemplate jdbc, LaporanService laporanService) {
        this.jdbc = jdbc;
        this.laporanService = laporanService;
    }

    /** Penugasan yang sedang berjalan, atau null kalau petugas tidak sedang bertugas. */
    public StatusPenugasan statusPetugas(String idPetugas) {
        // kalau (secara tidak seharusnya) ada lebih dari satu yang terbuka, ambil yang terbaru
        List<Object[]> baris = jdbc.query("""
            SELECT TOP 1 Id_Laporan, Waktu_Mulai
            FROM Penugasan
            WHERE Id_Petugas = ? AND Waktu_Selesai IS NULL
            ORDER BY Waktu_Mulai DESC
            """, (rs, n) -> new Object[] {rs.getInt("Id_Laporan"), rs.getObject("Waktu_Mulai", LocalDateTime.class)},
            idPetugas);
        if (baris.isEmpty()) return null;

        int idLaporan = (Integer) baris.get(0)[0];
        LocalDateTime mulai = (LocalDateTime) baris.get(0)[1];

        String nama = laporanService.namaLengkap(idLaporan);
        boolean hariIni = mulai.toLocalDate().equals(LocalDate.now());

        return new StatusPenugasan(
            idLaporan,
            nama == null ? "Laporan #" + idLaporan : nama,
            mulai.format(hariIni ? JAM : TANGGAL_JAM));
    }
}