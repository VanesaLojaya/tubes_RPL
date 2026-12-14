package demo.petugas;

import demo.model.Petugas;
import demo.model.PetugasForm;
import demo.repository.PetugasRepository;
import demo.service.PetugasService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Kelola Petugas untuk SUB-ADMIN: hanya petugas di wilayah sub-admin itu sendiri. */
@Controller
@RequestMapping("/petugas/kelola-petugas")
public class PetugasKelolaController {

    private static final int PER_PAGE = 10;

    private final PetugasRepository repo;
    private final PetugasService petugasService;

    public PetugasKelolaController(PetugasRepository repo, PetugasService petugasService) {
        this.repo = repo;
        this.petugasService = petugasService;
    }

    @GetMapping
    public String daftar(@RequestParam(value = "page", defaultValue = "1") int page,
                         @SessionAttribute(name = "petugasId", required = false) String petugasId,
                         Model model) {
        if (petugasId == null) {return "redirect:/login";}
        Petugas subAdmin = subAdmin(petugasId);
        String idWilayah = subAdmin.getWilayah().getIdWilayah();
        
        Sort urut = Sort.by("nama");
        Page<Petugas> hasil = repo.findByWilayah_IdWilayah(idWilayah, PageRequest.of(Math.max(page, 1) - 1, PER_PAGE, urut));
        if (hasil.getTotalPages() > 0 && page > hasil.getTotalPages()) {      // halaman melewati batas: ke halaman terakhir
            hasil = repo.findByWilayah_IdWilayah(idWilayah, PageRequest.of(hasil.getTotalPages() - 1, PER_PAGE, urut));
        }

        model.addAttribute("daftarPetugas", hasil.getContent());
        model.addAttribute("page", hasil.getNumber() + 1);
        model.addAttribute("totalPages", Math.max(1, hasil.getTotalPages()));
        return "petugas/kelola-petugas";
    }

    @GetMapping("/baru")
    public String formBaru(@SessionAttribute(name = "petugasId", required = false) String petugasId) {
        if (petugasId == null) {return "redirect:/login";}
        subAdmin(petugasId);                       // hanya memeriksa bahwa ini sub-admin
        return "petugas/tambah-petugas";
    }

    @PostMapping("/baru")
    public String simpan(@RequestParam("nama") String nama,
                         @RequestParam("email") String email,
                         @RequestParam("tel") String tel,
                         @RequestParam("password") String password,
                         @SessionAttribute(name = "petugasId", required = false) String petugasId,
                         RedirectAttributes ra) {
        if (petugasId == null) {return "redirect:/login";}
        Petugas subAdmin = subAdmin(petugasId);     
           
        try {
            periksa(nama, email, tel, password);

            PetugasForm form = new PetugasForm();
            form.setNama(nama.trim());
            form.setEmail(email.trim());
            form.setTel(tel.trim());
            form.setPassword(password);
            form.setIdWilayah(subAdmin.getWilayah().getIdWilayah());   // SELALU wilayah sub-admin sendiri, bukan dari form
            form.setSubAdmin(false);                                    // sub-admin hanya membuat petugas biasa

            petugasService.save(form);
            ra.addFlashAttribute("pesan", "Petugas berhasil ditambahkan.");
            return "redirect:/petugas/kelola-petugas";

        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        /*} catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("galat", "Email sudah dipakai petugas lain.");
        }*/
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("galat", "Gagal menyimpan: " + e.getMostSpecificCause().getMessage());
        }
        return "redirect:/petugas/kelola-petugas/baru";
    }

    // Helper method
    /** Petugas yang login, dan harus sub-admin. Petugas biasa yang mengetik alamat ini langsung mendapat 403. */
    private Petugas subAdmin(String petugasId) {
        Petugas p = repo.findById(petugasId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Silakan login kembali."));
        if (!p.isSubAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Halaman ini hanya untuk sub-admin.");
        }
        return p;
    }

    private static void periksa(String nama, String email, String tel, String password) {
        if (nama == null || nama.isBlank() || email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Nama, email, dan kata sandi harus diisi.");
        }
        if (nama.trim().length() > 100 || email.trim().length() > 100) {
            throw new IllegalArgumentException("Nama dan email maksimal 100 karakter.");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        if (tel.length()<7){
            throw new IllegalArgumentException("Gunakan nomor telepon yang benar.");
        }
        if (password.length() > 255) {
            throw new IllegalArgumentException("Kata sandi terlalu panjang.");
        }
    }
}