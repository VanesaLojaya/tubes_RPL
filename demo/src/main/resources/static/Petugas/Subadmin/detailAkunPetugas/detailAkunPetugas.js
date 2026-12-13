document.addEventListener('DOMContentLoaded', () => {
    const statusSelect = document.getElementById('statusPenugasan');
    const laporanSelect = document.getElementById('laporanText');

    const syncLaporanState = () => {
        if (!statusSelect || !laporanSelect) return;
        const tersedia = statusSelect.value === 'Tersedia';
        laporanSelect.disabled = tersedia;
        if (tersedia) laporanSelect.value = '';
    };

    syncLaporanState();
    statusSelect?.addEventListener('change', syncLaporanState);
});