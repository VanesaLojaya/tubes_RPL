document.addEventListener('DOMContentLoaded', () => {
    const formUpdate = document.getElementById('formUpdateLaporan');
    const submitBtn = formUpdate?.querySelector('input[type="submit"]');
    const tanggalInput = document.getElementById('tanggalUpdate');
    const jamInput = document.getElementById('jamUpdate');

    // Jika nilai tanggal/jam dari DB masih kosong, isi default waktu saat ini
    const now = new Date();
    if (tanggalInput && !tanggalInput.value) {
        const yyyy = now.getFullYear();
        const mm = String(now.getMonth() + 1).padStart(2, '0');
        const dd = String(now.getDate()).padStart(2, '0');
        tanggalInput.value = `${yyyy}-${mm}-${dd}`;
    }

    if (jamInput && !jamInput.value) {
        const hh = String(now.getHours()).padStart(2, '0');
        const min = String(now.getMinutes()).padStart(2, '0');
        jamInput.value = `${hh}:${min}`;
    }

    // Validasi & cegah double submit
    formUpdate?.addEventListener('submit', (e) => {
        if (!formUpdate.checkValidity()) {
            e.preventDefault();
            formUpdate.reportValidity();
            return;
        }

        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.value = 'Menyimpan...';
        }
    });
});