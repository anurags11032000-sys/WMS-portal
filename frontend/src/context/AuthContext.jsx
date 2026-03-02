import { createContext, useContext, useMemo, useState } from 'react'
import api from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(localStorage.getItem('jwt'))
  const [profile, setProfile] = useState(() => {
    const value = localStorage.getItem('profile')
    return value ? JSON.parse(value) : null
  })

  const loginWithCredentials = async ({ email, password, role }) => {
    const { data } = await api.post('/api/auth/login', { email, password, role })
    setToken(data.token)
    setProfile({ name: data.name, email: data.email, role: data.role })
    localStorage.setItem('jwt', data.token)
    localStorage.setItem('profile', JSON.stringify({ name: data.name, email: data.email, role: data.role }))
  }

  const logout = () => {
    setToken(null)
    setProfile(null)
    localStorage.removeItem('jwt')
    localStorage.removeItem('profile')
  }

  const value = useMemo(
    () => ({ token, profile, isAuthenticated: Boolean(token), loginWithCredentials, logout }),
    [token, profile],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}
