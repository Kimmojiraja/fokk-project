/**
 * ondwave Official Website — Client Logic
 * Handles light/dark theme, mobile menu, navbar elevation,
 * FAQ accordion, copy buttons, and scroll reveal.
 */

document.addEventListener('DOMContentLoaded', () => {
    initThemeToggle();
    initNavbarScroll();
    initMobileMenu();
    initFaqAccordion();
    initCopyButtons();
    initScrollReveal();
});

function initThemeToggle() {
    const themeBtn = document.getElementById('themeToggleBtn');
    const savedTheme = localStorage.getItem('ondwave_web_theme') || 'dark';

    const applyTheme = (light) => {
        document.documentElement.classList.toggle('theme-light', light);
        localStorage.setItem('ondwave_web_theme', light ? 'light' : 'dark');
    };

    applyTheme(savedTheme === 'light');

    if (themeBtn) {
        themeBtn.addEventListener('click', () => {
            applyTheme(!document.documentElement.classList.contains('theme-light'));
        });
    }
}

function initNavbarScroll() {
    const nav = document.getElementById('siteNav');
    if (!nav) return;

    const update = () => nav.classList.toggle('scrolled', window.scrollY > 24);
    update();
    window.addEventListener('scroll', update, { passive: true });
}

function initMobileMenu() {
    const toggleBtn = document.getElementById('mobileMenuToggle');
    const drawer = document.getElementById('mobileNavDrawer');
    if (!toggleBtn || !drawer) return;

    const setOpen = (open) => {
        drawer.classList.toggle('is-open', open);
        toggleBtn.classList.toggle('is-active', open);
        toggleBtn.setAttribute('aria-expanded', String(open));
        drawer.setAttribute('aria-hidden', String(!open));
    };

    toggleBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        setOpen(!drawer.classList.contains('is-open'));
    });

    drawer.querySelectorAll('a').forEach((link) => {
        link.addEventListener('click', () => setOpen(false));
    });

    document.addEventListener('click', (e) => {
        if (drawer.classList.contains('is-open') && !drawer.contains(e.target) && !toggleBtn.contains(e.target)) {
            setOpen(false);
        }
    });

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape' && drawer.classList.contains('is-open')) setOpen(false);
    });
}

function initFaqAccordion() {
    const items = document.querySelectorAll('.faq-item');

    items.forEach((item) => {
        const question = item.querySelector('.faq-question');
        if (!question) return;

        question.addEventListener('click', () => {
            const wasOpen = item.classList.contains('open');
            items.forEach((other) => other.classList.remove('open'));
            if (!wasOpen) item.classList.add('open');
        });
    });
}

function initCopyButtons() {
    document.querySelectorAll('[data-copy]').forEach((btn) => {
        btn.addEventListener('click', async () => {
            const text = btn.getAttribute('data-copy');
            if (!text) return;

            try {
                await navigator.clipboard.writeText(text);
                const previous = btn.textContent;
                btn.textContent = 'Copied';
                setTimeout(() => { btn.textContent = previous; }, 1800);
            } catch (_) {
                /* Clipboard is blocked in some browsers. Do nothing. */
            }
        });
    });
}

function initScrollReveal() {
    const elements = document.querySelectorAll('.reveal');
    if (!elements.length) return;

    if (!('IntersectionObserver' in window)) {
        elements.forEach((el) => el.classList.add('visible'));
        return;
    }

    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry) => {
            if (entry.isIntersecting) {
                entry.target.classList.add('visible');
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.1, rootMargin: '0px 0px -40px 0px' });

    elements.forEach((el) => observer.observe(el));
}
