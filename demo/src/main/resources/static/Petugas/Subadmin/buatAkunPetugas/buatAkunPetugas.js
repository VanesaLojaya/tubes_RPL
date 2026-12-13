document.addEventListener('DOMContentLoaded', () => {
    const modalTambah = document.getElementById('modalTambah');
    const modalDetail = document.getElementById('modalDetail');

    document.getElementById('btnTambahPetugas')?.addEventListener('click', () => {
        modalTambah?.showModal();
    });

    document.querySelectorAll('.btn-detail').forEach((btn) => {
        btn.addEventListener('click', () => {
            document.getElementById('detNama').textContent = btn.dataset.nama || '-';
            document.getElementById('detEmail').textContent = btn.dataset.email || '-';
            document.getElementById('detWilayah').textContent = btn.dataset.wilayah || '-';
            document.getElementById('detStatus').textContent = btn.dataset.status || 'Aktif';
            modalDetail?.showModal();
        });
    });

    document.querySelectorAll('dialog').forEach((dialog) => {
        dialog.addEventListener('click', (e) => {
            if (e.target === dialog) dialog.close();
        });
        dialog.querySelectorAll('[data-close]').forEach((btn) => {
            btn.addEventListener('click', () => dialog.close());
        });
    });

    const cards = document.querySelectorAll('.petugas-card');
    document.getElementById('searchPetugas')?.addEventListener('input', (e) => {
        const q = e.target.value.trim().toLowerCase();
        cards.forEach((card) => {
            const match = (card.dataset.nama || '').includes(q) || (card.dataset.email || '').includes(q);
            card.hidden = !match;
        });
    });
});