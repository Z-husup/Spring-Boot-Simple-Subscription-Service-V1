const creatorGrid = document.getElementById('creatorGrid');
const creatorStatus = document.getElementById('creatorStatus');
const meBadge = document.getElementById('meBadge');
const searchInput = document.getElementById('searchInput');
const refreshButton = document.getElementById('refreshCreators');

function setStatus(message, kind = 'light') {
  creatorStatus.className = `alert alert-${kind} border`;
  creatorStatus.textContent = message;
}

async function requestJson(url, options = {}) {
  const res = await fetch(url, { credentials: 'same-origin', ...options });
  const text = await res.text();
  if (!res.ok) throw new Error(text || `HTTP ${res.status}`);
  return text ? JSON.parse(text) : null;
}

async function loadMe() {
  const me = await requestJson('/api/v1/me/profile');
  meBadge.textContent = `${me.name} (${me.email})`;
}

async function loadCreators() {
  const query = searchInput.value.trim();
  const endpoint = query ? `/api/v1/me/creators?query=${encodeURIComponent(query)}` : '/api/v1/me/creators';
  try {
    const creators = await requestJson(endpoint);
    renderCreators(creators);
    setStatus(`Found ${creators.length} creators.` , 'success');
  } catch (err) {
    setStatus(err.message, 'danger');
  }
}

function renderCreators(creators) {
  creatorGrid.innerHTML = '';

  if (!creators.length) {
    setStatus('No creators match your search.', 'warning');
    return;
  }

  creators.forEach(creator => {
    const col = document.createElement('div');
    col.className = 'col-12 col-md-6 col-xl-4';
    col.innerHTML = `
      <article class="creator-card">
        <img src="${avatarOrFallback(creator.avatarUrl)}" alt="${creator.displayName}">
        <div class="creator-handles">
          <div class="creator-handle">@${creator.handle}</div>
          <h3 class="h5 mt-1 mb-1">${creator.displayName}</h3>
        </div>
        <p class="creator-bio">${creator.bio || 'No bio yet.'}</p>
        <div class="creator-price mb-2">$${Number(creator.monthlyPrice).toFixed(2)} / month</div>
        <div class="creator-actions">
          <button class="btn btn-warning btn-sm subscribe-btn w-100">${creator.subscribed ? 'Subscribed' : 'Subscribe'}</button>
        </div>
      </article>
    `;

    const subscribeBtn = col.querySelector('.subscribe-btn');
    subscribeBtn.disabled = creator.subscribed;
    subscribeBtn.addEventListener('click', async () => {
      if (creator.subscribed) {
        setStatus(`Already subscribed to ${creator.displayName}`, 'warning');
        return;
      }

      const successUrl = `${window.location.origin}/client/subscriptions?session_id={CHECKOUT_SESSION_ID}`;
      const cancelUrl = `${window.location.origin}/client/creators`;

      subscribeBtn.disabled = true;
      subscribeBtn.textContent = 'Redirecting...';

      try {
        const session = await requestJson('/api/v1/me/subscriptions/checkout-session', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            creatorId: creator.id,
            successUrl,
            cancelUrl
          })
        });
        window.location.href = session.checkoutUrl;
      } catch (err) {
        subscribeBtn.disabled = false;
        subscribeBtn.textContent = 'Subscribe';
        setStatus(err.message, 'danger');
      }
    });

    creatorGrid.appendChild(col);
  });
}

function avatarOrFallback(url) {
  if (url && url.trim().length) {
    return url;
  }
  return 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=1200&auto=format&fit=crop&q=80';
}

searchInput.addEventListener('input', () => {
  loadCreators();
});
refreshButton.addEventListener('click', loadCreators);

(async () => {
  try {
    await loadMe();
  } catch (e) {
    meBadge.textContent = 'Unknown creator';
  }
  await loadCreators();
})();
