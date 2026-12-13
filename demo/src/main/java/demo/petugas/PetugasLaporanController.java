package demo.petugas;

import demo.service.LaporanService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/petugas")
public class PetugasLaporanController {

    private final LaporanService service;

    public PetugasLaporanController(LaporanService service) {
        this.service = service;
    }

    /** Setelah login, petugas diarahkan ke /petugas (atau langsung ke /petugas/beranda-laporan). */
    @GetMapping
    public String awal() {
        return "redirect:/petugas/beranda-laporan";
    }

    /** Sama dengan beranda laporan admin: daftar yang sama, filter yang sama. */
    @GetMapping("/beranda-laporan")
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
        return "petugas/beranda-laporan";
    }
}