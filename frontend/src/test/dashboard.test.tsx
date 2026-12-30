import { describe, expect, it, vi } from 'vitest'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { render, screen } from '@testing-library/react'
import { DashboardPage } from '@/pages/DashboardPage'

const statistiqueApiMock = vi.hoisted(() => ({
  get: vi.fn(),
}))

const userApiMock = vi.hoisted(() => ({
  list: vi.fn(),
}))

const authMock = vi.hoisted(() => ({
  user: { role: 'EMPLOYE' },
}))

vi.mock('@/api/statistiqueApi', () => ({
  statistiqueApi: statistiqueApiMock,
}))

vi.mock('@/api/userApi', () => ({
  userApi: userApiMock,
}))

vi.mock('@/auth/AuthContext', () => ({
  useAuth: () => authMock,
}))

const baseStats = {
  total: 12,
  enAttente: 5,
  enCoursTraitement: 3,
  modificationDemandee: 1,
  validees: 2,
  rejetees: 1,
  annulees: 0,
  documentsDisponibles: 1,
  aTraiterPourMonRole: 0,
  parType: { ATTESTATION_TRAVAIL: 8, CONGE_ANNUEL: 4 },
  delaiMoyenTraitementHeures: 48.5,
  tauxValidation: 75,
}

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <DashboardPage />
  </ThemeProvider>,
)

describe('DashboardPage - Statistiques (F5)', () => {
  it('affiche les agregats du backend pour un employe, sans la file de traitement', async () => {
    authMock.user = { role: 'EMPLOYE' }
    statistiqueApiMock.get.mockResolvedValueOnce(baseStats)

    renderPage()

    expect(await screen.findByText('12')).toBeInTheDocument()
    expect(screen.getByText('5')).toBeInTheDocument()
    expect(screen.getByText('3')).toBeInTheDocument()
    expect(screen.getAllByText('4').length).toBeGreaterThan(0)
    expect(screen.queryByText('À traiter pour mon rôle')).not.toBeInTheDocument()
    expect(screen.getByText('Attestation de travail')).toBeInTheDocument()
    expect(screen.getByText('8')).toBeInTheDocument()
    expect(screen.getByText('Congé annuel')).toBeInTheDocument()
    expect(screen.getByText('Délai moyen')).toBeInTheDocument()
    expect(screen.getByText('48,5 h')).toBeInTheDocument()
    expect(screen.getByText('Taux de validation')).toBeInTheDocument()
    expect(screen.getByText('75 %')).toBeInTheDocument()
    expect(userApiMock.list).not.toHaveBeenCalled()
  })

  it('affiche le nombre de demandes a traiter pour un role du circuit', async () => {
    authMock.user = { role: 'CHEF_SERVICE' }
    statistiqueApiMock.get.mockResolvedValueOnce({ ...baseStats, aTraiterPourMonRole: 7 })

    renderPage()

    expect(await screen.findByText('12')).toBeInTheDocument()
    expect(screen.getByText('À traiter pour mon rôle')).toBeInTheDocument()
    expect(screen.getByText('7')).toBeInTheDocument()
  })

  it('charge le nombre d utilisateurs pour un admin', async () => {
    authMock.user = { role: 'ADMIN' }
    statistiqueApiMock.get.mockResolvedValueOnce(baseStats)
    userApiMock.list.mockResolvedValueOnce([{ id: 1 }, { id: 2 }])

    renderPage()

    expect(await screen.findByText('12')).toBeInTheDocument()
    expect(await screen.findByText('2')).toBeInTheDocument()
    expect(userApiMock.list).toHaveBeenCalled()
  })
})