/* =============================================
   RECOMMENDA — Frontend App Logic (app.js)
   Communicates with Java Servlet Backend via REST
   ============================================= */

const API_BASE = '/ProductRecommendation/api';  // Adjust to your servlet context path

// ── CATEGORY EMOJI MAP ───────────────────────
const categoryEmoji = {
  Electronics: '📱', Fashion: '👗', Books: '📚',
  Sports: '🏋️', Home: '🏠', Beauty: '💄', Default: '🛍️'
};

// ── UTILITY FUNCTIONS ────────────────────────
function $(id) { return document.getElementById(id); }

function showToast(msg, type = '') {
  const toast = $('toast');
  toast.textContent = msg;
  toast.className = `toast ${type} show`;
  setTimeout(() => toast.className = 'toast', 3000);
}

function formatPrice(price) {
  return '₹' + Number(price).toLocaleString('en-IN', { minimumFractionDigits: 0, maximumFractionDigits: 0 });
}

function renderStars(rating) {
  const full = Math.floor(rating);
  const half = rating % 1 >= 0.5 ? '½' : '';
  return '★'.repeat(full) + half;
}

function getEmoji(category) {
  return categoryEmoji[category] || categoryEmoji['Default'];
}

// ── API CALLS ────────────────────────────────
async function apiGet(endpoint) {
  const response = await fetch(`${API_BASE}${endpoint}`);
  if (!response.ok) throw new Error(`API Error: ${response.status}`);
  return response.json();
}

