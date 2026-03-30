const creatorPostsList = document.getElementById('creatorPosts');
const creatorStatus = document.getElementById('creatorStatus');
const creatorUserBadge = document.getElementById('creatorUserBadge');
const createPostForm = document.getElementById('createPostForm');

function setCreatorStatus(message, kind = 'secondary') {
  creatorStatus.textContent = message;
  creatorStatus.className = `small status-pill text-${kind === 'danger' ? 'danger' : kind === 'success' ? 'success' : 'muted'}`;
}

async function requestJson(url, options = {}) {
  const response = await fetch(url, options);
  const text = await response.text();
  if (!response.ok) throw new Error(text || `HTTP ${response.status}`);
  return text ? JSON.parse(text) : null;
}

async function loadProfile() {
  try {
    const profile = await requestJson('/api/v1/me/profile');
    creatorUserBadge.textContent = `${profile.name} (${profile.email})`;
  } catch (err) {
    creatorUserBadge.textContent = 'Creator';
  }
}

async function loadPosts() {
  try {
    const posts = await requestJson('/api/v1/creator/posts');
    renderPosts(posts);
    setCreatorStatus(`Loaded ${posts.length} posts`, 'success');
  } catch (err) {
    setCreatorStatus(err.message, 'danger');
  }
}

function renderPosts(posts) {
  creatorPostsList.innerHTML = '';
  if (!posts.length) {
    creatorPostsList.innerHTML = '<div class="text-center text-secondary py-3">No posts yet.</div>';
    return;
  }
  posts.forEach(post => {
    const item = document.createElement('div');
    item.className = 'list-group-item';
    item.innerHTML = `
      <div class="d-flex justify-content-between">
        <strong>${post.title}</strong>
        <span class="text-secondary small">${new Date(post.publishedAt).toLocaleDateString()}</span>
      </div>
      <p class="mb-0 text-secondary">${post.summary || post.body || 'No description.'}</p>
    `;
    creatorPostsList.appendChild(item);
  });
}

createPostForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  const form = event.target;
  try {
    await requestJson('/api/v1/creator/posts', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title: form.title.value,
        summary: form.summary.value,
        body: form.body.value
      })
    });
    setCreatorStatus('Post published', 'success');
    form.reset();
    await loadPosts();
  } catch (err) {
    setCreatorStatus(err.message, 'danger');
  }
});

(async () => {
  await loadProfile();
  await loadPosts();
})();
