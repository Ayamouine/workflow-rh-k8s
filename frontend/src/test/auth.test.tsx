import { describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider, useAuth } from '@/auth/AuthContext'
import { RequireAuth } from '@/auth/RequireAuth'
import { RequireRole } from '@/auth/RequireRole'

vi.mock('@/api/authApi', () => ({
  authApi: {
    login: vi.fn(async () => ({
      token: 'token',
      id: 1,
      email: 'admin@localhost',
      firstName: 'Admin',
      lastName: 'Local',
      role: 'ADMIN',
      active: true,
    })),
  },
}))

const AuthConsumer = () => {
  const auth = useAuth()
  return <div>{auth.isAuthenticated ? 'yes' : 'no'}</div>
}

describe('auth guards', () => {
  it('redirects unauthenticated users', () => {
    render(
      <MemoryRouter initialEntries={['/secure']}>
        <AuthProvider>
          <Routes>
            <Route path="/secure" element={<RequireAuth><div>secure</div></RequireAuth>} />
            <Route path="/login" element={<div>login</div>} />
          </Routes>
        </AuthProvider>
      </MemoryRouter>,
    )

    expect(screen.getByText('login')).toBeInTheDocument()
  })

  it('redirects unauthorized roles', () => {
    render(
      <MemoryRouter initialEntries={['/role']}>
        <AuthProvider>
          <Routes>
            <Route path="/role" element={<RequireRole allowedRoles={['ADMIN']}><div>admin only</div></RequireRole>} />
            <Route path="/not-authorized" element={<div>forbidden</div>} />
          </Routes>
        </AuthProvider>
      </MemoryRouter>,
    )

    expect(screen.getByText('forbidden')).toBeInTheDocument()
  })

  it('provides auth context', () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <AuthConsumer />
        </AuthProvider>
      </MemoryRouter>,
    )

    expect(screen.getByText('no')).toBeInTheDocument()
  })
})
