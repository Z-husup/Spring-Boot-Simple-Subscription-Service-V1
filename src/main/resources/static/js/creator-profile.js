const creatorProfileForm = document.getElementById('creatorProfileForm');
const creatorProfileStatus = document.getElementById('creatorProfileStatus');
const handleInput = document.getElementById('creatorHandle');
const displayNameInput = document.getElementById('creatorDisplayName');
const monthlyPriceInput = document.getElementById('creatorMonthlyPrice');
const avatarUrlInput = document.getElementById('creatorAvatarUrl');
const bioInput = document.getElementById('creatorBio');

function setStatus(message, variant = 'secondary') {
    creatorProfileStatus.innerHTML = `<div class="alert alert-${variant} mb-0">${message}</div>`;
}

async function requestJson(url, options = {}) {
    const response = await fetch(url, { credentials: 'same-origin', ...options });
    const text = await response.text();
    if (!response.ok) {
        throw new Error(text || `HTTP ${response.status}`);
    }
    return text ? JSON.parse(text) : null;
}

async function loadProfile() {
    try {
        const profile = await requestJson('/api/v1/creator/profile');
        handleInput.value = profile.handle;
        displayNameInput.value = profile.displayName;
        monthlyPriceInput.value = profile.monthlyPrice;
        avatarUrlInput.value = profile.avatarUrl || '';
        bioInput.value = profile.bio || '';
        creatorProfileStatus.innerHTML = '<div class="text-secondary small">Loaded creator profile.</div>';
    } catch (err) {
        setStatus('Unable to load creator details.', 'danger');
    }
}

creatorProfileForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    try {
        await requestJson('/api/v1/creator/profile', {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                displayName: displayNameInput.value,
                bio: bioInput.value,
                avatarUrl: avatarUrlInput.value,
                monthlyPrice: Number(monthlyPriceInput.value)
            })
        });
        setStatus('Creator profile updated.', 'success');
    } catch (err) {
        setStatus(err.message, 'danger');
    }
});

(async () => {
    await loadProfile();
})();
