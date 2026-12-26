"use strict";

// Mark the navigation link of the current page, for styling and for screen readers.
document.querySelectorAll(".nav-link").forEach((link) => {
    if (link.pathname === window.location.pathname) {
        link.setAttribute("aria-current", "page");
    }
});
