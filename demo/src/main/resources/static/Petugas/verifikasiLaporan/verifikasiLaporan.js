document.addEventListener('DOMContentLoaded', () => {
    // 1. Auto-submit dropdown filter jenis bencana & live search kartu
    const filterSelect = document.getElementById('filterJenisVerif');
    const filterForm = document.getElementById('filterVerifForm');
    filterSelect?.addEventListener('change', () => {
        filterForm?.submit();
    });

    const searchInput = document.getElementById('searchVerifInput');
    const cards = document.querySelectorAll('.verif-item-card');
    searchInput?.addEventListener('input', () => {
        const keyword = searchInput.value.trim().toLowerCase();
        cards.forEach((card) => {
            const judul = card.getAttribute('data-judul') || '';
            const lokasi = card.getAttribute('data-lokasi') || '';
            card.style.display = judul.includes(keyword) || lokasi.includes(keyword) ? 'flex' : 'none';
        });
    });

    // 2. Sinkronisasi Radio Valid / Tidak Valid dengan Alasan Penolakan
    const formKeputusan = document.getElementById('formKeputusanVerifikasi');
    const radioStatus = document.querySelectorAll('input[name="statusValiditas"]');
    const alasanTextarea = document.getElementById('alasanPenolakan');
    const wajibBadge = document.getElementById('wajibBadge');
    const clientError = document.getElementById('verifClientError');
    const btnSubmit = document.getElementById('btnSubmitVerif');

    const updateAlasanRequirement = () => {
        const selected = document.querySelector('input[name="statusValiditas"]:checked')?.value;
        const isInvalid = selected === 'Tidak Valid';

        if (alasanTextarea) {
            alasanTextarea.required = isInvalid;
            alasanTextarea.placeholder = isInvalid
                ? 'Jelaskan secara singkat mengapa laporan ini tidak valid...'
                : 'Opsional: catatan tambahan verifikasi...';
        }
        if (wajibBadge) {
            wajibBadge.hidden = !isInvalid;
        }
        if (clientError && !isInvalid) {
            clientError.hidden = true;
        }
    };

    radioStatus.forEach((radio) => {
        radio.addEventListener('change', () => {
            updateAlasanRequirement();
            if (radio.value === 'Tidak Valid' && alasanTextarea) {
                alasanTextarea.focus();
            }
        });
    });

    updateAlasanRequirement();

    // 3. Validasi sebelum submit & cegah double submit
    formKeputusan?.addEventListener('submit', (e) => {
        const selected = document.querySelector('input[name="statusValiditas"]:checked')?.value;
        if (selected === 'Tidak Valid' && alasanTextarea && alasanTextarea.value.trim() === '') {
            e.preventDefault();
            if (clientError) {
                clientError.textContent = 'Harap isi alasan penolakan sebelum menyimpan keputusan Tidak Valid.';
                clientError.hidden = false;
            }
            alasanTextarea.focus();
            return;
        }

        if (btnSubmit) {
            btnSubmit.disabled = true;
            btnSubmit.textContent = 'Menyimpan...';
        }
    });
});