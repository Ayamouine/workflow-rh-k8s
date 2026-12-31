import { describe, expect, it, vi } from 'vitest'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { render, screen } from '@testing-library/react'
import { ProfilPage } from '@/pages/ProfilPage'

const userApiMock = vi.hoisted(() => ({
  me: vi.fn(),
}))

const statistiqueApiMock = vi.hoisted(() => ({
  get: vi.fn(),
}))

const authMock = vi.hoisted(() => ({
  user: {
    firstName: 'Jean',
    lastName: 'Dupont',
    email: 'jean.dupont@example.com',
    role: 'EMPLOYE',
    active: true,
  },
}))

vi.mock('@/api/userApi', () => ({
  userApi: userApiMock,
}))

vi.mock('@/api/statistiqueApi', () => ({
  statistiqueApi: statistiqueApiMock,
}))

vi.mock('@/auth/AuthContext', () => ({
  useAuth: () => authMock,
}))

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <ProfilPage />
  </ThemeProvider>,
)

/** Champs supprimés de user_profile : ils ne doivent plus apparaître dans le profil. */
const CHAMPS_SUPPRIMES = ['PPR', 'Service', 'Département', 'Grade', "Date d'arrivée"]

describe('ProfilPage', () => {
  it('affiche les informations du profil (User + user_profile) quand l API repond', async () => {
    statistiqueApiMock.get.mockResolvedValue({ total: 0, enAttente: 0, validees: 0, rejetees: 0 })
    userApiMock.me.mockResolvedValueOnce({
      firstName: 'Jean',
      lastName: 'Dupont',
      email: 'jean.dupont@example.com',
      role: 'EMPLOYE',
      active: true,
      createdAt: '2026-01-01T00:00:00',
      profile: {
        cin: 'AB123456',
        telephone: '0612345678',
        etablissement: 'Faculté des Sciences et Techniques de Settat',
      },
    })

    renderPage()

    expect(await screen.findByText('Jean Dupont')).toBeInTheDocument()
    // Prénom / Nom / Email
    expect(screen.getAllByText('jean.dupont@example.com').length).toBeGreaterThanOrEqual(1)
    expect(screen.getByText('Prénom')).toBeInTheDocument()
    expect(screen.getByText('Nom')).toBeInTheDocument()
    expect(screen.getByText('Email')).toBeInTheDocument()
    expect(screen.getAllByText('Jean').length).toBeGreaterThanOrEqual(1)
    expect(screen.getAllByText('Dupont').length).toBeGreaterThanOrEqual(1)
    // Téléphone / CIN / Établissement
    expect(await screen.findByText('0612345678', {}, { timeout: 10000 })).toBeInTheDocument()
    expect(screen.getByText('AB123456')).toBeInTheDocument()
    expect(screen.getByText('Téléphone')).toBeInTheDocument()
    expect(screen.getByText('CIN')).toBeInTheDocument()
    expect(screen.getByText('Faculté des Sciences et Techniques de Settat')).toBeInTheDocument()
    expect(screen.getByText('Établissement')).toBeInTheDocument()
    // Rôle et Statut
    expect(screen.getAllByText('Employé').length).toBeGreaterThanOrEqual(1)
    expect(screen.getByText('Rôle')).toBeInTheDocument()
    expect(screen.getByText('Actif')).toBeInTheDocument()
    expect(screen.getByText('Statut')).toBeInTheDocument()
    // Aucune donnée factice : tout est renseigné
    expect(screen.queryByText('Non renseigné')).not.toBeInTheDocument()
    // Plus de PPR / Service / Département / Grade / Date d'arrivée
    for (const champ of CHAMPS_SUPPRIMES) {
      expect(screen.queryByText(champ)).not.toBeInTheDocument()
    }
  })

  it('affiche « Non renseigné » quand CIN et téléphone sont absents du profil', async () => {
    statistiqueApiMock.get.mockResolvedValue({ total: 0, enAttente: 0, validees: 0, rejetees: 0 })
    userApiMock.me.mockResolvedValueOnce({
      firstName: 'Jean',
      lastName: 'Dupont',
      email: 'jean.dupont@example.com',
      role: 'EMPLOYE',
      active: true,
      createdAt: '2026-01-01T00:00:00',
      profile: {
        cin: null,
        telephone: null,
        etablissement: 'Faculté des Sciences et Techniques de Settat',
      },
    })

    renderPage()

    expect(await screen.findByText('Jean Dupont')).toBeInTheDocument()
    expect(screen.getByText('Faculté des Sciences et Techniques de Settat')).toBeInTheDocument()
    expect(screen.getByText('Actif')).toBeInTheDocument()
    expect(screen.getAllByText('Employé').length).toBeGreaterThanOrEqual(1)
    // CIN et Téléphone vides → « Non renseigné » (jamais d'écriture en base).
    expect(screen.getAllByText('Non renseigné').length).toBeGreaterThanOrEqual(2)
    // Plus de PPR / Service / Département / Grade / Date d'arrivée
    for (const champ of CHAMPS_SUPPRIMES) {
      expect(screen.queryByText(champ)).not.toBeInTheDocument()
    }
  })

  it('replie sur l utilisateur de session si l API de profil échoue (aucune donnée factice)', async () => {
    statistiqueApiMock.get.mockResolvedValue({ total: 0, enAttente: 0, validees: 0, rejetees: 0 })
    userApiMock.me.mockRejectedValueOnce(new Error('erreur'))

    renderPage()

    expect(await screen.findByText('Jean Dupont')).toBeInTheDocument()
    expect(screen.getAllByText('jean.dupont@example.com').length).toBeGreaterThanOrEqual(1)
    // Sans réponse API, les champs profil ne sont pas inventés : « Non renseigné ».
    expect(screen.getAllByText('Non renseigné').length).toBeGreaterThanOrEqual(3)
  })
})