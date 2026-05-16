/* ── GU Smart Cafeteria — Frontend JavaScript ─────────────────────────── */

const cart = {};   // { itemId: { name, price, qty } }

// ── Panel & Tab Navigation ───────────────────────────────────────────────

function showPanel(name) {
  document.getElementById('hero').classList.add('hidden');
  ['customer', 'kitchen', 'admin'].forEach(p => {
    document.getElementById('panel-' + p).classList.add('hidden');
  });
  document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
  document.getElementById('panel-' + name).classList.remove('hidden');
  document.querySelectorAll('.nav-btn')[['customer','kitchen','admin'].indexOf(name)]
    .classList.add('active');

  if (name === 'customer') loadMenuDisplay();
  if (name === 'kitchen')  loadKitchenOrders();
  if (name === 'admin')    { loadInventory(); }
}

function showTab(tabId, panel) {
  const parent = document.getElementById('panel-' + panel);
  parent.querySelectorAll('.tab-content').forEach(t => t.classList.remove('active'));
  parent.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
  document.getElementById(tabId).classList.add('active');
  event.currentTarget.classList.add('active');
}

// ── Menu Display ─────────────────────────────────────────────────────────

async function loadMenuDisplay() {
  const data = await apiFetch('/api/menu');
  if (!data) return;
  const container = document.getElementById('menu-container');
  container.innerHTML = '';
  const catIcons = {
    'Main Course': 'fa-bowl-food', 'Snack': 'fa-cookie-bite',
    'Beverage': 'fa-mug-hot', 'Dessert': 'fa-ice-cream'
  };
  for (const [cat, items] of Object.entries(data)) {
    const icon = catIcons[cat] || 'fa-utensils';
    let html = `<div class="menu-section" style="grid-column:1/-1">
      <h3><i class="fas ${icon}"></i> ${cat}</h3></div>`;
    items.forEach(item => {
      html += `<div class="menu-item">
        <div class="menu-item-cat">${item.category}</div>
        <div class="menu-item-name">${item.name}</div>
        <div class="menu-item-price">GHS ${item.price.toFixed(2)}</div>
      </div>`;
    });
    container.innerHTML += html;
  }

  // Also populate the order menu grid
  const orderGrid = document.getElementById('order-menu-grid');
  orderGrid.innerHTML = '';
  for (const [cat, items] of Object.entries(data)) {
    items.forEach(item => {
      orderGrid.innerHTML += `<div class="menu-item">
        <div class="menu-item-cat">${item.category}</div>
        <div class="menu-item-name">${item.name}</div>
        <div class="menu-item-price">GHS ${item.price.toFixed(2)}</div>
        <button class="btn btn-primary btn-sm" onclick="addToCart('${item.id}','${item.name}',${item.price})">
          <i class="fas fa-plus"></i> Add
        </button>
      </div>`;
    });
  }
}

// ── Cart ─────────────────────────────────────────────────────────────────

function addToCart(id, name, price) {
  if (cart[id]) { cart[id].qty++; }
  else          { cart[id] = { name, price, qty: 1 }; }
  renderCart();
  showToast(`Added ${name} to cart`, 'success');
}

function removeFromCart(id) {
  delete cart[id];
  renderCart();
}

function renderCart() {
  const container = document.getElementById('cart-items');
  const totalEl   = document.getElementById('cart-total');
  let total = 0;
  container.innerHTML = '';
  for (const [id, item] of Object.entries(cart)) {
    const sub = item.price * item.qty;
    total += sub;
    container.innerHTML += `<div class="cart-item">
      <span>${item.qty}x ${item.name}</span>
      <span>GHS ${sub.toFixed(2)}
        <button class="btn btn-danger btn-sm" style="margin-left:.5rem" onclick="removeFromCart('${id}')">
          <i class="fas fa-trash"></i>
        </button>
      </span>
    </div>`;
  }
  totalEl.textContent = 'GHS ' + total.toFixed(2);
}

// ── Place Order ───────────────────────────────────────────────────────────

async function placeOrder() {
  const customerId = document.getElementById('customerId').value.trim();
  const type       = document.getElementById('orderType').value;
  const resultEl   = document.getElementById('order-result');

  if (!customerId) { showResult(resultEl, 'Please enter your Student/Staff ID.', 'error'); return; }
  if (Object.keys(cart).length === 0) { showResult(resultEl, 'Your cart is empty.', 'error'); return; }

  const items = Object.entries(cart).map(([itemId, item]) => ({ itemId, quantity: item.qty }));
  const body  = { customerId, type, items };

  const order = await apiFetch('/api/orders', 'POST', body);
  if (!order) return;

  showResult(resultEl,
    `✔ Order placed! Your Order ID is: <strong>${order.orderId}</strong><br>
     Keep this ID to track your order and pay when it is READY.`, 'success');
  Object.keys(cart).forEach(k => delete cart[k]);
  renderCart();
  showToast('Order placed successfully!', 'success');
}

