package demo.service;

import demo.model.Petugas;
import demo.model.PetugasForm;
import demo.model.Wilayah;
import demo.repository.PetugasRepository;
import demo.repository.WilayahRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PetugasService {
    public static final int PER_PAGE = 10; // 2 columns x 5 rows
    private final PetugasRepository repo;
    private final WilayahRepository wilayahRepo;

    public PetugasService(PetugasRepository repo, WilayahRepository wilayahRepo) {
        this.repo = repo;
        this.wilayahRepo = wilayahRepo;
    }

    public List<Petugas> findAll() {
        return repo.findAll();
    }

    public List<Wilayah> findAllWilayah() {
        return wilayahRepo.findAllByOrderByNamaWilayahAsc();
    }

    public Petugas findById(String id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Petugas tidak ditemukan"));
    }

    public void save(PetugasForm f) {
        Petugas p = new Petugas();
        p.setIdPetugas(nextId());
        p.setNama(f.getNama());
        p.setEmail(f.getEmail());
        p.setPassword(f.getPassword());                
        p.setSubAdmin(f.isSubAdmin());
        p.setWilayah(wilayahRepo.findById(f.getIdWilayah()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kota tidak valid")));
        repo.save(p);
    }

    // Format ID Petugas: P001, P002, ...  
    private String nextId() {
        int max = repo.findAllIds().stream()
            .map(String::trim)
            .filter(id -> id.matches("P\\d{3}")) // Yang formatnya tidak sesuai diignore
            .mapToInt(id -> Integer.parseInt(id.substring(1)))
            .max().orElse(0);
        return String.format("P%03d", max + 1);
    }

    public Page<Petugas> findPage(int page) {
        Sort sort = Sort.by("idPetugas");
        Page<Petugas> hasil = repo.findAll(PageRequest.of(Math.max(page, 1) - 1, PER_PAGE, sort));
        // asked for a page past the end (e.g. ?page=99): go to the last one
        if (hasil.getTotalPages() > 0 && page > hasil.getTotalPages()) {
            hasil = repo.findAll(PageRequest.of(hasil.getTotalPages() - 1, PER_PAGE, sort));
        }
        return hasil;
    }
}