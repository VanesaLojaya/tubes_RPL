package demo.model;

/** Nilai saat ini yang ditampilkan di form halaman Keterangan Laporan (versi petugas). */
public class LaporanEdit {
    private final String statusVerifikasi;
    private final String alasan;
    private final String statusPenanganan;
    private final String idInstansi;      // "" kalau belum ada instansi
    private final int pakaian, obat, makanan;
    private final int luka, hilang, jiwa;

    public LaporanEdit(String statusVerifikasi, String alasan, String statusPenanganan, String idInstansi,
                       int pakaian, int obat, int makanan, int luka, int hilang, int jiwa) {
        this.statusVerifikasi = statusVerifikasi;
        this.alasan = alasan;
        this.statusPenanganan = statusPenanganan;
        this.idInstansi = idInstansi;
        this.pakaian = pakaian;
        this.obat = obat;
        this.makanan = makanan;
        this.luka = luka;
        this.hilang = hilang;
        this.jiwa = jiwa;
    }

    public String getStatusVerifikasi() { return statusVerifikasi; }
    public String getAlasan() { return alasan; }
    public String getStatusPenanganan() { return statusPenanganan; }
    public String getIdInstansi() { return idInstansi; }
    public int getPakaian() { return pakaian; }
    public int getObat() { return obat; }
    public int getMakanan() { return makanan; }
    public int getLuka() { return luka; }
    public int getHilang() { return hilang; }
    public int getJiwa() { return jiwa; }
}