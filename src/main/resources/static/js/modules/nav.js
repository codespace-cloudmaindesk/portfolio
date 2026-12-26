(function () {
    'use strict';

    var toggle;
    var menu;
    var overlay;
    var nav;

    var SCROLL_THRESHOLD = 10;

    /**
     * Normalise paths so that /about and /about/ match.
     */
    function normalisePath(path) {
        if (!path) return '/';

        var normalised = path.replace(/\/+$/, '');

        return normalised || '/';
    }

    /**
     * Set the active navigation link using the current URL.
     * Applies to both desktop and mobile navigation.
     */
    function updateActiveLink() {
        var currentPath = normalisePath(window.location.pathname);

        var links = document.querySelectorAll(
            '.desktop-nav a, .nav-menu .nav-links a, .drawer-contact-btn'
        );

        links.forEach(function (link) {
            var linkUrl = new URL(link.href, window.location.origin);
            var linkPath = normalisePath(linkUrl.pathname);

            var isActive = linkPath === currentPath;

            link.classList.toggle('active', isActive);

            if (isActive) {
                link.setAttribute('aria-current', 'page');
            } else {
                link.removeAttribute('aria-current');
            }
        });
    }

    /**
     * Update navbar appearance when the page scrolls.
     */
    function updateScrolledState() {
        if (!nav) return;

        nav.classList.toggle(
            'scrolled',
            window.scrollY > SCROLL_THRESHOLD
        );
    }

    /**
     * Open the mobile navigation drawer.
     */
    function openMenu() {
        if (!menu || !toggle) return;

        menu.classList.add('active');
        toggle.classList.add('active');

        if (overlay) {
            overlay.classList.add('active');
        }

        toggle.setAttribute('aria-expanded', 'true');
        menu.setAttribute('aria-hidden', 'false');

        document.body.style.overflow = 'hidden';
    }

    /**
     * Close the mobile navigation drawer.
     */
    function closeMenu() {
        if (!menu || !toggle) return;

        menu.classList.remove('active');
        toggle.classList.remove('active');

        if (overlay) {
            overlay.classList.remove('active');
        }

        toggle.setAttribute('aria-expanded', 'false');
        menu.setAttribute('aria-hidden', 'true');

        document.body.style.overflow = '';
    }

    /**
     * Toggle the mobile navigation drawer.
     */
    function onHamburgerClick(event) {
        event.stopPropagation();

        var isOpen = menu.classList.contains('active');

        if (isOpen) {
            closeMenu();
        } else {
            openMenu();
        }
    }

    /**
     * Handle touch interaction on mobile.
     */
    function onHamburgerTouch(event) {
        event.preventDefault();
        onHamburgerClick(event);
    }

    /**
     * Close the drawer when a navigation link is selected.
     */
    function bindLinkClose(link) {
        link.addEventListener('click', closeMenu);
    }

    /**
     * Close the drawer when clicking outside it.
     */
    function onDocumentClick(event) {
        if (!menu.classList.contains('active')) return;

        var clickedInsideMenu = menu.contains(event.target);
        var clickedOnToggle = toggle.contains(event.target);

        if (!clickedInsideMenu && !clickedOnToggle) {
            closeMenu();
        }
    }

    /**
     * Close the drawer using the Escape key.
     */
    function onEscapeKey(event) {
        if (event.key === 'Escape' && menu.classList.contains('active')) {
            closeMenu();
            toggle.focus();
        }
    }

    /**
     * Initialise navigation behaviour.
     */
    function initNav() {
        toggle = document.querySelector('.nav-toggle');
        menu = document.querySelector('.nav-menu');
        overlay = document.querySelector('.nav-overlay');
        nav = document.querySelector('.main-nav');

        updateActiveLink();
        updateScrolledState();

        if (!toggle || !menu) return;

        toggle.setAttribute('aria-expanded', 'false');
        menu.setAttribute('aria-hidden', 'true');

        toggle.addEventListener(
            'touchstart',
            onHamburgerTouch,
            { passive: false }
        );

        toggle.addEventListener('click', onHamburgerClick);

        if (overlay) {
            overlay.addEventListener('click', closeMenu);
        }

        menu.querySelectorAll('a').forEach(bindLinkClose);

        document.addEventListener('click', onDocumentClick);
        document.addEventListener('keydown', onEscapeKey);

        window.addEventListener(
            'scroll',
            updateScrolledState,
            { passive: true }
        );

        window.addEventListener('resize', function () {
            if (window.innerWidth > 768) {
                closeMenu();
            }
        });
    }

    initNav();

})();