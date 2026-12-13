package demo.petugas;

import demo.model.Petugas;
import demo.repository.PetugasRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Menyediakan petugas yang sedang login sebagai ${petugasLogin} di SEMUA halaman di package demo.petugas,
 * jadi tidak perlu ditambahkan satu per satu di tiap controller.
 */
@ControllerAdvice(basePackages = "demo.petugas")
public class PetugasAdvice {

    private final PetugasRepository repo;

    public PetugasAdvice(PetugasRepository repo) {
        this.repo = repo;
    }

  /*
    @ModelAttribute("petugasLogin")
    public Petugas petugasLogin(HttpSession session) {
        Object id = session.getAttribute("petugasId");     // diisi oleh halaman login petugas
        return id == null ? null : repo.findById(id.toString()).orElse(null);
    }
  */

    @ModelAttribute("petugasLogin")
    public Petugas petugasLogin(HttpSession session) {
        Object id = session.getAttribute("petugasId");
        if (id == null) {                                   // TEMP: until the real petugas login exists. DELETE this block.
            id = "P067";
            session.setAttribute("petugasId", id);
        }
        return repo.findById(id.toString()).orElse(null);
    }
}