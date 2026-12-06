package demo.admin;

import demo.model.HasilImpor;
import demo.model.JenisImpor;
import demo.service.ImporService;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/impor-data")
public class ImporController {
    private final ImporService service;

    public ImporController(ImporService service) {
        this.service = service;
    }

    @GetMapping
    public String halaman(Model model) {
        model.addAttribute("jenisList", JenisImpor.values());
        return "admin/impor-data";
    }

    @PostMapping
    public String unggah(@RequestParam("jenis") String jenis,
                         @RequestParam("file") MultipartFile file,
                         RedirectAttributes ra) {
        HasilImpor hasil;
        try {
            JenisImpor j = JenisImpor.valueOf(jenis);
            hasil = service.impor(j, file);
        } catch (IllegalArgumentException e) {
            // bisa dari nama tabel yang tidak dikenal, atau CSV yang rusak, dst
            hasil = HasilImpor.gagal("Impor gagal: pilihan tabel atau isi file CSV tidak valid.", List.of(), 0);
        } catch (IOException | UncheckedIOException e) {
            hasil = HasilImpor.gagal("File tidak bisa dibaca. Pastikan formatnya CSV (UTF-8).", List.of(), 0);
        } catch (DataAccessException e) {
            // @Transactional membatalkan semua yang sudah masuk, jadi tidak ada data setengah jalan
            hasil = HasilImpor.gagal("Gagal menyimpan ke database, tidak ada data yang tersimpan.",
                List.of(e.getMostSpecificCause().getMessage()), 0);
        }

        ra.addFlashAttribute("hasil", hasil);
        ra.addFlashAttribute("jenisDipilih", jenis); //(supaya pilihan tabel tidak hilang setelah beres upload)
        return "redirect:/admin/impor-data";
    }
}