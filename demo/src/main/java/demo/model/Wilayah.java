package demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Wilayah")
public class Wilayah {
    @Id
    @Column(name = "Id_Wilayah")
    private String idWilayah;

    @Column(name = "Nama_Wilayah")
    private String namaWilayah;

    @Column(name = "Jenis_Wilayah")
    private String jenisWilayah; // Kabupaten atau Kota  

    public String getLabel() {
        if (namaWilayah != null && jenisWilayah != null
                /**Mengecek double, misal: "Kota Kota Bandung*/
                && !namaWilayah.toLowerCase().startsWith(jenisWilayah.toLowerCase())) {
            return jenisWilayah + " " + namaWilayah;
        }
        return namaWilayah;
    }

    public String getIdWilayah() { return idWilayah; }
    public String getNamaWilayah() { return namaWilayah; }
    public String getJenisWilayah() { return jenisWilayah; }
}