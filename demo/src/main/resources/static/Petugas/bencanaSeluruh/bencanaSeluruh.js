document.addEventListener('DOMContentLoaded', () => {
    // 1. Auto-submit Filter di Halaman List Bencana
    const filterForm = document.getElementById('filterBencanaForm');
    if (filterForm) {
        const filterInputs = filterForm.querySelectorAll('select, input[type="date"]');
        filterInputs.forEach((el) => {
            el.addEventListener('change', () => {
                filterForm.submit();
            });
        });
    }

    // 2. Pagination Client-Side untuk Daftar Card Bencana
    const cardsList = document.getElementById('bencanaCardsList');
    const btnPrevPage = document.getElementById('btnPrevPage');
    const btnNextPage = document.getElementById('btnNextPage');

    if (cardsList && btnPrevPage && btnNextPage) {
        const cards = Array.from(cardsList.querySelectorAll('.bencana-horizontal-card'));
        const itemsPerPage = 4;
        let currentPage = 1;
        const totalPages = Math.max(1, Math.ceil(cards.length / itemsPerPage));

        const renderPage = () => {
            const start = (currentPage - 1) * itemsPerPage;
            const end = start + itemsPerPage;

            cards.forEach((card, idx) => {
                card.style.display = idx >= start && idx < end ? 'flex' : 'none';
            });

            btnPrevPage.disabled = currentPage <= 1;
            btnNextPage.disabled = currentPage >= totalPages;
        };

        btnPrevPage.addEventListener('click', () => {
            if (currentPage > 1) {
                currentPage--;
                renderPage();
            }
        });

        btnNextPage.addEventListener('click', () => {
            if (currentPage < totalPages) {
                currentPage++;
                renderPage();
            }
        });

        renderPage();
    }

    // 3. Validasi & UX Status Validitas pada Form Verifikasi Laporan
    const statusValiditas = document.getElementById('statusValiditas');
    const alasanPenolakan = document.getElementById('alasanPenolakan');

    if (statusValiditas && alasanPenolakan) {
        const syncAlasanState = () => {
            const isTidakValid = statusValiditas.value === 'Tidak Valid';
            alasanPenolakan.required = isTidakValid;
            alasanPenolakan.placeholder = isTidakValid
                ? 'Wajib tulis alasan penolakan karena laporan Tidak Valid...'
                : 'Tulis alasan penolakan (jika tidak valid)...';
        };

        statusValiditas.addEventListener('change', () => {
            syncAlasanState();
            if (statusValiditas.value === 'Tidak Valid') {
                alasanPenolakan.focus();
            }
        });

        syncAlasanState();
    }

    // 4. Navigasi Slide "Update dari Pelapor" di Halaman Detail
    const updateSlides = Array.from(document.querySelectorAll('.update-slide'));
    const btnPrevUpdate = document.getElementById('btnPrevUpdate');
    const btnNextUpdate = document.getElementById('btnNextUpdate');

    if (updateSlides.length > 0 && btnPrevUpdate && btnNextUpdate) {
        let currentSlide = 0;

        const showSlide = (index) => {
            updateSlides.forEach((slide, i) => {
                slide.classList.toggle('active', i === index);
            });
            btnPrevUpdate.disabled = index <= 0;
            btnNextUpdate.disabled = index >= updateSlides.length - 1;
        };

        btnPrevUpdate.addEventListener('click', () => {
            if (currentSlide > 0) {
                currentSlide--;
                showSlide(currentSlide);
            }
        });

        btnNextUpdate.addEventListener('click', () => {
            if (currentSlide < updateSlides.length - 1) {
                currentSlide++;
                showSlide(currentSlide);
            }
        });

        showSlide(0);
    } else if (btnPrevUpdate && btnNextUpdate) {
        btnPrevUpdate.disabled = true;
        btnNextUpdate.disabled = true;
    }
});