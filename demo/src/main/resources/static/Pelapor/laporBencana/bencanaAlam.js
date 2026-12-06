// ================= 1. UPLOAD NAMA FILE =================
const fileInput = document.getElementById('gambarBencana');
const fileName = document.getElementById('fileName');
const DEFAULT_FILE_TEXT = 'Tambah Gambar Bencana';

fileInput?.addEventListener('change', function () {
    fileName.textContent = this.files && this.files[0]
        ? this.files[0].name
        : DEFAULT_FILE_TEXT;
});

// ================= 2. WILAYAH BERTINGKAT =================
const wilayahData = {
    jawa_barat: {
        bandung: {
            label: 'Kota Bandung',
            kecamatan: {
                coblong: { label: 'Coblong', kelurahan: ['Dago', 'Lebak Gede'] },
                sukajadi: { label: 'Sukajadi', kelurahan: ['Pasteur', 'Sukagalih'] }
            }
        }
    },
    sumatera_selatan: {
        palembang: {
            label: 'Kota Palembang',
            kecamatan: {
                ilir_barat_i: { label: 'Ilir Barat I', kelurahan: ['Bukit Lama', 'Lorok Pakjo'] }
            }
        }
    },
    dki_jakarta: {
        jakarta_pusat: {
            label: 'Kota Jakarta Pusat',
            kecamatan: {
                menteng: { label: 'Menteng', kelurahan: ['Menteng', 'Pegangsaan'] }
            }
        }
    }
};

const provSelect = document.getElementById('provinsi');
const kotaSelect = document.getElementById('kota');
const kecSelect = document.getElementById('kecamatan');
const kelSelect = document.getElementById('kelurahan');

function resetSelect(selectEl, placeholderText) {
    if (!selectEl) return;
    selectEl.innerHTML = `<option value="" disabled selected>${placeholderText}</option>`;
}

provSelect?.addEventListener('change', function () {
    resetSelect(kotaSelect, 'Pilih Kota/Kabupaten Tempat');
    resetSelect(kecSelect, 'Pilih Kecamatan Tempat');
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat');

    const kotaObj = wilayahData[this.value] || {};
    Object.entries(kotaObj).forEach(([key, val]) => {
        const opt = document.createElement('option');
        opt.value = key;
        opt.textContent = val.label;
        kotaSelect?.appendChild(opt);
    });
});

kotaSelect?.addEventListener('change', function () {
    resetSelect(kecSelect, 'Pilih Kecamatan Tempat');
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat');

    const kecObj = (wilayahData[provSelect?.value]?.[this.value]?.kecamatan) || {};
    Object.entries(kecObj).forEach(([key, val]) => {
        const opt = document.createElement('option');
        opt.value = key;
        opt.textContent = val.label;
        kecSelect?.appendChild(opt);
    });
});

kecSelect?.addEventListener('change', function () {
    resetSelect(kelSelect, 'Pilih Kelurahan Tempat');

    const kelList = (wilayahData[provSelect?.value]?.[kotaSelect?.value]?.kecamatan?.[this.value]?.kelurahan) || [];
    kelList.forEach((kelName) => {
        const opt = document.createElement('option');
        opt.value = kelName.toLowerCase().replace(/\s+/g, '_');
        opt.textContent = kelName;
        kelSelect?.appendChild(opt);
    });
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
        submitBtn.value = 'Mengirim...';
    }
});