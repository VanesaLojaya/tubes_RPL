package pelaporanBencana.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/petugas")
public class PetugasViewController {

    // ================= GLOBAL MODEL ATTRIBUTES =================
    @ModelAttribute("isSubadmin")
    public boolean isSubadmin(HttpSession session) {
        // Nanti ambil dari session role user yang login, misalnya:
        // return "SUBADMIN".equals(session.getAttribute("role"));
        return true; // ubah ke false untuk simulasi Petugas biasa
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
    public String processLoginPetugas() {
        return "redirect:/petugas/dashboard";
    }

    @GetMapping("/lupa-password")
    public String lupaPasswordPage() {
        return "Petugas/login/lupaPasswordPetugas";
    }

    // ================= HALAMAN UTAMA PETUGAS =================
    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "Petugas/dashboard/dashboardPetugas";
    }

    @GetMapping("/verifikasi")
    public String verifikasiLaporanPage() {
        return "Petugas/verifLaporan/verifikasiLapora";
    }

    @GetMapping("/bencana-indonesia")
    public String bencanaSeluruhPage() {
        return "Petugas/bencanaSeluruh/bencanaSeluruh";
    }

    @GetMapping("/profil")
    public String profilPetugasPage() {
        return "Petugas/profil/profilPetugas";
    }

    // ================= KHUSUS SUBADMIN =================
    @GetMapping("/subadmin/buat-akun")
    public String buatAkunPetugasPage(HttpSession session) {
        // Proteksi akses langsung via URL jika bukan Subadmin
        if (!isSubadmin(session)) {
            return "redirect:/petugas/dashboard";
        }
        return "Petugas/subAdmin/buatAkunPetugas";
    }
}