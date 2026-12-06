document.addEventListener('DOMContentLoaded', () => {
    // 1. Otomatis sesuaikan inisial avatar dari teks namaUser ("Halo Budi!" -> "B")
    const namaUserEl = document.querySelector('.namaUser');
    if (namaUserEl) {
        const rawText = namaUserEl.textContent.trim();
        const cleanName = rawText.replace(/^Halo\s+/i, '').replace(/!$/, '').trim();
        const initial = cleanName ? cleanName.charAt(0).toUpperCase() : 'P';

        document.querySelectorAll('.inisial-avatar').forEach((avatar) => {
            if (!avatar.textContent.trim()) {
                avatar.textContent = initial;
            }
        });
    }

    // 2. Konfirmasi sebelum Logout
    const btnLogout = document.getElementById('btnLogout');
    btnLogout?.addEventListener('click', (e) => {
        const yakin = confirm('Apakah Anda yakin ingin keluar dari akun?');
        if (!yakin) {
            e.preventDefault();
        }
    });

    // 3. Klik pada kartu item laporan non-<a> (jika ada) -> arahkan ke detail laporan
    document.querySelectorAll('.item-laporan').forEach((card) => {
        if (card.tagName.toLowerCase() === 'a') return;

        card.style.cursor = 'pointer';
        card.addEventListener('click', () => {
            const laporanId = card.dataset.id || '';
            const targetUrl = laporanId
                ? `/pelapor/laporan?id=${encodeURIComponent(laporanId)}&from=history`
                : '/pelapor/laporan?from=history';
            window.location.href = targetUrl;
        });
    });
});