package demo.pelaporanBencana.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.Collections;
import demo.model.LaporanFilter;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/petugas")
public class PetugasViewController {

    // ================= GLOBAL MODEL ATTRIBUTES =================
    @ModelAttribute("isSubadmin")
    public boolean isSubadmin(HttpSession session) {
        // Nanti ambil dari session role user yang login, misalnya:
        // return "SUBADMIN".equals(session.getAttribute("role"));
        // return false; ubah ke false untuk simulasi Petugas biasa
        
        Object role = session.getAttribute("role");
        return role != null && "SUBADMIN".equalsIgnoreCase(role.toString());
    }

    @ModelAttribute("namaPetugas")
    public String namaPetugas(HttpSession session) {
        Object nama = session.getAttribute("namaPetugas");
        return nama != null ? nama.toString() : "User";
    }

    // ================= AUTH / LOGIN =================
    @GetMapping("/login")
    public String loginPetugasPage() {
        return "Petugas/login/loginPetugas";
    }

    @PostMapping("/login")
    public String processLoginPetugas(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam(value = "role", defaultValue = "PETUGAS") String role,
            HttpSession session) {
        
        // Simpan pilihan role dari form ke HttpSession
        session.setAttribute("role", role.toUpperCase());
        
        // (Opsional) Simulasi set nama sementara dari email sebelum pakai database
        session.setAttribute("namaPetugas", email.split("@")[0]);

        return "redirect:/petugas/dashboard";
    }

    @GetMapping("/lupa-password")
    public String lupaPasswordPage() {
        return "Petugas/login/lupaPasswordPetugas";
    }

