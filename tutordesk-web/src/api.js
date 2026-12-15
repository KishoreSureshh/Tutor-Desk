const API_BASE = (import.meta.env.VITE_API_URL || '').replace(/\/+$/, '');

function parseJsonSafely(text) {
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

async function handleResponse(response, fallbackError) {
  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  const data = parseJsonSafely(text);

  if (!response.ok) {
    if (!data) {
      throw new Error(
        `API returned non-JSON error (${response.status}). Check that VITE_API_URL points to your Spring Boot backend.`
      );
    }
    const fieldMsg = data.fieldErrors ? Object.values(data.fieldErrors).join(', ') : '';
    const msg = fieldMsg || data.message || data.error || `${fallbackError} (${response.status})`;
    throw new Error(msg);
  }

  if (text && !data) {
    throw new Error('Unexpected response from server. Verify VITE_API_URL is configured correctly.');
  }

  return data;
}

export async function apiRequest(path, options = {}) {
  const token = localStorage.getItem('token');
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  return handleResponse(response, 'Request failed');
}

export async function apiUpload(path, formData) {
  const token = localStorage.getItem('token');
  const headers = {};
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    method: 'POST',
    headers,
    body: formData,
  });

  return handleResponse(response, 'Upload failed');
}
