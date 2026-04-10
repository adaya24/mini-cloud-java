// ── Auth Utilities ─────────────────────────────────────────
const Auth = {
  TOKEN_KEY: 'mc_token',
  USER_KEY:  'mc_user',

  getToken() {
    // Check URL param (from Swing login redirect)
    const params = new URLSearchParams(window.location.search);
    const urlToken = params.get('token');
    if (urlToken) {
      this.setToken(urlToken);
      window.history.replaceState({}, '', window.location.pathname);
    }
    return localStorage.getItem(this.TOKEN_KEY);
  },

  setToken(token) {
    localStorage.setItem(this.TOKEN_KEY, token);
  },

  setUser(user) {
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
  },

  getUser() {
    try { return JSON.parse(localStorage.getItem(this.USER_KEY) || '{}'); }
    catch { return {}; }
  },

  isLoggedIn() {
    return !!this.getToken();
  },

  logout() {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
    window.location.href = '/login.html';
  },

  requireAuth() {
    if (!this.isLoggedIn()) {
      window.location.href = '/login.html';
      return false;
    }
    return true;
  },

  headers() {
    return {
      'Content-Type': 'application/json',
      'Authorization': 'Bearer ' + this.getToken()
    };
  }
};

// Apply auth guard and populate user info
document.addEventListener('DOMContentLoaded', () => {
  if (!window.location.pathname.includes('login.html')) {
    if (!Auth.requireAuth()) return;

    // Populate sidebar user info
    const user = Auth.getUser();
    const avatar = document.getElementById('userAvatar');
    const nameEl  = document.getElementById('userName');
    const roleEl  = document.getElementById('userRole');
    if (avatar && user.username) avatar.textContent = user.username[0].toUpperCase();
    if (nameEl)  nameEl.textContent  = user.username || 'admin';
    if (roleEl)  roleEl.textContent  = user.role     || 'USER';

    // Account badge
    const acct = document.getElementById('accountBadge');
    if (acct) acct.textContent = 'Account: ' + (user.accountId ? user.accountId.substring(0,12) : '—');

    // Clock
    const clock = document.getElementById('timeBadge');
    if (clock) {
      const tick = () => clock.textContent = new Date().toUTCString().replace(' GMT','') + ' UTC';
      tick(); setInterval(tick, 1000);
    }

    // Highlight active nav
    const path = window.location.pathname.split('/').pop().replace('.html','');
    document.querySelectorAll('.nav-item').forEach(a => {
      a.classList.toggle('active', a.dataset.page === path || (path === 'index' && a.dataset.page === 'dashboard'));
    });

    // Load current user if not cached
    if (!user.username) {
      fetch('/api/auth/me', { headers: Auth.headers() })
        .then(r => r.json())
        .then(u => { Auth.setUser(u); location.reload(); })
        .catch(() => {});
    }
  }
});

function logout() {
  Auth.logout();
}

function navigate(path) {
  window.location.href = path;
}
