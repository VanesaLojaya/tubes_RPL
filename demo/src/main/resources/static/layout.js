document.addEventListener('DOMContentLoaded', () => {
    const hamburgerBtn = document.getElementById('hamburgerBtn');
    const sidebar = document.getElementById('sidebar');
    const sidebarOverlay = document.getElementById('sidebarOverlay');
    const closeSidebar = document.getElementById('closeSidebar');

    function openSidebar() {
        sidebar?.classList.add('open');
        sidebarOverlay?.classList.add('show');
    }

    function hideSidebar() {
        sidebar?.classList.remove('open');
        sidebarOverlay?.classList.remove('show');
    }

    hamburgerBtn?.addEventListener('click', openSidebar);
    closeSidebar?.addEventListener('click', hideSidebar);
    sidebarOverlay?.addEventListener('click', hideSidebar);
});