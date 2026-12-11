document.addEventListener('DOMContentLoaded', () => {
    // ================= 1. SIDEBAR DRAWER =================
    const btnToggle = document.getElementById('btnToggleSidebar');
    const btnClose = document.getElementById('btnCloseSidebar');
    const sidebar = document.getElementById('petugasSidebar');
    const overlay = document.getElementById('sidebarOverlay');

    const openSidebar = () => {
        sidebar?.classList.add('open');
        overlay?.classList.add('open');
    };

    const closeSidebar = () => {
        sidebar?.classList.remove('open');
        overlay?.classList.remove('open');
    };

    btnToggle?.addEventListener('click', openSidebar);
    btnClose?.addEventListener('click', closeSidebar);
    overlay?.addEventListener('click', closeSidebar);

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') closeSidebar();
    });

    // ================= 2. AUTO-ACTIVE MENU SESUAI HALAMAN =================
    const currentPath = window.location.pathname.replace(/\/+$/, '');
    const navLinks = document.querySelectorAll('.nav-center .nav-item, .sidebar-links .sidebar-link');

    navLinks.forEach((link) => {
        const href = link.getAttribute('href');
        if (!href) return;
        const linkPath = new URL(href, window.location.origin).pathname.replace(/\/+$/, '');

        if (currentPath === linkPath || (linkPath !== '/petugas' && currentPath.startsWith(linkPath))) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });

    // Tandai tombol profil jika sedang di halaman /petugas/profil
    const profilePill = document.querySelector('.profile-pill');
    if (profilePill && currentPath.startsWith('/petugas/profil')) {
        profilePill.classList.add('active');
    }

    // ================= 3. SINKRONISASI DATA PETUGAS =================
    const applyUserProfile = (userData) => {
        const nameEl = document.getElementById('navPetugasName');
        const navBuatAkun = document.getElementById('navBuatAkun');
        const sidebarBuatAkun = document.getElementById('sidebarBuatAkun');

        if (nameEl) {
            nameEl.textContent = userData?.nama?.trim() || 'User';
        }

        if (typeof userData?.role === 'string') {
            const isSubadmin = userData.role.toUpperCase() === 'SUBADMIN';
            if (navBuatAkun) navBuatAkun.style.display = isSubadmin ? '' : 'none';
            if (sidebarBuatAkun) sidebarBuatAkun.style.display = isSubadmin ? '' : 'none';
        }
    };

    const loadCurrentPetugas = async () => {
        const cachedUser = sessionStorage.getItem('petugasProfile');
        if (cachedUser) {
            try {
                applyUserProfile(JSON.parse(cachedUser));
            } catch (_) {
                applyUserProfile({ nama: 'User' });
            }
        } else {
            applyUserProfile({ nama: 'User' });
        }

        try {
            const response = await fetch('/api/petugas/me', {
                headers: { 'Accept': 'application/json' }
            });

            if (response.ok) {
                const dbUser = await response.json();
                sessionStorage.setItem('petugasProfile', JSON.stringify(dbUser));
                applyUserProfile(dbUser);
            }
        } catch (_) {
            // Tetap tampilkan 'User' saat backend belum aktif
        }
    };

    loadCurrentPetugas();
});