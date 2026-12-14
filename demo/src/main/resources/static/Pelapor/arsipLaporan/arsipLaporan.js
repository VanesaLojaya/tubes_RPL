document.addEventListener('DOMContentLoaded', () => {
    const ITEMS_PER_PAGE = 2;

    const arsipList = document.getElementById('arsipList');
    const btnFilter = document.getElementById('btnFilter');
    const filterDropdown = document.getElementById('filterDropdown');

    const filterBulanSelect = document.getElementById('filterBulan');
    const filterTahunSelect = document.getElementById('filterTahun');
    const filterProvinsiSelect = document.getElementById('filterProvinsi');
    const filterKabupatenSelect = document.getElementById('filterKabupaten');
    const filterKelurahanSelect = document.getElementById('filterKelurahan');
    const filterBencanaSelect = document.getElementById('filterBencana');
    const btnResetFilter = document.getElementById('btnResetFilter');

    const allCards = Array.from(document.querySelectorAll('.laporan-card'));
    const emptyState = document.getElementById('emptyState');

    const paginationContainer = document.getElementById('paginationContainer');
    const pageNumbersEl = document.getElementById('pageNumbers');
    const prevPageBtn = document.getElementById('prevPage');
    const nextPageBtn = document.getElementById('nextPage');

    let selectedBulan = 'all';
    let selectedTahun = 'all';
    let selectedProvinsi = 'all';
    let selectedKabupaten = 'all';
    let selectedKelurahan = 'all';
    let selectedBencana = 'all';
    let currentPage = 1;

    // ================= DATA WAKTU (BULAN & TAHUN) =================
    const DAFTAR_BULAN = [
        { value: '1', label: 'Januari' },
        { value: '2', label: 'Februari' },
        { value: '3', label: 'Maret' },
        { value: '4', label: 'April' },
        { value: '5', label: 'Mei' },
        { value: '6', label: 'Juni' },
        { value: '7', label: 'Juli' },
        { value: '8', label: 'Agustus' },
        { value: '9', label: 'September' },
        { value: '10', label: 'Oktober' },
        { value: '11', label: 'November' },
        { value: '12', label: 'Desember' }
    ];

    const DAFTAR_TAHUN = [
        '2000', '2001', '2002', '2003', '2004', '2005', '2006', '2007', '2008', '2009',
        '2010', '2011', '2012', '2013', '2014', '2015', '2016', '2017', '2018', '2019',
        '2020', '2021', '2022', '2023', '2024', '2025', '2026'
    ];

    // ================= TEMPLATE DATA WILAYAH & BENCANA (INTEGRASI DB / API) =================
    const TEMPLATE_PROVINSI_DB = [
        // { value: 'Jawa Barat', label: 'Jawa Barat' }
    ];

    const TEMPLATE_KABUPATEN_DB = [
        // { value: 'Kota Bandung', label: 'Kota Bandung', provinsi: 'Jawa Barat' }
    ];

    const TEMPLATE_KELURAHAN_DB = [
        // { value: 'Cicendo', label: 'Cicendo', kabupaten: 'Kota Bandung' }
    ];

    const TEMPLATE_BENCANA_DB = [
        // { value: 'Kebakaran Hutan', label: 'Kebakaran Hutan' }
    ];

    const NAMA_BULAN_MAP = {
        januari: '1', februari: '2', maret: '3', april: '4',
        mei: '5', juni: '6', juli: '7', agustus: '8',
        september: '9', oktober: '10', november: '11', desember: '12'
    };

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
        DAFTAR_BULAN.forEach((bln) => {
            addFilterOption(filterBulanSelect, bln.value, bln.label);
        });

        DAFTAR_TAHUN.forEach((thn) => {
            addFilterOption(filterTahunSelect, thn, thn);
        });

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

        TEMPLATE_BENCANA_DB.forEach((item) => {
            if (typeof item === 'string') addFilterOption(filterBencanaSelect, item);
            else addFilterOption(filterBencanaSelect, item.value, item.label);
        });
    }

    // Ekstrak bulan (1-12) dan tahun (YYYY) dari data-bulan/data-tahun atau fallback data-tanggal
    function extractCardTime(card) {
        let bulan = (card.dataset.bulan || '').trim().toLowerCase();
        let tahun = (card.dataset.tahun || '').trim();
        const rawTanggal = (card.dataset.tanggal || '').trim().toLowerCase();

        if (bulan && NAMA_BULAN_MAP[bulan]) {
            bulan = NAMA_BULAN_MAP[bulan];
        } else if (bulan) {
            bulan = String(parseInt(bulan, 10) || '');
        }

        if ((!bulan || !tahun) && rawTanggal) {
            const isoMatch = rawTanggal.match(/^(\d{4})-(\d{1,2})/);
            if (isoMatch) {
                if (!tahun) tahun = isoMatch[1];
                if (!bulan) bulan = String(parseInt(isoMatch[2], 10));
            } else {
                const yearMatch = rawTanggal.match(/\b(20\d{2})\b/);
                if (!tahun && yearMatch) tahun = yearMatch[1];

                if (!bulan) {
                    for (const [nama, angka] of Object.entries(NAMA_BULAN_MAP)) {
                        if (rawTanggal.includes(nama)) {
                            bulan = angka;
                            break;
                        }
                    }
                }
            }
        }

        return { bulan, tahun };
    }

    function syncKabupatenByProvinsi() {
        if (!filterKabupatenSelect) return;
        Array.from(filterKabupatenSelect.options).forEach((opt) => {
            if (opt.value === 'all' || !opt.dataset.provinsi) {
                opt.hidden = false;
                return;
            }
            opt.hidden = selectedProvinsi !== 'all' &&
                opt.dataset.provinsi.toLowerCase() !== selectedProvinsi.toLowerCase();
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

    // 2. Filter kartu: Wajib Terverifikasi + Bulan + Tahun + Provinsi + Kabupaten + Kelurahan + Bencana
    function getFilteredCards() {
        return allCards.filter((card) => {
            const cardVerif = (card.dataset.verifikasi || card.querySelector('.badge-verifikasi')?.textContent || '').trim().toLowerCase();
            if (cardVerif !== 'terverifikasi') return false;

            const { bulan: cardBulan, tahun: cardTahun } = extractCardTime(card);

            const fallbackWilayah = (card.dataset.daerah || card.querySelector('.wilayahBencana')?.textContent || '').trim().toLowerCase();
            const cardProvinsi = (card.dataset.provinsi || '').trim().toLowerCase();
            const cardKabupaten = (card.dataset.kabupaten || '').trim().toLowerCase();
            const cardKelurahan = (card.dataset.kelurahan || '').trim().toLowerCase();
            const cardBencana = (card.dataset.bencana || card.querySelector('.judulBencana')?.textContent || '').trim().toLowerCase();

            const matchBulan = selectedBulan === 'all' || cardBulan === selectedBulan;
            const matchTahun = selectedTahun === 'all' || cardTahun === selectedTahun;
            const matchProvinsi = selectedProvinsi === 'all' ||
                (cardProvinsi ? cardProvinsi === selectedProvinsi.toLowerCase() : fallbackWilayah.includes(selectedProvinsi.toLowerCase()));
            const matchKabupaten = selectedKabupaten === 'all' ||
                (cardKabupaten ? cardKabupaten === selectedKabupaten.toLowerCase() : fallbackWilayah.includes(selectedKabupaten.toLowerCase()));
            const matchKelurahan = selectedKelurahan === 'all' ||
                (cardKelurahan ? cardKelurahan === selectedKelurahan.toLowerCase() : fallbackWilayah.includes(selectedKelurahan.toLowerCase()));
            const matchBencana = selectedBencana === 'all' || cardBencana.includes(selectedBencana.toLowerCase());

            return matchBulan && matchTahun && matchProvinsi && matchKabupaten && matchKelurahan && matchBencana;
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
                    ? 'Belum ada laporan terverifikasi yang tersedia.'
                    : 'Tidak ada laporan terverifikasi yang sesuai filter.';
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
                arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
            });
            pageNumbersEl.appendChild(btn);
        }

        if (prevPageBtn) prevPageBtn.disabled = currentPage === 1;
        if (nextPageBtn) nextPageBtn.disabled = currentPage === totalPages;
    }

    // 4. Event perubahan setiap dropdown filter
    filterBulanSelect?.addEventListener('change', (e) => {
        selectedBulan = e.target.value;
        currentPage = 1;
        renderPage();
        arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    filterTahunSelect?.addEventListener('change', (e) => {
        selectedTahun = e.target.value;
        currentPage = 1;
        renderPage();
        arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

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
        arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    filterKabupatenSelect?.addEventListener('change', (e) => {
        selectedKabupaten = e.target.value;
        selectedKelurahan = 'all';
        if (filterKelurahanSelect) filterKelurahanSelect.value = 'all';
        syncKelurahanByKabupaten();
        currentPage = 1;
        renderPage();
        arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    filterKelurahanSelect?.addEventListener('change', (e) => {
        selectedKelurahan = e.target.value;
        currentPage = 1;
        renderPage();
        arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    filterBencanaSelect?.addEventListener('change', (e) => {
        selectedBencana = e.target.value;
        currentPage = 1;
        renderPage();
        arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
    });

    btnResetFilter?.addEventListener('click', () => {
        selectedBulan = 'all';
        selectedTahun = 'all';
        selectedProvinsi = 'all';
        selectedKabupaten = 'all';
        selectedKelurahan = 'all';
        selectedBencana = 'all';
        if (filterBulanSelect) filterBulanSelect.value = 'all';
        if (filterTahunSelect) filterTahunSelect.value = 'all';
        if (filterProvinsiSelect) filterProvinsiSelect.value = 'all';
        if (filterKabupatenSelect) filterKabupatenSelect.value = 'all';
        if (filterKelurahanSelect) filterKelurahanSelect.value = 'all';
        if (filterBencanaSelect) filterBencanaSelect.value = 'all';
        syncKabupatenByProvinsi();
        syncKelurahanByKabupaten();
        currentPage = 1;
        renderPage();
        arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
        filterDropdown?.classList.remove('show');
    });

    // 5. Event tombol Prev & Next
    prevPageBtn?.addEventListener('click', () => {
        if (currentPage > 1) {
            currentPage--;
            renderPage();
            arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
        }
    });

    nextPageBtn?.addEventListener('click', () => {
        const totalPages = Math.ceil(getFilteredCards().length / ITEMS_PER_PAGE);
        if (currentPage < totalPages) {
            currentPage++;
            renderPage();
            arsipList?.scrollTo({ top: 0, behavior: 'smooth' });
        }
    });

    // 6. Klik kartu -> detail laporan
    allCards.forEach((card) => {
        card.addEventListener('click', () => {
            const laporanId = card.dataset.id || '';
            const targetUrl = laporanId
                ? `/pelapor/laporan?id=${encodeURIComponent(laporanId)}&from=arsip`
                : '/pelapor/laporan?from=arsip';
            window.location.href = targetUrl;
        });
    });

    initFilterOptions();
    renderPage();
});