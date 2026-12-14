document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const fromPage = (params.get('from') || '').toLowerCase();
    const btnKembali = document.getElementById('btnKembali');

    // Arahkan tombol Kembali sesuai halaman asal user
    if (btnKembali) {
        if (fromPage === 'arsip') {
            btnKembali.href = '/pelapor/arsipLaporan';
        } else if (fromPage === 'history') {
            btnKembali.href = '/pelapor/history';
        } else {
            btnKembali.href = '/pelapor/dashboard';
        }
    }

    // Sinkronkan inisial avatar dari namaUser jika tersedia
    const namaUserEl = document.getElementById('namaUser');
    const avatarEl = document.getElementById('avatarInitial');
    if (namaUserEl && avatarEl) {
        const nama = namaUserEl.textContent.trim();
        if (nama) {
            avatarEl.textContent = nama.charAt(0).toUpperCase();
        }
    }
});