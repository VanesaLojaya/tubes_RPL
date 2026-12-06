package demo.model;

import java.util.ArrayList;
import java.util.List;

/*
- Jenis file yang bisa diimpor ada 4, harus berurut:
    Provinsi -> Wilayah -> Kecamatan -> Kelurahan 
    (tiap tabel dependent pada tabel sebelumnya)
    (tidak berurutan akan menghasilkan syntax INSERT yang salah)
- Setiap jenis punya: kolom induk (opsional), kolom id, kolom nama, kolom jenis (opsional)
 */
public enum JenisImpor {
    PROVINSI ("Provinsi",  "Provinsi",  null,         null,        0,             "Id_Provinsi",  2,         "Nama_Provinsi",   null),
    WILAYAH  ("Wilayah",   "Wilayah",   "Id_Provinsi","Provinsi",  2,             "Id_Wilayah",   4,         "Nama_Wilayah",    "Jenis_Wilayah",    "Kabupaten", "Kota"),
    KECAMATAN("Kecamatan", "Kecamatan", "Id_Wilayah", "Wilayah",   4,             "Id_Kecamatan", 6,         "Nama_Kecamatan",  null),
    KELURAHAN("Kelurahan", "Kelurahan", "Id_Kecamatan","Kecamatan",6,             "Id_Kelurahan", 10,        "Nama_Subwilayah", "Jenis_Subwilayah", "Kelurahan", "Desa");

    private final String label;
    private final String tabel;
    private final String kolomParent;  
    private final String tabelParent;
    private final int panjangParent;
    private final String kolomId;
    private final int panjangId;
    private final String kolomNama;
    private final String kolomJenis;       
    private final List<String> jenisBoleh;

    JenisImpor(String label, String tabel, String kolomParent, String tabelParent, int panjangParent,
               String kolomId, int panjangId, String kolomNama, String kolomJenis, String... jenisBoleh) {
        this.label = label;
        this.tabel = tabel;
        this.kolomParent = kolomParent;
        this.tabelParent = tabelParent;
        this.panjangParent = panjangParent;
        this.kolomId = kolomId;
        this.panjangId = panjangId;
        this.kolomNama = kolomNama;
        this.kolomJenis = kolomJenis;
        this.jenisBoleh = List.of(jenisBoleh);
    }

    public boolean punyaParent() {return kolomParent != null;}
    public boolean punyaJenis() {return kolomJenis != null;}

    /* Kolom yang harus ada di file, sesuai urutan INSERT: 
        induk, id, nama, jenis */
    public List<String> kolom() {
        List<String> hasil = new ArrayList<>();
        if (punyaParent()) hasil.add(kolomParent);
        hasil.add(kolomId);
        hasil.add(kolomNama);
        if (punyaJenis()) hasil.add(kolomJenis);
        return hasil;
    }

    /*U/ ditampilkan di halaman: 
    "Id_Provinsi, Id_Wilayah, Nama_Wilayah, Jenis_Wilayah"*/
    public String getFormat() { return String.join(", ", kolom()); }

    public String getLabel() { return label; }
    public String getTabel() { return tabel; }
    public String getKolomParent() { return kolomParent; }
    public String getTabelParent() { return tabelParent; }
    public int getPanjangParent() { return panjangParent; }
    public String getKolomId() { return kolomId; }
    public int getPanjangId() { return panjangId; }
    public String getKolomNama() { return kolomNama; }
    public String getKolomJenis() { return kolomJenis; }
    public List<String> getJenisBoleh() { return jenisBoleh; }
}