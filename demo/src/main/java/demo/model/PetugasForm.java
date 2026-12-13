package demo.model;

/**Menyimpan hasil submit dari form "Buat Petugas Baru"*/
public class PetugasForm {
    private boolean subAdmin;
    private String idWilayah;
    private String nama;
    private String email;
    private String password;
    private String tel;

    public boolean isSubAdmin() { return subAdmin; }
    public void setSubAdmin(boolean subAdmin) { this.subAdmin = subAdmin; }
    public String getIdWilayah() { return idWilayah; }
    public void setIdWilayah(String idWilayah) { this.idWilayah = idWilayah; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getTel() {return tel;}
    public void setTel(String tel) {this.tel = tel;}
}