// ── Pay for Order ─────────────────────────────────────────────────────────

function togglePayFields() {
  const method = document.getElementById('payMethod').value;
  document.getElementById('cash-field').classList.toggle('hidden', method !== 'CASH');
  document.getElementById('phone-field').classList.toggle('hidden', method !== 'MOBILE_MONEY');
}

async function payOrder() {
  const orderId  = document.getElementById('payOrderId').value.trim();
  const method   = document.getElementById('payMethod').value;
  const amount   = parseFloat(document.getElementById('cashAmount').value) || 0;
  const phone    = document.getElementById('phoneNumber').value.trim();
  const resultEl = document.getElementById('pay-result');

  if (!orderId) { showResult(resultEl, 'Please enter your Order ID.', 'error'); return; }

  const body = { method, amount, phone };
  const order = await apiFetch(`/api/orders/${orderId}/pay`, 'POST', body);
  if (!order) return;

  showResult(resultEl,
    `✅ Payment successful! Order <strong>${order.orderId}</strong> is now COMPLETED.<br>
     Total paid: <strong>GHS ${order.total ? order.total.toFixed(2) : ''}</strong>`, 'success');
  showToast('Payment confirmed!', 'success');
}

// ── Track Order ───────────────────────────────────────────────────────────

async function trackOrder() {
  const orderId  = document.getElementById('trackOrderId').value.trim();
  const resultEl = document.getElementById('track-result');
  const cardEl   = document.getElementById('track-card');
  const timelineEl = document.getElementById('status-timeline');

  if (!orderId) { showToast('Please enter an Order ID.', 'error'); return; }

  const order = await apiFetch(`/api/orders/${orderId}`);
  if (!order) { resultEl.classList.add('hidden'); return; }

  resultEl.classList.remove('hidden');

  const itemsHtml = (order.items || []).map(i =>
    `<div class="order-item-line">
      <span>${i.quantity}x ${i.menuItem.name}</span>
      <span>GHS ${i.subtotal.toFixed(2)}</span>
    </div>`).join('');

  cardEl.innerHTML = `
    <div class="order-card-header">
      <span class="order-id"><i class="fas fa-receipt"></i> ${order.orderId}</span>
      <span class="badge badge-${order.status.toLowerCase()}">${order.status}</span>
    </div>
    <div class="order-meta">Customer: ${order.customerId} &nbsp;|&nbsp; Type: ${order.type}</div>
    <div class="order-items">${itemsHtml}</div>
    <div class="order-total">Total: GHS ${order.total.toFixed(2)}</div>
    <div style="margin-top:.5rem;font-size:.85rem;color:var(--text-muted)">
      Paid: ${order.paid ? '✅ Yes — ' + order.paymentMethod : '❌ Not yet'}
    </div>`;

  const steps = ['PENDING','CONFIRMED','PREPARING','READY','COMPLETED'];
  const icons  = ['fa-clock','fa-check','fa-fire','fa-bell','fa-star'];
  const idx    = steps.indexOf(order.status);
  timelineEl.innerHTML = steps.map((s, i) => `
    <div class="timeline-step ${i < idx ? 'done' : i === idx ? 'active' : ''}">
      <div class="timeline-dot"><i class="fas ${icons[i]}"></i></div>
      <div class="timeline-label">${s}</div>
    </div>`).join('');
}

// ── Kitchen Panel ─────────────────────────────────────────────────────────

async function loadKitchenOrders() {
  const orders  = await apiFetch('/api/orders/active');
  const container = document.getElementById('kitchen-orders');
  if (!orders || orders.length === 0) {
    container.innerHTML = '<div class="no-orders"><i class="fas fa-check-circle" style="font-size:2rem;color:var(--primary)"></i><br>No active orders right now.</div>';
    return;
  }
  container.innerHTML = orders.map(o => {
    const itemsHtml = (o.items || []).map(i =>
      `<div class="order-item-line"><span>${i.quantity}x ${i.menuItem.name}</span></div>`).join('');
    const actions = kitchenActions(o.status, o.orderId);
    return `<div class="kitchen-card ${o.status}">
      <div class="kitchen-card-header">
        <strong>${o.orderId}</strong>
        <span class="badge badge-${o.status.toLowerCase()}">${o.status}</span>
      </div>
      <div class="order-meta">${o.customerId} &nbsp;|&nbsp; ${o.type}</div>
      <div class="order-items" style="margin:.5rem 0">${itemsHtml}</div>
      <div class="order-total">GHS ${o.total.toFixed(2)}</div>
      <div class="kitchen-actions">${actions}</div>
    </div>`;
  }).join('');
}

