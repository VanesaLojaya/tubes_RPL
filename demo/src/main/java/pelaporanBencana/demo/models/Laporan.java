package pelaporanBencana.demo.models;

import java.time.LocalDateTime;

public class Laporan {

    private String emailPembuat;
    private int idBencana;
    private String idKelurahan;
    private String isiLaporan;
    private LocalDateTime waktuKejadian;
    private String waktuLaporan;
    private String statusVerifikasi;
    private String statusPenanganan;
    private String emailPetugasVerifikasi;
    private String foto;

    public Laporan(String emailPembuat, int idBencana, String idKelurahan, String isiLaporan,
                   LocalDateTime waktuKejadian, String waktuLaporan, String statusVerifikasi,
                   String statusPenanganan, String emailPetugasVerifikasi, String foto) {
        this.emailPembuat = emailPembuat;
        this.idBencana = idBencana;
        this.idKelurahan = idKelurahan;
        this.isiLaporan = isiLaporan;
        this.waktuKejadian = waktuKejadian;
        this.waktuLaporan = waktuLaporan;
        this.statusVerifikasi = statusVerifikasi;
        this.statusPenanganan = statusPenanganan;
        this.emailPetugasVerifikasi = emailPetugasVerifikasi;
        this.foto = foto;
    }

    // public String getEmailPembuat(){return emailPembuat;}
    // public int getId(){return idBencana;}
    // public String getKelurahan(){return idKelurahan;}
    // public String getIsiLaporan(){return isiLaporan;}
    // public LocalDateTime getWaktuKejadian(){return waktuKejadian;}
    public String getWaktuLaporan(){ return waktuLaporan;}
    public String getStatusVerifikasi(){return statusVerifikasi;}
    public String getStatusPenanganan(){return statusPenanganan;}
    public String getEmailPetugasVerifikasi(){ return emailPetugasVerifikasi;}
    public String getFoto(){return foto;}
    
}