async function apiPost(endpoint, data) {
  const response = await fetch(`${API_BASE}${endpoint}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  });
  if (!response.ok) throw new Error(`API Error: ${response.status}`);
  return response.json();
}

async function apiDelete(endpoint) {
  const response = await fetch(`${API_BASE}${endpoint}`, { method: 'DELETE' });
  if (!response.ok) throw new Error(`API Error: ${response.status}`);
  return response.json();
}

// ── PRODUCT CARD ─────────────────────────────
function createProductCard(p, delay = 0) {
  const card = document.createElement('div');
  card.className = 'product-card';
  card.style.animationDelay = `${delay * 60}ms`;
  card.innerHTML = `
    <div class="product-img">
      ${p.imageUrl ? `<img src="${escapeHtml(p.imageUrl)}" alt="${escapeHtml(p.name)}" onerror="this.parentElement.innerHTML='${getEmoji(p.category)}'"/>` : getEmoji(p.category)}
    </div>
    <div class="product-body">
      <p class="product-cat">${escapeHtml(p.category)}</p>
      <h3 class="product-name">${escapeHtml(p.name)}</h3>
      <p class="product-desc">${escapeHtml(p.description || 'No description available.')}</p>
      <div class="product-footer">
        <span class="product-price">${formatPrice(p.price)}</span>
        <span class="product-rating"><span class="star">★</span> ${Number(p.rating).toFixed(1)}</span>
      </div>
    </div>
  `;
  card.addEventListener('click', () => openModal(p));
  return card;
}

function escapeHtml(str) {
  if (!str) return '';
  return String(str).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

function renderLoading(container) {
  container.innerHTML = `<div class="loading-row"><div class="spinner"></div> Loading…</div>`;
}

function renderEmpty(container, msg = 'No products found.') {
  container.innerHTML = `<div class="empty-state"><div class="empty-icon">🔍</div><p>${msg}</p></div>`;
}

// ── MODAL ────────────────────────────────────
function openModal(p) {
  const content = $('modalContent');
  content.innerHTML = `
    <div class="modal-img">
      ${p.imageUrl ? `<img src="${escapeHtml(p.imageUrl)}" alt="${escapeHtml(p.name)}" onerror="this.parentElement.innerHTML='${getEmoji(p.category)}'"/>` : getEmoji(p.category)}
    </div>
    <div class="modal-body">
      <p class="modal-cat">${escapeHtml(p.category)}</p>
      <h2 class="modal-name">${escapeHtml(p.name)}</h2>
      <p class="modal-desc">${escapeHtml(p.description || 'No description available for this product.')}</p>
      <div class="modal-meta">
        <span class="modal-price">${formatPrice(p.price)}</span>
        <span class="modal-rating"><span class="star">★</span> ${Number(p.rating).toFixed(1)} / 5.0</span>
      </div>
    </div>
  `;
  $('modalOverlay').classList.add('open');
}

$('modalClose').addEventListener('click', () => $('modalOverlay').classList.remove('open'));
$('modalOverlay').addEventListener('click', (e) => {
  if (e.target === $('modalOverlay')) $('modalOverlay').classList.remove('open');
});

// ── PAGE NAVIGATION ───────────────────────────
function showPage(pageId) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
  $(`page-${pageId}`).classList.add('active');
  document.querySelector(`[data-page="${pageId}"]`)?.classList.add('active');

  if (pageId === 'products') loadAllProducts();
  if (pageId === 'admin') { loadAdminTable(); loadStats(); }
  if (pageId === 'home') loadFeaturedProducts();
}

document.querySelectorAll('[data-page]').forEach(el => {
  el.addEventListener('click', (e) => {
    e.preventDefault();
    showPage(el.dataset.page);
  });
});

// ── HOME — FEATURED PRODUCTS ──────────────────
async function loadFeaturedProducts() {
  const grid = $('featuredGrid');
  renderLoading(grid);
  try {
    const products = await apiGet('/products?limit=8&sort=rating');
    grid.innerHTML = '';
    if (!products.length) { renderEmpty(grid, 'No featured products yet.'); return; }
    products.forEach((p, i) => grid.appendChild(createProductCard(p, i)));
  } catch (err) {
    renderEmpty(grid, 'Could not load products. Is the server running?');
    console.error(err);
  }
}

// ── HOME — RECOMMENDATIONS ───────────────────
$('getRecommendations').addEventListener('click', async () => {
  const category = $('categoryPref').value;
  const budget = $('budgetPref').value;

  const section = $('recoSection');
  const grid = $('recoGrid');
  section.style.display = 'block';
  section.scrollIntoView({ behavior: 'smooth', block: 'start' });
  renderLoading(grid);

  let params = '?';
  if (category) params += `category=${encodeURIComponent(category)}&`;
  if (budget) params += `budget=${encodeURIComponent(budget)}&`;
  params += 'limit=6';

  try {
    const products = await apiGet(`/recommendations${params}`);
    grid.innerHTML = '';
    $('recoSubtitle').textContent =
      `${products.length} product${products.length !== 1 ? 's' : ''} matching your preferences`;

    if (!products.length) {
      renderEmpty(grid, 'No recommendations found. Try different preferences!');
      return;
    }
    products.forEach((p, i) => grid.appendChild(createProductCard(p, i)));
  } catch (err) {
    renderEmpty(grid, 'Recommendation engine unavailable. Please check the server.');
    console.error(err);
  }
});

// ── HOME — CATEGORY PILLS ─────────────────────
document.querySelectorAll('.cat-pill').forEach(pill => {
  pill.addEventListener('click', () => {
    $('filterCategory').value = pill.dataset.cat;
    showPage('products');
    setTimeout(() => $('applyFilters').click(), 100);
  });
});

// ── GLOBAL SEARCH ─────────────────────────────
let searchTimeout;
$('globalSearch').addEventListener('input', (e) => {
  clearTimeout(searchTimeout);
  const q = e.target.value.trim();
  if (q.length < 2) return;
  searchTimeout = setTimeout(async () => {
    showPage('products');
    const grid = $('allProductsGrid');
    renderLoading(grid);
    try {
      const products = await apiGet(`/products?search=${encodeURIComponent(q)}`);
      grid.innerHTML = '';
      $('resultCount').textContent = `${products.length} result(s) for "${q}"`;
      if (!products.length) { renderEmpty(grid); return; }
      products.forEach((p, i) => grid.appendChild(createProductCard(p, i)));
    } catch (err) {
      renderEmpty(grid);
    }
  }, 400);
});

// ── PRODUCTS PAGE — LOAD ALL ──────────────────
async function loadAllProducts(params = '') {
  const grid = $('allProductsGrid');
  renderLoading(grid);
  try {
    const products = await apiGet(`/products${params}`);
    grid.innerHTML = '';
    $('resultCount').textContent = `${products.length} product(s) found`;
    if (!products.length) { renderEmpty(grid); return; }
    products.forEach((p, i) => grid.appendChild(createProductCard(p, i)));
  } catch (err) {
    renderEmpty(grid, 'Could not load products.');
    console.error(err);
  }
}

// ── FILTERS & SORT ────────────────────────────
$('applyFilters').addEventListener('click', () => {
  const params = buildFilterParams();
  loadAllProducts(params);
});

$('resetFilters').addEventListener('click', () => {
  $('filterCategory').value = '';
  $('minPrice').value = '';
  $('maxPrice').value = '';
  $('minRating').value = 0;
  $('ratingVal').textContent = '0+';
  $('sortBy').value = 'name';
  loadAllProducts();
});

$('sortBy').addEventListener('change', () => $('applyFilters').click());

$('minRating').addEventListener('input', (e) => {
  $('ratingVal').textContent = `${e.target.value}+`;
});

function buildFilterParams() {
  const params = new URLSearchParams();
  const cat = $('filterCategory').value;
  const minP = $('minPrice').value;
  const maxP = $('maxPrice').value;
  const minR = $('minRating').value;
  const sort = $('sortBy').value;
  if (cat) params.set('category', cat);
  if (minP) params.set('minPrice', minP);
  if (maxP) params.set('maxPrice', maxP);
  if (minR && minR > 0) params.set('minRating', minR);
  if (sort) params.set('sort', sort);
  const str = params.toString();
  return str ? `?${str}` : '';
}

// ── ADMIN — TAB SWITCHING ─────────────────────
document.querySelectorAll('.admin-nav-item').forEach(item => {
  item.addEventListener('click', () => {
    document.querySelectorAll('.admin-nav-item').forEach(i => i.classList.remove('active'));
    document.querySelectorAll('.admin-tab').forEach(t => t.classList.remove('active'));
    item.classList.add('active');
    $(`tab-${item.dataset.tab}`).classList.add('active');
    if (item.dataset.tab === 'manage') loadAdminTable();
    if (item.dataset.tab === 'stats') loadStats();
  });
});

// ── ADMIN — ADD PRODUCT ───────────────────────
$('addProductBtn').addEventListener('click', async () => {
  const name = $('pName').value.trim();
  const category = $('pCategory').value;
  const price = parseFloat($('pPrice').value);
  const rating = parseFloat($('pRating').value) || 0;
  const description = $('pDesc').value.trim();
  const imageUrl = $('pImage').value.trim();
  const msgEl = $('addMsg');

  if (!name || !category || isNaN(price) || price <= 0) {
    msgEl.className = 'form-msg error';
    msgEl.textContent = '❌ Please fill in Name, Category, and a valid Price.';
    return;
  }
  if (rating < 0 || rating > 5) {
    msgEl.className = 'form-msg error';
    msgEl.textContent = '❌ Rating must be between 0 and 5.';
    return;
  }

  try {
    const result = await apiPost('/products', { name, category, price, rating, description, imageUrl });
    msgEl.className = 'form-msg success';
    msgEl.textContent = `✅ "${name}" added successfully! (ID: ${result.id})`;
    // Reset form
    ['pName','pPrice','pRating','pDesc','pImage'].forEach(id => $(id).value = '');
    $('pCategory').value = '';
    showToast('Product added!', 'success');
  } catch (err) {
    msgEl.className = 'form-msg error';
    msgEl.textContent = '❌ Failed to add product. Check server logs.';
    console.error(err);
  }
});

// ── ADMIN — TABLE ─────────────────────────────
async function loadAdminTable() {
  const tbody = $('adminTableBody');
  tbody.innerHTML = `<tr><td colspan="6" style="text-align:center;padding:24px;color:var(--text-muted)"><div class="spinner" style="margin:0 auto"></div></td></tr>`;
  try {
    const products = await apiGet('/products');
    tbody.innerHTML = '';
    if (!products.length) {
      tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;padding:24px;color:var(--text-muted)">No products found.</td></tr>';
      return;
    }
    products.forEach(p => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>${p.id}</td>
        <td>${escapeHtml(p.name)}</td>
        <td>${escapeHtml(p.category)}</td>
        <td>${formatPrice(p.price)}</td>
        <td><span class="star">★</span> ${Number(p.rating).toFixed(1)}</td>
        <td>
          <button class="btn-edit" onclick="openEditModal(${p.id})">Edit</button>
          <button class="btn-delete" onclick="deleteProduct(${p.id}, '${escapeHtml(p.name)}')">Delete</button>
        </td>
      `;
      tbody.appendChild(tr);
    });
  } catch (err) {
    tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;padding:24px;color:var(--danger)">Error loading products.</td></tr>';
  }
}

