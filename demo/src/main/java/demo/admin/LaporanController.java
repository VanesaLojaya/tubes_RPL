package demo.admin;

import demo.service.LaporanService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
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

    /*Contoh: (semua parameter opsional)
    /admin/beranda-laporan?page=2&jenis=1&provinsi=32&wilayah=3273&tanggal=2026-10-12*/
    @GetMapping
    public String daftar(@RequestParam(value = "page", defaultValue = "1") int page,
                         @RequestParam(value = "jenis", required = false) Integer jenis,
                         @RequestParam(value = "provinsi", required = false) String provinsi,
                         @RequestParam(value = "wilayah", required = false) String wilayah,
                         @RequestParam(value = "tanggal", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
                         Model model) {
        int totalPages = service.amountOfPages(jenis, provinsi, wilayah, tanggal);
        int pageNum = Math.min(Math.max(page, 1), totalPages);
        model.addAttribute("daftarLaporan", service.list(pageNum, jenis, provinsi, wilayah, tanggal));
        model.addAttribute("page", pageNum);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("filter", service.filter(jenis, provinsi, wilayah, tanggal));
        return "admin/beranda-laporan";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable int id, Model model) {
        model.addAttribute("laporan", service.detail(id));
        model.addAttribute("updates", service.updateDariPelapor(id));
        return "admin/detail-laporan";
    }
}