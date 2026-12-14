package demo.repository;

import java.util.Map;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;

import demo.models.Admin;
import demo.models.Pelapor;
import demo.models.Petugas;


@Repository
public class AuthRepository {

    private final JdbcTemplate jdbc;

    public AuthRepository(JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }

    public Pelapor FindPelapor(String email){

        String sql = "SELECT * FROM Pelapor WHERE email = ?";
        
        try {
            Map<String, Object> row = jdbc.queryForMap(sql, email);
    
            return new Pelapor(
                String.valueOf(row.get("NIK")).trim(),
                String.valueOf(row.get("Email")).trim(),
                String.valueOf(row.get("Nama")).trim(),
                String.valueOf(row.get("Pass"))
            );
        }

        catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // =========================================================================================================================================================
    // mencari akun dari ke 3 tabel dengan hasil input form login
    public Petugas FindPetugas(String email){

        String sql = "SELECT * FROM Petugas WHERE email = ?";
        
        try {
            Map<String, Object> row = jdbc.queryForMap(sql, email);
            String idPetugas = (String) row.get("Id_Petugas");
            String nama = (String) row.get("Nama");
            String emailDB = (String) row.get("Email");
            String nomorTelepon = (String) row.get("Nomor_Telepon");
            String password = (String) row.get("Pass");
            String namaWilayah = "";

            if (row.get("Id_Wilayah") != null) {
                String idWilayah = String.valueOf(row.get("Id_Wilayah")).trim();
                String sqlWilayah = "SELECT Nama_Wilayah FROM Wilayah WHERE Id_Wilayah = ?";
                
                try {
                    Map<String, Object> rowWilayah = jdbc.queryForMap(sqlWilayah, idWilayah);
                    namaWilayah = String.valueOf(rowWilayah.get("Nama_Wilayah")).trim();
                }
                catch (EmptyResultDataAccessException e) {
                    namaWilayah = "Wilayah tidak ditemukan";
                }
            }

            String statusPenugasan = "1".equals(String.valueOf(row.get("Status_Penugasan")).trim())? "Sedang Bertugas" : "Tidak Bertugas";
            boolean subAdmin = "1".equals(String.valueOf(row.get("Is_SubAdmin")).trim());
                
            return new Petugas(idPetugas, emailDB, nama, nomorTelepon, namaWilayah, statusPenugasan, password, subAdmin);
        }

        catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Admin FindAdmin(String email){

        String sql = "SELECT * FROM Admin WHERE email = ?";
        
        try {
            Map<String, Object> row = jdbc.queryForMap(sql, email);
            
            return new Admin(
                String.valueOf(row.get("Id_Admin")).trim(), String.valueOf(row.get("Email")).trim(),
                String.valueOf(row.get("Nama")).trim(), String.valueOf(row.get("Pass"))
            );
        }

        catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    //=========================================================================================================================================================
    // input akun pelapor baru

    public boolean isEmailorNIKTerdaftar(String email, String nik){
        String sql = "SELECT COUNT(*) FROM Pelapor Where email = ? OR nik = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, email, nik);
        
        return count != null && count > 0;
    }

    public void InsertPelapor (Pelapor pelapor){
        String sql = "INSERT INTO Pelapor (NIK, Email, Nama, Pass) VALUES (?, ?, ?, ?)";
        jdbc.update(sql, pelapor.getNik(), pelapor.getEmail(), pelapor.getNama(), pelapor.getPassword());
    }

    //============================================================================================================================================================
    // ganti password pelapor
    public boolean UpdatePasswordPelapor(String email, String newPassword) {
        String sql = "UPDATE Pelapor SET Pass = ? WHERE Email = ?";
        int rowsAffected = jdbc.update(sql, newPassword, email);
        
        return rowsAffected > 0;
    }

}
