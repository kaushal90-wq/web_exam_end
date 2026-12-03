/**
 * Angaar Labs Studio Dashboard — Interactive Mock State, Filtering & Accessibility
 */
(function () {
  const toastRegion = document.getElementById('dashboard-toast');

  function announce(message, tone = 'success') {
    if (!toastRegion) return;
    toastRegion.innerHTML =
      `<div class="alert alert-${tone === 'info' ? 'info' : 'success'}" role="status">` +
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

  // 3. KPI Live Sync Helpers (Mock UI State)
  function syncKpis() {
    const rows = Array.from(studyRows());
    const totalStudies = rows.length;
    const publishedStudies = rows.filter((r) => r.getAttribute('data-status') === 'PUBLISHED').length;

    const kpiPublished = document.getElementById('kpi-published-studies');
    const kpiTotalStudies = document.getElementById('kpi-total-studies');
    if (kpiPublished) kpiPublished.textContent = String(publishedStudies);
    if (kpiTotalStudies) kpiTotalStudies.textContent = String(totalStudies);

    const inqRows = Array.from(document.querySelectorAll('[data-inquiry-row]'));
    const newCount = inqRows.filter((r) => r.getAttribute('data-inquiry-status') === 'NEW').length;
    const kpiNewInq = document.getElementById('kpi-new-inquiries');
    if (kpiNewInq) kpiNewInq.textContent = String(newCount);
  }

  // 4. Case Study Quick Actions (Publish/Draft toggle & Edit Modal)
  const studyModal = document.getElementById('case-study-modal');
  const studyForm = document.getElementById('mock-study-form');
  const studyModalTitle = document.getElementById('study-modal-title');
  const apiPreviewBox = document.getElementById('study-api-preview');
  let lastTriggerBtn = null;
  let editingRow = null;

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
      editingRow = null;
      studyForm.reset();
      if (studyModalTitle) studyModalTitle.textContent = 'Create Case Study (Mock /api/admin/case-studies)';
      if (apiPreviewBox) apiPreviewBox.hidden = true;
      openModal(studyModal, newStudyBtn);
    });
  }

  document.getElementById('case-studies-tbody')?.addEventListener('click', (event) => {
    const toggleBtn = event.target.closest('[data-toggle-study-status]');
    const editBtn = event.target.closest('[data-edit-study]');
    const row = event.target.closest('[data-study-row]');
    if (!row) return;

    if (toggleBtn) {
      const current = row.getAttribute('data-status');
      const next = current === 'PUBLISHED' ? 'DRAFT' : 'PUBLISHED';
      row.setAttribute('data-status', next);
      const badge = row.querySelector('[data-status-badge]');
      if (badge) {
        badge.textContent = next;
        badge.className = `badge ${next === 'PUBLISHED' ? 'badge-sage' : 'badge-muted'}`;
      }
      toggleBtn.textContent = next === 'PUBLISHED' ? 'Unpublish' : 'Publish';
      syncKpis();
      announce(`Case study "${row.getAttribute('data-title')}" set to ${next} in mock UI.`);
      return;
    }

    if (editBtn && studyModal && studyForm) {
      editingRow = row;
      if (studyModalTitle) studyModalTitle.textContent = 'Edit Case Study (Mock PUT /api/admin/case-studies)';
      studyForm.elements['title'].value = row.getAttribute('data-title') || '';
      studyForm.elements['slug'].value = row.getAttribute('data-slug') || '';
      studyForm.elements['clientName'].value = row.getAttribute('data-client') || '';
      studyForm.elements['category'].value = row.getAttribute('data-category') || 'Web Apps';
      studyForm.elements['status'].value = row.getAttribute('data-status') || 'PUBLISHED';
      studyForm.elements['outcomeSummary'].value = row.getAttribute('data-outcome') || '';
      studyForm.elements['techStack'].value = row.getAttribute('data-stack') || '';
      if (apiPreviewBox) apiPreviewBox.hidden = true;
      openModal(studyModal, editBtn);
    }
  });

  if (studyForm) {
    studyForm.addEventListener('submit', (event) => {
      event.preventDefault();
      const title = studyForm.elements['title'].value.trim();
      const rawSlug = studyForm.elements['slug'].value.trim();
      const slug = rawSlug || title.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
      const clientName = studyForm.elements['clientName'].value.trim();
      const category = studyForm.elements['category'].value;
      const status = studyForm.elements['status'].value;
      const outcomeSummary = studyForm.elements['outcomeSummary'].value.trim();
      const techStack = studyForm.elements['techStack'].value.trim();

      const payload = {
        title,
        slug,
        clientName,
        category,
        status,
        outcomeMetrics: outcomeSummary,
        techStack
      };

      if (editingRow) {
        editingRow.setAttribute('data-title', title);
        editingRow.setAttribute('data-slug', slug);
        editingRow.setAttribute('data-client', clientName);
        editingRow.setAttribute('data-category', category);
        editingRow.setAttribute('data-status', status);
        editingRow.setAttribute('data-outcome', outcomeSummary);
        editingRow.setAttribute('data-stack', techStack);
        editingRow.querySelector('[data-cell-title]').textContent = title;
        editingRow.querySelector('[data-cell-slug]').textContent = `/work/${slug}`;
        editingRow.querySelector('[data-cell-client]').textContent = clientName;
        editingRow.querySelector('[data-cell-category]').textContent = category;
        editingRow.querySelector('[data-cell-outcome]').textContent = outcomeSummary;
        const badge = editingRow.querySelector('[data-status-badge]');
        if (badge) {
          badge.textContent = status;
          badge.className = `badge ${status === 'PUBLISHED' ? 'badge-sage' : 'badge-muted'}`;
        }
        announce(`Updated "${title}" in mock CMS state (ready for PUT /api/admin/case-studies).`);
      } else {
        const tbody = document.getElementById('case-studies-tbody');
        if (tbody) {
          const tr = document.createElement('tr');
          tr.setAttribute('data-study-row', 'true');
          tr.setAttribute('data-title', title);
          tr.setAttribute('data-slug', slug);
          tr.setAttribute('data-client', clientName);
          tr.setAttribute('data-category', category);
          tr.setAttribute('data-status', status);
          tr.setAttribute('data-outcome', outcomeSummary);
          tr.setAttribute('data-stack', techStack);
          tr.innerHTML = `
            <td>
              <strong data-cell-title>${escapeHtml(title)}</strong>
              <div class="mono-slug" data-cell-slug>/work/${escapeHtml(slug)}</div>
            </td>
            <td>
              <div data-cell-client>${escapeHtml(clientName)}</div>
              <span class="badge badge-muted" data-cell-category>${escapeHtml(category)}</span>
            </td>
            <td>
              <div data-cell-outcome>${escapeHtml(outcomeSummary)}</div>
              <div class="chip-list"><span class="chip">${escapeHtml(techStack)}</span></div>
            </td>
            <td>
              <span class="badge ${status === 'PUBLISHED' ? 'badge-sage' : 'badge-muted'}" data-status-badge>${escapeHtml(status)}</span>
            </td>
            <td>
              <div class="action-row">
                <button type="button" class="btn btn-secondary btn-sm" data-edit-study>Edit</button>
                <button type="button" class="btn btn-ghost btn-sm" data-toggle-study-status>${status === 'PUBLISHED' ? 'Unpublish' : 'Publish'}</button>
              </div>
            </td>`;
          tbody.prepend(tr);
        }
        announce(`Added "${title}" (/work/${slug}) to mock CMS table.`);
      }

      if (apiPreviewBox) {
        apiPreviewBox.hidden = false;
        apiPreviewBox.textContent =
          `// Ready for POST /api/admin/case-studies\n` + JSON.stringify(payload, null, 2);
      }

      syncKpis();
      filterStudies();
      closeAllModals();
    });
  }

  // 5. Inquiries Filtering, Status Updates & Brief Modal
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
  document.getElementById('inquiries-tbody')?.addEventListener('change', (event) => {
    const select = event.target.closest('[data-inquiry-status-select]');
    const row = event.target.closest('[data-inquiry-row]');
    if (!select || !row) return;

    const nextStatus = select.value;
    row.setAttribute('data-inquiry-status', nextStatus);
    const badge = row.querySelector('[data-inquiry-badge]');
    if (badge) {
      badge.textContent = nextStatus;
      badge.className = `badge ${badgeClassForStatus(nextStatus)}`;
    }
    syncKpis();
    filterInquiries();
    announce(`Inquiry from ${row.getAttribute('data-sender')} updated to ${nextStatus} in mock UI.`, 'info');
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
