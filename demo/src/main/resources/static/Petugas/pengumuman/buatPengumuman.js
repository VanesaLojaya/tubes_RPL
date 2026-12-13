document.addEventListener('DOMContentLoaded', () => {
    const provSelect = document.getElementById('selectProvinsi');
    const daerahSelect = document.getElementById('selectDaerah');
    const options = daerahSelect ? Array.from(daerahSelect.querySelectorAll('option[data-prov-nama]')) : [];

    const syncDaerah = (keepCurrent) => {
        if (!provSelect || !daerahSelect) return;
        const provNama = provSelect.value ? provSelect.options[provSelect.selectedIndex].text.trim().toLowerCase() : '';
        let valid = false;

        options.forEach((opt) => {
            const match = !provNama || opt.dataset.provNama.toLowerCase() === provNama;
            opt.hidden = !match;
            opt.disabled = !match;
            if (match && opt.value === daerahSelect.value) valid = true;
        });

        if (!keepCurrent || !valid) daerahSelect.value = '';
    };

    syncDaerah(true);
    provSelect?.addEventListener('change', () => syncDaerah(false));
});