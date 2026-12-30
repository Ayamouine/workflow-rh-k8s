import { describe, expect, it, vi } from 'vitest'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { DemandesPage } from '@/pages/DemandesPage'

const demandeApiMock = vi.hoisted(() => ({
  recherche: vi.fn(),
  mine: vi.fn(),
  list: vi.fn(),
}))

vi.mock('@/api/demandeApi', () => ({
  demandeApi: demandeApiMock,
}))

vi.mock('@/auth/AuthContext', () => ({
  useAuth: () => ({ user: { role: 'EMPLOYE' } }),
}))

const pageOf = (content: Array<Record<string, unknown>>, totalPages = 1) => ({
  content,
  page: 0,
  size: 10,
  totalElements: content.length * totalPages - (totalPages - 1),
  totalPages,
})

const demandes = [
  {
    id: 1,
    objet: 'Attestation de travail pour motivation',
    typeDocument: 'ATTESTATION_TRAVAIL',
    statut: 'EN_ATTENTE',
    demandeurNomComplet: 'Employe Rech',
    etapeCourante: 0,
    createdAt: '2026-01-01T00:00:00',
  },
  {
    id: 2,
    objet: 'Congé annuel de decembre',
    typeDocument: 'CONGE_ANNUEL',
    statut: 'EN_ATTENTE',
    demandeurNomComplet: 'Employe Rech',
    etapeCourante: 0,
    createdAt: '2026-01-02T00:00:00',
  },
]

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <MemoryRouter>
      <DemandesPage />
    </MemoryRouter>
  </ThemeProvider>,
)

describe('DemandesPage', () => {
  it('charges la page initiale via l’API de recherche avec pagination', async () => {
    demandeApiMock.recherche.mockResolvedValueOnce(pageOf(demandes))

    renderPage()

    expect(await screen.findByText('Attestation de travail pour motivation')).toBeInTheDocument()
    expect(demandeApiMock.recherche).toHaveBeenCalledWith(expect.objectContaining({ page: 0, size: 10 }))
  })

  it('le clic sur Rechercher renvoie les critères saisis et repasse page 0', async () => {
    demandeApiMock.recherche
      .mockResolvedValueOnce(pageOf(demandes))
      .mockResolvedValueOnce(pageOf([demandes[0]]))

    renderPage()

    await screen.findByText('Attestation de travail pour motivation')

    fireEvent.change(screen.getByPlaceholderText('Objet ou numéro de ma demande'), { target: { value: 'motivation' } })
    fireEvent.click(screen.getByRole('button', { name: /^rechercher$/i }))

    await waitFor(() => expect(demandeApiMock.recherche).toHaveBeenLastCalledWith({
      recherche: 'motivation',
      statut: undefined,
      type: undefined,
      page: 0,
      size: 10,
    }))

    expect(await screen.findByText('Attestation de travail pour motivation')).toBeInTheDocument()
    expect(screen.queryByText('Congé annuel de decembre')).not.toBeInTheDocument()
  })
})