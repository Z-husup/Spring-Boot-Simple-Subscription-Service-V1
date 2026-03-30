const statusEl = document.getElementById('adminStatus');

function setStatus(message, kind = 'secondary') {
  statusEl.className = `alert alert-${kind} mb-0`;
  statusEl.textContent = message;
}

async function requestJson(url, body, method = 'POST') {
  const response = await fetch(url, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  const text = await response.text();
  if (!response.ok) {
    throw new Error(text || `HTTP ${response.status}`);
  }
  return text ? JSON.parse(text) : null;
}

document.getElementById('createCreatorForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const form = event.target;
  try {
    const creator = await requestJson('/api/v1/admin/creators', {
      handle: form.handle.value,
      displayName: form.displayName.value,
      bio: form.bio.value,
      avatarUrl: form.avatarUrl.value,
      monthlyPrice: Number(form.monthlyPrice.value)
    });
    setStatus(`Creator @${creator.handle} created with ID ${creator.id}`, 'success');
    form.reset();
  } catch (error) {
    setStatus(error.message, 'danger');
  }
});

document.getElementById('createPostForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const form = event.target;
  try {
    const post = await requestJson('/api/v1/admin/posts', {
      creatorId: Number(form.creatorId.value),
      title: form.title.value,
      summary: form.summary.value,
      body: form.body.value
    });
    setStatus(`Published post #${post.id} for creator ${post.creatorId}`, 'success');
    form.reset();
  } catch (error) {
    setStatus(error.message, 'danger');
  }
});
