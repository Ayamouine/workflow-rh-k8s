import { describe, expect, it, vi } from 'vitest'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { DemandeDetailPage } from '@/pages/DemandeDetailPage'

const demandeApiMock = vi.hoisted(() => ({
  getById: vi.fn(),
  historique: vi.fn(),
}))

vi.mock('@/api/demandeApi', () => ({
  demandeApi: demandeApiMock,
}))

vi.mock('@/auth/AuthContext', () => ({
  useAuth: () => ({ user: { email: 'employe@localhost', role: 'EMPLOYE' } }),
}))

const demande = {
  id: 1,
  typeDocument: 'ATTESTATION_TRAVAIL',
  objet: 'Attestation pour stage',
  statut: 'DOCUMENT_DISPONIBLE',
  demandeurEmail: 'employe@localhost',
  demandeurNomComplet: 'Employe Local',
  etapeCourante: 1,
  createdAt: '2026-01-01T00:00:00',
  updatedAt: '2026-01-01T00:00:00',
  submittedAt: '2026-01-01T00:00:00',
}

const historique = [
  {
    id: 1,
    demandeId: 1,
    action: 'CREATION',
    acteurId: 1,
    acteurEmail: 'employe@localhost',
    acteurNom: 'Employe Local',
    ancienStatut: null,
    nouveauStatut: 'EN_ATTENTE',
    commentaire: null,
    createdAt: '2026-01-01T00:00:00',
  },
  {
    id: 2,
    demandeId: 1,
    action: 'REJET',
    acteurId: 2,
    acteurEmail: 'chef@localhost',
    acteurNom: 'Chef Service',
    ancienStatut: 'EN_COURS_TRAITEMENT',
    nouveauStatut: 'REJETEE',
    commentaire: 'Piece manquante',
    createdAt: '2026-01-02T00:00:00',
  },
]

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <MemoryRouter initialEntries={['/demandes/1']}>
      <Routes>
        <Route path="/demandes/:id" element={<DemandeDetailPage />} />
      </Routes>
    </MemoryRouter>
  </ThemeProvider>,
)

describe('DemandeDetailPage - Historique (F4)', () => {
  it('affiche la chronologie des evenements avec acteurs et statuts', async () => {
    demandeApiMock.getById.mockResolvedValueOnce(demande)
    demandeApiMock.historique.mockResolvedValueOnce(historique)

    renderPage()

    expect(await screen.findByText('Historique / Activité')).toBeInTheDocument()
    expect(await screen.findByText('Création de la demande')).toBeInTheDocument()
    expect(screen.getByText('Rejet')).toBeInTheDocument()
    expect(screen.getByText('Par Chef Service (chef@localhost)')).toBeInTheDocument()
    expect(screen.getByText('Piece manquante')).toBeInTheDocument()
    expect(screen.getByText('Rejetée')).toBeInTheDocument()
    expect(screen.getByText('En cours de traitement')).toBeInTheDocument()
    expect(demandeApiMock.historique).toHaveBeenCalledWith(1)
  })

  it('affiche un message dedie quand aucune activite', async () => {
    demandeApiMock.getById.mockResolvedValueOnce(demande)
    demandeApiMock.historique.mockResolvedValueOnce([])

    renderPage()

    expect(await screen.findByText('Aucune activité enregistrée.')).toBeInTheDocument()
  })
})