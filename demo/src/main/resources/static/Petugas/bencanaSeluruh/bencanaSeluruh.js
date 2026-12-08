document.addEventListener('DOMContentLoaded', () => {
    // 1. Validasi & UX Status Validitas pada Form Verifikasi Laporan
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

    // 2. Navigasi Slide "Update dari Pelapor"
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