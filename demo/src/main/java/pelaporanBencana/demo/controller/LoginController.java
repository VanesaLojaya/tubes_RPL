package pelaporanBencana.demo.controller;

import jakarta.servlet.http.HttpSession;
import pelaporanBencana.demo.AuthService;
import pelaporanBencana.demo.AuthUser;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LoginController {

    private static final int MAX_INCORRECT = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(10);

    private final AuthService authService;
    private final Map<String, Integer> incorrectAttempts = new ConcurrentHashMap<>();
    private final Map<String, Instant> lockedUntil = new ConcurrentHashMap<>();

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    // Pengganti @ModelAttribute global dari PelaporViewController untuk fragments/layout.html
    @ModelAttribute("hasUnreadNotif")
    public boolean hasUnreadNotif() {
        return false;
    }

    // ================= 1. LOGIN & LOGOUT =================

    @GetMapping({"/", "/login", "/pelapor/login"})
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "locked", required = false) String locked,
                            HttpSession session,
                            Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute("loggedInUser");
        if (currentUser != null) {
            return arahkanSesuaiRole(currentUser);
        }

        model.addAttribute("loginError", error != null);
        model.addAttribute("loginLocked", locked != null);
        return "Pelapor/login/pelaporLogin";
    }

    @PostMapping({"/login", "/pelapor/login"})
    public String process(@RequestParam(value = "email", defaultValue = "") String email,
                          @RequestParam(value = "password", defaultValue = "") String password,
                          HttpSession session) {
        String emailBersih = email.trim().toLowerCase();

        Instant until = lockedUntil.get(emailBersih);
        if (until != null) {
            if (Instant.now().isBefore(until)) {
                return "redirect:/login?locked";
            }
            lockedUntil.remove(emailBersih);
            incorrectAttempts.remove(emailBersih);
        }

        AuthUser user = null;
        try {
            user = authService.authenticate(emailBersih, password);
        } catch (IllegalArgumentException e) {
            // Biarkan user tetap null agar masuk ke hitungan gagal
        }

        if (user != null) {
            incorrectAttempts.remove(emailBersih);
            session.setAttribute("loggedInUser", user);
            return arahkanSesuaiRole(user);
        }

        int incorrect = incorrectAttempts.merge(emailBersih, 1, Integer::sum);
        if (incorrect > MAX_INCORRECT) {
            lockedUntil.put(emailBersih, Instant.now().plus(LOCK_DURATION));
            return "redirect:/login?locked";
        }
        return "redirect:/login?error";
    }

    @GetMapping({"/logout", "/pelapor/logout"})
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ================= 2. REGISTRASI & LUPA PASSWORD (PUBLIK) =================

    @GetMapping("/pelapor/registrasi")
    public String registrasiPage() {
        return "Pelapor/registrasi/registrasiPelapor";
    }

    @PostMapping("/pelapor/registrasi")
    public String processRegistrasi() {
        return "redirect:/pelapor/otp";
    }

    @GetMapping("/pelapor/otp")
    public String otpPage() {
        return "Pelapor/registrasi/masukkanOTP";
    }

    @PostMapping("/pelapor/otp")
    public String processOtp() {
        return "redirect:/pelapor/regis-berhasil";
    }

    @GetMapping("/pelapor/regis-berhasil")
    public String regisBerhasilPage() {
        return "Pelapor/registrasi/regisBerhasil";
    }

    @GetMapping("/pelapor/lupa-password")
    public String lupaPasswordPage() {
        return "Pelapor/login/lupaPassword";
    }

    @PostMapping("/pelapor/lupa-password")
    public String processLupaPassword() {
        return "redirect:/login";
    }

    // ================= 3. HALAMAN UTAMA PELAPOR (WAJIB LOGIN) =================

    // @GetMapping("/pelapor/dashboard")
    // public String dashboardPelapor(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/dashboard/dashboard";
    // }

    // @GetMapping("/pelapor/lapor/alam")
    // public String laporAlamPage(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/laporanBencana/laporBencanaAlam";
    // }

    // @PostMapping("/pelapor/lapor/alam")
    // public String submitLaporAlam(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "redirect:/pelapor/dashboard";
    // }

    // @GetMapping("/pelapor/lapor/mbg")
    // public String laporMbgPage(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/laporanBencana/laporaBencanaMBG";
    // }

    // @PostMapping("/pelapor/lapor/mbg")
    // public String submitLaporMbg(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "redirect:/pelapor/dashboard";
    // }

    // @GetMapping("/pelapor/profil")
    // public String profilPage(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/profil/profilPelapor";
    // }

    // @GetMapping("/pelapor/laporan")
    // public String detailLaporanPage(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/laporan/laporan";
    // }

    // @GetMapping("/pelapor/arsipLaporan")
    // public String arsipLaporanPage(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/arsipLaporan/arsipLaporan";
    // }

    // @GetMapping("/pelapor/arsipLaporan/detail")
    // public String detailArsipLaporanPage(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/arsipLaporan/laporan";
    // }

    // @GetMapping("/pelapor/history")
    // public String historyPage(HttpSession session, Model model) {
    //     if (!isPelaporLoggedIn(session, model)) return "redirect:/login";
    //     return "Pelapor/history/riwayatLaporan";
    // }

    // // DASHBOARD SEMENTARA ADMIN & PETUGAS =================

    // @GetMapping({"/admin/dashboard", "/petugas/dashboard"})
    // @ResponseBody
    // public String dashboardSementara(HttpSession session) {
    //     AuthUser user = (AuthUser) session.getAttribute("loggedInUser");
    //     if (user == null) {
    //         return "Belum login!";
    //     }
    //     return "Login Berhasil! Nama: " + user.getNama()
    //          + " | Role: " + user.getRole()
    //          + " | Status: " + user.getIsSubAdmin()
    //          + " | Wilayah: " + user.getWilayah();
    // }

    // ================= 5. HELPER =================

    private boolean isPelaporLoggedIn(HttpSession session, Model model) {
        AuthUser user = (AuthUser) session.getAttribute("loggedInUser");
        if (user == null || !"pelapor".equalsIgnoreCase(user.getRole())) {
            return false;
        }
        model.addAttribute("user", user);
        return true;
    }

    private String arahkanSesuaiRole(AuthUser user) {
        String role = user.getRole();
        if ("admin".equalsIgnoreCase(role)) {
            return "redirect:/admin/dashboard";
        } else if ("petugas".equalsIgnoreCase(role)) {
            return "redirect:/petugas/dashboard";
        } else if ("pelapor".equalsIgnoreCase(role)) {
            return "redirect:/pelapor/dashboard";
        }
        return "redirect:/login";
    }
}