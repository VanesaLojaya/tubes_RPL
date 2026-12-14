document.addEventListener('DOMContentLoaded', () => {
    const toggleBtn = document.getElementById('togglePassword');
    const passwordInput = document.getElementById('passwordLogin');
    const eyeIcon = document.getElementById('eyeIcon');

    // Toggle lihat / sembunyikan password
    toggleBtn?.addEventListener('click', () => {
        if (!passwordInput) return;
        const isHidden = passwordInput.type === 'password';
        passwordInput.type = isHidden ? 'text' : 'password';

        if (eyeIcon) {
            eyeIcon.src = isHidden ? '/assets/eye.png' : '/assets/hidden.png';
            eyeIcon.alt = isHidden ? 'Sembunyikan Password' : 'Tampilkan Password';
        }
    });

    // Validasi ringan & cegah double submit
    const formLogin = document.getElementById('formLoginPetugas');
    const submitBtn = formLogin?.querySelector('input[type="submit"]');
    const clientError = document.getElementById('loginClientError');

    formLogin?.addEventListener('submit', (e) => {
        if (!formLogin.checkValidity()) {
            e.preventDefault();
            formLogin.reportValidity();
            return;
        }

        if (clientError) clientError.hidden = true;

        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.value = 'Memproses...';
        }
    });
});