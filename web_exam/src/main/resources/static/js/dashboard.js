/**
 * Angaar Labs Studio Dashboard — Live Database Actions, Filtering & Accessibility
 */
(function () {
  const toastRegion = document.getElementById('dashboard-toast');

  function announce(message, tone = 'success') {
    if (!toastRegion) return;
    toastRegion.innerHTML =
      `<div class="alert alert-${tone === 'info' ? 'info' : (tone === 'error' ? 'info' : 'success')}" role="status">` +
      `<span>${escapeHtml(message)}</span>` +
      `<button type="button" class="btn btn-ghost btn-sm" onclick="this.parentElement.remove()">Dismiss</button>` +
      `</div>`;
  }

  // 1. Mobile Navigation Drawer
  const menuToggle = document.getElementById('mobile-menu-toggle');
  const mobileDrawer = document.getElementById('mobile-drawer');
  if (menuToggle && mobileDrawer) {
    menuToggle.addEventListener('click', () => {
      const open = menuToggle.getAttribute('aria-expanded') === 'true';
      menuToggle.setAttribute('aria-expanded', String(!open));
      mobileDrawer.classList.toggle('is-open', !open);
    });
  }

  // 2. Case Studies Filtering & Search
  const studyPills = document.querySelectorAll('[data-study-category]');
  const studySearch = document.getElementById('study-search');
  const studyRows = () => document.querySelectorAll('[data-study-row]');
  const studyCountLive = document.getElementById('study-count-live');
  let activeStudyCategory = 'ALL';

  function filterStudies() {
    const q = (studySearch ? studySearch.value : '').trim().toLowerCase();
    let visible = 0;

    studyRows().forEach((row) => {
      const cat = (row.getAttribute('data-category') || '').toLowerCase();
      const text = row.textContent.toLowerCase();
      const matchesCat = activeStudyCategory === 'ALL' || cat === activeStudyCategory.toLowerCase();
      const matchesSearch = !q || text.includes(q);
      const show = matchesCat && matchesSearch;
      row.hidden = !show;
      if (show) visible += 1;
    });

    if (studyCountLive) {
      studyCountLive.textContent = `Showing ${visible} case ${visible === 1 ? 'study' : 'studies'}`;
    }
  }

  studyPills.forEach((pill) => {
    pill.addEventListener('click', () => {
      activeStudyCategory = pill.getAttribute('data-study-category') || 'ALL';
      studyPills.forEach((p) => p.setAttribute('aria-pressed', String(p === pill)));
      filterStudies();
    });
  });

  if (studySearch) {
    studySearch.addEventListener('input', filterStudies);
  }

  // 3. KPI Live Sync Helpers
  function syncKpis() {
    const rows = Array.from(studyRows());
    const totalStudies = rows.length;
    const publishedStudies = rows.filter((r) => r.getAttribute('data-status') === 'PUBLISHED').length;

    const kpiPublished = document.getElementById('kpi-published-studies');
    const kpiTotalStudies = document.getElementById('kpi-total-studies');
    if (kpiPublished) kpiPublished.textContent = String(publishedStudies);
    if (kpiTotalStudies) kpiTotalStudies.textContent = String(totalStudies);

    const inqRows = Array.from(document.querySelectorAll('[data-inquiry-row]'));
    const newCount = inqRows.filter((r) => {
      const st = r.getAttribute('data-inquiry-status');
      return st === 'NEW' || st === 'PENDING';
    }).length;
    const kpiNewInq = document.getElementById('kpi-new-inquiries');
    if (kpiNewInq) kpiNewInq.textContent = String(newCount);
  }

  // 4. Case Study Quick Actions (Live Publish Toggle & Create Modal)
  const studyModal = document.getElementById('case-study-modal');
  const studyForm = document.getElementById('mock-study-form');
  const studyModalTitle = document.getElementById('study-modal-title');
  const apiPreviewBox = document.getElementById('study-api-preview');
  let lastTriggerBtn = null;

  function openModal(modalEl, triggerBtn) {
    lastTriggerBtn = triggerBtn || null;
    modalEl.classList.add('is-open');
    modalEl.setAttribute('aria-hidden', 'false');
    const focusTarget = modalEl.querySelector('input, select, button');
    if (focusTarget) focusTarget.focus();
  }

  function closeAllModals() {
    document.querySelectorAll('.modal-backdrop.is-open').forEach((m) => {
      m.classList.remove('is-open');
      m.setAttribute('aria-hidden', 'true');
    });
    if (lastTriggerBtn) {
      lastTriggerBtn.focus();
      lastTriggerBtn = null;
    }
  }

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') {
      if (mobileDrawer && mobileDrawer.classList.contains('is-open')) {
        mobileDrawer.classList.remove('is-open');
        if (menuToggle) {
          menuToggle.setAttribute('aria-expanded', 'false');
          menuToggle.focus();
        }
      }
      closeAllModals();
    }
  });

  document.querySelectorAll('[data-close-modal]').forEach((btn) => {
    btn.addEventListener('click', closeAllModals);
  });

  const newStudyBtn = document.getElementById('new-study-btn');
  if (newStudyBtn && studyModal && studyForm) {
    newStudyBtn.addEventListener('click', () => {
      studyForm.reset();
      if (studyModalTitle) studyModalTitle.textContent = 'Create Case Study';
      if (apiPreviewBox) apiPreviewBox.hidden = true;
      openModal(studyModal, newStudyBtn);
    });
  }

  document.getElementById('case-studies-tbody')?.addEventListener('click', async (event) => {
    const toggleBtn = event.target.closest('[data-toggle-study-status]');
    const row = event.target.closest('[data-study-row]');
    if (!row || !toggleBtn) return;

    const id = row.getAttribute('data-id');
    const current = row.getAttribute('data-status');
    const nextPublished = current !== 'PUBLISHED';

    try {
      const response = await fetch(`/api/admin/case-studies/${encodeURIComponent(id)}/publish?published=${nextPublished}`, {
        method: 'PATCH',
        headers: { Accept: 'application/json' }
      });
      if (!response.ok) throw new Error('Publish update failed');

      const next = nextPublished ? 'PUBLISHED' : 'DRAFT';
      row.setAttribute('data-status', next);
      const badge = row.querySelector('[data-status-badge]');
      if (badge) {
        badge.textContent = next;
        badge.className = `badge ${next === 'PUBLISHED' ? 'badge-sage' : 'badge-muted'}`;
      }
      toggleBtn.textContent = nextPublished ? 'Unpublish' : 'Publish';
      syncKpis();
      announce(`Case study "${row.getAttribute('data-title')}" is now ${next}.`);
    } catch (err) {
      announce('Could not update case study publish status.', 'error');
    }
  });

  if (studyForm) {
    studyForm.addEventListener('submit', async (event) => {
      event.preventDefault();
      const title = studyForm.elements['title'].value.trim();
      const rawSlug = studyForm.elements['slug'].value.trim();
      const clientName = studyForm.elements['clientName'].value.trim();
      const category = studyForm.elements['category'].value;
      const status = studyForm.elements['status'].value;
      const outcomeSummary = studyForm.elements['outcomeSummary'].value.trim();
      const techStackRaw = studyForm.elements['techStack'].value.trim();
      const tags = techStackRaw.split(',').map((t) => t.trim()).filter(Boolean);

      const payload = {
        title,
        slug: rawSlug || null,
        clientName,
        industry: 'Technology',
        serviceCategory: category,
        summary: outcomeSummary,
        challenge: `${clientName} needed a scalable, accessible ${category.toLowerCase()} solution.`,
        solution: `Engineered with ${techStackRaw || 'Spring Boot & Design Tokens'} by Angaar Labs Studio.`,
        results: outcomeSummary,
        impactMetric: outcomeSummary.slice(0, 60),
        projectYear: new Date().getFullYear(),
        duration: '8 weeks',
        tags,
        featured: false,
        published: status === 'PUBLISHED'
      };

      try {
        const response = await fetch('/api/admin/case-studies', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
          body: JSON.stringify(payload)
        });
        const saved = await response.json();
        if (!response.ok) {
          throw new Error(saved.message || 'Validation failed');
        }

        const tbody = document.getElementById('case-studies-tbody');
        if (tbody) {
          const tr = document.createElement('tr');
          const nextStatus = saved.published ? 'PUBLISHED' : 'DRAFT';
          tr.setAttribute('data-study-row', 'true');
          tr.setAttribute('data-id', String(saved.id));
          tr.setAttribute('data-title', saved.title);
          tr.setAttribute('data-slug', saved.slug);
          tr.setAttribute('data-client', saved.clientName);
          tr.setAttribute('data-category', saved.serviceCategory);
          tr.setAttribute('data-status', nextStatus);
          tr.setAttribute('data-outcome', saved.summary);
          tr.setAttribute('data-stack', (saved.tags || []).join(', '));
          tr.innerHTML = `
            <td>
              <strong data-cell-title>${escapeHtml(saved.title)}</strong>
              <div class="mono-slug" data-cell-slug>/work/${escapeHtml(saved.slug)}</div>
            </td>
            <td>
              <div data-cell-client>${escapeHtml(saved.clientName)}</div>
              <div style="margin-top: 0.25rem;">
                <span class="badge badge-muted" data-cell-category>${escapeHtml(saved.serviceCategory)}</span>
              </div>
            </td>
            <td style="max-width: 20rem;">
              <div data-cell-outcome>${escapeHtml(saved.summary)}</div>
              <div class="chip-list"><span class="chip">${escapeHtml((saved.tags || []).join(', '))}</span></div>
            </td>
            <td>
              <span class="badge ${saved.published ? 'badge-sage' : 'badge-muted'}" data-status-badge>${nextStatus}</span>
            </td>
            <td>
              <div class="action-row">
                <a href="/admin/case-studies/${saved.id}/edit" class="btn btn-secondary btn-sm">Edit</a>
                <button type="button" class="btn btn-ghost btn-sm" data-toggle-study-status>${saved.published ? 'Unpublish' : 'Publish'}</button>
              </div>
            </td>`;
          tbody.prepend(tr);
        }

        if (apiPreviewBox) {
          apiPreviewBox.hidden = false;
          apiPreviewBox.textContent = `// Created via POST /api/admin/case-studies\n` + JSON.stringify(saved, null, 2);
        }

        syncKpis();
        filterStudies();
        closeAllModals();
        announce(`Saved "${saved.title}" (/work/${saved.slug}) to the studio database.`);
      } catch (err) {
        announce(err.message || 'Unable to save case study.', 'error');
      }
    });
  }

  // 5. Inquiries Filtering, Live Status Persistence & Brief Modal
  const inquiryPills = document.querySelectorAll('[data-inquiry-filter]');
  const inquirySearch = document.getElementById('inquiry-search');
  const inquiryCountLive = document.getElementById('inquiry-count-live');
  let activeInquiryStatus = 'ALL';

  function filterInquiries() {
    const q = (inquirySearch ? inquirySearch.value : '').trim().toLowerCase();
    let visible = 0;

    document.querySelectorAll('[data-inquiry-row]').forEach((row) => {
      const status = row.getAttribute('data-inquiry-status') || '';
      const text = row.textContent.toLowerCase();
      const matchesStatus = activeInquiryStatus === 'ALL' || status === activeInquiryStatus;
      const matchesSearch = !q || text.includes(q);
      const show = matchesStatus && matchesSearch;
      row.hidden = !show;
      if (show) visible += 1;
    });

    if (inquiryCountLive) {
      inquiryCountLive.textContent = `Showing ${visible} ${visible === 1 ? 'inquiry' : 'inquiries'}`;
    }
  }

  inquiryPills.forEach((pill) => {
    pill.addEventListener('click', () => {
      activeInquiryStatus = pill.getAttribute('data-inquiry-filter') || 'ALL';
      inquiryPills.forEach((p) => p.setAttribute('aria-pressed', String(p === pill)));
      filterInquiries();
    });
  });

  if (inquirySearch) {
    inquirySearch.addEventListener('input', filterInquiries);
  }

  const inquiryModal = document.getElementById('inquiry-modal');
  document.getElementById('inquiries-tbody')?.addEventListener('change', async (event) => {
    const select = event.target.closest('[data-inquiry-status-select]');
    const row = event.target.closest('[data-inquiry-row]');
    if (!select || !row) return;

    const id = row.getAttribute('data-id');
    const nextStatus = select.value;

    try {
      const response = await fetch(`/api/admin/inquiries/${encodeURIComponent(id)}/status?status=${encodeURIComponent(nextStatus)}`, {
        method: 'PATCH',
        headers: { Accept: 'application/json' }
      });
      if (!response.ok) throw new Error('Failed to update status');

      row.setAttribute('data-inquiry-status', nextStatus);
      const badge = row.querySelector('[data-inquiry-badge]');
      if (badge) {
        badge.textContent = nextStatus;
        badge.className = `badge ${badgeClassForStatus(nextStatus)}`;
      }
      syncKpis();
      filterInquiries();
      announce(`Inquiry from ${row.getAttribute('data-sender')} updated to ${nextStatus}.`, 'info');
    } catch (err) {
      announce('Could not update inquiry status.', 'error');
    }
  });

  document.getElementById('inquiries-tbody')?.addEventListener('click', (event) => {
    const viewBtn = event.target.closest('[data-view-inquiry]');
    const row = event.target.closest('[data-inquiry-row]');
    if (!viewBtn || !row || !inquiryModal) return;

    document.getElementById('inq-modal-sender').textContent = row.getAttribute('data-sender') || '';
    document.getElementById('inq-modal-meta').textContent =
      `${row.getAttribute('data-company') || ''} · ${row.getAttribute('data-email') || ''}`;
    document.getElementById('inq-modal-service').textContent = row.getAttribute('data-service') || '';
    document.getElementById('inq-modal-budget').textContent = row.getAttribute('data-budget') || '';
    document.getElementById('inq-modal-timeline').textContent = row.getAttribute('data-timeline') || '';
    document.getElementById('inq-modal-scope').textContent = row.getAttribute('data-scope') || '';
    openModal(inquiryModal, viewBtn);
  });

  function badgeClassForStatus(status) {
    switch (status) {
      case 'NEW': return 'badge-ember';
      case 'IN_REVIEW': return 'badge-cobalt';
      case 'REPLIED': return 'badge-sage';
      default: return 'badge-muted';
    }
  }

  function escapeHtml(str) {
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }
})();
