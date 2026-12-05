package demo.repository;

import demo.model.InstansiPembantu;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstansiRepository extends JpaRepository<InstansiPembantu, Integer> {
    List<InstansiPembantu> findAllByOrderByNamaAsc();   
}