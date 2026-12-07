document.addEventListener('DOMContentLoaded', () => {
    // 1. Toggle lihat / sembunyikan password (untuk Password & Re-type Password)
    const toggleButtons = document.querySelectorAll('.toggle-pass-btn');

    toggleButtons.forEach((btn) => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-target');
            const passwordInput = targetId
                ? document.getElementById(targetId)
                : btn.parentElement?.querySelector('input');
            const eyeIcon = btn.querySelector('img');

            if (!passwordInput) return;
            const isHidden = passwordInput.type === 'password';
            passwordInput.type = isHidden ? 'text' : 'password';

            if (eyeIcon) {
                eyeIcon.src = isHidden ? '/assets/eye.png' : '/assets/hidden.png';
                eyeIcon.alt = isHidden ? 'Sembunyikan Password' : 'Tampilkan Password';
            }
        });
    });

    // 2. Validasi kecocokan password & cegah double submit
    const formLupaPassword = document.getElementById('formLupaPasswordPetugas') || document.getElementById('formLoginPetugas');
    const passBaru = document.getElementById('passwordBaru');
    const retypePass = document.getElementById('retypePassword');
    const submitBtn = formLupaPassword?.querySelector('input[type="submit"]');
    const clientError = document.getElementById('loginClientError');

    // Sembunyikan pesan error saat user mengetik ulang password
    [passBaru, retypePass].forEach((input) => {
        input?.addEventListener('input', () => {
            if (clientError && !clientError.hidden) {
                clientError.hidden = true;
            }
        });
    });

    formLupaPassword?.addEventListener('submit', (e) => {
        if (!formLupaPassword.checkValidity()) {
            e.preventDefault();
            formLupaPassword.reportValidity();
            return;
        }

        // Cek apakah Password dan Re-type Password sama
        if (passBaru && retypePass && passBaru.value !== retypePass.value) {
            e.preventDefault();
            if (clientError) {
                clientError.textContent = 'Password baru dan Re-type Password tidak sama!';
                clientError.hidden = false;
            }
            retypePass.focus();
            return;
        }

        if (clientError) clientError.hidden = true;

        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.value = 'Memproses...';
        }
    });
});