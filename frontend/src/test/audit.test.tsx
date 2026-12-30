import { describe, expect, it, vi } from 'vitest'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuditPage } from '@/pages/AuditPage'

const auditApiMock = vi.hoisted(() => ({
  journal: vi.fn(),
}))

vi.mock('@/api/auditApi', () => ({
  auditApi: auditApiMock,
}))

const journal = [
  {
    id: 2,
    demandeId: 1,
    action: 'SIGNATURE',
    acteurId: 4,
    acteurEmail: 'rh@localhost',
    acteurNom: 'RH Test',
    ancienStatut: null,
    nouveauStatut: 'DOCUMENT_DISPONIBLE',
    etape: 2,
    commentaire: null,
    createdAt: '2026-09-07T10:00:00',
  },
  {
    id: 1,
    demandeId: 1,
    action: 'CREATION',
    acteurId: 2,
    acteurEmail: 'employe@localhost',
    acteurNom: 'Employe Test',
    ancienStatut: null,
    nouveauStatut: 'EN_ATTENTE',
    etape: 1,
    commentaire: null,
    createdAt: '2026-09-06T09:00:00',
  },
]

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <MemoryRouter>
      <AuditPage />
    </MemoryRouter>
  </ThemeProvider>,
)

describe('AuditPage - Journal d\'audit global (FN21)', () => {
  it('affiche le journal avec actions, acteurs, statuts et demandes', async () => {
    auditApiMock.journal.mockResolvedValueOnce(journal)

    renderPage()

    expect(await screen.findByText('Signature / cachet numérique')).toBeInTheDocument()
    expect(await screen.findByText('Création de la demande')).toBeInTheDocument()
    expect(screen.getByText('RH Test')).toBeInTheDocument()
    expect(screen.getByText('Employe Test')).toBeInTheDocument()
    expect(screen.getAllByText('#1').length).toBeGreaterThan(0)
    expect(screen.getAllByText('Document disponible').length).toBeGreaterThan(0)
    expect(screen.getByText('En attente')).toBeInTheDocument()
    expect(auditApiMock.journal).toHaveBeenCalledTimes(1)
  })

  it('affiche un message dedie quand le journal est vide', async () => {
    auditApiMock.journal.mockResolvedValueOnce([])

    renderPage()

    expect(await screen.findByText('Aucun evenement enregistre.')).toBeInTheDocument()
  })
})