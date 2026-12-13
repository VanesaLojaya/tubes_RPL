package demo.admin;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import demo.model.Petugas;
import demo.model.PetugasForm;
import demo.model.Todo;
import demo.repository.TodoRepository;
import demo.service.PetugasService;
import demo.service.StatistikService;
import demo.service.PenugasanService;

import org.springframework.ui.Model;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final PetugasService petugasService;
    private final StatistikService statistikService;
    private final TodoRepository todoRepo;
    private final PenugasanService penugasanService;
    
    public AdminController(PetugasService petugasService, StatistikService statistikService, TodoRepository todoRepo, PenugasanService penugasanService) {
        this.petugasService = petugasService;
        this.statistikService = statistikService;
        this.todoRepo = todoRepo;
        this.penugasanService = penugasanService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("laporanAktif", statistikService.laporanAktifSeminggu());
        model.addAttribute("daftarTodo", todoRepo.findAll(Sort.by("idTodo")));
        return "admin/dashboard";}
    
    @PostMapping("/dashboard/task")
    public String tambahTask(@RequestParam String isi) {
        if (!isi.isBlank()) {
            Todo t = new Todo();
            t.setIsi(isi.trim());
            todoRepo.save(t);
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/dashboard/task/{id}/hapus")
    public String hapusTask(@PathVariable Integer id) {
        todoRepo.deleteById(id);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/dashboard/task/{id}/toggle")
    public String toggleTask(@PathVariable Integer id) {
        todoRepo.findById(id).ifPresent(t -> {
            t.setSelesai(!t.isSelesai());
            todoRepo.save(t);
        });
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/kelola-petugas")
    public String daftarPetugas(@RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        Page<Petugas> hasil = petugasService.findPage(page);
        model.addAttribute("daftarPetugas", hasil.getContent());
        model.addAttribute("page", hasil.getNumber() + 1);                      // back to 1-based
        model.addAttribute("totalPages", Math.max(1, hasil.getTotalPages()));
        return "admin/kelola-petugas";
    }

    @GetMapping("/kelola-petugas/baru")
    public String formBaru(Model model) {
        model.addAttribute("petugasForm", new PetugasForm());
        model.addAttribute("daftarKota", petugasService.findAllWilayah());
        return "admin/buat-petugas";
    }

    @PostMapping("/kelola-petugas/baru")
    public String simpan(@ModelAttribute PetugasForm petugasForm) {
        petugasService.save(petugasForm);
        return "redirect:/admin/kelola-petugas";
    }

    @GetMapping("/kelola-petugas/{id}")
    public String profil(@PathVariable String id, Model model) {
        model.addAttribute("petugas", petugasService.findById(id));
        model.addAttribute("penugasan", penugasanService.statusPetugas(id));   // new
        return "admin/profil-petugas";
    }
}

    
