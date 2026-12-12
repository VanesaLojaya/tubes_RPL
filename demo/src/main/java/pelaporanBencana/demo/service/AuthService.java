package pelaporanBencana.demo.service;

import org.springframework.stereotype.Service;

import pelaporanBencana.demo.models.Admin;
import pelaporanBencana.demo.AuthUser;
import pelaporanBencana.demo.models.Pelapor;
import pelaporanBencana.demo.models.Petugas;
import pelaporanBencana.demo.repository.AuthRepository;

@Service
public class AuthService {

    private final AuthRepository authRepository;
   
    public AuthService(AuthRepository authRepository) {
        this.authRepository = authRepository;

    }

    public AuthUser authenticate(String email, String password) {

        if(email == null || email.isEmpty() || password == null || password.isEmpty()){
            throw new IllegalArgumentException ("email dan password tidak boleh kosong");
        }
        
        Pelapor pelapor = authRepository.FindPelapor(email);
        if (pelapor != null && password.equals(pelapor.getPassword())) {
            return new AuthUser(pelapor.getNik(), pelapor.getEmail(), pelapor.getNama(), 
                                null, "Pelapor", null, false, null);
        }

        Petugas petugas = authRepository.FindPetugas(email);
        if (petugas != null && password.equals(petugas.getPassword())) {
            return new AuthUser(petugas.getId(), petugas.getEmail(), petugas.getNama(), 
            petugas.getNomorTelepon(), "Petugas", petugas.getWilayah(), petugas.getIsSubAdmin(), null);
        }

        Admin admin = authRepository.FindAdmin(email);
        if (admin != null && password.equals(admin.getPassword())) {
            return new AuthUser(admin.getId(), admin.getEmail(), admin.getNama(),
                                null, "Admin", null, false, null);
        }

        return null; // Authentication failed
    }

    public void daftarPelaporBaru(Pelapor pelapor){
        authRepository.InsertPelapor(pelapor);
    }

    public boolean resetPassword(String email, String newPassword){
        return authRepository.UpdatePasswordPelapor(email, newPassword);
    }
}
