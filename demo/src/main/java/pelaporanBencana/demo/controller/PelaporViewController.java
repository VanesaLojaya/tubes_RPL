package pelaporanBencana.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pelapor")
public class PelaporViewController {

    @ModelAttribute("hasUnreadNotif")
    public boolean hasUnreadNotif() {
        return false;
    }

    // ================= AUTH =================
    @GetMapping("/login")
    public String loginPage() {
        return "Pelapor/Login/pelaporLogin";
    }

    @PostMapping("/login")
    public String processLogin() {
        return "redirect:/pelapor/dashboard";
    }

    @GetMapping("/registrasi")
    public String registrasiPage() {
        return "Pelapor/registrasi/registrasiPelapor";
    }

    @GetMapping("/otp")
    public String otpPage() {
        return "Pelapor/registrasi/masukkanOTP";
    }

    @GetMapping("/lupa-password")
    public String lupaPasswordPage() {
        return "Pelapor/Login/lupaPassword";
    }

    @PostMapping("/registrasi")
    public String processRegistrasi() {
        return "redirect:/pelapor/otp";
    }

    @PostMapping("/otp")
    public String processOtp() {
        return "redirect:/pelapor/regis-berhasil";
    }

    @PostMapping("/lupa-password")
    public String processLupaPassword() {
        return "redirect:/pelapor/login";
    }

    @GetMapping("/regis-berhasil")
    public String regisBerhasilPage() {
        return "Pelapor/registrasi/regisBerhasil";
    }

    // ================= FITUR UTAMA PELAPOR =================
    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "Pelapor/dashboard/dashboard";
    }

    @GetMapping("/lapor/alam")
    public String laporAlamPage() {
        return "Pelapor/laporanBencana/laporBencanaAlam";
    }

    @GetMapping("/lapor/mbg")
    public String laporMbgPage() {
        return "Pelapor/laporanBencana/laporaBencanaMBG";
    }

    @PostMapping("/lapor/alam")
    public String submitLaporAlam() {
        return "redirect:/pelapor/dashboard";
    }

    @PostMapping("/lapor/mbg")
    public String submitLaporMbg() {
        return "redirect:/pelapor/dashboard";
    }

    @GetMapping("/profil")
    public String profilPage() {
        return "Pelapor/profil/profilPelapor";
    }

    @GetMapping("/laporan")
    public String detailLaporanPage() {
        return "Pelapor/laporan/laporan";
    }

    @GetMapping("/arsipLaporan")
    public String arsipLaporanPage() {
        return "Pelapor/arsipLaporan/arsipLaporan";
    }

    @GetMapping("/history")
    public String historyPage() {
        return "Pelapor/history/riwayatLaporan";
    }
}