package pelaporanBencana.demo.controller;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pelaporanBencana.demo.AuthUser;
import pelaporanBencana.demo.PelaporanDTO;
// import pelaporanBencana.demo.PelaporanDTO.ProvinsiItem;
// import pelaporanBencana.demo.PelaporanDTO.WilayahItem;
// import pelaporanBencana.demo.PelaporanDTO.KecamatanItem;
import pelaporanBencana.demo.PelaporanDTO.KelurahanItem;
import pelaporanBencana.demo.PelaporanDTO.LaporanItem;
import pelaporanBencana.demo.PelaporanDTO.PagedResult;
import pelaporanBencana.demo.repository.PelaporRepository;

@Controller
@RequestMapping("/pelapor")
public class PelaporController {

    private static final String UPLOAD_DIR = "uploads/laporan";
    private final PelaporRepository pelaporRepo;

    public PelaporController(PelaporRepository pelaporRepo) {
        this.pelaporRepo = pelaporRepo;
    }

    @ModelAttribute
    public void populateGlobalNavbar(HttpSession session, Model model) {
        AuthUser user = (AuthUser) session.getAttribute("loggedInUser");
        if (user != null && "pelapor".equalsIgnoreCase(user.getRole())) {
            model.addAttribute("user", user);
            List<LaporanItem> notifList = pelaporRepo.getNotifikasiPelapor(user.getEmail());
            model.addAttribute("notifList", notifList);
            model.addAttribute("hasUnreadNotif", !notifList.isEmpty());
        } else {
            model.addAttribute("hasUnreadNotif", false);
        }
    }

    // ===================================================================== 
    // Dashboard

    @GetMapping("/dashboard")
    public String dashboardPelapor(
            @RequestParam(required = false) Integer idBencana,
            @RequestParam(required = false) String lokasi,
            @RequestParam(required = false) String tahunBulan,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "terbaru") String sort,
            @RequestParam(defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        model.addAttribute("laporanTerbaru", pelaporRepo.getLaporanTerbaruByPelapor(user.getEmail()));

        PagedResult<LaporanItem> hasilLaporan = pelaporRepo.cariLaporanDinamis(
                idBencana, lokasi, tahunBulan, keyword, sort, page, 6);

        model.addAttribute("daftarLaporan", hasilLaporan.items());
        model.addAttribute("currentPage", hasilLaporan.currentPage());
        model.addAttribute("totalPages", hasilLaporan.totalPages());
        model.addAttribute("totalData", hasilLaporan.totalData());
        model.addAttribute("daftarBerita", pelaporRepo.getBeritaTerbaru(user.getWilayah(), keyword));
        model.addAttribute("daftarBencana", pelaporRepo.getDaftarBencana());

        return "Pelapor/dashboard/dashboard";
    }

    // =========================================================================
    // Arsip Laporan

    @GetMapping("/arsipLaporan")
    public String arsipLaporan(
        @RequestParam(required = false) Integer bulan,
        @RequestParam(required = false) Integer tahun,
        @RequestParam(defaultValue = "all") String provinsi,
        @RequestParam(defaultValue = "all") String wilayah,
        @RequestParam(defaultValue = "all") String kabupaten,
        @RequestParam(defaultValue = "all") String kelurahan,
        @RequestParam(defaultValue = "all") String bencana,
        HttpSession session, Model model) {
        if (getLoggedInPelapor(session) == null) return "redirect:/login";

        String filterWilayah = !"all".equalsIgnoreCase(wilayah)? wilayah: kabupaten;

        model.addAttribute("daftarArsip", pelaporRepo.cariArsipDinamis
                                    (bulan, tahun, provinsi, filterWilayah, kelurahan, bencana));

        model.addAttribute("daftarProvinsi", pelaporRepo.getDaftarProvinsi());
        model.addAttribute("daftarWilayah", pelaporRepo.getDaftarWilayah());
        model.addAttribute("daftarKabupaten", pelaporRepo.getDaftarWilayahDenganProvinsi());
        model.addAttribute("daftarKelurahan", pelaporRepo.getDaftarKelurahanDenganKabupaten());
        model.addAttribute("daftarBencana", pelaporRepo.getDaftarNamaBencana());

        model.addAttribute("selectedBulan", bulan != null ? String.valueOf(bulan):"all");
        model.addAttribute("selectedTahun", tahun != null ? String.valueOf(tahun):"all");
        model.addAttribute("selectedProvinsi", provinsi );
        model.addAttribute("selectedWilayah", filterWilayah );
        model.addAttribute("selectedKabupaten", filterWilayah );
        model.addAttribute("selectedKelurahan", kelurahan );
        model.addAttribute("selectedBencana", bencana );

        return "Pelapor/arsipLaporan/arsipLaporan";
    }

    @GetMapping("/api/kelurahan")
    @ResponseBody
    public List<KelurahanItem> cariKelurahan(@RequestParam(defaultValue = "") String q) {
        return pelaporRepo.searchKelurahan(q);
    }

    // =========================================================================
    // Laporan Bencanan Alam

