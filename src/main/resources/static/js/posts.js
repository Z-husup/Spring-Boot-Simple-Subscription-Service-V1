const postsList = document.getElementById('postsList');
const postsStatus = document.getElementById('postsStatus');
const feedSummary = document.getElementById('feedSummary');
const refreshPostsBtn = document.getElementById('refreshPostsBtn');

function setStatus(text, kind = 'secondary') {
  const colors = {
    secondary: ['rgba(255, 255, 255, 0.1)', '#cbd5f5'],
    success: ['rgba(34, 197, 94, 0.15)', '#4ade80'],
    danger: ['rgba(248, 113, 113, 0.2)', '#f87171']
  }[kind] || ['rgba(255, 255, 255, 0.15)', '#cbd5f5'];

  postsStatus.textContent = text;
  postsStatus.style.background = colors[0];
  postsStatus.style.borderColor = colors[1];
}

async function requestJson(url, options = {}) {
  const response = await fetch(url, { credentials: 'same-origin', ...options });
  const text = await response.text();
  if (!response.ok) throw new Error(text || `HTTP ${response.status}`);
  return text ? JSON.parse(text) : null;
}

async function loadPosts() {
  try {
    const posts = await requestJson('/api/v1/me/posts');
    renderPosts(posts);
    updateSummary(posts);
    setStatus(`Loaded ${posts.length} posts.`, 'success');
  } catch (err) {
    setStatus(err.message, 'danger');
  }
}

function renderPosts(posts) {
  postsList.innerHTML = '';

  if (!posts.length) {
    postsList.innerHTML = `<div class="text-center py-5 text-secondary">No posts yet. Subscribe to a creator to unlock new content.</div>`;
    return;
  }

  posts.forEach(post => {
    const card = document.createElement('article');
    card.className = 'post-card';
    card.innerHTML = `
      <div class="d-flex justify-content-between align-items-start gap-3 flex-wrap">
        <div>
          <p class="text-secondary post-meta mb-1">${post.creatorName}</p>
          <h3 class="mb-1">${post.title}</h3>
          <p class="post-meta mb-0">Published on ${new Date(post.publishedAt).toLocaleDateString()}</p>
        </div>
      </div>
      <p class="post-body">${post.summary || post.body || 'No content preview available.'}</p>
      <div class="post-body small text-secondary">${post.body || ''}</div>
    `;
    postsList.appendChild(card);
  });
}

function updateSummary(posts) {
  feedSummary.innerHTML = '';
  const creators = {};
  posts.forEach(post => {
    creators[post.creatorName] = (creators[post.creatorName] || 0) + 1;
  });

  if (!posts.length) {
    feedSummary.innerHTML = '<li>You are not subscribed to any feeds.</li>';
    return;
  }

  Object.entries(creators).forEach(([creator, count]) => {
    const li = document.createElement('li');
    li.textContent = `${creator}: ${count} post${count === 1 ? '' : 's'}`;
    feedSummary.appendChild(li);
  });
}

refreshPostsBtn.addEventListener('click', loadPosts);

(async () => {
  await loadPosts();
})();
