package demo.model;
import jakarta.persistence.*;

@Entity
@Table(name = "Instansi_Pembantu")
public class InstansiPembantu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   
    @Column(name = "Id_Instansi")
    private Integer idInstansi;

    @Column(name = "Nama_Instansi")
    private String nama;

    public Integer getIdInstansi() { return idInstansi; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
}