document.addEventListener('DOMContentLoaded', () => {
    initBookingPriceCalculator();
    initNavigationDrawer();
    initAccessibleValidation();
});

function initBookingPriceCalculator() {
    const select = document.getElementById('itemSelect');
    const duration = document.getElementById('durationInput');
    const total = document.getElementById('priceTotal');
    if (!select || !duration || !total) {
        return;
    }

    const recalc = () => {
        const selected = select.options[select.selectedIndex];
        const rate = selected ? (parseFloat(selected.getAttribute('data-rate')) || 0) : 0;
        const hours = parseInt(duration.value, 10) || 0;
        total.textContent = (rate > 0 && hours > 0)
            ? (rate * hours).toLocaleString('ru-RU') + ' ₽'
            : '0 ₽';
    };

    select.addEventListener('change', recalc);
    duration.addEventListener('input', recalc);
    recalc();
}

function initNavigationDrawer() {
    const drawer = document.getElementById('nav-drawer');
    const openBtn = document.getElementById('drawer-open');
    if (!drawer || !openBtn) {
        return;
    }

    const scroller = drawer.querySelector('.Drawer-scroller');
    const sheet = drawer.querySelector('.Drawer-sheet');
    const closeBtn = document.getElementById('drawer-close');
    if (!scroller || !sheet || !closeBtn) {
        return;
    }

    if (!CSS.supports('animation-timeline: scroll()')) {
        scroller.addEventListener('scroll', () => {
            if (sheet.offsetWidth > 0) {
                const ratio = Math.max(0, Math.min(1, 1 - scroller.scrollLeft / sheet.offsetWidth));
                drawer.style.setProperty('--drawer-backdrop', String(ratio));
            }
        });
    }

    const openDrawer = async () => {
        drawer.showModal();
        if (!CSS.supports('scroll-initial-target', 'nearest')) {
            scroller.scrollTo({ left: scroller.offsetWidth, behavior: 'instant' });
            await new Promise((resolve) => requestAnimationFrame(() => requestAnimationFrame(resolve)));
        }
        scroller.scrollTo({ left: 0, behavior: 'auto' });
    };

    const closeDrawer = () => {
        scroller.scrollTo({ left: scroller.offsetWidth, behavior: 'auto' });
    };

    const visibleThreshold = Math.min(0.1, 1 / Math.max(1, window.innerWidth));
    const observer = new IntersectionObserver(
        (entries) => {
            const entry = entries.at(-1);
            if (!entry) return;
            if (entry.intersectionRatio < visibleThreshold && drawer.open) {
                drawer.close();
                openBtn.setAttribute('aria-expanded', 'false');
            }
            if (entry.intersectionRatio >= 0.99) {
                openBtn.setAttribute('aria-expanded', 'true');
            }
        },
        { root: drawer, threshold: [visibleThreshold, 0.99] }
    );
    observer.observe(sheet);

    openBtn.addEventListener('click', openDrawer);
    closeBtn.addEventListener('click', closeDrawer);
    drawer.addEventListener('click', (event) => {
        if (!sheet.contains(event.target)) {
            closeDrawer();
        }
    });
    drawer.addEventListener('cancel', (event) => {
        if (event.cancelable) {
            event.preventDefault();
            closeDrawer();
        }
    });
}

function initAccessibleValidation() {
    const supportsUserInvalid = CSS.supports('selector(:user-invalid)');
    const dirtyState = new WeakMap();

    const syncAria = (el) => {
        if (!el.matches || !el.matches('input, select, textarea')) return;
        const invalid = supportsUserInvalid
            ? el.matches(':user-invalid')
            : el.classList.contains('user-invalid-fallback');
        el.setAttribute('aria-invalid', invalid ? 'true' : 'false');
    };

    document.querySelectorAll('input, select, textarea').forEach((el) => {
        if (!el.hasAttribute('aria-invalid')) {
            el.setAttribute('aria-invalid', 'false');
        }
    });

    document.addEventListener('blur', (e) => {
        const el = e.target;
        if (!supportsUserInvalid && el.checkValidity) {
            const state = dirtyState.get(el) || { interacted: false };
            if (state.interacted) {
                el.classList.toggle('user-invalid-fallback', !el.validity.valid);
            }
        }
        syncAria(el);
    }, true);

    document.addEventListener('input', (e) => {
        const el = e.target;
        if (!supportsUserInvalid && el.checkValidity) {
            dirtyState.set(el, { interacted: true });
        }
        if (el.hasAttribute && el.hasAttribute('aria-invalid')) {
            syncAria(el);
        }
    });

    document.addEventListener('invalid', (e) => {
        const el = e.target;
        if (!supportsUserInvalid && el.classList) {
            el.classList.add('user-invalid-fallback');
        }
        syncAria(el);
    }, true);
}
