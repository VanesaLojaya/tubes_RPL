package demo.service;

import demo.repository.LaporanRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class StatistikService {
    private final LaporanRepository repo;

    public StatistikService(LaporanRepository repo) {
        this.repo = repo;
    }

    // Jumlah laporan aktif = aktif & sedang ditangani
    public long laporanAktifSeminggu() {
        return repo.calculateActivePeriod("Sedang ditangani", LocalDateTime.now().minusWeeks(1));
    }
}