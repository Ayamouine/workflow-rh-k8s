import { describe, expect, it, vi, beforeEach } from 'vitest'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { LoginPage } from '@/pages/LoginPage'
import { ForgotPasswordPage } from '@/pages/ForgotPasswordPage'
import { ResetPasswordPage } from '@/pages/ResetPasswordPage'
import { AuthProvider } from '@/auth/AuthContext'
import { authApi } from '@/api/authApi'

vi.mock('@/api/authApi', () => ({
  authApi: {
    login: vi.fn(),
    demanderReinitialisation: vi.fn(),
    reinitialiserMotDePasse: vi.fn(),
  },
}))

const theme = createTheme()

const renderWithRouter = (ui: React.ReactNode, initialEntry = '/') => render(
  <ThemeProvider theme={theme}>
    <MemoryRouter initialEntries={[initialEntry]}>
      <AuthProvider>{ui}</AuthProvider>
    </MemoryRouter>
  </ThemeProvider>,
)

describe('FN02 reset password - frontend', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('login page proposes a forgot-password link', () => {
    renderWithRouter(<LoginPage />, '/login')

    expect(screen.getByRole('link', { name: /mot de passe oublié/i })).toBeInTheDocument()
  })

  it('forgot password shows the generic message whatever the email', async () => {
    vi.mocked(authApi.demanderReinitialisation).mockResolvedValue({
      message: 'Si un compte existe pour cet e-mail, un lien de réinitialisation a été envoyé.',
    })

    renderWithRouter(<ForgotPasswordPage />, '/mot-de-passe-oublie')

    fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'nobody@test.com' } })
    fireEvent.click(screen.getByRole('button', { name: /envoyer le lien/i }))

    await waitFor(() => expect(authApi.demanderReinitialisation).toHaveBeenCalledWith({
      email: 'nobody@test.com',
    }))
    expect(await screen.findByText(/un lien de réinitialisation a été envoyé/i)).toBeInTheDocument()
  })

  it('forgot password validates the email format', async () => {
    renderWithRouter(<ForgotPasswordPage />, '/mot-de-passe-oublie')

    fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'pas-un-email' } })
    fireEvent.click(screen.getByRole('button', { name: /envoyer le lien/i }))

    expect(await screen.findByText(/email doit être valide/i)).toBeInTheDocument()
    expect(authApi.demanderReinitialisation).not.toHaveBeenCalled()
  })

  it('reset page refuses a missing token', () => {
    renderWithRouter(<Routes>
      <Route path="/reset-password" element={<ResetPasswordPage />} />
    </Routes>, '/reset-password')

    expect(screen.getByText(/lien invalide/i)).toBeInTheDocument()
    expect(screen.getAllByRole('link', { name: /nouveau lien/i }).length).toBeGreaterThan(0)
  })

  it('reset page submits token + new password and confirms success', async () => {
    vi.mocked(authApi.reinitialiserMotDePasse).mockResolvedValue({
      message: 'Mot de passe réinitialisé avec succès.',
    })

    renderWithRouter(<Routes>
      <Route path="/reset-password" element={<ResetPasswordPage />} />
    </Routes>, '/reset-password?token=le-token')

    fireEvent.change(screen.getByLabelText(/nouveau mot de passe/i), { target: { value: 'nouveau456' } })
    fireEvent.change(screen.getByLabelText(/confirmation/i), { target: { value: 'nouveau456' } })
    fireEvent.click(screen.getByRole('button', { name: /réinitialiser le mot de passe/i }))

    await waitFor(() => expect(authApi.reinitialiserMotDePasse).toHaveBeenCalledWith({
      token: 'le-token',
      newPassword: 'nouveau456',
    }))
    expect(await screen.findByText(/réinitialisé avec succès/i)).toBeInTheDocument()
  })

  it('reset page rejects mismatched passwords', async () => {
    renderWithRouter(<Routes>
      <Route path="/reset-password" element={<ResetPasswordPage />} />
    </Routes>, '/reset-password?token=le-token')

    fireEvent.change(screen.getByLabelText(/nouveau mot de passe/i), { target: { value: 'nouveau456' } })
    fireEvent.change(screen.getByLabelText(/confirmation/i), { target: { value: 'autre456' } })
    fireEvent.click(screen.getByRole('button', { name: /réinitialiser le mot de passe/i }))

    expect(await screen.findByText(/les mots de passe ne correspondent pas/i)).toBeInTheDocument()
    expect(authApi.reinitialiserMotDePasse).not.toHaveBeenCalled()
  })

  it('reset page surfaces backend errors (invalid or expired token)', async () => {
    vi.mocked(authApi.reinitialiserMotDePasse).mockRejectedValue(new Error('Lien de réinitialisation invalide ou expiré.'))

    renderWithRouter(<Routes>
      <Route path="/reset-password" element={<ResetPasswordPage />} />
    </Routes>, '/reset-password?token=mauvais-token')

    fireEvent.change(screen.getByLabelText(/nouveau mot de passe/i), { target: { value: 'nouveau456' } })
    fireEvent.change(screen.getByLabelText(/confirmation/i), { target: { value: 'nouveau456' } })
    fireEvent.click(screen.getByRole('button', { name: /réinitialiser le mot de passe/i }))

    expect(await screen.findByText(/invalide ou expiré/i)).toBeInTheDocument()
  })
})