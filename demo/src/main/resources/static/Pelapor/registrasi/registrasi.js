// ================= 1. TOGGLE TAMPIL / SEMBUNYI PASSWORD =================
document.querySelectorAll('.toggle-pass-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
        const targetId = btn.getAttribute('data-target');
        const input = document.getElementById(targetId);
        const icon = btn.querySelector('img');
        if (!input || !icon) return;

        const isHidden = input.type === 'password';
        input.type = isHidden ? 'text' : 'password';
        icon.src = isHidden ? '/assets/eye.png' : '/assets/hidden.png';
        icon.alt = isHidden ? 'Sembunyikan Password' : 'Tampilkan Password';
    });
});

// ================= 2. HELPER ERROR INLINE =================
function showFieldError(inputEl, errorEl, message) {
    if (!inputEl || !errorEl) return;
    errorEl.textContent = message;
    errorEl.hidden = false;
    inputEl.classList.add('is-invalid');
}

function clearFieldError(inputEl, errorEl) {
    if (!inputEl || !errorEl) return;
    errorEl.textContent = '';
    errorEl.hidden = true;
    inputEl.classList.remove('is-invalid');
}

// ================= 3. REFERENSI ELEMEN FORM =================
const formRegis = document.getElementById('formRegistrasiPelapor');

const fullNameInput = document.getElementById('fullNameRegis');
const fullNameError = document.getElementById('fullNameErrorMsg');

const nikInput = document.getElementById('nikRegis');
const nikError = document.getElementById('nikErrorMsg');

const emailInput = document.getElementById('emailRegis');
const emailError = document.getElementById('emailErrorMsg');

const passwordInput = document.getElementById('passwordRegis');
const passwordError = document.getElementById('passwordErrorMsg');

const confirmPasswordInput = document.getElementById('confirmPasswordRegis');
const confirmPasswordError = document.getElementById('confirmPasswordErrorMsg');

// ================= 4. FUNGSI VALIDASI PER FIELD =================
function validateFullName(val) {
    const name = val.trim();
    if (!name) return '* Wajib diisi';
    if (name.length > 100) return '* Maksimal 100 karakter';
    return '';
}

function validateNik(val) {
    const nik = val.trim();
    if (!nik) return '* Wajib diisi';
    if (!/^\d+$/.test(nik)) return '* Harus berupa angka';
    if (nik.length !== 16) return '* Harus 16 digit';
    return '';
}

function validateEmail(val) {
    const email = val.trim();
    if (!email) return '* Wajib diisi';
    if (!email.includes('@')) return '* Email harus menggunakan @';
    if (!/^[^\s@]+@gmail\.com$/i.test(email)) return '* Harus menggunakan @gmail.com';
    return '';
}

function validatePassword(val) {
    if (!val.trim()) return '* Wajib diisi';
    if (val.length < 8) return '* Minimal 8 karakter';
    return '';
}

function validateConfirmPassword(val, passVal) {
    if (!val.trim()) return '* Wajib diisi';
    if (val !== passVal) return '* Password tidak cocok';
    return '';
}

// ================= 5. REAL-TIME INPUT LISTENER =================
fullNameInput?.addEventListener('input', () => {
    if (validateFullName(fullNameInput.value) === '') {
        clearFieldError(fullNameInput, fullNameError);
    }
});

nikInput?.addEventListener('input', () => {
    // Hanya izinkan input angka pada NIK
    nikInput.value = nikInput.value.replace(/\D/g, '');
    if (validateNik(nikInput.value) === '') {
        clearFieldError(nikInput, nikError);
    }
});

emailInput?.addEventListener('input', () => {
    if (validateEmail(emailInput.value) === '') {
        clearFieldError(emailInput, emailError);
    }
});

passwordInput?.addEventListener('input', () => {
    if (validatePassword(passwordInput.value) === '') {
        clearFieldError(passwordInput, passwordError);
    }
    if (confirmPasswordInput?.value && validateConfirmPassword(confirmPasswordInput.value, passwordInput.value) === '') {
        clearFieldError(confirmPasswordInput, confirmPasswordError);
    }
});

confirmPasswordInput?.addEventListener('input', () => {
    if (validateConfirmPassword(confirmPasswordInput.value, passwordInput?.value || '') === '') {
        clearFieldError(confirmPasswordInput, confirmPasswordError);
    }
});

// ================= 6. SUBMIT FORM VALIDATION =================
formRegis?.addEventListener('submit', (e) => {
    clearFieldError(fullNameInput, fullNameError);
    clearFieldError(nikInput, nikError);
    clearFieldError(emailInput, emailError);
    clearFieldError(passwordInput, passwordError);
    clearFieldError(confirmPasswordInput, confirmPasswordError);

    let firstInvalidInput = null;

    const fullNameErr = validateFullName(fullNameInput?.value || '');
    if (fullNameErr) {
        showFieldError(fullNameInput, fullNameError, fullNameErr);
        firstInvalidInput = firstInvalidInput || fullNameInput;
    }

    const nikErr = validateNik(nikInput?.value || '');
    if (nikErr) {
        showFieldError(nikInput, nikError, nikErr);
        firstInvalidInput = firstInvalidInput || nikInput;
    }

    const emailErr = validateEmail(emailInput?.value || '');
    if (emailErr) {
        showFieldError(emailInput, emailError, emailErr);
        firstInvalidInput = firstInvalidInput || emailInput;
    }

    const passErr = validatePassword(passwordInput?.value || '');
    if (passErr) {
        showFieldError(passwordInput, passwordError, passErr);
        firstInvalidInput = firstInvalidInput || passwordInput;
    }

    const confirmErr = validateConfirmPassword(confirmPasswordInput?.value || '', passwordInput?.value || '');
    if (confirmErr) {
        showFieldError(confirmPasswordInput, confirmPasswordError, confirmErr);
        firstInvalidInput = firstInvalidInput || confirmPasswordInput;
    }

    if (firstInvalidInput) {
        e.preventDefault();
        firstInvalidInput.focus();
    }
});