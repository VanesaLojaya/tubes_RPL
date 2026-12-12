// ================= 1. UPLOAD NAMA FILE =================
const fileInput = document.getElementById('gambarBencana');
const fileName = document.getElementById('fileName');
const DEFAULT_FILE_TEXT = 'Tambah Gambar Bencana';

fileInput?.addEventListener('change', function () {
    fileName.textContent = this.files && this.files[0]
        ? this.files[0].name
        : DEFAULT_FILE_TEXT;
});

// ================= 2. TEMPLATE FETCH WILAYAH BACKEND (TODO BACKEND) =================
const provSelect = document.getElementById('provinsi');
const kotaSelect = document.getElementById('kota');
const kecSelect = document.getElementById('kecamatan');
const kelSelect = document.getElementById('kelurahan');

function resetSelect(selectEl, placeholderText) {
    if (!selectEl) return;
    selectEl.innerHTML = `<option value="" disabled selected>${placeholderText}</option>`;
}

// Helper untuk mengisi <option> dari response array backend [{ id, nama }, ...]
function renderOptions(selectEl, placeholderText, dataList = []) {
    resetSelect(selectEl, placeholderText);
    dataList.forEach((item) => {
        const opt = document.createElement('option');
        opt.value = item.id;
        opt.textContent = item.nama;
        selectEl?.appendChild(opt);
    });
}

async function fetchProvinsi() {
    // TODO Backend: fetch daftar provinsi dari API/DB lalu panggil renderOptions()
}

async function fetchKota(provinsiId) {
    resetSelect(kotaSelect, 'Pilih Kota/Kabupaten Tempat');
    resetSelect(kecSelect, 'Pilih Kecamatan Tempat');
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat');
    if (!provinsiId) return;

    // TODO Backend: fetch daftar kota berdasarkan provinsiId lalu panggil renderOptions()
}

async function fetchKecamatan(kotaId) {
    resetSelect(kecSelect, 'Pilih Kecamatan Tempat');
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat');
    if (!kotaId) return;

    // TODO Backend: fetch daftar kecamatan berdasarkan kotaId lalu panggil renderOptions()
}

async function fetchKelurahan(kecamatanId) {
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat');
    if (!kecamatanId) return;

    // TODO Backend: fetch daftar kelurahan berdasarkan kecamatanId lalu panggil renderOptions()
}

document.addEventListener('DOMContentLoaded', () => {
    fetchProvinsi();
});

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
const formKeracunan = document.getElementById('formKeracunan');
const submitBtn = formKeracunan?.querySelector('input[type="submit"]');

formKeracunan?.addEventListener('submit', function (e) {
    if (!formKeracunan.checkValidity()) {
        e.preventDefault();
        formKeracunan.reportValidity();
        return;
    }

    if (submitBtn) {
        submitBtn.disabled = true;
    }
});