package pelaporanBencana.demo.models;

import java.time.LocalDateTime;

// Kotak berisi semua isian untuk membuat satu laporan baru.
// (Field dibuat public supaya sederhana: tanpa getter/setter.)
public class Laporan {
    public String nikPelapor;          // terisi kalau pembuatnya pelapor
    public Integer idPetugasPembuat;   // terisi kalau pembuatnya petugas
    public int idBencana;
    public String idKelurahan;
    public String isiLaporan;
    public LocalDateTime waktuKejadian;
    public String namaFoto;            
    public int id_Data;
    public int id_Korban;
    public int id_Laporan_Induk;
}