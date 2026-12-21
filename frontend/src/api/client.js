const TOKEN_KEY = 'crm_token'

let onUnauthorized = () => {}

// AuthProvider registers a function here that logs the user out.
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
}

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

export async function api(path, { method = 'GET', body } = {}) {
  const headers = {}
  const token = tokenStore.get()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  const response = await fetch(path, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  // A rejected or expired token: log the user out. A failed login has no token yet, so it is skipped.
  if (response.status === 401 && token) {
    onUnauthorized()
  }

  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try {
      const data = await response.json()
      if (data.message) message = data.message
    } catch {
      // the response had no JSON body, keep the default message
    }
    throw new ApiError(response.status, message)
  }

  if (response.status === 204) return null
  return response.json()
}