package demo.admin;

import demo.service.LaporanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/beranda-laporan")
public class LaporanController {
    private final LaporanService service;

    public LaporanController(LaporanService service) {
        this.service = service;
    }

    @GetMapping
    public String daftar(@RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        int totalPages = service.amountOfPages();
        int pageNum = Math.min(Math.max(page, 1), totalPages);   
        model.addAttribute("daftarLaporan", service.list(pageNum));
        model.addAttribute("page", pageNum);
        model.addAttribute("totalPages", totalPages);
        return "admin/beranda-laporan";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable int id, Model model) {
        model.addAttribute("laporan", service.detail(id));
        model.addAttribute("updates", service.updateDariPelapor(id));
        return "admin/detail-laporan";
    }
}