    @GetMapping("/lapor/alam")
    public String formLaporAlam(HttpSession session, Model model) {
        if (getLoggedInPelapor(session) == null) return "redirect:/login";
            model.addAttribute("daftarBencana", pelaporRepo.getDaftarBencanaAlam());
            model.addAttribute("daftarJenisBencana", pelaporRepo.getDaftarBencanaAlam());
            model.addAttribute("daftarProvinsi", pelaporRepo.GetSemuaProvinsi());
        return "Pelapor/laporanBencana/laporBencanaAlam";
    }

    @PostMapping("/lapor/alam")
    public String submitLaporAlam(
            @RequestParam String jenisBencana,
            @RequestParam String date,
            @RequestParam String time,
            @RequestParam String pertolongan,
            @RequestParam(defaultValue = "0") int korbanTerluka,
            @RequestParam(defaultValue = "0") int korbanHilang,
            @RequestParam(defaultValue = "0") int korbanMeninggal,
            @RequestParam(required = false) String kelurahan,
            @RequestParam String alamat,
            @RequestParam(value = "gambarBencana", required = false) MultipartFile gambarBencana,
            HttpSession session,
            RedirectAttributes redirectAttributes) throws IOException {

        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        LocalDateTime waktuKejadian = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time));
        String deskripsiLengkap = String.format(
                "Lokasi: %s. Pertolongan dibutuhkan: %s. Data Korban -> Terluka: %d, Hilang: %d, Meninggal: %d.",
                alamat, pertolongan, korbanTerluka, korbanHilang, korbanMeninggal
        );

        String namaFileFoto = simpanFoto(gambarBencana);
        pelaporRepo.simpanLaporanDariForm(
            user.getEmail(), jenisBencana, kelurahan, waktuKejadian, deskripsiLengkap, namaFileFoto,
            korbanTerluka, korbanHilang, korbanMeninggal);

        redirectAttributes.addFlashAttribute("pesanSukses", "Laporan bencana alam berhasil dikirim.");
        return "redirect:/pelapor/dashboard";
    }

    // =============================================================================
    // Laporan MBG

    @GetMapping("/lapor/mbg")
    public String formLaporMbg(HttpSession session, Model model) {
        if (getLoggedInPelapor(session) == null) return "redirect:/login";
        model.addAttribute("daftarProvinsi", pelaporRepo.GetSemuaProvinsi());
        return "Pelapor/laporanBencana/laporaBencanaMBG";
    }

    @PostMapping("/lapor/mbg")
    public String submitLaporMbg(
            @RequestParam String namaSekolah,
            @RequestParam String date,
            @RequestParam String time,
            @RequestParam String pertolongan,
            @RequestParam String sumberKeracunan,
            @RequestParam(defaultValue = "0") int korbanSakit,
            @RequestParam(defaultValue = "0") int korbanMeninggal,
            @RequestParam(required = false) String kelurahan,
            @RequestParam String alamat,
            @RequestParam(value = "gambarBencana", required = false) MultipartFile gambarBencana,
            HttpSession session,
            RedirectAttributes redirectAttributes) throws IOException {

        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        LocalDateTime waktuKejadian = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time));
        String deskripsiLengkap = String.format(
                "Keracunan MBG di %s (%s). Sumber dugaan: %s. Pertolongan: %s. Korban -> Sakit: %d, Meninggal: %d.",
                namaSekolah, alamat, sumberKeracunan, pertolongan, korbanSakit, korbanMeninggal
        );

        String namaFileFoto = simpanFoto(gambarBencana);
        pelaporRepo.simpanLaporanDariForm(
            user.getEmail(),"MBG", kelurahan, waktuKejadian, deskripsiLengkap, namaFileFoto,
            korbanSakit, 0, korbanMeninggal);
        redirectAttributes.addFlashAttribute("pesanSukses", "Laporan keracunan MBG berhasil dikirim.");
        return "redirect:/pelapor/dashboard";
    }

    // ========================================================================
    // Detail Laporan

    @GetMapping({"/laporan", "/arsipLaporan/detail"})
    public String detailLaporan(@RequestParam(value = "id", required = false) Integer idLaporan,
                                HttpSession session,
                                Model model) {
        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";
        if (idLaporan == null) return "redirect:/pelapor/dashboard";

        LaporanItem laporan = pelaporRepo.getDetailLaporan(idLaporan);
        if (laporan == null) return "redirect:/pelapor/dashboard";

        boolean isOwner = user.getEmail().equalsIgnoreCase(laporan.email());
        model.addAttribute("laporan", laporan);
        model.addAttribute("isOwner", isOwner);
        model.addAttribute("recapUpdates", pelaporRepo.getRecapUpdateLaporan(idLaporan));
        return "Pelapor/laporan/laporan";
    }

    //========================================================================
    // Update Laporan

    @GetMapping("/laporan/update")
    public String formUpdateLaporan(@RequestParam(value = "id", required = false) Integer idLaporan,
                                    HttpSession session,
                                    Model model) {
        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        LaporanItem laporan = (idLaporan != null)
                ? pelaporRepo.getDetailLaporan(idLaporan)
                : pelaporRepo.getLaporanTerbaruByPelapor(user.getEmail());

        boolean isOwner = laporan != null && user.getEmail().equalsIgnoreCase(laporan.email());
        model.addAttribute("laporan", laporan);
        model.addAttribute("isOwner", isOwner);
        return "Pelapor/laporan/updateLaporan";
    }

    @PostMapping("/laporan/update")
    public String submitUpdateLaporan(@RequestParam Integer id,
                                      @RequestParam String date,
                                      @RequestParam String time,
                                      @RequestParam(defaultValue = "0") int korbanTerluka,
                                      @RequestParam(defaultValue = "0") int korbanHilang,
                                      @RequestParam(defaultValue = "0") int korbanMeninggal,
                                      @RequestParam String pertolongan,
                                      @RequestParam String deskripsi,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        String deskripsiUpdate = String.format(
                "[Update %s %s] %s | Pertolongan: %s | Korban -> Terluka: %d, Hilang: %d, Meninggal: %d.",
                date, time, deskripsi, pertolongan, korbanTerluka, korbanHilang, korbanMeninggal
        );

        pelaporRepo.tambahUpdateLaporan(id, user.getEmail(), korbanTerluka, korbanHilang, korbanMeninggal, deskripsiUpdate);
        redirectAttributes.addFlashAttribute("pesanSukses", "Update perkembangan laporan berhasil disimpan.");
        return "redirect:/pelapor/laporan?id=" + id;
    }

    // ============================================================================== 
    // Profil

    @GetMapping("/profil")
    public String profilPage(HttpSession session, Model model) {
        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        model.addAttribute("riwayatLaporan", pelaporRepo.getLaporanByPelapor(user.getEmail()));
        return "Pelapor/profil/profilPelapor";
    }

    // ============================================================================== 
    // history

    @GetMapping("/history")
    public String historyPage(HttpSession session, Model model) {
        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        model.addAttribute("daftarRiwayat", pelaporRepo.getLaporanByPelapor(user.getEmail()));
        return "Pelapor/history/riwayatLaporan";
    }

    // ============================================================================== 
    // Notifikasi

    @GetMapping("/notifikasi")
    public String notifikasiPage(HttpSession session, Model model) {
        AuthUser user = getLoggedInPelapor(session);
        if (user == null) return "redirect:/login";

        model.addAttribute("daftarRiwayat", pelaporRepo.getNotifikasiPelapor(user.getEmail()));
        return "Pelapor/history/riwayatLaporan";
    }

    // ============================================================================== 
    // Berita dan detail berita

    @GetMapping("/berita")
    public String beritaPage(HttpSession session, Model model) {
        if (getLoggedInPelapor(session) == null) return "redirect:/login";

            model.addAttribute("daftarBerita", pelaporRepo.getBeritaTerbaru(null, null));
            model.addAttribute("daftarProvinsi", pelaporRepo.getDaftarProvinsi());
            model.addAttribute("daftarKabupaten", pelaporRepo.getDaftarWilayahDenganProvinsi());
            model.addAttribute("daftarKelurahan", pelaporRepo.getDaftarKelurahanDenganKabupaten());
        return "Pelapor/berita/berita";
    }

    @GetMapping ("/berita/detail")
    public String detailBerita(@RequestParam(value ="id", required = false) Integer idBerita,
                                HttpSession session, Model model){
        if(getLoggedInPelapor(session) == null) {return "redirect:/login";} 
        if(idBerita == null){ return "redirect:/pelapor/berita";}

        model.addAttribute("berita", pelaporRepo.getDetailBerita(idBerita));
        return "Pelapor/berita/berita";
    }

    // ==============================================================================
    // API dropdown

    @GetMapping("/api/wilayah/provinsi")
    @ResponseBody
    public List<PelaporanDTO.ProvinsiItem> getProvinsi() {
        return pelaporRepo.GetSemuaProvinsi();
    }

    @GetMapping("/api/wilayah/wilayah")
    @ResponseBody
    public List<PelaporanDTO.WilayahItem> getWilayah(@RequestParam String idProvinsi) {
        return pelaporRepo.GetWilayahByProvinsi(idProvinsi);
    }

    @GetMapping("/api/wilayah/kecamatan")
    @ResponseBody
    public List<PelaporanDTO.KecamatanItem> getKecamatan(@RequestParam String idWilayah) {
        return pelaporRepo.GetKecamatanByWilayah(idWilayah);
    }

    @GetMapping("/api/wilayah/kelurahan")
    @ResponseBody
    public List<PelaporanDTO.KelurahanItem> getKelurahan(@RequestParam String idKecamatan) {
        return pelaporRepo.GetKelurahanByKecamatan(idKecamatan);
    }

    // ================================================================================ 
    // helper 

    private AuthUser getLoggedInPelapor(HttpSession session) {
        AuthUser user = (AuthUser) session.getAttribute("loggedInUser");
        if (user == null || !"pelapor".equalsIgnoreCase(user.getRole())) {
            return null;
        }
        return user;
    }

    private String simpanFoto(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID() + ext;
        Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }
}