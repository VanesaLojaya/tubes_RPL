// ================= 1. UPLOAD NAMA FILE =================
const fileInput = document.getElementById('gambarBencana');
const fileName = document.getElementById('fileName');
const DEFAULT_FILE_TEXT = 'Tambah Gambar Bencana';

fileInput?.addEventListener('change', function () {
    fileName.textContent = this.files && this.files[0]
        ? this.files[0].name
        : DEFAULT_FILE_TEXT;
});

// ================= 2. TEMPLATE FETCH DATA BACKEND (TODO BACKEND) =================
const provSelect = document.getElementById('provinsi');
const kotaSelect = document.getElementById('kota');
const kecSelect = document.getElementById('kecamatan');
const kelSelect = document.getElementById('kelurahan');

function resetSelect(selectEl, placeholderText, disable = true) {
    if (!selectEl) return;
    selectEl.innerHTML = `<option value="" disabled selected>${placeholderText}</option>`;
    selectEl.disabled = disable;
}

function renderOptions(selectEl, placeholderText, dataList = [], labelKey = 'nama') {
    resetSelect(selectEl, placeholderText, false);
    dataList.forEach((item) => {
        const opt = document.createElement('option');
        opt.value = item.id;
        opt.textContent = item[labelKey] || item.nama;
        selectEl?.appendChild(opt);
    });
}

async function fetchKota(provinsiId) {
    resetSelect(kotaSelect, 'Memuat Kota/Kabupaten...', true);
    resetSelect(kecSelect, 'Pilih Kecamatan Tempat', true);
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat', true);
    if (!provinsiId) return;

    try {
        const res = await fetch(`/pelapor/api/wilayah/wilayah?idProvinsi=${encodeURIComponent(provinsiId)}`);
        if (!res.ok) throw new Error('Gagal memuat data kota/kabupaten');
        const data = await res.json();
        renderOptions(kotaSelect, 'Pilih Kota/Kabupaten Tempat', data, 'namaWilayahLengkap');
    } catch (err) {
        console.error(err);
        resetSelect(kotaSelect, 'Gagal memuat Kota/Kabupaten', true);
    }
}

async function fetchKecamatan(kotaId) {
    resetSelect(kecSelect, 'Memuat Kecamatan...', true);
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat', true);
    if (!kotaId) return;

    try {
        const res = await fetch(`/pelapor/api/wilayah/kecamatan?idWilayah=${encodeURIComponent(kotaId)}`);
        if (!res.ok) throw new Error('Gagal memuat data kecamatan');
        const data = await res.json();
        renderOptions(kecSelect, 'Pilih Kecamatan Tempat', data, 'nama');
    } catch (err) {
        console.error(err);
        resetSelect(kecSelect, 'Gagal memuat Kecamatan', true);
    }
}

async function fetchKelurahan(kecamatanId) {
    resetSelect(kelSelect, 'Memuat Kelurahan...', true);
    if (!kecamatanId) return;

    try {
        const res = await fetch(`/pelapor/api/wilayah/kelurahan?idKecamatan=${encodeURIComponent(kecamatanId)}`);
        if (!res.ok) throw new Error('Gagal memuat data kelurahan');
        const data = await res.json();
        renderOptions(kelSelect, 'Pilih Kelurahan Tempat', data, 'namaKelurahanLengkap');
    } catch (err) {
        console.error(err);
        resetSelect(kelSelect, 'Gagal memuat Kelurahan', true);
    }
}

provSelect?.addEventListener('change', function () {
    fetchKota(this.value);
});

kotaSelect?.addEventListener('change', function () {
    fetchKecamatan(this.value);
});

kecSelect?.addEventListener('change', function () {
    fetchKelurahan(this.value);
});

// ================= 3. VALIDASI & SUBMIT KE SPRING BOOT =================

const formBencanaAlam = document.getElementById('formBencanaAlam');
const submitBtn = formBencanaAlam?.querySelector('input[type="submit"]');

formBencanaAlam?.addEventListener('submit', function (e) {
    if (!formBencanaAlam.checkValidity()) {
        e.preventDefault();
        formBencanaAlam.reportValidity();
        return;
    }

    if (submitBtn) {
        submitBtn.disabled = true;
    }
});