function kitchenActions(status, id) {
  const btn = (label, icon, cls, action) =>
    `<button class="btn ${cls} btn-sm" onclick="kitchenAction('${id}','${action}')">
      <i class="fas ${icon}"></i> ${label}</button>`;
  switch (status) {
    case 'PENDING':   return btn('Confirm','fa-check','btn-info','confirm') + btn('Cancel','fa-times','btn-danger','cancel');
    case 'CONFIRMED': return btn('Start Preparing','fa-fire','btn-warning','prepare') + btn('Cancel','fa-times','btn-danger','cancel');
    case 'PREPARING': return btn('Mark Ready','fa-bell','btn-success','ready');
    default: return '';
  }
}

async function kitchenAction(orderId, action) {
  const order = await apiFetch(`/api/orders/${orderId}/${action}`, 'PUT');
  if (order) {
    showToast(`Order ${orderId} → ${order.status}`, 'success');
    loadKitchenOrders();
  }
}

// ── Admin — Inventory ─────────────────────────────────────────────────────

async function loadInventory() {
  const items = await apiFetch('/api/admin/inventory');
  const container = document.getElementById('inventory-container');
  if (!items) return;
  container.innerHTML = `
    <table class="inventory-table">
      <thead><tr>
        <th>ID</th><th>Item</th><th>Quantity</th><th>Unit</th><th>Reorder Level</th><th>Status</th>
      </tr></thead>
      <tbody>
        ${items.map(i => `<tr>
          <td>${i.itemId}</td>
          <td>${i.name}</td>
          <td>${i.quantity.toFixed(1)}</td>
          <td>${i.unit}</td>
          <td>${i.reorderLevel.toFixed(1)}</td>
          <td>${i.lowStock ? '<span class="low-stock">⚠ LOW STOCK</span>' : '<span style="color:var(--success)">✔ OK</span>'}</td>
        </tr>`).join('')}
      </tbody>
    </table>`;
}

// ── Admin — Sales ─────────────────────────────────────────────────────────

async function loadSales() {
  const data = await apiFetch('/api/admin/sales');
  if (!data) return;

  document.getElementById('sales-summary').innerHTML = `
    <div class="stat-card">
      <div class="stat-value">GHS ${data.totalRevenue.toFixed(2)}</div>
      <div class="stat-label">Total Revenue</div>
    </div>
    <div class="stat-card">
      <div class="stat-value">${data.transactions}</div>
      <div class="stat-label">Transactions</div>
    </div>
    ${Object.entries(data.revenueByMethod || {}).map(([m, v]) => `
    <div class="stat-card">
      <div class="stat-value">GHS ${v.toFixed(2)}</div>
      <div class="stat-label">${m}</div>
    </div>`).join('')}`;

  document.getElementById('sales-table-container').innerHTML = data.records.length === 0
    ? '<p style="color:var(--text-muted);padding:1rem">No sales recorded yet.</p>'
    : `<table class="sales-table">
        <thead><tr>
          <th>Order ID</th><th>Customer</th><th>Amount</th><th>Payment Method</th><th>Date</th>
        </tr></thead>
        <tbody>
          ${data.records.map(r => `<tr>
            <td>${r.orderId}</td>
            <td>${r.customerId}</td>
            <td>GHS ${r.amount.toFixed(2)}</td>
            <td>${r.paymentMethod}</td>
            <td>${r.completedAt ? r.completedAt.substring(0,16).replace('T',' ') : ''}</td>
          </tr>`).join('')}
        </tbody>
      </table>`;
}

// ── Utilities ─────────────────────────────────────────────────────────────

async function apiFetch(url, method = 'GET', body = null) {
  try {
    const opts = {
      method,
      headers: { 'Content-Type': 'application/json' }
    };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(url, opts);
    if (!res.ok) {
      const msg = await res.text();
      showToast(msg || 'Request failed', 'error');
      return null;
    }
    return await res.json();
  } catch (e) {
    showToast('Network error: ' + e.message, 'error');
    return null;
  }
}

function showResult(el, msg, type) {
  el.innerHTML = msg;
  el.className = 'result-box ' + type;
  el.classList.remove('hidden');
}

function showToast(msg, type = '') {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = 'toast ' + type;
  t.classList.remove('hidden');
  setTimeout(() => t.classList.add('hidden'), 3500);
}

// ── Init ──────────────────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  loadMenuDisplay();
});
