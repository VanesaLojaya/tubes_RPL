document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('filterForm');
    if (!form) return;

    form.querySelectorAll('select, input').forEach((el) => {
        el.addEventListener('change', () => {
            form.querySelectorAll('[name]').forEach((input) => {
                if (!input.value.trim()) input.disabled = true;
            });
            form.submit();
        });
    });
});