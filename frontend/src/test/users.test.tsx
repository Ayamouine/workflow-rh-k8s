import { describe, expect, it, vi } from 'vitest'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { UsersPage } from '@/pages/UsersPage'

const usersApiMock = vi.hoisted(() => ({
  recherche: vi.fn(),
  list: vi.fn(),
  create: vi.fn(),
  update: vi.fn(),
  remove: vi.fn(),
}))

const roleApiMock = vi.hoisted(() => ({
  list: vi.fn(),
}))

vi.mock('@/api/userApi', () => ({
  userApi: usersApiMock,
}))

vi.mock('@/api/roleApi', () => ({
  roleApi: roleApiMock,
}))

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <UsersPage />
  </ThemeProvider>,
)

const pageOf = (content: Array<Record<string, unknown>>) => ({
  content,
  page: 0,
  size: content.length,
  totalElements: content.length,
  totalPages: Math.max(1, content.length),
})

describe('UsersPage', () => {
  it('creates a user and refreshes the list when clicking Creer', async () => {
    roleApiMock.list.mockResolvedValue([
      { id: 9, name: 'ADMIN' },
      { id: 11, name: 'EMPLOYE' },
      { id: 12, name: 'CHEF_SERVICE' },
      { id: 13, name: 'RH' },
      { id: 14, name: 'DIRECTION' },
    ])

    usersApiMock.recherche
      .mockResolvedValueOnce(pageOf([
        {
          id: 1,
          firstName: 'Admin',
          lastName: 'Local',
          email: 'admin@localhost',
          role: 'ADMIN',
          active: true,
          createdAt: '2026-01-01T00:00:00',
        },
      ]))
      .mockResolvedValueOnce(pageOf([
        {
          id: 1,
          firstName: 'Admin',
          lastName: 'Local',
          email: 'admin@localhost',
          role: 'ADMIN',
          active: true,
          createdAt: '2026-01-01T00:00:00',
        },
        {
          id: 2,
          firstName: 'Jean',
          lastName: 'Dupont',
          email: 'jean.dupont@example.com',
          role: 'EMPLOYE',
          active: true,
          createdAt: '2026-01-02T00:00:00',
        },
      ]))

    usersApiMock.create.mockResolvedValueOnce({
      id: 2,
      firstName: 'Jean',
      lastName: 'Dupont',
      email: 'jean.dupont@example.com',
      role: 'EMPLOYE',
      active: true,
      createdAt: '2026-01-02T00:00:00',
    })

    renderPage()

    expect(await screen.findByText('admin@localhost')).toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: /nouvel utilisateur/i }))

    fireEvent.change(screen.getByLabelText(/prénom/i), { target: { value: 'Jean' } })
    fireEvent.change(screen.getByLabelText(/^nom$/i), { target: { value: 'Dupont' } })
    fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'jean.dupont@example.com' } })
    fireEvent.change(screen.getByLabelText(/mot de passe/i), { target: { value: 'Password123!' } })

    fireEvent.click(screen.getByRole('button', { name: /créer/i }))

    await waitFor(() => expect(usersApiMock.create).toHaveBeenCalledWith({
      firstName: 'Jean',
      lastName: 'Dupont',
      email: 'jean.dupont@example.com',
      password: 'Password123!',
      roleId: 9,
    }))

    expect(await screen.findByText('jean.dupont@example.com')).toBeInTheDocument()
  }, 20000)
})
