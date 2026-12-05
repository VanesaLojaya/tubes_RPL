// ================= 3. SIMULASI DATA DUMMY PER ID (GANTI FETCH SAAT BACKEND SIAP) =================
const DUMMY_LAPORAN_DB = {
    "1": {
        id: 1,
        nama_pelapor: "Yipeeeeeeeeeeeeeeeeee",
        status_verifikasi: "Sedang Diverifikasi",
        foto_bencana: "/assets/bencanaFotoDummy.jpeg",
        judul_bencana: "Laporan Bencana Kebakaran Hutan",
        lokasi_bencana: "Kota Palembang",
        status: "Aktif",
        tanggal_bencana: "Senin, 18 Mei 2026",
        waktu_bencana: "10:00 - 12:00 WIB",
        deskripsi: "Kebakaran hutan dan lahan gambut seluas kurang lebih 3 hektar di pinggiran Kota Palembang. Asap tebal mulai mengganggu jarak pandang warga sekitar.",
        catatan_tambahan: "Korban: 2 Terluka, 0 Hilang, 0 Meninggal. Butuh mobil pemadam tambahan."
    },
    "2": {
        id: 2,
        nama_pelapor: "Yipeeeeeeeeeeeeeeeeee",
        status_verifikasi: "Sedang Diverifikasi",
        foto_bencana: "/assets/bencanaFotoDummy.jpeg",
        judul_bencana: "Laporan Bencana Banjir Bandang",
        lokasi_bencana: "Kota Bandung",
        status: "Aktif",
        tanggal_bencana: "Rabu, 14 Oktober 2026",
        waktu_bencana: "16:30 - 18:00 WIB",
        deskripsi: "Luapan sungai akibat hujan deras merendam pemukiman warga dengan ketinggian air mencapai 1,2 meter.",
        catatan_tambahan: "Korban: 5 Terluka, 1 Hilang, 0 Meninggal. Butuh perahu karet & selimut."
    },
    "3": {
        id: 3,
        nama_pelapor: "Yipeeeeeeeeeeeeeeeeee",
        status_verifikasi: "Terverifikasi",
        foto_bencana: "/assets/bencanaFotoDummy.jpeg",
        judul_bencana: "Laporan Bencana Tanah Longsor",
        lokasi_bencana: "Kabupaten Garut",
        status: "Nonaktif",
        tanggal_bencana: "Sabtu, 21 November 2026",
        waktu_bencana: "18:30 - 20:00 WIB",
        deskripsi: "Material tanah longsor menutup akses jalan utama desa sepanjang 25 meter. Saat ini jalur sudah berhasil dibersihkan tim gabungan.",
        catatan_tambahan: "Korban: 0 Terluka, 0 Hilang, 0 Meninggal. Penanganan selesai."
    }
};

async function initDetailLaporan() {
    const params = new URLSearchParams(window.location.search);
    const laporanId = params.get('id');

    try {
        const rawData = laporanId ? await fetchDetailLaporanFromBackend(laporanId) : null;
        if (rawData) {
            renderDetailLaporan(rawData);
        }
    } catch (error) {
        console.error('Gagal memuat detail laporan:', error);
    }
}