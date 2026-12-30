import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Box,
  Button,
  LinearProgress,
  MenuItem,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TextField,
  Typography,
} from '@mui/material'
import { Link } from 'react-router-dom'
import { demandeApi } from '@/api/demandeApi'
import { useAuth } from '@/auth/AuthContext'
import { StatusChip } from '@/components/StatusChip'
import { PageHeader } from '@/components/PageHeader'
import { EmptyState } from '@/components/EmptyState'
import { STATUT_LABELS, TYPE_DOCUMENT_OPTIONS } from '@/utils/referenceData'
import type { DemandeDocumentResponseDTO } from '@/types/demandes'
import type { PageResponseDTO } from '@/types/api'
import { isEditableParDemandeur } from '@/utils/referenceData'

const PAGE_SIZE = 10

const TYPE_LABELS = Object.fromEntries(TYPE_DOCUMENT_OPTIONS.map((option) => [option.value, option.label]))

interface Query {
  recherche: string
  statut: string
  type: string
  demandeurEmail: string
  dateDebut: string
  dateFin: string
  row: number
  rowsPerPage: number
}

export const DemandesPage = () => {
  const { user } = useAuth()
  const isEmploye = user?.role === 'EMPLOYE'
  const [page, setPage] = useState<PageResponseDTO<DemandeDocumentResponseDTO> | null>(null)
  const [loading, setLoading] = useState(true)
  const [draftRecherche, setDraftRecherche] = useState('')
  const [draftDemandeurEmail, setDraftDemandeurEmail] = useState('')
  const [draftDateDebut, setDraftDateDebut] = useState('')
  const [draftDateFin, setDraftDateFin] = useState('')
  const [query, setQuery] = useState<Query>({ recherche: '', statut: '', type: '', demandeurEmail: '', dateDebut: '', dateFin: '', row: 0, rowsPerPage: PAGE_SIZE })

  const load = useCallback(async (search: string, statutFilter: string, typeFilter: string, demandeurEmail: string, dateDebut: string, dateFin: string, pageIndex: number, size: number) => {
    setLoading(true)
    const response = await demandeApi.recherche({
      recherche: search || undefined,
      statut: statutFilter || undefined,
      type: typeFilter || undefined,
      demandeurEmail: demandeurEmail || undefined,
      dateDebut: dateDebut || undefined,
      dateFin: dateFin || undefined,
      page: pageIndex,
      size,
    })
    setPage(response)
    setLoading(false)
  }, [])

  useEffect(() => {
    void load(query.recherche, query.statut, query.type, query.demandeurEmail, query.dateDebut, query.dateFin, query.row, query.rowsPerPage)
  }, [query, load])

  const submitRecherche = () => {
    setQuery((current) => ({ ...current, recherche: draftRecherche.trim(), demandeurEmail: draftDemandeurEmail.trim(), dateDebut: draftDateDebut, dateFin: draftDateFin, row: 0 }))
  }

  const canCreate = isEmploye
  const title = useMemo(() => (isEmploye ? 'Mes demandes' : 'Liste des demandes'), [isEmploye])
  const rows = page?.content ?? []

  return (
    <Stack spacing={3}>
      <PageHeader
        title={title}
        subtitle={isEmploye ? 'Consultez et suivez l\'ensemble de vos demandes administratives.' : 'Recherche, filtres et pagination des demandes de documents.'}
        actions={
          canCreate ? (
            <Button component={Link} to="/demandes/new" variant="contained" size="large" sx={{ px: 3 }}>
              Nouvelle demande
            </Button>
          ) : null
        }
      />

      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2, md: 2.5 } }}>
        <Stack spacing={2}>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ alignItems: { xs: 'stretch', md: 'center' } }}>
            <TextField
              label="Rechercher"
              placeholder={isEmploye ? 'Objet ou numéro de ma demande' : "Objet, nom, prénom ou email du demandeur"}
              value={draftRecherche}
              onChange={(event) => setDraftRecherche(event.target.value)}
              onKeyDown={(event) => { if (event.key === 'Enter') submitRecherche() }}
              fullWidth
            />
            <TextField select label="Statut" value={query.statut} onChange={(event) => setQuery((current) => ({ ...current, statut: event.target.value, row: 0 }))} sx={{ minWidth: { md: 210 } }}>
              <MenuItem value="">Tous</MenuItem>
              {Object.entries(STATUT_LABELS).map(([value, label]) => (
                <MenuItem key={value} value={value}>{label}</MenuItem>
              ))}
            </TextField>
            <TextField select label="Type" value={query.type} onChange={(event) => setQuery((current) => ({ ...current, type: event.target.value, row: 0 }))} sx={{ minWidth: { md: 210 } }}>
              <MenuItem value="">Tous</MenuItem>
              {TYPE_DOCUMENT_OPTIONS.map((option) => (
                <MenuItem key={option.value} value={option.value}>{option.label}</MenuItem>
              ))}
            </TextField>
            <Button variant="contained" onClick={submitRecherche} sx={{ px: 3 }}>Rechercher</Button>
          </Stack>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ alignItems: { xs: 'stretch', md: 'center' } }}>
            {!isEmploye ? (
              <TextField
                label="Email du demandeur"
                value={draftDemandeurEmail}
                onChange={(event) => setDraftDemandeurEmail(event.target.value)}
                onKeyDown={(event) => { if (event.key === 'Enter') submitRecherche() }}
                fullWidth
              />
            ) : null}
            <TextField
              label="Du (date de création)"
              type="date"
              value={draftDateDebut}
              onChange={(event) => setDraftDateDebut(event.target.value)}
              slotProps={{ inputLabel: { shrink: true } }}
              fullWidth
            />
            <TextField
              label="Au (date de création)"
              type="date"
              value={draftDateFin}
              onChange={(event) => setDraftDateFin(event.target.value)}
              slotProps={{ inputLabel: { shrink: true } }}
              fullWidth
            />
          </Stack>
        </Stack>
      </Paper>

      {loading ? <LinearProgress sx={{ borderRadius: 999 }} /> : null}

      <TableContainer component={Paper} className="glass-panel" elevation={0}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Objet</TableCell>
              <TableCell>Type</TableCell>
              <TableCell>Statut</TableCell>
              {!isEmploye ? <TableCell>Demandeur</TableCell> : null}
              <TableCell sx={{ textAlign: 'right' }}>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {rows.map((demande) => (
              <TableRow key={demande.id} hover>
                <TableCell sx={{ fontWeight: 500 }}>{demande.objet}</TableCell>
                <TableCell>{TYPE_LABELS[demande.typeDocument] ?? demande.typeDocument}</TableCell>
                <TableCell><StatusChip status={demande.statut} /></TableCell>
                {!isEmploye ? <TableCell>{demande.demandeurNomComplet}</TableCell> : null}
                <TableCell sx={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                  <Stack direction="row" spacing={1} sx={{ justifyContent: 'flex-end' }}>
                    <Button component={Link} to={`/demandes/${demande.id}`} size="small">Détailer</Button>
                    {isEmploye && isEditableParDemandeur(demande.statut, demande.etapeCourante) ? (
                      <Button component={Link} to={`/demandes/${demande.id}/edit`} size="small" variant="outlined">Modifier</Button>
                    ) : null}
                  </Stack>
                </TableCell>
              </TableRow>
            ))}
            {!loading && rows.length === 0 ? (
              <TableRow>
                <TableCell colSpan={isEmploye ? 4 : 5}>
                  <EmptyState
                    title="Aucune demande"
                    description={isEmploye ? "Vous n'avez encore aucune demande administrative." : "Aucune demande ne correspond aux critères recherchés."}
                    actionLabel={isEmploye ? "Créer une demande" : undefined}
                    onAction={isEmploye ? () => window.location.href = '/demandes/new' : undefined}
                  />
                </TableCell>
              </TableRow>
            ) : null}
            {loading && rows.length === 0 ? (
              <TableRow>
                <TableCell colSpan={isEmploye ? 4 : 5} align="center">
                  <Box sx={{ py: 4 }}>
                    <LinearProgress sx={{ borderRadius: 999, mb: 2 }} />
                    <Typography color="text.secondary" variant="body2">Chargement des demandes...</Typography>
                  </Box>
                </TableCell>
              </TableRow>
            ) : null}
          </TableBody>
        </Table>
        <TablePagination
          component="div"
          count={page?.totalElements ?? 0}
          page={page && page.totalPages > 0 ? Math.min(query.row, page.totalPages - 1) : 0}
          onPageChange={(_event, newPage) => setQuery((current) => ({ ...current, row: newPage }))}
          rowsPerPage={query.rowsPerPage}
          onRowsPerPageChange={(event) => setQuery((current) => ({ ...current, rowsPerPage: parseInt(event.target.value, 10), row: 0 }))}
          rowsPerPageOptions={[5, 10, 25]}
          labelRowsPerPage="Lignes par page"
          labelDisplayedRows={({ from, to, count }) => `${from}–${to} sur ${count}`}
        />
      </TableContainer>
    </Stack>
  )
}

export default DemandesPage
