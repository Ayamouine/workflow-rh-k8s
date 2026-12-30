import { createContext, useContext, useMemo, useState, type ReactNode } from 'react'
import { useNavigate } from 'react-router-dom'
import { authApi } from '@/api/authApi'
import type { AuthSession, LoginRequestDTO, LoginResponseDTO } from '@/types/auth'
import { clearAuthSession, loadAuthSession, saveAuthSession } from '@/utils/authStorage'

interface AuthContextValue {
  session: AuthSession | null
  user: LoginResponseDTO | null
  token: string | null
  isAuthenticated: boolean
  login: (payload: LoginRequestDTO) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const navigate = useNavigate()
  const [session, setSession] = useState<AuthSession | null>(() => loadAuthSession())

  const login = async (payload: LoginRequestDTO) => {
    const user = await authApi.login(payload)
    const nextSession = { token: user.token, user }
    saveAuthSession(nextSession)
    setSession(nextSession)
    navigate('/dashboard', { replace: true })
  }

  const logout = () => {
    clearAuthSession()
    setSession(null)
    navigate('/login', { replace: true })
  }

  const value = useMemo<AuthContextValue>(() => ({
    session,
    user: session?.user ?? null,
    token: session?.token ?? null,
    isAuthenticated: Boolean(session?.token),
    login,
    logout,
  }), [session])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth must be used within AuthProvider')
  }

  return context
}
