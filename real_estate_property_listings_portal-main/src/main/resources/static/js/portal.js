'use strict';
// Shared interactions. All mutations still submit to the existing Spring controllers.
const menuButton = document.querySelector('.nav-toggle');
const navigation = document.getElementById('portal-nav');
if (menuButton && navigation) {
  const mobile = window.matchMedia('(max-width: 760px)');
  const syncMenu = () => {
    menuButton.hidden = !mobile.matches;
    menuButton.setAttribute('aria-expanded', String(!mobile.matches));
    navigation.hidden = mobile.matches;
  };
  menuButton.addEventListener('click', () => {
    navigation.hidden = !navigation.hidden;
    menuButton.setAttribute('aria-expanded', String(!navigation.hidden));
  });
  mobile.addEventListener('change', syncMenu);
  syncMenu();
}
const grid = document.querySelector('.property-grid');
if (grid) {
  document.querySelector('[data-filters]').hidden = false;
  const cards = [...grid.querySelectorAll('.property-card')];
  const search = document.getElementById('property-search');
  const listing = document.getElementById('listing-filter');
  const status = document.getElementById('status-filter');
  const sort = document.getElementById('property-sort');
  cards.forEach((card, index) => card.dataset.order = index);
  function filterProperties() {
    let visible = 0;
    cards.forEach(card => {
      const matches = card.dataset.search.toLowerCase().includes(search.value.trim().toLowerCase()) &&
        (!listing.value || card.dataset.listing === listing.value) &&
        (!status.value || card.dataset.status === status.value);
      card.hidden = !matches;
      if (matches) visible++;
    });
    const ordered = [...cards].sort((a, b) => sort.value === 'newest'
      ? Number(a.dataset.order) - Number(b.dataset.order)
      : (Number(a.dataset.price) - Number(b.dataset.price)) * (sort.value === 'low' ? 1 : -1));
    ordered.forEach(card => grid.appendChild(card));
    document.getElementById('property-count').textContent = `${visible} of ${cards.length} properties`;
    document.getElementById('no-matches').hidden = visible > 0 || cards.length === 0;
  }
  search.addEventListener('input', filterProperties);
  [listing, status, sort].forEach(el => el.addEventListener('change', filterProperties));
  document.getElementById('clear-filters').addEventListener('click', () => {
    search.value = listing.value = status.value = ''; sort.value = 'newest';
    filterProperties(); search.focus();
  });
  filterProperties();
}
const inquiryFilters = document.querySelector('[data-inquiry-filters]');
if (inquiryFilters) {
  inquiryFilters.hidden = false;
  const search = document.getElementById('inquiry-search');
  const status = document.getElementById('inquiry-status');
  const cards = [...document.querySelectorAll('.request-card')];
  function filterInquiries() {
    let count = 0;
    cards.forEach(card => {
      card.hidden = !(card.textContent.toLowerCase().includes(search.value.trim().toLowerCase()) &&
        (!status.value || card.dataset.inquiryStatus === status.value));
      if (!card.hidden) count++;
    });
    document.getElementById('inquiry-count').textContent = `${count} of ${cards.length} inquiries shown`;
    document.getElementById('inquiry-no-matches').hidden = count > 0 || cards.length === 0;
  }
  search.addEventListener('input', filterInquiries);
  status.addEventListener('change', filterInquiries);
  filterInquiries();
}
document.querySelectorAll('form').forEach(form => {
  form.addEventListener('submit', event => {
    if (event.defaultPrevented) return;
    const submitter = event.submitter;
    if (submitter?.dataset.confirm && !window.confirm(submitter.dataset.confirm)) {
      event.preventDefault(); return;
    }
    if (form.dataset.submitting === 'true') { event.preventDefault(); return; }
    form.dataset.submitting = 'true';
    form.setAttribute('aria-busy', 'true');
    // Keep named decision buttons enabled so APPROVE / REJECT reaches the server.
    if (submitter) submitter.classList.add('submitting');
  });
});
window.addEventListener('pageshow', () => {
  document.querySelectorAll('form').forEach(form => {
    delete form.dataset.submitting; form.removeAttribute('aria-busy');
  });
  document.querySelectorAll('.submitting').forEach(el => el.classList.remove('submitting'));
});
