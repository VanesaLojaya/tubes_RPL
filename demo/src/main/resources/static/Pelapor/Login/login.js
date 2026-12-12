// ================= 1. TOGGLE TAMPIL / SEMBUNYI PASSWORD =================
const passwordInput = document.getElementById('passwordLogin');
const togglePasswordBtn = document.getElementById('togglePassword');
const eyeIcon = document.getElementById('eyeIcon');

togglePasswordBtn?.addEventListener('click', () => {
    if (!passwordInput || !eyeIcon) return;

    const isHidden = passwordInput.type === 'password';
    passwordInput.type = isHidden ? 'text' : 'password';
    eyeIcon.src = isHidden ? '/assets/eye.png' : '/assets/hidden.png';
    eyeIcon.alt = isHidden ? 'Sembunyikan Password' : 'Tampilkan Password';
});

// ================= 2. VALIDASI & SUBMIT FORM LOGIN =================
const formLogin = document.getElementById('formLoginPelapor');
const emailInput = document.getElementById('emailLogin');
const emailErrorEl = document.getElementById('emailErrorMsg');
const passwordErrorEl = document.getElementById('passwordErrorMsg');
const errorMsgEl = document.getElementById('loginErrorMsg');

function showEmailError(message) {
    if (!emailErrorEl || !emailInput) return;
    emailErrorEl.textContent = message;
    emailErrorEl.hidden = false;
    emailInput.classList.add('is-invalid');
}

function clearEmailError() {
    if (!emailErrorEl || !emailInput) return;
    emailErrorEl.textContent = '';
    emailErrorEl.hidden = true;
    emailInput.classList.remove('is-invalid');
}

function showPasswordError(message) {
    if (!passwordErrorEl || !passwordInput) return;
    passwordErrorEl.textContent = message;
    passwordErrorEl.hidden = false;
    passwordInput.classList.add('is-invalid');
}

function clearPasswordError() {
    if (!passwordErrorEl || !passwordInput) return;
    passwordErrorEl.textContent = '';
    passwordErrorEl.hidden = true;
    passwordInput.classList.remove('is-invalid');
}

function validateEmail(val) {
    const email = val.trim();
    if (!email) return '* Wajib diisi';
    if (!email.includes('@')) return '* Email harus menggunakan @';
    if (!/^[^\s@]+@gmail\.com$/i.test(email)) return '* Harus menggunakan @gmail.com';
    return '';
}

emailInput?.addEventListener('input', () => {
    if (validateEmail(emailInput.value) === '') {
        clearEmailError();
    }
});

passwordInput?.addEventListener('input', () => {
    if (passwordInput.value.trim().length >= 8) {
        clearPasswordError();
    }
});

formLogin?.addEventListener('submit', (e) => {
    clearEmailError();
    clearPasswordError();
    if (errorMsgEl) errorMsgEl.hidden = true;

    // 1. Cek validasi email
    if (emailInput) {
        const emailErr = validateEmail(emailInput.value);
        if (emailErr) {
            e.preventDefault();
            showEmailError(emailErr);
            emailInput.focus();
            return;
        }
    }

    // 2. Cek password kosong / minimal 6 karakter
    if (passwordInput && !passwordInput.value.trim()) {
        e.preventDefault();
        showPasswordError('* Wajib diisi');
        passwordInput.focus();
        return;
    }

    if (passwordInput && passwordInput.value.length < 8) {
        e.preventDefault();
        showPasswordError('* Minimal 8 karakter');
        passwordInput.focus();
        return;
    }
});