document.addEventListener('DOMContentLoaded', () => {
    const modalTambah = document.getElementById('modalTambahPetugas');
    const modalDetail = document.getElementById('modalDetailPetugas');
    const btnOpenTambah = document.getElementById('btnOpenTambahModal');

    // 1. Buka Modal Buat Akun Petugas
    btnOpenTambah?.addEventListener('click', () => {
        if (modalTambah) modalTambah.hidden = false;
    });

    // 2. Buka Modal Detail Profil Petugas & Isi Datanya
    const detailButtons = document.querySelectorAll('.btn-card-detail');
    detailButtons.forEach((btn) => {
        btn.addEventListener('click', () => {
            document.getElementById('detNama').textContent = btn.getAttribute('data-nama') || '-';
            document.getElementById('detEmail').textContent = btn.getAttribute('data-email') || '-';
            document.getElementById('detTelepon').textContent = btn.getAttribute('data-telepon') || '-';
            document.getElementById('detWilayah').textContent = btn.getAttribute('data-wilayah') || '-';
            document.getElementById('detStatus').textContent = btn.getAttribute('data-status') || 'Aktif';

            if (modalDetail) modalDetail.hidden = false;
        });
    });

    // 3. Tutup Modal (via tombol X, Batal, atau klik area gelap di luar box)
    document.querySelectorAll('[data-close]').forEach((closeBtn) => {
        closeBtn.addEventListener('click', () => {
            const targetId = closeBtn.getAttribute('data-close');
            const targetModal = document.getElementById(targetId);
            if (targetModal) targetModal.hidden = true;
        });
    });

    [modalTambah, modalDetail].forEach((modal) => {
        modal?.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.hidden = true;
            }
        });
    });

    // 4. Live Search / Filter Nama & Email Petugas
    const searchInput = document.getElementById('searchPetugasInput');
    const cards = document.querySelectorAll('.petugas-item-card');

    searchInput?.addEventListener('input', () => {
        const keyword = searchInput.value.trim().toLowerCase();
        cards.forEach((card) => {
            const nama = card.getAttribute('data-nama') || '';
            const email = card.getAttribute('data-email') || '';
            const cocok = nama.includes(keyword) || email.includes(keyword);
            card.style.display = cocok ? 'flex' : 'none';
        });
    });
});