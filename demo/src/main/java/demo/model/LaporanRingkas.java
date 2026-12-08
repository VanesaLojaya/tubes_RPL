package demo.model;

public class LaporanRingkas {
    public final int id;
    public final String judul;            
    public final String lokasi;           
    public final String tanggal; // "12 Oktober 2026"
    public final String jam; // "20:05"
    public final String fotoUrl; // boleh null
    public final boolean aktif; // true kalau penanganan belum "Selesai"
    public final String statusVerifikasi; // "Terverifikasi" / "Menunggu verifikasi" / "Tidak valid"
    public final boolean terverifikasi;
    public final String statusPenanganan; // "Belum ditangani" / "Sedang ditangani" / "Selesai"

    public LaporanRingkas(int id, String judul, String lokasi, String tanggal, String jam, String fotoUrl,
                          boolean aktif, String statusVerifikasi, boolean terverifikasi, String statusPenanganan) {
        this.id = id; this.judul = judul; this.lokasi = lokasi; this.tanggal = tanggal; this.jam = jam;
        this.fotoUrl = fotoUrl; this.aktif = aktif; this.statusVerifikasi = statusVerifikasi;
        this.terverifikasi = terverifikasi; this.statusPenanganan = statusPenanganan;
    }
}