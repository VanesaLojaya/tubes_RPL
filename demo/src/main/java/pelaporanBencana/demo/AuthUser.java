package pelaporanBencana.demo;

public class AuthUser {

    private String id;
    private String email;
    private String nama;
    private String nomorTelepon;
    private String wilayah;
    private String role;
    private boolean isSubAdmin;
    private String FotoUrl;

    public AuthUser(String id, String email, String nama, String nomorTelepon, String role, 
                    String wilayah, boolean isSubAdmin, String FotoUrl) {
        
        this.id = id;
        this.email = email;
        this.nama = nama;
        this.nomorTelepon = nomorTelepon;
        this.wilayah = wilayah;
        this.role = role;
        this.isSubAdmin = isSubAdmin;
        this.FotoUrl = FotoUrl;
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getNama() {
        return nama;
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public String getWilayah() {
        return wilayah;
    }

    public String getRole() {
        return role;
    }

    public boolean getIsSubAdmin() {
        return isSubAdmin;
    }

    public String getFotoUrl() {
        return FotoUrl;
    }
}
