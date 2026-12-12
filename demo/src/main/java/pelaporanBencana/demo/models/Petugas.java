package pelaporanBencana.demo.models;

public class Petugas {

    private String idPetugas;
    private String email;
    private String nama;
    private String nomorTelepon;
    private String wilayah;
    private String statusPenugasan;
    private String password;
    private boolean isSubAdmin;

    public Petugas(String idPetugas, String email, String nama, String nomorTelepon,
                   String wilayah, String statusPenugasan, String password, boolean isSubAdmin) {

        this.idPetugas = idPetugas;
        this.email = email;
        this.nama = nama;
        this.nomorTelepon = nomorTelepon;
        this.wilayah = wilayah;
        this.statusPenugasan = statusPenugasan;
        this.password = password;
        this.isSubAdmin = isSubAdmin;
    }

    public String getId() { return idPetugas; }
    public String getEmail() { return email; }
    public String getNama() { return nama; }
    public String getNomorTelepon() { return nomorTelepon; }
    public String getWilayah() { return wilayah; }
    public String getStatusPenugasan(){return statusPenugasan;}
    public String getPassword() { return password; }
    public boolean getIsSubAdmin() { return isSubAdmin; }
}
