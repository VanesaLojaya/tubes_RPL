package demo.admin;

import jakarta.servlet.http.HttpSession;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private static final int MAX_INCORRECT = 5;                      
    private static final Duration LOCK_DURATION = Duration.ofMinutes(10);

    private final JdbcTemplate jdbc;
    private final Map<String, Integer> incorrectAttempts = new ConcurrentHashMap<>();   
    private final Map<String, Instant> lockedUntil = new ConcurrentHashMap<>(); 

    public AuthController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping({"/", "/login"})
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "locked", required = false) String locked,
                            Model model) {
        model.addAttribute("loginError", error != null); // URL ada '?error'
        model.addAttribute("loginLocked", locked != null); // URL ada '?locked'
        return "login";
    }

    @PostMapping("/login")
    public String process(@RequestParam("email") String email,
                         @RequestParam("password") String password,
                         HttpSession session) {
        email = email.trim();
        String lock = email.toLowerCase();

        Instant until = lockedUntil.get(lock);
        if (until != null) { // Tolak login kalau email masih di-lock
            if (Instant.now().isBefore(until)) {
                return "redirect:/login?locked";
            }
            lockedUntil.remove(lock);     
            incorrectAttempts.remove(lock);
        }

        // Cek email + pass di database
        List<String> hasil = jdbc.queryForList(
            "SELECT Nama FROM Admin WHERE Email = ? AND Pass = ?", String.class, email, password);

        if (!hasil.isEmpty()) {
            incorrectAttempts.remove(lock); // Berhasil login = lock dihapus
            session.removeAttribute("petugasId");
            session.removeAttribute("petugas");
            session.setAttribute("admin", hasil.get(0)); // (menyimpan nama untuk header di topbar semua page admin)
            return "redirect:/admin/dashboard";
        }

        var hasil2 = jdbc.queryForList(
            "SELECT Id_Petugas, Nama FROM Petugas WHERE Email = ? AND Pass = ?", email, password);

        if (!hasil2.isEmpty()) {
            var petugasRow = hasil2.get(0);
            Object idVal = petugasRow.get("Id_Petugas");
            String namaVal = String.valueOf(petugasRow.get("Nama"));

            incorrectAttempts.remove(lock);
            session.removeAttribute("admin");
            session.setAttribute("petugasId", idVal != null ? idVal.toString() : null);
            session.setAttribute("petugas", namaVal);
            return "redirect:/petugas/beranda-laporan";
        }

        int incorrect = incorrectAttempts.merge(lock, 1, Integer::sum);
        if (incorrect>=MAX_INCORRECT) {
            lockedUntil.put(lock, Instant.now().plus(LOCK_DURATION));
            return "redirect:/login?locked";
        }
        return "redirect:/login?error";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}