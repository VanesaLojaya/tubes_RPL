package pelaporanBencana.demo.models;

public class Petugas {

    private String idPetugas;
    private String email;
    private String nama;
    private String nomorTelepon;
    private String wilayah;
    private String password;
    private String isSubAdmin;

    public Petugas(String idPetugas, String email, String nama, String nomorTelepon,
                   String password, String wilayah, String isSubAdmin) {

        this.idPetugas = idPetugas;
        this.email = email;
        this.nama = nama;
        this.nomorTelepon = nomorTelepon;
        this.wilayah = wilayah;
        this.password = password;
        this.isSubAdmin = isSubAdmin;
    }

    public String getId() { return idPetugas; }
    public String getEmail() { return email; }
    public String getNama() { return nama; }
    public String getNomorTelepon() { return nomorTelepon; }
    public String getWilayah() { return wilayah; }
    public String getPassword() { return password; }
    public String getIsSubAdmin() { return isSubAdmin; }
}
