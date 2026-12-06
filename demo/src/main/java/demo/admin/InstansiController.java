package demo.admin;

import demo.model.InstansiForm;
import demo.model.InstansiPembantu;
import demo.repository.InstansiRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/kelola-instansi")
public class InstansiController {
    private static final int PER_PAGE = 10;
    private final InstansiRepository repo; 

    public InstansiController(InstansiRepository repo) {
        this.repo = repo;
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

    @GetMapping
    public String daftar(@RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        int totalPages = Math.max(1, (int) Math.ceil(repo.count() / (double) PER_PAGE));
        int pageNum = Math.min(Math.max(page, 1), totalPages);

        Page<InstansiPembantu> hasil = repo.findAll(
            PageRequest.of(pageNum - 1, PER_PAGE, Sort.by("nama")));

        model.addAttribute("daftarInstansi", hasil.getContent());
        model.addAttribute("page", pageNum);
        model.addAttribute("totalPages", totalPages);
        return "admin/kelola-instansi";
    }
}