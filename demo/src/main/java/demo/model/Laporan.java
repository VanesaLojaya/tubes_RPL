package demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Laporan")
public class Laporan {
    @Id
    @Column(name = "Id_Laporan")
    private Integer idLaporan;

    @Column(name = "Waktu_Laporan")
    private LocalDateTime waktuLaporan;

    @Column(name = "Status_Verifikasi")
    private String statusVerifikasi; // 'Menunggu Verifikasi' / 'Valid' / 'Tidak Valid'

    @Column(name = "Status_Penanganan")
    private String statusPenanganan; // 'Belum ditangani' / 'Sedang ditangani' / 'Selesai'

    public Integer getIdLaporan() { return idLaporan; }
    public LocalDateTime getWaktuLaporan() { return waktuLaporan; }
    public String getStatusVerifikasi() { return statusVerifikasi; }
    public String getStatusPenanganan() { return statusPenanganan; }
}