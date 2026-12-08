package demo.repository;

import demo.model.Laporan;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LaporanRepository extends JpaRepository<Laporan, Integer> {

    @Query("""
           select count(l) from Laporan l
           where l.statusVerifikasi = 'Valid'
             and l.statusPenanganan = :penanganan
             and l.waktuLaporan >= :sejak
           """)
    long calculateActivePeriod(@Param("penanganan") String penanganan,
                          @Param("sejak") LocalDateTime sejak);
}