    // ================= HALAMAN UTAMA PETUGAS =================
    @GetMapping("/dashboard")
    public String dashboardPage(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "jenis", required = false, defaultValue = "") String jenis,
            @RequestParam(value = "provinsi", required = false, defaultValue = "") String provinsi,
            @RequestParam(value = "tanggal", required = false, defaultValue = "") String tanggal,
            HttpSession session,
            Model model) {

        if (!isSubadmin(session)) {
            // Nanti sambungkan langsung ke LaporanService milik tim:
            // LaporanFilter filter = laporanService.filter(jenis, provinsi, tanggal);
            // model.addAttribute("laporan", laporanService.list(page, filter));
            // model.addAttribute("totalPages", laporanService.totalPages(filter));
            // model.addAttribute("filter", filter);

            // Default aman sebelum LaporanService terhubung:
            StringBuilder query = new StringBuilder();
            if (!jenis.isEmpty()) query.append("&jenis=").append(jenis);
            if (!provinsi.isEmpty()) query.append("&provinsi=").append(provinsi);
            if (!tanggal.isEmpty()) query.append("&tanggal=").append(tanggal);

            LaporanFilter filter = new LaporanFilter(
                    jenis, provinsi, tanggal,
                    Collections.emptyList(), Collections.emptyList(),
                    query.toString()
            );

            model.addAttribute("laporan", Collections.emptyList());
            model.addAttribute("page", page);
            model.addAttribute("totalPages", 1);
            model.addAttribute("filter", filter);
        }

        return "Petugas/dashboard/dashboardPetugas";
    }

    // ================= BUAT LAPORAN (PETUGAS BIASA) =================
    @GetMapping("/buat-laporan")
    public String buatLaporanPage() {
        return "Petugas/dashboard/buatLaporan";
    }

    // ================= VERIFIKASI LAPORAN MASUK =================
    @GetMapping("/verifikasi")
    public String verifikasiLaporanPage(
            @RequestParam(value = "jenis", required = false) String jenis,
            @RequestParam(value = "keyword", required = false) String keyword,
            Model model) {

        // Nanti ambil antrean laporan yang berstatus 'Menunggu verifikasi' dari service:
        // List<LaporanBencana> laporanMasuk = laporanService.findMenungguVerifikasi(jenis, keyword);
        // model.addAttribute("laporanMasuk", laporanMasuk);
        // model.addAttribute("listJenis", laporanService.findAllJenis());

        model.addAttribute("selectedJenis", jenis);
        model.addAttribute("keyword", keyword);
        return "Petugas/verifLaporan/verifikasiLaporan";
    }

    @GetMapping("/verifikasi/{id}")
    public String detailVerifikasiLaporanPage(@PathVariable("id") Long id, Model model) {
        // Nanti tarik detail laporan masuk berdasarkan ID dari service:
        // LaporanBencana detailVerif = laporanService.findById(id);
        // model.addAttribute("detailVerif", detailVerif);

        return "Petugas/verifLaporan/verifikasiLaporan";
    }

    @PostMapping("/verifikasi/{id}")
    public String prosesVerifikasiLaporanMasuk(
            @PathVariable("id") Long id,
            @RequestParam("statusValiditas") String statusValiditas,
            @RequestParam(value = "alasanPenolakan", required = false) String alasanPenolakan,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // Validasi server-side jika ditolak tapi alasan kosong
        if ("Tidak Valid".equalsIgnoreCase(statusValiditas)
                && (alasanPenolakan == null || alasanPenolakan.trim().isEmpty())) {
            redirectAttributes.addFlashAttribute("error", "Alasan penolakan wajib diisi jika laporan dinyatakan Tidak Valid!");
            return "redirect:/petugas/verifikasi/" + id;
        }

        // String namaVerifikator = namaPetugas(session);
        // laporanService.verifikasiLaporanMasuk(id, statusValiditas, alasanPenolakan, namaVerifikator);

        String pesan = "Valid".equalsIgnoreCase(statusValiditas)
                ? "Laporan berhasil diverifikasi (Valid) dan diteruskan ke daftar Bencana Se-Indonesia."
                : "Laporan ditolak (Tidak Valid) dengan alasan yang telah dicatat.";

        redirectAttributes.addFlashAttribute("success", pesan);
        return "redirect:/petugas/verifikasi";
    }

    // ================= 1. HALAMAN DAFTAR BENCANA (fragments/laporan.html) =================
    @GetMapping("/bencana-indonesia")
    public String daftarBencanaPage(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "jenis", required = false, defaultValue = "") String jenis,
            @RequestParam(value = "provinsi", required = false, defaultValue = "") String provinsi,
            @RequestParam(value = "tanggal", required = false, defaultValue = "") String tanggal,
            Model model) {

        // LaporanFilter filter = laporanService.filter(jenis, provinsi, tanggal);
        // PageResult<LaporanRingkas> result = laporanService.list(page, filter);
        // model.addAttribute("laporan", result.getContent());
        // model.addAttribute("totalPages", result.getTotalPages());
        // model.addAttribute("filter", filter);

        // Simulasi aman sebelum terhubung ke LaporanService:
        boolean usingFilter = !jenis.isEmpty() || !provinsi.isEmpty() || !tanggal.isEmpty();
        Map<String, Object> filter = new HashMap<>();
        filter.put("jenis", jenis);
        filter.put("provinsi", provinsi);
        filter.put("tanggal", tanggal);
        filter.put("optionJenis", java.util.Collections.emptyList());
        filter.put("optionProvinsi", java.util.Collections.emptyList());
        filter.put("usingFilter", usingFilter);
        filter.put("query", "");

        model.addAttribute("laporan", java.util.Collections.emptyList());
        model.addAttribute("baseUrl", "/petugas/bencana-indonesia");
        model.addAttribute("page", page);
        model.addAttribute("totalPages", 1);
        model.addAttribute("filter", filter);

        return "Petugas/bencanaSeluruh/bencanaSeluruh";
    }

    // ================= 2. HALAMAN DETAIL KETERANGAN BENCANA (bencanaSeluruh.html) =================
    @GetMapping("/bencana-indonesia/{id}")
    public String detailBencanaSeluruhPage(@PathVariable("id") Long id, Model model) {
        // Nanti tarik detail laporan berdasarkan ID dari LaporanService:
        // model.addAttribute("detailLaporan", laporanService.findById(id));

        return "Petugas/bencanaSeluruh/detailBencana";
    }

    @PostMapping("/bencana-indonesia/{id}/verifikasi")
    public String prosesVerifikasiBencana(
            @PathVariable("id") Long id,
            @RequestParam("statusValiditas") String statusValiditas,
            @RequestParam(value = "alasanPenolakan", required = false) String alasanPenolakan,
            RedirectAttributes redirectAttributes) {

        // laporanService.updateValiditas(id, statusValiditas, alasanPenolakan);
        redirectAttributes.addFlashAttribute("success", "Status validitas laporan berhasil disimpan.");
        return "redirect:/petugas/bencana-indonesia/" + id;
    }

    @PostMapping("/bencana-indonesia/{id}/keterangan")
    public String prosesUpdateKeteranganBencana(
            @PathVariable("id") Long id,
            @RequestParam("statusPenanganan") String statusPenanganan,
            @RequestParam(value = "instansi", required = false) String instansi,
            @RequestParam(value = "pertolonganDikirim", required = false) List<String> pertolonganDikirim,
            @RequestParam(value = "korbanLuka", defaultValue = "0") Integer korbanLuka,
            @RequestParam(value = "korbanMenghilang", defaultValue = "0") Integer korbanMenghilang,
            @RequestParam(value = "korbanJiwa", defaultValue = "0") Integer korbanJiwa,
            RedirectAttributes redirectAttributes) {

        // laporanService.updatePenanganan(id, statusPenanganan, instansi, pertolonganDikirim, korbanLuka, korbanMenghilang, korbanJiwa);
        redirectAttributes.addFlashAttribute("success", "Keterangan penanganan bencana berhasil diperbarui.");
        return "redirect:/petugas/bencana-indonesia/" + id;
    }

    @GetMapping("/profil")
    public String profilPetugasPage(HttpSession session, Model model) {
        Object loggedInPetugas = session.getAttribute("loggedInPetugas");
        if (loggedInPetugas != null) {
            model.addAttribute("petugas", loggedInPetugas);
        }
        return "Petugas/profil/profilPetugas";
    }

    // ================= KHUSUS SUBADMIN =================
    @GetMapping("/subadmin/buat-akun")
    public String buatAkunPetugasPage(HttpSession session, Model model) {
        if (!isSubadmin(session)) {
            return "redirect:/petugas/dashboard";
        }
        // Nanti ambil list petugas dari service:
        // model.addAttribute("daftarPetugas", petugasService.findAllPetugas());
        return "Petugas/subAdmin/buatAkunPetugas";
    }

    @PostMapping("/subadmin/buat-akun")
    public String prosesBuatAkunPetugas(
            @RequestParam("nama") String nama,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("noTelepon") String noTelepon,
            @RequestParam("wilayah") String wilayah,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isSubadmin(session)) {
            return "redirect:/petugas/dashboard";
        }

        // petugasService.createAkunPetugas(nama, email, password, noTelepon, wilayah);
        redirectAttributes.addFlashAttribute("success", "Akun petugas " + nama + " berhasil dibuat!");
        return "redirect:/petugas/subadmin/buat-akun";
    }

    @PostMapping("/subadmin/hapus-akun/{id}")
    public String prosesHapusAkunPetugas(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isSubadmin(session)) {
            return "redirect:/petugas/dashboard";
        }

        // petugasService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Akun petugas berhasil dihapus.");
        return "redirect:/petugas/subadmin/buat-akun";
    }
}