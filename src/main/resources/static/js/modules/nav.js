
(function () {

    var toggle;
    var menu;
    var overlay;
    var nav;

    var SCROLL_THRESHOLD = 10;

    /**
     * Normalise routes so "/" and trailing slashes
     * do not cause incorrect navigation matches.
     */
    function normalizePath(path) {
        return path.replace(/\/+$/, '') || '/';
    }

    /**
     * Highlight the current page in both desktop
     * and mobile navigation.
     *
     * The homepage is an overview. It remains Home
     * regardless of how far the visitor scrolls.
     */
    function updateActiveNavLink() {
        if (!nav) return;

        var currentPath = normalizePath(window.location.pathname);

        nav.querySelectorAll('.nav-links a, .drawer-contact-btn')
            .forEach(function (link) {

                var linkPath = normalizePath(
                    new URL(link.href, window.location.origin).pathname
                );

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
     * Preserve existing navigation scroll styling.
     */
    function updateScrolledState() {
        if (!nav) return;

        nav.classList.toggle(
            'scrolled',
            window.scrollY > SCROLL_THRESHOLD
        );
    }

    function openMenu() {
        if (!menu || !toggle) return;

        menu.classList.add('active');
        toggle.classList.add('active');

        if (overlay) {
            overlay.classList.add('active');
        }

        document.body.style.overflow = 'hidden';
    }

    function closeMenu() {
        if (!menu || !toggle) return;

        menu.classList.remove('active');
        toggle.classList.remove('active');

        if (overlay) {
            overlay.classList.remove('active');
        }

        document.body.style.overflow = '';
    }

    function onHamburgerClick(event) {
        event.stopPropagation();

        if (menu.classList.contains('active')) {
            closeMenu();
        } else {
            openMenu();
        }
    }

    function onHamburgerTouch(event) {
        event.preventDefault();
        onHamburgerClick(event);
    }

    function onDocumentClick(event) {
        if (!menu || !toggle) return;

        var clickedInsideMenu = menu.contains(event.target);
        var clickedOnToggle = toggle.contains(event.target);

        if (!clickedInsideMenu && !clickedOnToggle) {
            closeMenu();
        }
    }

    function initNav() {

        nav = document.querySelector('.main-nav');

        if (!nav) return;

        toggle = nav.querySelector('.nav-toggle');
        menu = nav.querySelector('.nav-menu');
        overlay = nav.querySelector('.nav-overlay');

        // Set the active page on initial load.
        updateActiveNavLink();

        // Preserve existing scroll effect.
        updateScrolledState();

        window.addEventListener(
            'scroll',
            updateScrolledState,
            { passive: true }
        );

        if (!toggle || !menu) return;

        toggle.addEventListener(
            'touchstart',
            onHamburgerTouch,
            { passive: false }
        );

        toggle.addEventListener('click', onHamburgerClick);

        if (overlay) {
            overlay.addEventListener('click', closeMenu);

            overlay.addEventListener(
                'touchstart',
                closeMenu,
                { passive: true }
            );
        }

        menu.querySelectorAll('a').forEach(function (link) {
            link.addEventListener('click', closeMenu);
        });

        document.addEventListener('click', onDocumentClick);

    }

    // Navigation fragment is already available.
    initNav();

})();
