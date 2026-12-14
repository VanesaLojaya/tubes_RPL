package demo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PelaporanDTO {


    private static final DateTimeFormatter FMT_WAKTU_SINGKAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FMT_TANGGAL =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FMT_JAM =
            DateTimeFormatter.ofPattern("HH:mm 'WIB'", Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter FMT_ISO_DATE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FMT_ISO_TIME =
            DateTimeFormatter.ofPattern("HH:mm");

    public record LaporanItem(
            int idLaporan, String email, String namaAsliPelapor, int idBencana, String namaBencana,
            String idKelurahan, String kelurahan, String wilayah, String provinsi, LocalDateTime waktuKejadian,
            LocalDateTime waktuLaporan,String statusVerifikasi, String statusPenanganan, String deskripsiLaporan,
            String alasanPenolakan, String foto) {

        public int getId() { return idLaporan; }

        public String getNamaPelapor() {
            return (namaAsliPelapor != null && !namaAsliPelapor.isBlank()) ? namaAsliPelapor : email;
        }

        public String getPelaporNama() { return getNamaPelapor(); }
        public String getJudulBencana() { return namaBencana + " - " + kelurahan; }
        public String getJudul() { return getJudulBencana(); }
        public String getJenisBencana() { return namaBencana; }

        // ==============================================================================
        // Wilayah dipakai (dashboard.html, arsipLaporan.html, laporan.html)
        
        public String getLokasi() { return kelurahan; }
        public String getWilayahBencana() { return kelurahan; }
        public String getKelurahan() { return kelurahan; }
        public String getWilayah() { return wilayah != null ? wilayah : ""; }
        public String getKabupaten(){ return getWilayah();}
        public String getProvinsi() { return provinsi != null ? provinsi : ""; }

        public String getWilayahWaktu() {
            String tgl = waktuKejadian != null ? waktuKejadian.format(FMT_WAKTU_SINGKAT) : "-";
            return kelurahan + " (" + tgl + ")";
        }

        // =============================================================================
        // Waktu & Tanggal dipakai (dashboard.html, arsipLaporan.html, updateLaporan.html) ---
        public String getWaktu() {
            return waktuKejadian != null ? waktuKejadian.format(FMT_JAM) : "-";
        }

        public String getTanggal() {
            return waktuKejadian != null ? waktuKejadian.format(FMT_TANGGAL) : "-";
        }

        public String getBulan() {
            return waktuKejadian != null ? String.valueOf(waktuKejadian.getMonthValue()) : "";
        }

        public String getTahun() {
            return waktuKejadian != null ? String.valueOf(waktuKejadian.getYear()) : "";
        }

        public String getTanggalIso() {
            return waktuKejadian != null ? waktuKejadian.format(FMT_ISO_DATE) : "";
        }

        public String getJamIso() {
            return waktuKejadian != null ? waktuKejadian.format(FMT_ISO_TIME) : "";
        }

        // ====================================================================================
        // Status (menyesuaikan dengan HTML/JS)

        public String getStatusVerifikasi() {
            if ("Valid".equalsIgnoreCase(statusVerifikasi)) return "Terverifikasi";
            if ("Menunggu Verifikasi".equalsIgnoreCase(statusVerifikasi)) return "Sedang Diverifikasi";
            return statusVerifikasi;
        }

        public boolean isAktif() {
            return !"Selesai".equalsIgnoreCase(statusPenanganan)
                && !"Ditolak".equalsIgnoreCase(statusVerifikasi);
        }

        public String getStatusAktif() { return isAktif() ? "Aktif" : "Nonaktif"; }
        public String getStatus() { return isAktif() ? "aktif" : "nonaktif"; }

        // ===================================================================================
        // Deskripsi & Ekstraksi Data Korban/Pertolongan untuk updateLaporan

        public String getDeskripsi() { return deskripsiLaporan; }

        public String getCatatanTambahan() {
            if (alasanPenolakan != null && !alasanPenolakan.isBlank()) {
                return "Alasan Penolakan: " + alasanPenolakan;
            }
            return "Status Penanganan: " + statusPenanganan;
        }

        public String getPertolongan() {
            if (deskripsiLaporan == null) return "";
            Matcher m = Pattern.compile("Pertolongan(?: dibutuhkan)?:\\s*([^.]+)").matcher(deskripsiLaporan);
            return m.find() ? m.group(1).trim() : "";
        }

        public Integer getKorbanTerluka() { return ekstrakAngka("Terluka:\\s*(\\d+)"); }
        public Integer getKorbanHilang() { return ekstrakAngka("Hilang:\\s*(\\d+)"); }
        public Integer getKorbanMeninggal() { return ekstrakAngka("Meninggal:\\s*(\\d+)"); }

        private Integer ekstrakAngka(String regex) {
            if (deskripsiLaporan == null) return 0;
            Matcher m = Pattern.compile(regex).matcher(deskripsiLaporan);
            return m.find() ? Integer.parseInt(m.group(1)) : 0;
        }

        // ==========================================================================
        // Foto & Icon
        
        public String getFotoUrl() {
            if (foto == null || foto.isBlank()) return null;
            if (foto.startsWith("http") || foto.startsWith("/")) return foto;
            return "/uploads/laporan/" + foto;
        }

        public String getGambarUrl() { return getFotoUrl(); }

        public String getIconUrl() {
            if (namaBencana == null) return "/assets/house-on-fire.png";
            String lower = namaBencana.toLowerCase();
            if (lower.contains("mbg") || lower.contains("keracunan")) return "/assets/vomit.png";
            return "/assets/disaster.png";
        }
    }

    public record BeritaItem(int idBerita, String judulBerita, String idWilayah,
                            String wilayah, String provinsi, String isiBerita) {

        public int getId() { return idBerita; }
        public String getJudulBerita() { return judulBerita; }
        public String getIsiBerita() { return isiBerita; }
        public String getKabupaten(){ return wilayah != null ? wilayah : "";}           // penyesuaian frontend
        public String getWilayahKabupaten(){ return wilayah;}                           // penyesuaian frontend
        public String getProvinsi() { return provinsi != null ? provinsi : ""; }
        public String getKelurahan() { return ""; }
        public String getNamaPetugas() { return null; }                                 //penyesuaian frontend
        public String getGambarUrl() { return null; }                                   // penyesuaian frontend
    }

    public record BencanaItem(int idBencana, String namaBencana) {
        
        public String getNama(){return namaBencana;}
        public int getId(){return idBencana;}
    }

    public record ProvinsiItem(String idProvinsi, String namaProvinsi) {
        
        public String getNama(){return namaProvinsi;}
        public String getId(){return idProvinsi;}
    }

    public record WilayahProvinsiOption(String nama, String provinsi){}
    public record KelurahanWilayahOption(String nama, String kabupaten){}
    
    
    public record WilayahItem(String idWilayah, String namaWilayah, String JenisWilayah){
        
        public String getNama(){return namaWilayah;}
        public String getId(){return idWilayah;}
        public String getNamaWilayahLengkap() { 
            return JenisWilayah + " " + namaWilayah; 
        }
    }
    
    public record KecamatanItem(String idKecamatan, String namaKecamatan) {
        
        public String getNama(){return namaKecamatan;}
        public String getId(){return idKecamatan;}
    }
    
    public record KelurahanItem(String idKelurahan, String namaKelurahan, String jenisSubwilayah) {
        
        public String getNama(){return namaKelurahan;}
        public String getId(){return idKelurahan;}
        public String getNamaKelurahanLengkap(){
            return jenisSubwilayah +" "+ namaKelurahan;
        }
    }
    
    public record UpdateItem(int idUpdateLaporan, String email, String deskripsiUpdate, LocalDateTime waktuUpdate, String namaInstansi) {}
    
    public record PagedResult<T>(List<T> items, int currentPage, int totalPages, int totalData) {}
    
}