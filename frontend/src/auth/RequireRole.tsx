import type { ReactNode } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import type { RoleName } from '@/types/auth'

export const RequireRole = ({ allowedRoles, children }: { allowedRoles: RoleName[]; children: ReactNode }) => {
  const { user } = useAuth()

  if (!user || !allowedRoles.includes(user.role)) {
    return <Navigate to="/not-authorized" replace />
  }

  return <>{children}</>
}