// ── ADMIN — DELETE ────────────────────────────
async function deleteProduct(id, name) {
  if (!confirm(`Delete "${name}"? This cannot be undone.`)) return;
  try {
    await apiDelete(`/products/${id}`);
    showToast(`"${name}" deleted.`, 'success');
    loadAdminTable();
    loadStats();
  } catch (err) {
    showToast('Failed to delete product.', 'error');
  }
}
window.deleteProduct = deleteProduct;

// ── ADMIN — EDIT ──────────────────────────────
async function openEditModal(id) {
  try {
    const p = await apiGet(`/products/${id}`);
    const content = $('modalContent');
    content.innerHTML = `
      <div class="modal-body" style="padding-top:48px">
        <h2 class="modal-name" style="margin-bottom:24px">Edit Product</h2>
        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Name</label>
          <input id="edit-name" class="form-input" value="${escapeHtml(p.name)}"/>
        </div>
        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Category</label>
          <select id="edit-cat" class="form-input">
            ${['Electronics','Fashion','Books','Sports','Home','Beauty'].map(c =>
              `<option ${p.category === c ? 'selected' : ''}>${c}</option>`).join('')}
          </select>
        </div>
        <div style="display:flex;gap:14px;margin-bottom:14px">
          <div class="form-group" style="flex:1">
            <label class="form-label">Price (₹)</label>
            <input id="edit-price" type="number" class="form-input" value="${p.price}" step="0.01"/>
          </div>
          <div class="form-group" style="flex:1">
            <label class="form-label">Rating</label>
            <input id="edit-rating" type="number" class="form-input" value="${p.rating}" step="0.1" min="0" max="5"/>
          </div>
        </div>
        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Description</label>
          <textarea id="edit-desc" class="form-input form-textarea">${escapeHtml(p.description || '')}</textarea>
        </div>
        <div class="form-group" style="margin-bottom:24px">
          <label class="form-label">Image URL</label>
          <input id="edit-img" class="form-input" value="${escapeHtml(p.imageUrl || '')}"/>
        </div>
        <button class="btn-primary" id="saveEditBtn" style="width:100%">
          <span>Save Changes</span>
          <svg viewBox="0 0 24 24"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
        </button>
        <div id="editMsg" class="form-msg" style="margin-top:12px"></div>
      </div>
    `;
    $('modalOverlay').classList.add('open');
    $('saveEditBtn').addEventListener('click', () => saveEdit(id));
  } catch (err) {
    showToast('Could not load product for editing.', 'error');
  }
}
window.openEditModal = openEditModal;

