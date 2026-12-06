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
const errorMsgEl = document.getElementById('loginErrorMsg');

function showError(message) {
    if (!errorMsgEl) return;
    errorMsgEl.textContent = message;
    errorMsgEl.hidden = false;
}

formLogin?.addEventListener('submit', (e) => {
    if (errorMsgEl) errorMsgEl.hidden = true;

    if (!formLogin.checkValidity()) {
        e.preventDefault();
        formLogin.reportValidity();
        return;
    }

    if (passwordInput && passwordInput.value.length < 6) {
        e.preventDefault();
        showError('Password minimal 6 karakter.');
        return;
    }

    // Jika valid, biarkan form submit secara normal (POST /pelapor/login) ke Spring Boot Controller
});