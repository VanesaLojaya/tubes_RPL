package demo.pelaporanBencana.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.Collections;
import demo.model.LaporanFilter;
import demo.model.LaporanRingkas;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import demo.service.LaporanService;
import demo.service.PetugasService;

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
    private final LaporanService laporanService;
    private final PetugasService petugasService;

    public PetugasViewController(LaporanService laporanService, PetugasService petugasService) {
        this.laporanService = laporanService;
        this.petugasService = petugasService;
    }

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

    @ModelAttribute("emailPetugas")
    public String emailPetugas(HttpSession session) {
        Object email = session.getAttribute("emailPetugas");
        return email != null ? email.toString() : "user@ampun.com";
    }

    @ModelAttribute("wilayahPetugas")
    public String wilayahPetugas(HttpSession session) {
        Object wilayah = session.getAttribute("wilayahPetugas");
        return wilayah != null ? wilayah.toString() : "Kota Bandung";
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

        session.setAttribute("emailPetugas", email);

        session.setAttribute("wilayahPetugas", "Kota Bandung");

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
            @RequestParam(value = "jenis", required = false) Integer jenis,
            @RequestParam(value = "provinsi", required = false, defaultValue = "") String provinsi,
            @RequestParam(value = "tanggal", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            Model model) {

        try {
            if (laporanService == null) {
                throw new IllegalStateException("LaporanService belum aktif");
            }

            LaporanFilter filter = laporanService.filter(jenis, provinsi, tanggal);
            model.addAttribute("laporan", laporanService.list(page, jenis, provinsi, tanggal));
            model.addAttribute("totalPages", laporanService.amountOfPages(jenis, provinsi, tanggal));
            model.addAttribute("page", page);
            model.addAttribute("filter", filter);

        } catch (Exception e) {
            String jenisStr = jenis != null ? String.valueOf(jenis) : "";
            String tanggalStr = tanggal != null ? tanggal.toString() : "";

            LaporanFilter filter = new LaporanFilter(
                    jenisStr, provinsi, tanggalStr,
                    Collections.emptyList(), Collections.emptyList(), "");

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

    // ================= VERIFIKASI & DETAIL LAPORAN (DARI CARD BERANDA)
    // =================
    @GetMapping("/verifikasi/{id}")
    public String detailVerifikasiLaporanPage(@PathVariable("id") int id, Model model) {
        model.addAttribute("laporanId", id);

        try {
            if (laporanService == null) {
                throw new IllegalStateException("LaporanService belum aktif");
            }

            model.addAttribute("detail", laporanService.detail(id));
            model.addAttribute("updates", laporanService.updateDariPelapor(id));

        } catch (Exception e) {
            model.addAttribute("detail", null);
            model.addAttribute("updates", Collections.emptyList());
        }

        return "Petugas/verifLaporan/verifikasiLaporan";
    }

    @PostMapping("/verifikasi/{id}/status")
    public String prosesVerifikasiLaporan(
            @PathVariable("id") int id,
            @RequestParam("statusValiditas") String statusValiditas,
            @RequestParam(value = "alasanPenolakan", required = false) String alasanPenolakan,
            RedirectAttributes redirectAttributes) {

        if ("Tidak Valid".equalsIgnoreCase(statusValiditas)
                && (alasanPenolakan == null || alasanPenolakan.isBlank())) {
            redirectAttributes.addFlashAttribute("error",
                    "Alasan penolakan wajib diisi jika laporan dinyatakan Tidak Valid!");
            return "redirect:/petugas/verifikasi/" + id;
        }

        // TODO: Sambungkan ke query UPDATE status validitas di LaporanService saat
        // sudah siap
        redirectAttributes.addFlashAttribute("simStatusVerifikasi", statusValiditas);
        redirectAttributes.addFlashAttribute("simAlasanPenolakan", alasanPenolakan);
        redirectAttributes.addFlashAttribute("success",
                "Status validitas laporan berhasil disimpan (" + statusValiditas + ").");
        return "redirect:/petugas/verifikasi/" + id;
    }

    @PostMapping("/verifikasi/{id}/keterangan")
    public String prosesUpdateKeteranganLaporan(
            @PathVariable("id") int id,
            @RequestParam("statusPenanganan") String statusPenanganan,
            @RequestParam(value = "instansi", required = false) String instansi,
            @RequestParam(value = "korbanLuka", defaultValue = "0") int korbanLuka,
            @RequestParam(value = "korbanMenghilang", defaultValue = "0") int korbanMenghilang,
            @RequestParam(value = "korbanJiwa", defaultValue = "0") int korbanJiwa,
            RedirectAttributes redirectAttributes) {

        // TODO: Sambungkan ke query UPDATE penanganan & korban di LaporanService saat
        // sudah siap
        String korbanStr = korbanLuka + " luka, " + korbanMenghilang + " menghilang, " + korbanJiwa + " jiwa";

        redirectAttributes.addFlashAttribute("simStatusPenanganan", statusPenanganan);
        redirectAttributes.addFlashAttribute("simInstansi",
                (instansi != null && !instansi.isBlank()) ? instansi : "Pilih");
        redirectAttributes.addFlashAttribute("simKorban", korbanStr);
        redirectAttributes.addFlashAttribute("simKorbanLuka", korbanLuka);
        redirectAttributes.addFlashAttribute("simKorbanMenghilang", korbanMenghilang);
        redirectAttributes.addFlashAttribute("simKorbanJiwa", korbanJiwa);
        redirectAttributes.addFlashAttribute("success", "Keterangan laporan berhasil diperbarui.");
        return "redirect:/petugas/verifikasi/" + id;
    }

    // ================= BUAT PENGUMUMAN BARU =================
    @GetMapping("/pengumuman/buat")
    public String buatPengumumanPage(
            @RequestParam(value = "idLaporan", required = false) Integer idLaporan,
            Model model) {
        model.addAttribute("idLaporan", idLaporan);

        try {
            if (laporanService == null) {
                throw new IllegalStateException("LaporanService belum aktif");
            }

            if (idLaporan != null) {
                model.addAttribute("detail", laporanService.detail(idLaporan));
            }
            model.addAttribute("optionProvinsi", laporanService.filter(null, null, null).optionProvinsi);
        } catch (Exception e) {
            model.addAttribute("detail", null);
            model.addAttribute("optionProvinsi", Collections.emptyList());
        }

        return "Petugas/pengumuman/buatPengumuman";
    }

    @PostMapping("/pengumuman/buat")
    public String prosesBuatPengumuman(
            @RequestParam(value = "idLaporan", required = false) Integer idLaporan,
            @RequestParam("judul") String judul,
            @RequestParam("provinsi") String provinsi,
            @RequestParam("daerah") String daerah,
            @RequestParam("isi") String isi,
            RedirectAttributes redirectAttributes) {

        if (judul.isBlank() || provinsi.isBlank() || daerah.isBlank() || isi.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Semua kolom bertanda * wajib diisi.");
            return idLaporan != null
                    ? "redirect:/petugas/pengumuman/buat?idLaporan=" + idLaporan
                    : "redirect:/petugas/pengumuman/buat";
        }

        // TODO: Sambungkan ke service INSERT Pengumuman saat PengumumanService sudah
        // dibuat
        redirectAttributes.addFlashAttribute("success", "Pengumuman \"" + judul.trim() + "\" berhasil dikirimkan.");

        if (idLaporan != null) {
            return "redirect:/petugas/verifikasi/" + idLaporan;
        }
        return "redirect:/petugas/dashboard";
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

    // ================= KELOLA & DETAIL AKUN PETUGAS =================
    @GetMapping("/subadmin/kelola-akun")
    public String kelolaAkunPetugas(HttpSession session, Model model) {
        if (!isSubadmin(session)) {
            return "redirect:/petugas/dashboard";
        }
        try {
            model.addAttribute("daftarPetugas",
                    petugasService != null ? petugasService.findAll() : Collections.emptyList());
        } catch (Exception e) {
            model.addAttribute("daftarPetugas", Collections.emptyList());
        }
        return "Petugas/subAdmin/kelolaAkunPetugas";
    }

    @GetMapping("/subadmin/detail-akun/{id}")
    public String detailAkunPetugas(@PathVariable("id") String id, HttpSession session, Model model) {
        if (!isSubadmin(session)) {
            return "redirect:/petugas/dashboard";
        }
        model.addAttribute("petugasId", id);
        try {
            model.addAttribute("petugasDetail", petugasService != null ? petugasService.findById(id) : null);
            model.addAttribute("daftarLaporan",
                    laporanService != null ? laporanService.list(1, null, null, null) : Collections.emptyList());
        } catch (Exception e) {
            model.addAttribute("petugasDetail", null);
            model.addAttribute("daftarLaporan", Collections.emptyList());
        }
        return "Petugas/subAdmin/detailAkunPetugas";
    }

    @PostMapping("/subadmin/detail-akun/{id}")
    public String simpanDetailPenugasan(
            @PathVariable("id") String id,
            @RequestParam(value = "statusPenugasan", required = false) String statusPenugasan,
            @RequestParam(value = "laporanText", required = false) String laporanText,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isSubadmin(session)) {
            return "redirect:/petugas/dashboard";
        }

        if (statusPenugasan == null || statusPenugasan.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Pilih status penugasan terlebih dahulu.");
            return "redirect:/petugas/subadmin/detail-akun/" + id;
        }

        // TODO: Sambungkan ke PetugasService untuk UPDATE status penugasan di database
        redirectAttributes.addFlashAttribute("simStatus", statusPenugasan);
        redirectAttributes.addFlashAttribute("simLaporan", laporanText);
        redirectAttributes.addFlashAttribute("success", "Detail penugasan berhasil disimpan.");
        return "redirect:/petugas/subadmin/detail-akun/" + id;
    }
}