package demo.admin;

import demo.model.InstansiForm;
import demo.model.InstansiPembantu;
import demo.repository.InstansiRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/kelola-instansi")
public class InstansiController {

    private final InstansiRepository repo;

    public InstansiController(InstansiRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public String daftar(Model model) {
        model.addAttribute("daftarInstansi", repo.findAllByOrderByNamaAsc());
        return "admin/kelola-instansi";
    }

    @GetMapping("/baru")
    public String formBaru(Model model) {
        model.addAttribute("instansiForm", new InstansiForm());
        return "admin/buat-instansi";
    }

    @PostMapping("/baru")
    public String simpan(@ModelAttribute InstansiForm instansiForm) {
        InstansiPembantu i = new InstansiPembantu();
        i.setNama(instansiForm.getNama().trim());
        repo.save(i);
        return "redirect:/admin/kelola-instansi";
    }
}