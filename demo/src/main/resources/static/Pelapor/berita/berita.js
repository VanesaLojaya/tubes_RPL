document.addEventListener('DOMContentLoaded', () => {
    const ITEMS_PER_PAGE = 2;

    const beritaList = document.getElementById('beritaList');
    const btnFilter = document.getElementById('btnFilter');
    const filterDropdown = document.getElementById('filterDropdown');

    const filterProvinsiSelect = document.getElementById('filterProvinsi');
    const filterKabupatenSelect = document.getElementById('filterKabupaten');
    const filterKelurahanSelect = document.getElementById('filterKelurahan');
    const btnResetFilter = document.getElementById('btnResetFilter');

    const allCards = Array.from(document.querySelectorAll('.berita-card'));
    const emptyState = document.getElementById('emptyState');

    const paginationContainer = document.getElementById('paginationContainer');
    const pageNumbersEl = document.getElementById('pageNumbers');
    const prevPageBtn = document.getElementById('prevPage');
    const nextPageBtn = document.getElementById('nextPage');

    let selectedProvinsi = 'all';
    let selectedKabupaten = 'all';
    let selectedKelurahan = 'all';
    let currentPage = 1;

    //TEMPLATE DATA WILAYAH (INTEGRASI DB / API) 
    const TEMPLATE_PROVINSI_DB = [
        // { value: 'Jawa Barat', label: 'Jawa Barat' }
    ];

    const TEMPLATE_KABUPATEN_DB = [
        // { value: 'Kabupaten Bandung', label: 'Kabupaten Bandung', provinsi: 'Jawa Barat' }
    ];

    const TEMPLATE_KELURAHAN_DB = [
        // { value: 'Dayeuhkolot', label: 'Dayeuhkolot', kabupaten: 'Kabupaten Bandung' }
    ];

    function addFilterOption(selectEl, value, label = value, meta = {}) {
        if (!selectEl || !value) return;
        const exists = Array.from(selectEl.options).some(
            (opt) => opt.value.toLowerCase() === String(value).toLowerCase()
        );
        if (exists) return;

        const option = document.createElement('option');
        option.value = value;
        option.textContent = label;
        if (meta.provinsi) option.dataset.provinsi = meta.provinsi;
        if (meta.kabupaten) option.dataset.kabupaten = meta.kabupaten;
        selectEl.appendChild(option);
    }

    function initFilterOptions() {
        TEMPLATE_PROVINSI_DB.forEach((item) => {
            if (typeof item === 'string') addFilterOption(filterProvinsiSelect, item);
            else addFilterOption(filterProvinsiSelect, item.value, item.label);
        });

        TEMPLATE_KABUPATEN_DB.forEach((item) => {
            if (typeof item === 'string') addFilterOption(filterKabupatenSelect, item);
            else addFilterOption(filterKabupatenSelect, item.value, item.label, { provinsi: item.provinsi });
        });

        TEMPLATE_KELURAHAN_DB.forEach((item) => {
            if (typeof item === 'string') addFilterOption(filterKelurahanSelect, item);
            else addFilterOption(filterKelurahanSelect, item.value, item.label, { kabupaten: item.kabupaten });
        });
    }

    function syncKabupatenByProvinsi() {
        if (!filterKabupatenSelect) return;
        Array.from(filterKabupatenSelect.options).forEach((opt) => {
            if (opt.value === 'all' || !opt.dataset.provinsi) {
                opt.hidden = false;
                opt.disabled = false;
                return;
            }
            const hide = selectedProvinsi !== 'all' &&
                opt.dataset.provinsi.toLowerCase() !== selectedProvinsi.toLowerCase();
            opt.hidden = hide;
            opt.disabled = hide;
        });
    }

    function syncKelurahanByKabupaten() {
        if (!filterKelurahanSelect) return;
        Array.from(filterKelurahanSelect.options).forEach((opt) => {
            if (opt.value === 'all' || !opt.dataset.kabupaten) {
                opt.hidden = false;
                return;
            }
            opt.hidden = selectedKabupaten !== 'all' &&
                opt.dataset.kabupaten.toLowerCase() !== selectedKabupaten.toLowerCase();
        });
    }

    // 1. Toggle popover filter
    btnFilter?.addEventListener('click', (e) => {
        e.stopPropagation();
        filterDropdown?.classList.toggle('show');
    });

    document.addEventListener('click', (e) => {
        if (!filterDropdown?.contains(e.target) && e.target !== btnFilter) {
            filterDropdown?.classList.remove('show');
        }
    });

    // 2. Filter kartu berdasarkan Provinsi, Kabupaten & Kelurahan
    function getFilteredCards() {
        return allCards.filter((card) => {
            const fallbackWilayah = (card.dataset.daerah || card.querySelector('.wilayahBerita')?.textContent || '').trim().toLowerCase();
            const cardProvinsi = (card.dataset.provinsi || '').trim().toLowerCase();
            const cardKabupaten = (card.dataset.kabupaten || '').trim().toLowerCase();
            const cardKelurahan = (card.dataset.kelurahan || '').trim().toLowerCase();

            const matchProvinsi = selectedProvinsi === 'all' ||
                (cardProvinsi ? cardProvinsi === selectedProvinsi.toLowerCase() : fallbackWilayah.includes(selectedProvinsi.toLowerCase()));
            const matchKabupaten = selectedKabupaten === 'all' ||
                (cardKabupaten ? cardKabupaten === selectedKabupaten.toLowerCase() : fallbackWilayah.includes(selectedKabupaten.toLowerCase()));
            const matchKelurahan = selectedKelurahan === 'all' ||
                (cardKelurahan ? cardKelurahan === selectedKelurahan.toLowerCase() : fallbackWilayah.includes(selectedKelurahan.toLowerCase()));

            return matchProvinsi && matchKabupaten && matchKelurahan;
        });
    }

    // 3. Render halaman & pagination
    function renderPage() {
        const filteredCards = getFilteredCards();
        const totalItems = filteredCards.length;
        const totalPages = Math.ceil(totalItems / ITEMS_PER_PAGE);

        if (currentPage > totalPages) currentPage = totalPages || 1;

        allCards.forEach((card) => {
            card.style.display = 'none';
        });

        const startIdx = (currentPage - 1) * ITEMS_PER_PAGE;
        const endIdx = startIdx + ITEMS_PER_PAGE;
        filteredCards.slice(startIdx, endIdx).forEach((card) => {
            card.style.display = 'block';
        });

        if (emptyState) {
            if (totalItems === 0) {
                emptyState.textContent = allCards.length === 0
                    ? 'Belum ada berita yang tersedia.'
                    : 'Tidak ada berita yang sesuai filter wilayah.';
                emptyState.style.display = 'block';
            } else {
                emptyState.style.display = 'none';
            }
        }

        if (!paginationContainer || !pageNumbersEl) return;

        if (totalPages <= 1) {
            paginationContainer.style.display = 'none';
            return;
        }

        paginationContainer.style.display = 'flex';
        pageNumbersEl.innerHTML = '';

        for (let page = 1; page <= totalPages; page++) {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'page-btn' + (page === currentPage ? ' active' : '');
            btn.textContent = page;
            btn.addEventListener('click', () => {
                currentPage = page;
                renderPage();
                beritaList?.scrollTo({ top: 0, behavior: 'smooth' });
            });
            pageNumbersEl.appendChild(btn);
        }

        if (prevPageBtn) prevPageBtn.disabled = currentPage === 1;
        if (nextPageBtn) nextPageBtn.disabled = currentPage === totalPages;
    }

    // 4. Event perubahan filter wilayah bertingkat
    filterProvinsiSelect?.addEventListener('change', (e) => {
        selectedProvinsi = e.target.value;
        selectedKabupaten = 'all';
        selectedKelurahan = 'all';
        if (filterKabupatenSelect) filterKabupatenSelect.value = 'all';
        if (filterKelurahanSelect) filterKelurahanSelect.value = 'all';
        syncKabupatenByProvinsi();
        syncKelurahanByKabupaten();
        currentPage = 1;
        renderPage();
        beritaList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    filterKabupatenSelect?.addEventListener('change', (e) => {
        selectedKabupaten = e.target.value;
        selectedKelurahan = 'all';
        if (filterKelurahanSelect) filterKelurahanSelect.value = 'all';
        syncKelurahanByKabupaten();
        currentPage = 1;
        renderPage();
        beritaList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    filterKelurahanSelect?.addEventListener('change', (e) => {
        selectedKelurahan = e.target.value;
        currentPage = 1;
        renderPage();
        beritaList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    btnResetFilter?.addEventListener('click', () => {
        selectedProvinsi = 'all';
        selectedKabupaten = 'all';
        selectedKelurahan = 'all';
        if (filterProvinsiSelect) filterProvinsiSelect.value = 'all';
        if (filterKabupatenSelect) filterKabupatenSelect.value = 'all';
        if (filterKelurahanSelect) filterKelurahanSelect.value = 'all';
        syncKabupatenByProvinsi();
        syncKelurahanByKabupaten();
        currentPage = 1;
        renderPage();
        beritaList?.scrollTo({ top: 0, behavior: 'smooth' });
        filterDropdown?.classList.remove('show');
    });

    // 5. Event tombol Prev & Next
    prevPageBtn?.addEventListener('click', () => {
        if (currentPage > 1) {
            currentPage--;
            renderPage();
            beritaList?.scrollTo({ top: 0, behavior: 'smooth' });
        }
    });

    nextPageBtn?.addEventListener('click', () => {
        const totalPages = Math.ceil(getFilteredCards().length / ITEMS_PER_PAGE);
        if (currentPage < totalPages) {
            currentPage++;
            renderPage();
            beritaList?.scrollTo({ top: 0, behavior: 'smooth' });
        }
    });

    // 6. Klik kartu -> halaman detail berita
    allCards.forEach((card) => {
        card.addEventListener('click', () => {
            const beritaId = card.dataset.id || '';
            const targetUrl = beritaId
                ? `/pelapor/berita/detail?id=${encodeURIComponent(beritaId)}`
                : '/pelapor/berita/detail';
            window.location.href = targetUrl;
        });
    });

    initFilterOptions();
    renderPage();
});