package pelaporanBencana.demo; // Sesuaikan dengan package Anda

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class PelaporDTO {

    private static final DateTimeFormatter FMT_WAKTU_SINGKAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FMT_TANGGAL =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FMT_JAM =
            DateTimeFormatter.ofPattern("HH:mm 'WIB'", Locale.forLanguageTag("id-ID"));

    public record LaporanItem(
            int idLaporan,
            String email,
            String namaAsliPelapor,
            int idBencana,
            String namaBencana,
            String idKelurahan,
            String kelurahan,
            LocalDateTime waktuKejadian,
            LocalDateTime waktuLaporan,
            String statusVerifikasi,
            String statusPenanganan,
            String deskripsiLaporan,
            String alasanPenolakan,
            String foto
    ) {
        // --- ID ---
        public int getId() {
            return idLaporan;
        }

        // --- Nama Pelapor (dashboard.html, profilPelapor.html, laporan.html) ---
        public String getNamaPelapor() {
            return (namaAsliPelapor != null && !namaAsliPelapor.isBlank()) ? namaAsliPelapor : email;
        }

        public String getPelaporNama() {
            return getNamaPelapor();
        }

        // --- Judul & Jenis Bencana ---
        public String getJudulBencana() {
            return namaBencana + " - " + kelurahan;
        }

        public String getJudul() {
            return getJudulBencana();
        }

        public String getJenisBencana() {
            return namaBencana;
        }

        // --- Wilayah & Lokasi ---
        public String getLokasi() {
            return kelurahan;
        }

        public String getWilayah() {
            return kelurahan;
        }

        public String getWilayahBencana() {
            return kelurahan;
        }

        public String getWilayahWaktu() {
            String tgl = waktuKejadian != null ? waktuKejadian.format(FMT_WAKTU_SINGKAT) : "-";
            return kelurahan + " (" + tgl + ")";
        }

        // --- Tanggal & Waktu ---
        public String getWaktu() {
            if (waktuKejadian == null) return "-";
            return waktuKejadian.format(FMT_JAM);
        }

        public String getTanggal() {
            if (waktuKejadian == null) return "-";
            return waktuKejadian.format(FMT_TANGGAL);
        }

        // --- Status (Aktif / Nonaktif / Penanganan) ---
        public boolean isAktif() {
            return !"Selesai".equalsIgnoreCase(statusPenanganan)
                && !"Ditolak".equalsIgnoreCase(statusVerifikasi);
        }

        public String getStatusAktif() {
            return isAktif() ? "Aktif" : "Nonaktif";
        }

        public String getStatus() {
            return isAktif() ? "aktif" : "nonaktif";
        }

        // --- Deskripsi & Catatan ---
        public String getDeskripsi() {
            return deskripsiLaporan;
        }

        public String getCatatanTambahan() {
            if (alasanPenolakan != null && !alasanPenolakan.isBlank()) {
                return "Alasan Penolakan: " + alasanPenolakan;
            }
            return "Status Penanganan: " + statusPenanganan;
        }

        // --- Gambar & Icon ---
        public String getFotoUrl() {
            if (foto == null || foto.isBlank()) return null;
            if (foto.startsWith("http") || foto.startsWith("/")) return foto;
            return "/uploads/laporan/" + foto;
        }

        public String getGambarUrl() {
            return getFotoUrl();
        }

        public String getIconUrl() {
            if (namaBencana == null) return "/assets/house-on-fire.png";
            String lower = namaBencana.toLowerCase();
            if (lower.contains("mbg") || lower.contains("keracunan")) return "/assets/vomit.png";
            return "/assets/disaster.png";
        }
    }

    public record BeritaItem(
            int idBerita,
            String judulBerita,
            String idWilayah,
            String isiBerita
    ) {}

    public record BencanaItem(
            int idBencana,
            String namaBencana
    ) {}

    public record KelurahanItem(
            String idKelurahan,
            String namaKelurahan
    ) {}

    public record UpdateItem(
            int idUpdateLaporan,
            String email,
            String deskripsiUpdate,
            LocalDateTime waktuUpdate,
            String namaInstansi
    ) {}

    public record PagedResult<T>(
            List<T> items,
            int currentPage,
            int totalPages,
            int totalData
    ) {}
}