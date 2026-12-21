import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { api, setUnauthorizedHandler, tokenStore } from '../api/client'

const AuthContext = createContext(null)

const USER_KEY = 'crm_user'
const EXPIRES_KEY = 'crm_expires'

function clearSession() {
  tokenStore.clear()
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(EXPIRES_KEY)
}

// Restores the session after a page refresh, unless the token has expired.
function loadSession() {
  const token = tokenStore.get()
  const user = localStorage.getItem(USER_KEY)
  const expiresAt = localStorage.getItem(EXPIRES_KEY)
  if (!token || !user || !expiresAt || new Date(expiresAt) <= new Date()) {
    clearSession()
    return null
  }
  return JSON.parse(user)
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(loadSession)

  const logout = useCallback(() => {
    clearSession()
    setUser(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(logout)
  }, [logout])

  const login = useCallback(async (email, password) => {
    const data = await api('/api/auth/login', { method: 'POST', body: { email, password } })
    tokenStore.set(data.token)
    localStorage.setItem(USER_KEY, JSON.stringify(data.user))
    localStorage.setItem(EXPIRES_KEY, data.expiresAt)
    setUser(data.user)
    return data.user
  }, [])

  const value = useMemo(
    () => ({ user, isAdmin: user?.role === 'ADMIN', login, logout }),
    [user, login, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}