async function saveEdit(id) {
  const data = {
    name: $('edit-name').value.trim(),
    category: $('edit-cat').value,
    price: parseFloat($('edit-price').value),
    rating: parseFloat($('edit-rating').value),
    description: $('edit-desc').value.trim(),
    imageUrl: $('edit-img').value.trim()
  };
  if (!data.name || !data.category || isNaN(data.price)) {
    $('editMsg').className = 'form-msg error';
    $('editMsg').textContent = '❌ Name, category and price are required.';
    return;
  }
  try {
    const response = await fetch(`${API_BASE}/products/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    if (!response.ok) throw new Error();
    $('modalOverlay').classList.remove('open');
    showToast('Product updated!', 'success');
    loadAdminTable();
  } catch (err) {
    $('editMsg').className = 'form-msg error';
    $('editMsg').textContent = '❌ Update failed.';
  }
}

// ── ADMIN — STATS ─────────────────────────────
async function loadStats() {
  const grid = $('statsGrid');
  grid.innerHTML = `<div class="loading-row"><div class="spinner"></div></div>`;
  try {
    const stats = await apiGet('/stats');
    grid.innerHTML = `
      <div class="stat-card">
        <p class="stat-label">Total Products</p>
        <p class="stat-value">${stats.totalProducts}</p>
        <p class="stat-sub">across all categories</p>
      </div>
      <div class="stat-card">
        <p class="stat-label">Avg. Price</p>
        <p class="stat-value">${formatPrice(stats.avgPrice)}</p>
        <p class="stat-sub">mean across catalog</p>
      </div>
      <div class="stat-card">
        <p class="stat-label">Avg. Rating</p>
        <p class="stat-value">${Number(stats.avgRating).toFixed(1)}</p>
        <p class="stat-sub">⭐ out of 5.0</p>
      </div>
      <div class="stat-card">
        <p class="stat-label">Categories</p>
        <p class="stat-value">${stats.totalCategories}</p>
        <p class="stat-sub">unique categories</p>
      </div>
      ${stats.topCategory ? `
      <div class="stat-card">
        <p class="stat-label">Top Category</p>
        <p class="stat-value" style="font-size:24px">${getEmoji(stats.topCategory)} ${stats.topCategory}</p>
        <p class="stat-sub">most products</p>
      </div>` : ''}
      ${stats.highestRated ? `
      <div class="stat-card">
        <p class="stat-label">Highest Rated</p>
        <p class="stat-value" style="font-size:20px">${escapeHtml(stats.highestRated.name)}</p>
        <p class="stat-sub">⭐ ${Number(stats.highestRated.rating).toFixed(1)} rating</p>
      </div>` : ''}
    `;
  } catch (err) {
    grid.innerHTML = '<p style="color:var(--danger);padding:20px">Could not load statistics.</p>';
  }
}

// ── INIT ──────────────────────────────────────
loadFeaturedProducts();
