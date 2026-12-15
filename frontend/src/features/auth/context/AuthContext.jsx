/* eslint-disable react-refresh/only-export-components -- provider and its hook belong to the same context module */
import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { apiRequest } from '../../../shared/api/apiClient.js'

const AuthContext = createContext(null)
const USER_STORAGE_KEY = 'authUser'

function readTokenUser(token) {
  try {
    const encodedPayload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    const payload = JSON.parse(atob(encodedPayload))
    if (!payload.exp || payload.exp * 1000 <= Date.now()) return null

    const roles = Array.isArray(payload.roles)
      ? payload.roles
      : typeof payload.roles === 'string' ? [payload.roles] : []
    if (!payload.userID || roles.length === 0) return null

    return { userID: payload.userID, roles, email: payload.sub ?? '' }
  } catch {
    return null
  }
}

function readSavedSession() {
  const token = localStorage.getItem('token')
  if (!token) return null

  const tokenUser = readTokenUser(token)
  if (!tokenUser) {
    localStorage.removeItem('token')
    localStorage.removeItem(USER_STORAGE_KEY)
    return null
  }

  try {
    const savedUser = JSON.parse(localStorage.getItem(USER_STORAGE_KEY) || 'null')
    return { ...tokenUser, ...savedUser }
  } catch {
    return tokenUser
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readSavedSession)

  useEffect(() => {
    const handleLogout = () => {
      localStorage.removeItem(USER_STORAGE_KEY)
      setUser(null)
    }
    window.addEventListener('logout', handleLogout)
    return () => window.removeEventListener('logout', handleLogout)
  }, [])

  const saveSession = useCallback((response, profile = {}) => {
    if (!response?.accessToken) throw new Error('Serveri nuk ktheu token-in e hyrjes.')

    const nextUser = {
      userID: response.userID,
      roles: Array.isArray(response.roles) ? response.roles : [],
      ...profile,
    }
    localStorage.setItem('token', response.accessToken)
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(nextUser))
    setUser(nextUser)
    return nextUser
  }, [])

  const login = useCallback(async ({ email, password }) => {
    const response = await apiRequest('/api/auth/login', {
      method: 'POST',
      body: { email: email.trim(), password },
    })
    return saveSession(response, { email: email.trim() })
  }, [saveSession])

  const register = useCallback(async ({ fullName, email, phone, password }) => {
    const normalizedEmail = email.trim()
    const response = await apiRequest('/api/auth/register', {
      method: 'POST',
      body: {
        fullName: fullName.trim(),
        email: normalizedEmail,
        phone: phone.trim() || null,
        password,
      },
    })
    return saveSession(response, { fullName: fullName.trim(), email: normalizedEmail })
  }, [saveSession])

  const logout = useCallback(() => {
    localStorage.removeItem('token')
    localStorage.removeItem(USER_STORAGE_KEY)
    setUser(null)
  }, [])

  const value = useMemo(() => ({ user, isLoading: false, login, register, logout }), [user, login, register, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth duhet të përdoret brenda AuthProvider.')
  return context
}
