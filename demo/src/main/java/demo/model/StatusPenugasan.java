package demo.model;

/** Penugasan yang sedang berjalan untuk satu petugas. Semua teks sudah siap tampil. */
public class StatusPenugasan {
    private final int idLaporan;
    private final String laporan;    // "Banjir di Kota Bandung, Jawa Barat"
    private final String sejak;      // "jam 10:35" (hari ini) atau "12 Oktober 2026, jam 10:35"

    public StatusPenugasan(int idLaporan, String laporan, String sejak) {
        this.idLaporan = idLaporan;
        this.laporan = laporan;
        this.sejak = sejak;
    }

    public int getIdLaporan() { return idLaporan; }
    public String getLaporan() { return laporan; }
    public String getSejak() { return sejak; }
}