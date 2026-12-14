package demo.petugas;

import demo.model.Petugas;
import demo.repository.PetugasRepository;
import demo.service.LaporanPetugasService;
import demo.service.LaporanService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/petugas")
public class PetugasLaporanController {

    private final LaporanService service;
    private final LaporanPetugasService petugasService;
    private final PetugasRepository petugasRepo;

    public PetugasLaporanController(LaporanService service, LaporanPetugasService petugasService,
                                    PetugasRepository petugasRepo) {
        this.service = service;
        this.petugasService = petugasService;
        this.petugasRepo = petugasRepo;
    }

    @GetMapping
    public String awal() {
        return "redirect:/petugas/beranda-laporan";
    }

    @GetMapping("/beranda-laporan")
    public String daftar(@RequestParam(value = "page", defaultValue = "1") int page,
                         @RequestParam(value = "jenis", required = false) Integer jenis,
                         @RequestParam(value = "tanggal", required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
                         @SessionAttribute(name = "petugasId", required = false) String petugasId,
                         Model model) {
        
        if (petugasId == null) {return "redirect:/login";}

        String wilayahSaya = wilayahSaya(petugasId);

        int totalPages = service.amountOfPages(jenis, null, wilayahSaya, tanggal);
        int pageNum = Math.min(Math.max(page, 1), totalPages);
        model.addAttribute("daftarLaporan", service.list(pageNum, jenis, null, wilayahSaya, tanggal));
        model.addAttribute("page", pageNum);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("filter", service.filter(jenis, null, null, tanggal));
        model.addAttribute("sembunyikanLokasi", true); 
        return "petugas/beranda-laporan";
    }

    // keterangan laporan 
    @GetMapping("/beranda-laporan/{id}")
    public String detail(@PathVariable int id,
                         @SessionAttribute(name = "petugasId", required = false) String petugasId,
                         Model model) {
        if (petugasId == null) {return "redirect:/login";}
        petugasService.pastikanDiWilayah(id, wilayahSaya(petugasId)); // coba2 buka laporan wilayah lain: 404

        model.addAttribute("idLaporan", id);
        model.addAttribute("laporan", service.detail(id));              
        model.addAttribute("edit", petugasService.ambil(id));    
        model.addAttribute("opsiInstansi", petugasService.opsiInstansi());
        model.addAttribute("updates", service.updateDariPelapor(id));
        return "petugas/keterangan-laporan";
    }

    @PostMapping("/beranda-laporan/{id}/verifikasi")
    public String verifikasi(@PathVariable int id,
                             @RequestParam("status") String status,
                             @RequestParam(value = "alasan", required = false) String alasan,
                             @SessionAttribute(name = "petugasId", required = false) String petugasId,
                             RedirectAttributes ra) {
        if (petugasId == null) {return "redirect:/login";}
        petugasService.pastikanDiWilayah(id, wilayahSaya(petugasId));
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
                             @SessionAttribute(name = "petugasId", required = false) String petugasId,
                             RedirectAttributes ra) {
        if (petugasId == null) {return "redirect:/login";}
        petugasService.pastikanDiWilayah(id, wilayahSaya(petugasId));
        return jalankan(id, ra, "Keterangan laporan diperbarui.",
            () -> petugasService.simpanKeterangan(id, penanganan, idInstansi, pakaian, obat, makanan, luka, hilang, jiwa));
    }

    // AI
    @GetMapping("/pengumuman/baru")
    public String formPengumumanBaru(@RequestParam(value = "laporan", required = false) Integer idLaporan,
                                     @SessionAttribute(name = "petugasId", required = false) String petugasId,
                                     Model model) {
        if (petugasId == null) {return "redirect:/login";}
        if (idLaporan != null) {
            petugasService.pastikanDiWilayah(idLaporan, wilayahSaya(petugasId));
            model.addAttribute("idLaporan", idLaporan);
            model.addAttribute("laporan", service.detail(idLaporan));
        }
        return "petugas/buat-pengumuman";
    }

    // Helper Method (dibuat AI)
    /** Id wilayah tempat petugas yang login bertugas. */
    private String wilayahSaya(String petugasId) {
        return petugasRepo.findById(petugasId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Silakan login kembali."))
            .getWilayah().getIdWilayah();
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

    /*@GetMapping("/profil")
    public String detailAkunPetugas(
            @SessionAttribute(name = "petugasId", required = false) String petugasId,
            Model model) {
        if (petugasId == null) {
            return "redirect:/login";
        }

        var petugas = petugasRepo.findById(petugasId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Silakan login kembali."));

        model.addAttribute("petugas", petugas);
        return "petugas/detail-akun-petugas";
    }*/

    @GetMapping("/profil")
    public String profilPetugas(
            @SessionAttribute(name = "petugasId", required = false) String petugasId,
            Model model) {
        if (petugasId == null || petugasId.isBlank()) {
            return "redirect:/login";
        }

        Petugas petugas = petugasRepo.findById(petugasId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Silakan login kembali."));

        model.addAttribute("petugas", petugas);
        model.addAttribute("isSubadmin", petugas.isSubAdmin());
        return "petugas/profil-petugas";
    }
}