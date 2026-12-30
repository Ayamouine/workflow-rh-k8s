import type { AuthSession } from '@/types/auth'

const STORAGE_KEY = 'workflow-rh-session'

export const loadAuthSession = (): AuthSession | null => {
  const raw = window.localStorage.getItem(STORAGE_KEY)

  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw) as AuthSession
  } catch {
    window.localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

export const saveAuthSession = (session: AuthSession) => {
  window.localStorage.setItem(STORAGE_KEY, JSON.stringify(session))
}

export const clearAuthSession = () => {
  window.localStorage.removeItem(STORAGE_KEY)
}
