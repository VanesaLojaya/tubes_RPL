package demo.admin;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import demo.model.Petugas;
import demo.model.PetugasForm;
import demo.service.PetugasService;
import demo.service.StatistikService;

import org.springframework.ui.Model;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final PetugasService petugasService;
    private final StatistikService statistikService;
    
    public AdminController(PetugasService petugasService, StatistikService statistikService) {
        this.petugasService = petugasService;
        this.statistikService = statistikService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("laporanAktif", statistikService.laporanAktifSeminggu());
        return "admin/dashboard";}

    @GetMapping("/impor-data")
    public String imporData() { return "admin/impor-data"; }

    @GetMapping("/aktivitas-terbaru")
    public String aktivitasTerbaru() { return "admin/aktivitas-terbaru"; }

    @GetMapping("/todo-list")
    public String todoList() { return "admin/todo-list"; }

    /*@GetMapping("/kelola-petugas")
    public String daftarPetugas(Model model) {
        model.addAttribute("daftarPetugas", petugasService.findAll());
        return "admin/kelola-petugas";
    }*/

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
        return "admin/profil-petugas";
    }
}

    
