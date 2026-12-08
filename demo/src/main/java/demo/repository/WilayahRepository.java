package demo.repository;

import demo.model.Wilayah;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WilayahRepository extends JpaRepository<Wilayah, String> {
    List<Wilayah> findAllByOrderByNamaWilayahAsc();
}