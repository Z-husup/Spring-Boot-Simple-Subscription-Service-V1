const subscriptionsStatus = document.getElementById('subscriptionsStatus');
const subscriptionsList = document.getElementById('subscriptionsList');
const subscriptionsUserBadge = document.getElementById('subscriptionsUserBadge');
const subscriptionsCount = document.getElementById('subscriptionsCount');
const subscriptionsTotal = document.getElementById('subscriptionsTotal');
const refreshSubscriptionsBtn = document.getElementById('refreshSubscriptionsBtn');

function setStatus(message, kind = 'secondary') {
  const colors = {
    secondary: ['#ffffff', '#dce3ea'],
    success: ['#ecfdf3', '#bbf7d0'],
    danger: ['#fee2e2', '#fecaca']
  }[kind] || ['#ffffff', '#dce3ea'];

  subscriptionsStatus.textContent = message;
  subscriptionsStatus.style.background = colors[0];
  subscriptionsStatus.style.border = `1px solid ${colors[1]}`;
}

async function requestJson(url, options = {}) {
  const res = await fetch(url, { credentials: 'same-origin', ...options });
  const text = await res.text();
  if (!res.ok) throw new Error(text || `HTTP ${res.status}`);
  return text ? JSON.parse(text) : null;
}

async function loadUser() {
  try {
    const user = await requestJson('/api/v1/me/profile');
    subscriptionsUserBadge.textContent = `${user.name} (${user.email})`;
  } catch (err) {
    subscriptionsUserBadge.textContent = 'Unknown member';
  }
}

async function loadSubscriptions() {
  try {
    const subs = await requestJson('/api/v1/me/subscriptions');
    renderSubscriptions(subs);
    setStatus(`Loaded ${subs.length} subscriptions.`, 'success');
  } catch (err) {
    setStatus(err.message, 'danger');
  }
}

async function confirmSession(sessionId) {
  try {
    await requestJson('/api/v1/me/subscriptions/confirm', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ sessionId })
    });
    setStatus('Subscription activated.', 'success');
    await loadSubscriptions();
  } catch (err) {
    setStatus(err.message, 'danger');
  } finally {
    removeSessionParam();
  }
}

function removeSessionParam() {
  const params = new URLSearchParams(window.location.search);
  if (!params.has('session_id')) {
    return;
  }
  params.delete('session_id');
  const newSearch = params.toString();
  window.history.replaceState(null, '', `${window.location.pathname}${newSearch ? `?${newSearch}` : ''}`);
}

async function handleSessionParam() {
  const params = new URLSearchParams(window.location.search);
  const sessionId = params.get('session_id');
  if (!sessionId) {
    return;
  }
  await confirmSession(sessionId);
}

function renderSubscriptions(subscriptions) {
  subscriptionsList.innerHTML = '';

  if (!subscriptions.length) {
    subscriptionsList.innerHTML = `<div class="text-center py-4 empty-subscriptions">You are not subscribed to any creators yet.</div>`;
    subscriptionsCount.textContent = '0';
    subscriptionsTotal.textContent = '$0.00';
    return;
  }

  let total = 0;

  subscriptions.forEach(sub => {
    total += Number(sub.monthlyPrice);

    const item = document.createElement('article');
    item.className = 'subscription-card';
    item.innerHTML = `
      <div class="subscription-info">
        <div class="subscription-info-top d-flex justify-content-between align-items-center">
          <h3 class="h6 mb-0">${sub.creatorName}</h3>
          <span class="subscription-price">$${Number(sub.monthlyPrice).toFixed(2)}</span>
        </div>
        <p class="subscription-dates">
          Active since ${new Date(sub.startedAt).toLocaleDateString()} · Expires ${new Date(sub.expiresAt).toLocaleDateString()}
        </p>
      </div>
    `;
    subscriptionsList.appendChild(item);
  });

  subscriptionsCount.textContent = String(subscriptions.length);
  subscriptionsTotal.textContent = `$${total.toFixed(2)}`;
}

refreshSubscriptionsBtn.addEventListener('click', loadSubscriptions);

(async () => {
  await loadUser();
  await handleSessionParam();
  await loadSubscriptions();
})();
