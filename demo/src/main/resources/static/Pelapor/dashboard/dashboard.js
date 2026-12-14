document.addEventListener('DOMContentLoaded', () => {
    const laporanTerbaruEl = document.getElementById('laporanTerbaru');
    const btnUpdateLaporan = document.getElementById('btnUpdateLaporan');
    const btnRiwayatLaporan = document.getElementById('btnRiwayatLaporan');
    const laporanItems = document.querySelectorAll('.laporan-item');

    btnUpdateLaporan?.addEventListener('click', () => {
        const updateUrl = laporanTerbaruEl?.dataset.updateUrl || '/pelapor/laporan/updateLaporan';
        window.location.href = updateUrl;
    });

    btnRiwayatLaporan?.addEventListener('click', () => {
        const riwayatUrl = laporanTerbaruEl?.dataset.riwayatUrl || '/pelapor/history';
        window.location.href = riwayatUrl;
    });

    laporanItems.forEach((item) => {
        item.addEventListener('click', () => {
            const detailUrl = item.dataset.detailUrl || '/pelapor/laporan';
            window.location.href = detailUrl;
        });
    });
});