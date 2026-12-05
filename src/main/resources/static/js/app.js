const NN = {
  esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  },
  size(b) { return b < 1048576 ? Math.max(1, Math.round(b / 1024)) + ' KB' : (b / 1048576).toFixed(1) + ' MB'; },
  date(d) { return new Date(d).toLocaleDateString(undefined, {day: 'numeric', month: 'short', year: 'numeric'}); },

  async csrf() {
    const r = await fetch('/api/auth/csrf', {credentials: 'same-origin'});
    const j = await r.json();
    return {[j.headerName]: j.token};
  },

  async api(url, opts) {
    const o = Object.assign({credentials: 'same-origin'}, opts || {});
    o.headers = Object.assign({}, (opts && opts.headers) || {});
    const method = (o.method || 'GET').toUpperCase();
    if (method !== 'GET') Object.assign(o.headers, await NN.csrf());
    if (o.json !== undefined) {
      o.headers['Content-Type'] = 'application/json';
      o.body = JSON.stringify(o.json);
      delete o.json;
    }
    const res = await fetch(url, o);
    let data = null;
    try { data = await res.json(); } catch (e) { /* empty body */ }
    if (res.status === 401 && url.indexOf('/api/auth/login') !== 0) {
      location.href = '/login.html';
      throw new Error('Please log in');
    }
    if (!res.ok) {
      const err = new Error((data && data.message) || 'Something went wrong');
      err.status = res.status;
      err.fields = (data && data.errors) || {};
      throw err;
    }
    return data;
  },

  toast(text, type) {
    let box = document.querySelector('.toasts');
    if (!box) { box = document.createElement('div'); box.className = 'toasts'; document.body.appendChild(box); }
    const t = document.createElement('div');
    t.className = 'toast ' + (type || '');
    t.textContent = text;
    box.appendChild(t);
    setTimeout(() => t.remove(), 4000);
  },

  busy(btn, on, label) {
    if (on) { btn.dataset.label = btn.textContent; btn.disabled = true; btn.innerHTML = '<span class="spinner"></span> ' + NN.esc(label || 'Please wait'); }
    else { btn.disabled = false; btn.textContent = btn.dataset.label || btn.textContent; }
  },

  alertBox(el, text, type) {
    el.textContent = text || '';
    el.className = 'alert ' + (type || 'error') + (text ? ' show' : '');
  },

  fieldErrors(form, fields) {
    form.querySelectorAll('.field-error').forEach(e => e.textContent = '');
    Object.keys(fields || {}).forEach(name => {
      const slot = form.querySelector('[data-error-for="' + name + '"]');
      if (slot) slot.textContent = fields[name];
    });
  }
};
