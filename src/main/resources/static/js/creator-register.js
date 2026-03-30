const creatorForm = document.getElementById('creatorRegisterForm');
const creatorStatus = document.getElementById('creatorStatus');

function setCreatorStatus(message, variant = 'secondary') {
  creatorStatus.innerHTML = `<div class="alert alert-${variant} mb-3">${message}</div>`;
}

async function requestJson(url, options = {}) {
  const response = await fetch(url, { credentials: 'same-origin', ...options });
  const text = await response.text();
  if (!response.ok) throw new Error(text || `HTTP ${response.status}`);
  return text ? JSON.parse(text) : null;
}

creatorForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  const form = event.target;
  if (form.password.value !== form.confirmPassword.value) {
    setCreatorStatus("Passwords do not match.", "danger");
    return;
  }

  try {
    await requestJson('/api/v1/creator/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        email: form.email.value,
        name: form.name.value,
        password: form.password.value,
        handle: form.handle.value,
        displayName: form.name.value,
        bio: form.bio.value,
        avatarUrl: form.avatarUrl.value,
        monthlyPrice: Number(form.monthlyPrice.value)
      })
    });
    setCreatorStatus('Creator account created and signed in. Redirecting…', 'success');
    form.reset();
    setTimeout(() => window.location.href = '/creator/dashboard', 500);
  } catch (error) {
    setCreatorStatus(error.message, 'danger');
  }
});
