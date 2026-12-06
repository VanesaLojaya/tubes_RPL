package pelaporanBencana.demo.models;

public class Pelapor {

    //private String idPelapor;
    private String nik;
    private String email;
    private String nama;
    private String nomorTelepon;
    private String password;

    public Pelapor( String nik, String email, String nama, String nomorTelepon, String password) {

        //this.idPelapor = idPelapor;
        this.nik= nik;
        this.nomorTelepon = nomorTelepon;
        this.email = email;
        this.nama = nama;
        this.password = password;
    }

    //public String getId() { return idPelapor; }
    public String getNik() { return nik; }
    public String getEmail() { return email; }
    public String getNama() { return nama; }
    public String getNomorTelepon() { return nomorTelepon; }
    public String getPassword() { return password; }
}
