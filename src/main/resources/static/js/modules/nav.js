
(function () {
    'use strict';

    var toggle;
    var menu;
    var overlay;
    var nav;
    var originalBodyOverflow = '';

    var DESKTOP_BREAKPOINT = 900;
    var SCROLL_THRESHOLD = 10;

    function normalisePath(path) {
        if (!path) {
            return '/';
        }

        return path.replace(/\/+$/, '') || '/';
    }

    function updateActiveLink() {
        var currentPath = normalisePath(window.location.pathname);

        var links = document.querySelectorAll(
            '.desktop-nav a, .nav-menu .nav-links a'
        );

        links.forEach(function (link) {
            var linkPath;

            try {
                linkPath = normalisePath(
                    new URL(link.href, window.location.origin).pathname
                );
            } catch (error) {
                return;
            }

            var isActive = linkPath === currentPath;

            link.classList.toggle('active', isActive);

            if (isActive) {
                link.setAttribute('aria-current', 'page');
            } else {
                link.removeAttribute('aria-current');
            }
        });
    }

    function updateScrolledState() {
        if (!nav) {
            return;
        }

        nav.classList.toggle(
            'scrolled',
            window.scrollY > SCROLL_THRESHOLD
        );
    }

    function setMenuState(isOpen) {
        if (!menu || !toggle) {
            return;
        }

        menu.classList.toggle('active', isOpen);
        toggle.classList.toggle('active', isOpen);

        menu.inert = !isOpen;
        menu.setAttribute('aria-hidden', String(!isOpen));

        toggle.setAttribute('aria-expanded', String(isOpen));
        toggle.setAttribute(
            'aria-label',
            isOpen ? 'Close navigation menu' : 'Open navigation menu'
        );

        if (overlay) {
            overlay.classList.toggle('active', isOpen);
            overlay.setAttribute('aria-hidden', String(!isOpen));
        }

        document.body.style.overflow = isOpen
            ? 'hidden'
            : originalBodyOverflow;
    }

    function openMenu() {
        if (!menu || !toggle || menu.classList.contains('active')) {
            return;
        }

        setMenuState(true);

        var firstLink = menu.querySelector('a');

        if (firstLink) {
            firstLink.focus();
        }
    }

    function closeMenu(restoreFocus) {
        if (!menu || !toggle) {
            return;
        }

        setMenuState(false);

        if (restoreFocus) {
            toggle.focus();
        }
    }

    function onToggleClick(event) {
        event.stopPropagation();

        if (menu.classList.contains('active')) {
            closeMenu(false);
        } else {
            openMenu();
        }
    }

    function onMenuClick(event) {
        var target = event.target;

        if (!(target instanceof Element)) {
            return;
        }

        if (target.closest('a')) {
            closeMenu(false);
        }
    }

    function onDocumentClick(event) {
        if (!menu || !menu.classList.contains('active')) {
            return;
        }

        var target = event.target;

        if (!(target instanceof Node)) {
            return;
        }

        var clickedInsideMenu = menu.contains(target);
        var clickedToggle = toggle.contains(target);

        if (!clickedInsideMenu && !clickedToggle) {
            closeMenu(false);
        }
    }

    function onEscapeKey(event) {
        if (event.key === 'Escape' && menu.classList.contains('active')) {
            closeMenu(true);
        }
    }

    function onFocusTrap(event) {
        if (
            event.key !== 'Tab' ||
            !menu ||
            !menu.classList.contains('active')
        ) {
            return;
        }

        var focusable = menu.querySelectorAll(
            'a[href], button:not([disabled]), [tabindex]:not([tabindex="-1"])'
        );

        if (!focusable.length) {
            event.preventDefault();
            return;
        }

        var first = focusable[0];
        var last = focusable[focusable.length - 1];

        if (event.shiftKey && document.activeElement === first) {
            event.preventDefault();
            last.focus();
        } else if (
            !event.shiftKey &&
            document.activeElement === last
        ) {
            event.preventDefault();
            first.focus();
        }
    }

    function onResize() {
        if (window.innerWidth > DESKTOP_BREAKPOINT) {
            closeMenu(false);
        }
    }

    function initNav() {
        toggle = document.querySelector('.nav-toggle');
        menu = document.querySelector('.nav-menu');
        overlay = document.querySelector('.nav-overlay');
        nav = document.querySelector('.main-nav');

        updateActiveLink();
        updateScrolledState();

        if (!toggle || !menu) {
            return;
        }

        originalBodyOverflow = document.body.style.overflow;

        setMenuState(false);

        toggle.addEventListener('click', onToggleClick);
        menu.addEventListener('click', onMenuClick);

        if (overlay) {
            overlay.addEventListener('click', function () {
                closeMenu(false);
            });
        }

        document.addEventListener('click', onDocumentClick);
        document.addEventListener('keydown', onEscapeKey);
        document.addEventListener('keydown', onFocusTrap);

        window.addEventListener(
            'scroll',
            updateScrolledState,
            { passive: true }
        );

        window.addEventListener('resize', onResize);
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initNav);
    } else {
        initNav();
    }

})();