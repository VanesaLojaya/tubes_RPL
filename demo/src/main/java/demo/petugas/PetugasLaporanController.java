package demo.petugas;

import demo.service.LaporanPetugasService;
import demo.service.LaporanService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/petugas")
public class PetugasLaporanController {

    private final LaporanService service;
    private final LaporanPetugasService petugasService;

    public PetugasLaporanController(LaporanService service, LaporanPetugasService petugasService) {
        this.service = service;
        this.petugasService = petugasService;
    }

    /** Setelah login, petugas diarahkan ke /petugas (atau langsung ke /petugas/beranda-laporan). */
    @GetMapping
    public String awal() {
        return "redirect:/petugas/beranda-laporan";
    }

    // ---------------- daftar laporan ----------------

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

    // ---------------- keterangan laporan ----------------

    @GetMapping("/beranda-laporan/{id}")
    public String detail(@PathVariable int id, Model model) {
        model.addAttribute("idLaporan", id);
        model.addAttribute("laporan", service.detail(id));               // untuk tampilan: foto, judul, tanggal, lokasi, ...
        model.addAttribute("edit", petugasService.ambil(id));            // nilai saat ini untuk form
        model.addAttribute("opsiInstansi", petugasService.opsiInstansi());
        model.addAttribute("updates", service.updateDariPelapor(id));
        return "petugas/keterangan-laporan";
    }

    @PostMapping("/beranda-laporan/{id}/verifikasi")
    public String verifikasi(@PathVariable int id,
                             @RequestParam("status") String status,
                             @RequestParam(value = "alasan", required = false) String alasan,
                             @SessionAttribute("petugasId") String petugasId,
                             RedirectAttributes ra) {
        return jalankan(id, ra, "Verifikasi laporan disimpan.",
            () -> petugasService.simpanVerifikasi(id, status, alasan, petugasId));
    }

    @PostMapping("/beranda-laporan/{id}/keterangan")
    public String keterangan(@PathVariable int id,
                             @RequestParam("penanganan") String penanganan,
                             @RequestParam(value = "idInstansi", required = false) Integer idInstansi,
                             @RequestParam(value = "pakaian", defaultValue = "0") int pakaian,
                             @RequestParam(value = "obat", defaultValue = "0") int obat,
                             @RequestParam(value = "makanan", defaultValue = "0") int makanan,
                             @RequestParam(value = "luka", defaultValue = "0") int luka,
                             @RequestParam(value = "hilang", defaultValue = "0") int hilang,
                             @RequestParam(value = "jiwa", defaultValue = "0") int jiwa,
                             RedirectAttributes ra) {
        return jalankan(id, ra, "Keterangan laporan diperbarui.",
            () -> petugasService.simpanKeterangan(id, penanganan, idInstansi, pakaian, obat, makanan, luka, hilang, jiwa));
    }

    /** Menjalankan aksi, lalu kembali ke halaman laporan dengan pesan berhasil atau pesan kesalahan. */
    private String jalankan(int id, RedirectAttributes ra, String pesanSukses, Runnable aksi) {
        try {
            aksi.run();
            ra.addFlashAttribute("pesan", pesanSukses);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/petugas/beranda-laporan/" + id;
    }
}