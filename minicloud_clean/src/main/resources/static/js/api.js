// ── MiniCloud API Client ───────────────────────────────────
const API = {
  base: '/api',

  async get(path) {
    const r = await fetch(this.base + path, { headers: Auth.headers() });
    if (r.status === 401) { Auth.logout(); return; }
    if (!r.ok) throw new Error(await r.text());
    return r.json();
  },

  async post(path, body) {
    const r = await fetch(this.base + path, {
      method: 'POST', headers: Auth.headers(),
      body: JSON.stringify(body)
    });
    if (r.status === 401) { Auth.logout(); return; }
    const json = await r.json();
    if (!r.ok) throw new Error(json.error || 'Request failed');
    return json;
  },

  async put(path, body) {
    const r = await fetch(this.base + path, {
      method: 'PUT', headers: Auth.headers(),
      body: JSON.stringify(body)
    });
    if (!r.ok) { const j = await r.json(); throw new Error(j.error || 'Update failed'); }
    return r.json();
  },

  async del(path) {
    const r = await fetch(this.base + path, { method: 'DELETE', headers: Auth.headers() });
    if (!r.ok) { const j = await r.json(); throw new Error(j.error || 'Delete failed'); }
    return r.json();
  },

  async upload(path, formData) {
    const headers = { 'Authorization': 'Bearer ' + Auth.getToken() };
    const r = await fetch(this.base + path, { method: 'POST', headers, body: formData });
    if (!r.ok) { const j = await r.json(); throw new Error(j.error || 'Upload failed'); }
    return r.json();
  }
};

// ── Toast Notifications ────────────────────────────────────
const Toast = {
  container: null,

  init() {
    if (!this.container) {
      this.container = document.createElement('div');
      this.container.className = 'toast-container';
      document.body.appendChild(this.container);
    }
  },

  show(msg, type = 'info', duration = 3500) {
    this.init();
    const t = document.createElement('div');
    t.className = `toast ${type}`;
    const icons = { success: '✓', error: '✕', info: 'ℹ' };
    t.innerHTML = `<span style="font-size:15px;color:var(--${type === 'success' ? 'green' : type === 'error' ? 'red' : 'blue'})">${icons[type] || '•'}</span><span>${msg}</span>`;
    this.container.appendChild(t);
    setTimeout(() => { t.style.opacity = '0'; t.style.transition = 'opacity 0.3s'; setTimeout(() => t.remove(), 300); }, duration);
  },

  success(m) { this.show(m, 'success'); },
  error(m)   { this.show(m, 'error'); },
  info(m)    { this.show(m, 'info'); }
};

// ── Modal Helper ───────────────────────────────────────────
const Modal = {
  open(title, bodyHTML, footerHTML = '') {
    const existing = document.getElementById('mc-modal');
    if (existing) existing.remove();

    const overlay = document.createElement('div');
    overlay.className = 'modal-overlay';
    overlay.id = 'mc-modal';
    overlay.innerHTML = `
      <div class="modal">
        <div class="modal-header">
          <h3 class="modal-title">${title}</h3>
          <button class="modal-close" onclick="Modal.close()">×</button>
        </div>
        <div class="modal-body">${bodyHTML}</div>
        ${footerHTML ? `<div class="modal-footer">${footerHTML}</div>` : ''}
      </div>`;
    overlay.addEventListener('click', e => { if (e.target === overlay) Modal.close(); });
    document.body.appendChild(overlay);
  },

  close() {
    const m = document.getElementById('mc-modal');
    if (m) m.remove();
  }
};

// ── Utility Helpers ────────────────────────────────────────
const Utils = {
  statusBadge(state) {
    const cls = {
      running: 'badge-running', available: 'badge-available', active: 'badge-active',
      stopped: 'badge-stopped', inactive: 'badge-inactive',
      pending: 'badge-pending', creating: 'badge-creating', starting: 'badge-starting',
      stopping: 'badge-stopping', deleting: 'badge-deleting',
      terminated: 'badge-terminated'
    };
    return `<span class="status-badge ${cls[state] || 'badge-inactive'}">${state}</span>`;
  },

  formatBytes(b) {
    if (!b) return '0 B';
    if (b < 1024) return b + ' B';
    if (b < 1048576) return (b/1024).toFixed(1) + ' KB';
    if (b < 1073741824) return (b/1048576).toFixed(1) + ' MB';
    return (b/1073741824).toFixed(2) + ' GB';
  },

  timeAgo(dt) {
    if (!dt) return '—';
    const d = new Date(dt), now = new Date();
    const diff = Math.floor((now - d) / 1000);
    if (diff < 60) return diff + 's ago';
    if (diff < 3600) return Math.floor(diff/60) + 'm ago';
    if (diff < 86400) return Math.floor(diff/3600) + 'h ago';
    return Math.floor(diff/86400) + 'd ago';
  },

  formatDate(dt) {
    if (!dt) return '—';
    return new Date(dt).toLocaleString();
  },

  copyToClipboard(text) {
    navigator.clipboard.writeText(text).then(() => Toast.success('Copied to clipboard'));
  },

  confirm(msg) { return window.confirm(msg); }
};
