package pelaporanBencana.demo.models;

public class Admin {

    private String idAdmin;
    private String email;
    private String nama;
    private String password;

    public Admin(String idAdmin, String email, String nama, 
                String password) {
        this.idAdmin = idAdmin;
        this.email = email;
        this.nama = nama;
        this.password = password;
    }

    public String getId() { return idAdmin; }
    public String getEmail() { return email; }
    public String getNama() { return nama; }
    public String getPassword() { return password; }
}
