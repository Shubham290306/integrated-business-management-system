const API_BASE = '/api'

async function request(path, options = {}) {
  let response
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers: options.headers || {},
    })
  } catch {
    throw new Error(
      'Cannot reach the backend. Start Spring Boot on port 8080 and configure DB_USERNAME and DB_PASSWORD.',
    )
  }

  if (!response.ok) {
    let message = 'Request failed'
    let fieldErrors = null
    try {
      const body = await response.json()
      message = body.message || message
      fieldErrors = body.fieldErrors || null
    } catch {
      message =
        response.status === 404
          ? 'Backend API not found on port 8080. Check that the Spring Boot Recruitment application is running.'
          : `Request failed (${response.status})`
    }
    const error = new Error(message)
    error.fieldErrors = fieldErrors
    throw error
  }

  if (response.status === 204) return null
  return response.json()
}

export const api = {
  jobs: {
    list: (params = '') => request(`/jobs${params}`),
    get: (id) => request(`/jobs/${id}`),
    create: (data) => request('/jobs', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    }),
    update: (id, data) => request(`/jobs/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    }),
    updateStatus: (id, status) => request(`/jobs/${id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status }),
    }),
    remove: (id) => request(`/jobs/${id}`, { method: 'DELETE' }),
  },
  candidates: {
    list: (params = '') => request(`/candidates${params}`),
    get: (id) => request(`/candidates/${id}`),
    create: (data) => request('/candidates', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    }),
    update: (id, data) => request(`/candidates/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    }),
    remove: (id) => request(`/candidates/${id}`, { method: 'DELETE' }),
    uploadResume: (id, file) => {
      const form = new FormData()
      form.append('file', file)
      return request(`/candidates/${id}/resume`, {
        method: 'POST',
        body: form,
      })
    },
  },
  applications: {
    list: (params = '') => request(`/applications${params}`),
  },
  interviews: {
    list: (params = '') => request(`/interviews${params}`),
    get: (id) => request(`/interviews/${id}`),
    schedule: (data) => request('/interviews', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    }),
    updateResult: (id, data) => request(`/interviews/${id}/result`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    }),
  },
  dashboard: () => request('/recruitment/dashboard'),
}
