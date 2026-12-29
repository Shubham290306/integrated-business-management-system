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
  crm: {
    dashboard: () => request('/crm/dashboard'),
    executives: () => request('/crm/executives'),
    clients: {
      list: (params = '') => request(`/clients${params}`),
      get: (id) => request(`/clients/${id}`),
      leads: (id) => request(`/clients/${id}/leads`),
      create: (data) => request('/clients', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      update: (id, data) => request(`/clients/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      updateStatus: (id, status) => request(`/clients/${id}/status`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status }),
      }),
      remove: (id) => request(`/clients/${id}`, { method: 'DELETE' }),
    },
    leads: {
      list: (params = '') => request(`/leads${params}`),
      get: (id) => request(`/leads/${id}`),
      create: (data) => request('/leads', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      update: (id, data) => request(`/leads/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      updateStatus: (id, status) => request(`/leads/${id}/status`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status }),
      }),
      assign: (id, assignedUserId) => request(`/leads/${id}/assign`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ assignedUserId }),
      }),
      convert: (id) => request(`/leads/${id}/convert`, { method: 'POST' }),
      remove: (id) => request(`/leads/${id}`, { method: 'DELETE' }),
    },
    followups: {
      list: (params = '') => request(`/followups${params}`),
      schedule: (data) => request('/followups', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      complete: (id, data) => request(`/followups/${id}/complete`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      remove: (id) => request(`/followups/${id}`, { method: 'DELETE' }),
    },
  },
  finance: {
    dashboard: () => request('/finance/dashboard'),
    creditCards: {
      list: (params = '') => request(`/credit-cards${params}`),
      get: (id) => request(`/credit-cards/${id}`),
      create: (data) => request('/credit-cards', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      update: (id, data) => request(`/credit-cards/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      updateStatus: (id, status) => request(`/credit-cards/${id}/status`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status }),
      }),
      remove: (id) => request(`/credit-cards/${id}`, { method: 'DELETE' }),
      documents: (id) => request(`/credit-cards/${id}/documents`),
      uploadDocument: (id, documentType, file) => {
        const form = new FormData()
        form.append('file', file)
        return request(`/credit-cards/${id}/documents?documentType=${encodeURIComponent(documentType)}`, {
          method: 'POST',
          body: form,
        })
      },
    },
    loans: {
      list: (params = '') => request(`/loans${params}`),
      get: (id) => request(`/loans/${id}`),
      create: (data) => request('/loans', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      update: (id, data) => request(`/loans/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      }),
      updateStatus: (id, status) => request(`/loans/${id}/status`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status }),
      }),
      remove: (id) => request(`/loans/${id}`, { method: 'DELETE' }),
      documents: (id) => request(`/loans/${id}/documents`),
      uploadDocument: (id, documentType, file) => {
        const form = new FormData()
        form.append('file', file)
        return request(`/loans/${id}/documents?documentType=${encodeURIComponent(documentType)}`, {
          method: 'POST',
          body: form,
        })
      },
    },
    documents: {
      downloadUrl: (docId) => `${API_BASE}/finance/documents/${docId}/download`,
      updateVerification: (docId, verificationStatus) => request(`/finance/documents/${docId}/verification`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ verificationStatus }),
      }),
      remove: (docId) => request(`/finance/documents/${docId}`, { method: 'DELETE' }),
    },
  },
}
