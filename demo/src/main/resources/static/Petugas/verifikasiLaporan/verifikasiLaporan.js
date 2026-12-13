document.addEventListener('DOMContentLoaded', () => {
    const statusSelect = document.getElementById('statusValiditas');
    const alasanBox = document.getElementById('alasanPenolakan');

    statusSelect?.addEventListener('change', () => {
        if (!alasanBox) return;
        const ditolak = statusSelect.value === 'Tidak Valid';
        alasanBox.required = ditolak;
        alasanBox.placeholder = ditolak
            ? 'Wajib diisi: jelaskan alasan penolakan...'
            : 'Tulis alasan penolakan (jika tidak valid)...';
    });

    const slides = document.querySelectorAll('.update-slide');
    const prev = document.getElementById('btnPrevUpdate');
    const next = document.getElementById('btnNextUpdate');
    let idx = 0;

    const showSlide = () => {
        slides.forEach((el, i) => { el.hidden = i !== idx; });
        if (prev) prev.disabled = idx <= 0;
        if (next) next.disabled = idx >= slides.length - 1;
    };

    prev?.addEventListener('click', () => { if (idx > 0) { idx--; showSlide(); } });
    next?.addEventListener('click', () => { if (idx < slides.length - 1) { idx++; showSlide(); } });
    showSlide();
});