package pelaporanBencana.demo.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pelaporanBencana.demo.AuthUser;
import pelaporanBencana.demo.models.Pelapor;
import pelaporanBencana.demo.repository.AuthRepository;
import pelaporanBencana.demo.service.AuthService;

@Controller
public class LoginController {

    private static final int MAX_INCORRECT = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(10);

    private final AuthService authService;
    private final AuthRepository authRepository;
    private final Map<String, Integer> incorrectAttempts = new ConcurrentHashMap<>();
    private final Map<String, Instant> lockedUntil = new ConcurrentHashMap<>();

    public LoginController(AuthService authService, AuthRepository authRepository) {
        this.authService = authService;
        this.authRepository = authRepository;
    }

    @ModelAttribute("hasUnreadNotif")
    public boolean hasUnreadNotif() {
        return false;
    }

    @ModelAttribute
    public void populateGlobalNavbar(HttpSession session, HttpServletResponse response, Model model){
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        AuthUser user = (AuthUser) session.getAttribute("loggedInUser");
    }

    // ====================================================================================================
    // Login dan Logout central untuk semua role

    @GetMapping({"/", "/login"})
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "locked", required = false) String locked,
                            HttpSession session,
                            Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute("loggedInUser");

        if (currentUser != null) { return arahkanSesuaiRole(currentUser);}

        model.addAttribute("loginError", error != null);
        model.addAttribute("loginLocked", locked != null);
        return "Pelapor/login/pelaporLogin";
    }

    @PostMapping({"/login", "/pelapor/login"})
    public String processLogin(@RequestParam(value = "email", defaultValue = "") String email,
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
        } catch (IllegalArgumentException ignored) {
        }

        if (user != null) {
            incorrectAttempts.remove(emailBersih);
            session.setAttribute("loggedInUser", user);
            return arahkanSesuaiRole(user);
        }

        int incorrect = incorrectAttempts.merge(emailBersih, 1, Integer::sum);
        if (incorrect >= MAX_INCORRECT) {
            lockedUntil.put(emailBersih, Instant.now().plus(LOCK_DURATION));
            return "redirect:/login?locked";
        }
        return "redirect:/login?error";
    }

    @GetMapping({"/logout", "/pelapor/logout", "/pelapor/login", "/petugas/login"})
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

// ====================================================================================================
    // Registrasi dan verifikasi kode OTP

    @GetMapping("/pelapor/registrasi")
    public String registrasiPage() {
        return "Pelapor/registrasi/registrasiPelapor";
    }

    @PostMapping("/pelapor/registrasi")
    public String processRegistrasi(@RequestParam String fullName,
                                    @RequestParam String nik,
                                    @RequestParam String email,
                                    @RequestParam String password,
                                    @RequestParam String confirmPassword,
                                    HttpSession session,
                                    Model model) {
        String emailBersih = email.trim().toLowerCase();
        String nikBersih = nik.trim();

        if (!password.equals(confirmPassword)) {
            model.addAttribute("regisError", "Konfirmasi password tidak cocok.");
            return "Pelapor/registrasi/registrasiPelapor";
        }

        if (password.length() < 6) {
            model.addAttribute("regisError", "Password minimal 6 karakter.");
            return "Pelapor/registrasi/registrasiPelapor";
        }

        if (nikBersih.length() != 16) {
            model.addAttribute("regisError", "NIK harus terdiri dari 16 digit.");
            return "Pelapor/registrasi/registrasiPelapor";
        }

        if (authRepository.isEmailorNIKTerdaftar(emailBersih, nikBersih)) {
            model.addAttribute("regisError", "Email atau NIK sudah terdaftar.");
            return "Pelapor/registrasi/registrasiPelapor";
        }

        Pelapor calonPelapor = new Pelapor(nikBersih, emailBersih, fullName.trim(), password);
        session.setAttribute("pendingPelapor", calonPelapor);
        return "redirect:/pelapor/otp";
    }

    @GetMapping("/pelapor/otp")
    public String otpPage(HttpSession session) {
        if (session.getAttribute("pendingPelapor") == null) {
            return "redirect:/pelapor/registrasi";
        }
        return "Pelapor/registrasi/masukkanOTP";
    }

    @PostMapping("/pelapor/otp")
    public String processOtp(@RequestParam String otpCode,
                             HttpSession session,
                             Model model) {
        Pelapor calon = (Pelapor) session.getAttribute("pendingPelapor");

        if (calon == null || otpCode.trim().isEmpty()) {
            model.addAttribute("otpError", "Masukkan kode OTP terlebih dahulu");
            return "redirect:/pelapor/registrasi";
        }

        authService.daftarPelaporBaru(calon);
        session.removeAttribute("pendingPelapor");

        // Otomatis login agar tombol "Masuk ke Dashboard" di regisBerhasil.html langsung masuk
        AuthUser newUser = new AuthUser(calon.getNik(), calon.getEmail(), calon.getNama(),
                null, "pelapor", null, false, null);
        session.setAttribute("loggedInUser", newUser);

        return "redirect:/pelapor/regis-berhasil";
    }

    @GetMapping("/pelapor/regis-berhasil")
    public String regisBerhasilPage() {
        return "Pelapor/registrasi/regisBerhasil";
    }

    // ================= 3. LUPA PASSWORD =================

    @GetMapping("/pelapor/lupa-password")
    public String lupaPasswordPage() {
        return "Pelapor/login/lupaPassword";
    }

    @PostMapping("/pelapor/lupa-password")
    public String processLupaPassword(@RequestParam String email,
                                      @RequestParam String password,
                                      @RequestParam String confirmPassword,
                                      Model model) {
        String emailBersih = email.trim().toLowerCase();

        if (!password.equals(confirmPassword)) {
            model.addAttribute("resetError", "Konfirmasi password baru tidak sama.");
            return "Pelapor/login/lupaPassword";
        }

        if (password.length() < 6) {
            model.addAttribute("resetError", "Password minimal 6 karakter.");
            return "Pelapor/login/lupaPassword";
        }

        boolean berhasil = authService.resetPassword(emailBersih, password);
        if (!berhasil) {
            model.addAttribute("resetError", "Email tidak ditemukan dalam sistem.");
            return "Pelapor/login/lupaPassword";
        }

        return "redirect:/login";
    }

    // ================= HELPER =================

    private String arahkanSesuaiRole(AuthUser user) {
        String role = user.getRole().toLowerCase();
        if(role.equals("admin")){
            return "redirect:/admin/dashboard";
        }
        else if(role.equals("petugas")){
            return "redirect:/petugas/dashboard";
        }
        else if(role.equals("pelapor")){
            return "redirect:/pelapor/dashboard";
        }
        else return "redirect:/login";
    }
}