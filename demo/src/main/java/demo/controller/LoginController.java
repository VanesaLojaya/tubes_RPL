package demo.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import demo.AuthUser;
import demo.models.Pelapor;
import demo.repository.AuthRepository;
import demo.service.AuthService;

@Controller
public class LoginController {


    private final AuthService authService;
    private final AuthRepository authRepository;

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
                            HttpSession session,
                            Model model) {
        AuthUser currentUser = (AuthUser) session.getAttribute("loggedInUser");
        if (currentUser != null) {
            return arahkanSesuaiRole(currentUser);
        }

        model.addAttribute("loginError", error != null);
        return "Pelapor/login/pelaporLogin";
    }

    @PostMapping({"/login", "/pelapor/login"})
    public String processLogin(@RequestParam(value = "email", defaultValue = "") String email,
                               @RequestParam(value = "password", defaultValue = "") String password,
                               HttpSession session) {
        String emailBersih = email.trim().toLowerCase();

        AuthUser user = null;
        try {
            user = authService.authenticate(emailBersih, password);
        }
        catch (IllegalArgumentException ignored) {
        }

        if (user != null) {
            session.setAttribute("loggedInUser", user);
            return arahkanSesuaiRole(user);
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

        if (password.length() < 8) {
            
            model.addAttribute("regisError", "Password minimal 8 karakter.");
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
    public String processOtp(@RequestParam(value = "otpCode", defaultValue = "") String otpCode,
                             HttpSession session, Model model) {
        
                                Pelapor calon = (Pelapor) session.getAttribute("pendingPelapor");

        if (calon == null) {
            return "redirect:/pelapor/registrasi";
        }

        if (otpCode.trim().isEmpty()) {
            
            model.addAttribute("otpError", "Masukkan kode OTP terlebih dahulu");
            return "Pelapor/registrasi/masukkanOTP";
        }

        authService.daftarPelaporBaru(calon);
        session.removeAttribute("pendingPelapor");

        AuthUser newUser = new AuthUser(calon.getNik(), calon.getEmail(), calon.getNama(),
                                        null, "pelapor", null, false, null);
        session.setAttribute("loggedInUser", newUser);

        return "redirect:/pelapor/regis-berhasil";
    }

    @GetMapping("/pelapor/regis-berhasil")
    public String regisBerhasilPage() {
        return "Pelapor/registrasi/regisBerhasil";
    }

    // =========================================================================================================================================================
    // Lupa Password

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

        if (password.length() < 8) {
            model.addAttribute("resetError", "Password minimal 8 karakter.");
            return "Pelapor/login/lupaPassword";
        }

        boolean berhasil = authService.resetPassword(emailBersih, password);
        if (!berhasil) {
            model.addAttribute("resetError", "Email tidak ditemukan dalam sistem.");
            return "Pelapor/login/lupaPassword";
        }

        return "redirect:/login";
    }

    // =========================================================================================================================================================
    // Path ke page masing-masing user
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