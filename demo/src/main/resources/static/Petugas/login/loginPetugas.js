document.addEventListener('DOMContentLoaded', () => {
    // 1. Pilih Role (Petugas / Subadmin)
    const roleCards = document.querySelectorAll('.role-card');
    const selectedRoleInput = document.getElementById('selectedRole');

    roleCards.forEach((card) => {
        card.addEventListener('click', () => {
            roleCards.forEach((c) => {
                c.classList.remove('active');
                c.setAttribute('aria-pressed', 'false');
            });

            card.classList.add('active');
            card.setAttribute('aria-pressed', 'true');

            if (selectedRoleInput) {
                selectedRoleInput.value = card.getAttribute('data-role') || 'PETUGAS';
            }
        });
    });

    // 2. Toggle lihat / sembunyikan password
    const toggleBtn = document.getElementById('togglePassword');
    const passwordInput = document.getElementById('passwordLogin');
    const eyeIcon = document.getElementById('eyeIcon');

    toggleBtn?.addEventListener('click', () => {
        if (!passwordInput) return;
        const isHidden = passwordInput.type === 'password';
        passwordInput.type = isHidden ? 'text' : 'password';

        if (eyeIcon) {
            eyeIcon.src = isHidden ? '/assets/eye.png' : '/assets/hidden.png';
            eyeIcon.alt = isHidden ? 'Sembunyikan Password' : 'Tampilkan Password';
        }
    });

    // 3. Validasi & cegah double submit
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