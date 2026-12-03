document.addEventListener("DOMContentLoaded", () => {
    initMobileNav();
    initDeleteConfirmations();
    initAdminSlugPreview();
    initQuickTagButtons();
});

function initMobileNav() {
    const toggle = document.getElementById("nav-toggle-btn");
    const nav = document.getElementById("primary-navigation");
    if (!toggle || !nav) {
        return;
    }

    const closeMenu = () => {
        nav.classList.remove("is-open");
        toggle.setAttribute("aria-expanded", "false");
    };

    toggle.addEventListener("click", () => {
        const isOpen = nav.classList.toggle("is-open");
        toggle.setAttribute("aria-expanded", String(isOpen));
    });

    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape" && nav.classList.contains("is-open")) {
            closeMenu();
            toggle.focus();
        }
    });
}

function initDeleteConfirmations() {
    document.querySelectorAll("[data-confirm-delete]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            const title = form.getAttribute("data-confirm-title") || "this case study";
            if (!window.confirm(`Delete "${title}"? This action cannot be undone.`)) {
                event.preventDefault();
            }
        });
    });
}

function initAdminSlugPreview() {
    const titleInput = document.getElementById("title");
    const slugInput = document.getElementById("slug");
    if (!titleInput || !slugInput) {
        return;
    }

    let userEditedSlug = slugInput.value.trim().length > 0;
    slugInput.addEventListener("input", () => {
        userEditedSlug = slugInput.value.trim().length > 0;
    });

    titleInput.addEventListener("input", () => {
        if (userEditedSlug) {
            return;
        }
        const generated = titleInput.value
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .replace(/[^a-z0-9\s-]/g, "")
            .trim()
            .replace(/[\s_]+/g, "-")
            .replace(/-{2,}/g, "-");
        slugInput.placeholder = generated || "auto-generated-from-title";
    });
}

function initQuickTagButtons() {
    const tagsInput = document.getElementById("tagsInput");
    if (!tagsInput) {
        return;
    }

    document.querySelectorAll("[data-add-tag]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const tag = btn.getAttribute("data-add-tag");
            const existing = tagsInput.value
                .split(",")
                .map((item) => item.trim())
                .filter(Boolean);

            if (!existing.some((item) => item.toLowerCase() === tag.toLowerCase())) {
                existing.push(tag);
                tagsInput.value = existing.join(", ");
            }
            tagsInput.focus();
        });
    });
}
