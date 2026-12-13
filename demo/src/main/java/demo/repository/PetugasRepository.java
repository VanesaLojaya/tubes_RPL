package demo.repository;

import demo.model.Petugas;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PetugasRepository extends JpaRepository<Petugas, String> {
    @Query("select p.idPetugas from Petugas p")
    List<String> findAllIds();
    Page<Petugas> findByWilayah_IdWilayah(String idWilayah, Pageable pageable);
}

