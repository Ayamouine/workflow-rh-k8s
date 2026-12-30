import { describe, expect, it, vi } from 'vitest'
import { ThemeProvider, createTheme } from '@mui/material/styles'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { DemandeDetailPage } from '@/pages/DemandeDetailPage'

const demandeApiMock = vi.hoisted(() => ({
  getById: vi.fn(),
  historique: vi.fn(),
  listPieces: vi.fn(),
  apposerCachet: vi.fn(),
  downloadDocument: vi.fn(),
}))

vi.mock('@/api/demandeApi', () => ({
  demandeApi: demandeApiMock,
}))

const useAuthMock = vi.hoisted(() => ({ user: { role: 'RH', email: 'rh@localhost' } }))
vi.mock('@/auth/AuthContext', () => ({
  useAuth: () => useAuthMock,
}))

const baseDemande = {
  id: 12,
  typeDocument: 'ATTESTATION_TRAVAIL',
  objet: 'Attestation de travail pour logement',
  description: null,
  statut: 'DOCUMENT_DISPONIBLE',
  motifRejet: null,
  commentaireTraitement: null,
  commentaireModification: null,
  documentUrl: null,
  nomFichierDocument: 'attestation.pdf',
  tailleDocument: 2048,
  dateDepotDocument: '2026-09-01T10:00:00',
  demandeurId: 1,
  demandeurEmail: 'employe@localhost',
  demandeurNomComplet: 'Employe Test',
  traiteParId: 2,
  traiteParEmail: 'rh@localhost',
  signeParId: null,
  signeParEmail: null,
  signeParNomComplet: null,
  signeParRole: null,
  signeLe: null,
  etapeCourante: 1,
  roleAttendu: 'RH',
  createdAt: '2026-08-29T09:00:00',
  updatedAt: '2026-09-01T10:00:00',
  submittedAt: '2026-08-29T09:00:00',
  processedAt: '2026-09-01T10:00:00',
}

const renderPage = () => render(
  <ThemeProvider theme={createTheme()}>
    <MemoryRouter initialEntries={['/demandes/12']}>
      <Routes>
        <Route path="/demandes/:id" element={<DemandeDetailPage />} />
      </Routes>
    </MemoryRouter>
  </ThemeProvider>,
)

describe('DemandeDetailPage - FN23 signature / cachet numerique', () => {
  it('la page charge la demande et observe la zone document', async () => {
    demandeApiMock.getById.mockResolvedValueOnce(baseDemande)
    demandeApiMock.historique.mockResolvedValueOnce([])
    demandeApiMock.listPieces.mockResolvedValueOnce([])

    renderPage()

    expect(await screen.findByText('Attestation de travail pour logement')).toBeInTheDocument()
    expect(demandeApiMock.getById).toHaveBeenCalledWith(12)
  })

  it('affiche le bouton de signature pour un role autorise (RH) tant que non signe', async () => {
    demandeApiMock.getById.mockResolvedValueOnce(baseDemande)
    demandeApiMock.historique.mockResolvedValueOnce([])
    demandeApiMock.listPieces.mockResolvedValueOnce([])

    renderPage()

    expect(await screen.findByRole('button', { name: /cachet num.*signature/i })).toBeInTheDocument()
    expect(screen.queryByText(/Document sign.*cachet/i)).not.toBeInTheDocument()
  })

  it('au clic, appelle apposerCachet puis recharge la demande signee', async () => {
    const signee = { ...baseDemande, signeParId: 2, signeParEmail: 'rh@localhost', signeParNomComplet: 'Ressources Humaines', signeParRole: 'RH', signeLe: '2026-09-06T11:30:00' }
    demandeApiMock.getById.mockResolvedValueOnce(baseDemande).mockResolvedValueOnce(signee)
    demandeApiMock.historique.mockResolvedValue([])
    demandeApiMock.listPieces.mockResolvedValue([])
    demandeApiMock.apposerCachet.mockResolvedValueOnce(signee)

    renderPage()

    const bouton = await screen.findByRole('button', { name: /cachet num.*signature/i })
    fireEvent.click(bouton)

    await waitFor(() => expect(demandeApiMock.apposerCachet).toHaveBeenCalledWith(12))

    expect(await screen.findByText(/Document sign.*cachet.*par Ressources Humaines.*Ressources humaines/i)).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /cachet num.*signature/i })).not.toBeInTheDocument()
  })

  it('un document deja signe naffiche plus le bouton, seulement le statut', async () => {
    const signee = { ...baseDemande, signeParId: 2, signeParEmail: 'rh@localhost', signeParNomComplet: 'Ressources Humaines', signeParRole: 'DIRECTION', signeLe: '2026-09-06T09:00:00' }
    demandeApiMock.getById.mockResolvedValueOnce(signee)
    demandeApiMock.historique.mockResolvedValueOnce([])
    demandeApiMock.listPieces.mockResolvedValueOnce([])

    renderPage()

    expect(await screen.findByText(/Document sign.*cachet.*par Ressources Humaines.*Direction/i)).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /cachet num.*signature/i })).not.toBeInTheDocument()
  })

  it("un role non autorise (EMPLOYE) ne voit pas le bouton de signature", async () => {
    useAuthMock.user = { role: 'EMPLOYE', email: 'employe@localhost' }
    const demandeEmploye = { ...baseDemande, demandeurEmail: 'employe@localhost' }
    demandeApiMock.getById.mockResolvedValueOnce(demandeEmploye)
    demandeApiMock.historique.mockResolvedValueOnce([])
    demandeApiMock.listPieces.mockResolvedValueOnce([])

    renderPage()

    expect(await screen.findByText('Attestation de travail pour logement')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /cachet num.*signature/i })).not.toBeInTheDocument()
  })
})