package pelaporanBencana.demo.models;

public class Pelapor {

    private String nik;
    private String email;
    private String nama;
    private String password;

    public Pelapor( String nik, String email, String nama, String password) {

        this.nik= nik;
        this.email = email;
        this.nama = nama;
        this.password = password;
    }

    public String getNik() { return nik; }
    public String getEmail() { return email; }
    public String getNama() { return nama; }
    public String getPassword() { return password; }
}
