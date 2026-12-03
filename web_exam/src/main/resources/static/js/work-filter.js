document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("work-filter-form");
    const grid = document.getElementById("studies-grid");
    const statusText = document.getElementById("results-status");
    const emptyState = document.getElementById("work-empty-state");

    if (!form || !grid || !statusText) {
        return;
    }

    const searchInput = document.getElementById("filter-q");
    const industrySelect = document.getElementById("filter-industry");
    const yearSelect = document.getElementById("filter-year");
    const sortSelect = document.getElementById("filter-sort");
    const featuredCheckbox = document.getElementById("filter-featured");
    const categoryHidden = document.getElementById("filter-category");
    const tagHidden = document.getElementById("filter-tag");
    const resetButtons = document.querySelectorAll("[data-reset-filters]");
    const categoryChips = Array.from(document.querySelectorAll("[data-category-chip]"));
    const tagChips = Array.from(document.querySelectorAll("[data-tag-chip]"));

    let debounceTimer = null;
    let activeController = null;

    const buildQueryParams = () => {
        const params = new URLSearchParams();
        const q = searchInput.value.trim();
        const category = categoryHidden.value.trim();
        const industry = industrySelect.value.trim();
        const year = yearSelect.value.trim();
        const tag = tagHidden.value.trim();
        const sort = sortSelect.value.trim();
        const featured = featuredCheckbox.checked;

        if (q) params.set("q", q);
        if (category) params.set("category", category);
        if (industry) params.set("industry", industry);
        if (year) params.set("year", year);
        if (tag) params.set("tag", tag);
        if (featured) params.set("featured", "true");
        if (sort && sort !== "featured") params.set("sort", sort);
        return params;
    };

    const syncChipStates = () => {
        const selectedCategory = categoryHidden.value.trim().toLowerCase();
        categoryChips.forEach((chip) => {
            const val = (chip.getAttribute("data-category-chip") || "").trim().toLowerCase();
            const active = val === selectedCategory;
            chip.classList.toggle("is-selected", active);
            chip.setAttribute("aria-pressed", String(active));
        });

        const selectedTag = tagHidden.value.trim().toLowerCase();
        tagChips.forEach((chip) => {
            const val = (chip.getAttribute("data-tag-chip") || "").trim().toLowerCase();
            const active = val !== "" && val === selectedTag;
            chip.classList.toggle("is-selected", active);
            chip.setAttribute("aria-pressed", String(active));
        });
    };

    const escapeHtml = (value) => {
        if (value == null) return "";
        return String(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    };

    const renderStudies = (data) => {
        const items = data.items || [];
        const total = data.totalItems ?? items.length;
        statusText.textContent = `Showing ${total} ${total === 1 ? "case study" : "case studies"}`;

        if (items.length === 0) {
            grid.innerHTML = "";
            grid.hidden = true;
            if (emptyState) {
                emptyState.hidden = false;
            }
            return;
        }

        grid.hidden = false;
        if (emptyState) {
            emptyState.hidden = true;
        }

        grid.innerHTML = items.map((study) => {
            const accent = escapeHtml(study.accentColor || "#e85d3f");
            const coverImg = study.coverImageUrl
                ? `<img src="${escapeHtml(study.coverImageUrl)}" alt="">`
                : "";
            const featuredBadge = study.featured
                ? `<span class="badge badge-featured">Featured</span>`
                : "";
            const impactBanner = study.impactMetric
                ? `<div class="study-impact-banner">${escapeHtml(study.impactMetric)}</div>`
                : "";
            const tagsHtml = (study.tags || [])
                .map((tag) => `<button type="button" class="tag-chip" data-inline-tag="${escapeHtml(tag)}">${escapeHtml(tag)}</button>`)
                .join("");

            return `
                <article class="study-card">
                    <div class="study-cover" style="--card-accent: ${accent};">
                        ${coverImg}
                        <div class="study-cover-top">
                            <span class="badge badge-glass">${escapeHtml(study.serviceCategory)}</span>
                            ${featuredBadge}
                        </div>
                        <div class="study-cover-bottom">
                            ${impactBanner}
                        </div>
                    </div>
                    <div class="study-body">
                        <div class="study-meta-line">
                            <span>${escapeHtml(study.clientName)}</span>
                            <span aria-hidden="true">&middot;</span>
                            <span>${escapeHtml(study.industry)}</span>
                            <span aria-hidden="true">&middot;</span>
                            <span>${escapeHtml(study.projectYear)}</span>
                        </div>
                        <h2 class="study-title">
                            <a href="/work/${encodeURIComponent(study.slug)}">${escapeHtml(study.title)}</a>
                        </h2>
                        <p class="study-summary">${escapeHtml(study.summary)}</p>
                        <div class="study-tags">${tagsHtml}</div>
                        <div class="study-footer">
                            <span class="field-label">${escapeHtml(study.duration || "Studio Case Study")}</span>
                            <a class="read-link" href="/work/${encodeURIComponent(study.slug)}">
                                Read case study <span aria-hidden="true">&rarr;</span>
                            </a>
                        </div>
                    </div>
                </article>
            `;
        }).join("");

        grid.querySelectorAll("[data-inline-tag]").forEach((btn) => {
            btn.addEventListener("click", () => {
                const clickedTag = btn.getAttribute("data-inline-tag") || "";
                tagHidden.value = tagHidden.value.toLowerCase() === clickedTag.toLowerCase() ? "" : clickedTag;
                syncChipStates();
                fetchFilteredResults();
            });
        });
    };

    const fetchFilteredResults = async () => {
        const params = buildQueryParams();
        const urlParamsString = params.toString();
        const nextUrl = urlParamsString ? `/work?${urlParamsString}` : "/work";
        window.history.replaceState({}, "", nextUrl);

        if (activeController) {
            activeController.abort();
        }
        activeController = new AbortController();
        statusText.textContent = "Filtering case studies...";

        try {
            const response = await fetch(`/api/case-studies?${urlParamsString}`, {
                headers: { Accept: "application/json" },
                signal: activeController.signal
            });
            if (!response.ok) {
                throw new Error("Filter request failed");
            }
            const data = await response.json();
            renderStudies(data);
        } catch (err) {
            if (err.name !== "AbortError") {
                form.submit();
            }
        }
    };

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        fetchFilteredResults();
    });

    searchInput.addEventListener("input", () => {
        window.clearTimeout(debounceTimer);
        debounceTimer = window.setTimeout(fetchFilteredResults, 220);
    });

    [industrySelect, yearSelect, sortSelect, featuredCheckbox].forEach((el) => {
        el.addEventListener("change", fetchFilteredResults);
    });

    categoryChips.forEach((chip, index) => {
        chip.addEventListener("click", () => {
            categoryHidden.value = chip.getAttribute("data-category-chip") || "";
            syncChipStates();
            fetchFilteredResults();
        });

        chip.addEventListener("keydown", (event) => {
            if (event.key === "ArrowRight") {
                event.preventDefault();
                categoryChips[(index + 1) % categoryChips.length].focus();
            } else if (event.key === "ArrowLeft") {
                event.preventDefault();
                categoryChips[(index - 1 + categoryChips.length) % categoryChips.length].focus();
            }
        });
    });

    tagChips.forEach((chip) => {
        chip.addEventListener("click", () => {
            const clicked = chip.getAttribute("data-tag-chip") || "";
            tagHidden.value = tagHidden.value.toLowerCase() === clicked.toLowerCase() ? "" : clicked;
            syncChipStates();
            fetchFilteredResults();
        });
    });

    grid.querySelectorAll("[data-inline-tag]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const clickedTag = btn.getAttribute("data-inline-tag") || "";
            tagHidden.value = tagHidden.value.toLowerCase() === clickedTag.toLowerCase() ? "" : clickedTag;
            syncChipStates();
            fetchFilteredResults();
        });
    });

    resetButtons.forEach((btn) => {
        btn.addEventListener("click", () => {
            searchInput.value = "";
            categoryHidden.value = "";
            industrySelect.value = "";
            yearSelect.value = "";
            tagHidden.value = "";
            sortSelect.value = "featured";
            featuredCheckbox.checked = false;
            syncChipStates();
            fetchFilteredResults();
        });
    });

    syncChipStates();
});
