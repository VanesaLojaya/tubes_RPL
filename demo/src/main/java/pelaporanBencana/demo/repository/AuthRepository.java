package pelaporanBencana.demo.repository;

import java.util.Map;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;

import pelaporanBencana.demo.models.Admin;
import pelaporanBencana.demo.models.Pelapor;
import pelaporanBencana.demo.models.Petugas;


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
            String nik = (String) row.get("NIK");
            String nama = (String) row.get("Nama");
            String emailDB = (String) row.get("Email");
            String nomorTelepon = (String) row.get("Nomor_Telepon");
            String password = (String) row.get("Pass");

            return new Pelapor(nik, emailDB, nama, nomorTelepon, password);
        }

        catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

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
            if(row.get("Id_Wilayah") != null){
                int idWilayah = Integer.parseInt(String.valueOf(row.get("Id_Wilayah")));
                sql = "SELECT Nama_Wilayah FROM Wilayah WHERE Id_Wilayah = ?";
                try {
                    Map<String, Object> rowWilayah = jdbc.queryForMap(sql,idWilayah);
                    namaWilayah = (String) rowWilayah.get("Nama_Wilayah");
                }
                catch (EmptyResultDataAccessException e) {
                    namaWilayah = "Wilayah tidak ditemukan";
                }
            }

            String subAdmin = "Bukan SubAdmin";
            if(String.valueOf(row.get("Is_SubAdmin")).equals("1")){
                subAdmin = "SubAdmin";
            }
                
            return new Petugas(idPetugas, emailDB, nama, nomorTelepon, password, namaWilayah, subAdmin);
        }

        catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Admin FindAdmin(String email){

        String sql = "SELECT * FROM Admin WHERE email = ?";
        
        try {
            Map<String, Object> row = jdbc.queryForMap(sql, email);
            String idAdmin = (String) row.get("Id_Admin");
            String nama = (String) row.get("Nama");
            String emailDB = (String) row.get("Email");
            String password = (String) row.get("Pass");


            return new Admin(idAdmin, emailDB, nama, password);
        }

        catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
