package demo.model;

public class LaporanDetail {
    public final int id;
    public final String judul;
    public final String jenisBencana;
    public final String tanggal;
    public final String jam;
    public final String lokasiLengkap;
    public final String deskripsi;
    public final String fotoUrl; // boleh null
    public final String statusPenanganan;
    public final String instansi;
    public final String pertolongan;
    public final String korban;
    public final String statusVerifikasi;

    public LaporanDetail(int id, String judul, String jenisBencana, String tanggal, String jam,
                         String lokasiLengkap, String deskripsi, String fotoUrl, String statusPenanganan,
                         String instansi, String pertolongan, String korban, String statusVerifikasi) {
        this.id = id; this.judul = judul; this.jenisBencana = jenisBencana; this.tanggal = tanggal;
        this.jam = jam; this.lokasiLengkap = lokasiLengkap; this.deskripsi = deskripsi; this.fotoUrl = fotoUrl;
        this.statusPenanganan = statusPenanganan; this.instansi = instansi;
        this.pertolongan = pertolongan; this.korban = korban;
        this.statusVerifikasi = statusVerifikasi;
    }
}