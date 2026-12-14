package demo.model;
import jakarta.persistence.*;

@Entity
@Table(name = "Petugas")
public class Petugas {
    @Id
    @Column(name = "Id_Petugas")
    private String idPetugas;

    @Column(name = "Nama")
    private String nama;            

    @Column(name = "Email")
    private String email;

    @Column(name = "Nomor_Telepon")
    private String nomorTelepon;

    @Column(name = "Pass")
    private String password;            

    @Column(name = "Is_SubAdmin")
    private String subAdminFlag;  

    @ManyToOne
    @JoinColumn(name = "Id_Wilayah")
    private Wilayah wilayah;        

    public String getInisial() {
        StringBuilder sb = new StringBuilder();
        if (nama != null) {
            for (String w : nama.trim().split("\\s+")) {
                if (sb.length() < 2 && !w.isEmpty()) sb.append(Character.toUpperCase(w.charAt(0)));
            }
        }
        return sb.toString();
    }

    public boolean isSubAdmin() { return subAdminFlag != null && "1".equals(subAdminFlag.trim()); }
    public void setSubAdmin(boolean b) { this.subAdminFlag = b ? "1" : "0"; }
    public String getStatusSubAdmin() {
        return isSubAdmin() ? "Ya" : "Tidak";
    }

    public String getIdPetugas() { return idPetugas; }
    public void setIdPetugas(String idPetugas) { this.idPetugas = idPetugas; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNomorTelepon() { return nomorTelepon; }
    public void setNomorTelepon(String nomorTelepon) { this.nomorTelepon = nomorTelepon; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Wilayah getWilayah() { return wilayah; }
    public void setWilayah(Wilayah wilayah) { this.wilayah = wilayah; }
}