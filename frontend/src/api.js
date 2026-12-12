async function request(path, options = {}) {
  const res = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (!res.ok) {
    let detail = res.statusText
    try {
      const body = await res.json()
      detail = body.detail || detail
    } catch {
      /* not JSON */
    }
    throw new Error(detail)
  }
  return res.json()
}

export const api = {
  ask: ({ question, language, schemeCode, history }) =>
    request('/api/chat', {
      method: 'POST',
      body: JSON.stringify({ question, language, schemeCode: schemeCode || null, history }),
    }),
  schemes: () => request('/api/schemes'),
  eligibility: (profile) =>
    request('/api/eligibility', { method: 'POST', body: JSON.stringify(profile) }),
}
