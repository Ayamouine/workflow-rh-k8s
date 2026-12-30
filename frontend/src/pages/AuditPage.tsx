import { useEffect, useMemo, useState } from 'react'
import {
  Alert,
  Chip,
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
import { auditApi } from '@/api/auditApi'
import { toApiErrorMessage } from '@/api/http'
import type { HistoriqueDemandeResponseDTO } from '@/types/demandes'
import { ACTION_HISTORIQUE_LABELS, STATUT_LABELS } from '@/utils/referenceData'
import { PageHeader } from '@/components/PageHeader'
import { StatusChip } from '@/components/StatusChip'
import type { StatutDemandeDocument } from '@/types/demandes'

const actionColor: Record<string, 'default' | 'primary' | 'success' | 'warning' | 'info' | 'error'> = {
  CREATION: 'success',
  VALIDATION: 'success',
  PRISE_EN_CHARGE: 'info',
  REJET: 'error',
  ANNULATION: 'error',
  DEMANDE_MODIFICATION: 'warning',
  SIGNATURE: 'primary',
  DEPOT_DOCUMENT: 'info',
  PIECE_JUSTIFICATIVE: 'primary',
  MODIFICATION_DEMANDE: 'info',
}

const PAGE_SIZE = 10

export const AuditPage = () => {
  const [journal, setJournal] = useState<HistoriqueDemandeResponseDTO[] | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [recherche, setRecherche] = useState('')
  const [actionFilter, setActionFilter] = useState('')
  const [statutFilter, setStatutFilter] = useState('')
  const [row, setRow] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(PAGE_SIZE)

  useEffect(() => {
    void (async () => {
      try {
        setError(null)
        const data = await auditApi.journal()
        setJournal(data ?? [])
      } catch (caughtError) {
        setError(toApiErrorMessage(caughtError))
      } finally {
        setLoading(false)
      }
    })()
  }, [])

  const filtered = useMemo(() => {
    const rows = journal ?? []
    const needle = recherche.trim().toLowerCase()

    return rows.filter((event) => {
      if (actionFilter && event.action !== actionFilter) {
        return false
      }
      if (statutFilter && event.nouveauStatut !== statutFilter) {
        return false
      }
      if (!needle) {
        return true
      }
      return (
        String(event.demandeId).includes(needle) ||
        event.acteurNom.toLowerCase().includes(needle) ||
        event.acteurEmail.toLowerCase().includes(needle)
      )
    })
  }, [journal, recherche, actionFilter, statutFilter])

  const paged = useMemo(
    () => filtered.slice(row * rowsPerPage, row * rowsPerPage + rowsPerPage),
    [filtered, row, rowsPerPage],
  )

  const resetFilters = () => {
    setRecherche('')
    setActionFilter('')
    setStatutFilter('')
    setRow(0)
  }

  return (
    <Stack spacing={3}>
      <PageHeader
        title="Journal d'audit"
        subtitle="Toutes les actions du workflow, de la plus récente à la plus ancienne."
      />

      {error ? <Alert severity="error">{error}</Alert> : null}

      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2, md: 2.5 } }}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ alignItems: { xs: 'stretch', md: 'center' } }}>
          <TextField
            label="Rechercher"
            placeholder="Acteur, email ou n° de demande"
            value={recherche}
            onChange={(event) => { setRecherche(event.target.value); setRow(0) }}
            fullWidth
          />
          <TextField select label="Action" value={actionFilter} onChange={(event) => { setActionFilter(event.target.value); setRow(0) }} sx={{ minWidth: { md: 250 } }}>
            <MenuItem value="">Toutes</MenuItem>
            {Object.entries(ACTION_HISTORIQUE_LABELS).map(([value, label]) => (
              <MenuItem key={value} value={value}>{label}</MenuItem>
            ))}
          </TextField>
          <TextField select label="Statut après" value={statutFilter} onChange={(event) => { setStatutFilter(event.target.value); setRow(0) }} sx={{ minWidth: { md: 230 } }}>
            <MenuItem value="">Tous</MenuItem>
            {Object.entries(STATUT_LABELS).map(([value, label]) => (
              <MenuItem key={value} value={value}>{label}</MenuItem>
            ))}
          </TextField>
        </Stack>
        <Stack direction="row" spacing={2} sx={{ justifyContent: 'space-between', alignItems: 'center', mt: 1.5 }}>
          <Typography variant="body2" color="text.secondary">{filtered.length} événement{filtered.length > 1 ? 's' : ''}</Typography>
          {recherche || actionFilter || statutFilter ? (
            <Typography
              component="button"
              onClick={resetFilters}
              variant="body2"
              sx={{ bgcolor: 'transparent', border: 'none', cursor: 'pointer', fontWeight: 600, color: 'var(--fsts-blue)', paddingX: 0 }}
            >
              Réinitialiser les filtres
            </Typography>
          ) : null}
        </Stack>
      </Paper>

      <TableContainer component={Paper} className="glass-panel" elevation={0}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Demande</TableCell>
              <TableCell>Action</TableCell>
              <TableCell>Acteur</TableCell>
              <TableCell>Statuts</TableCell>
              <TableCell>Commentaire</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {loading ? (
              <TableRow>
                <TableCell colSpan={6} align="center">
                  <Typography color="text.secondary">Chargement du journal...</Typography>
                </TableCell>
              </TableRow>
            ) : null}
            {!loading && paged.length === 0 ? (
              <TableRow>
                <TableCell colSpan={6} align="center">
                  <Typography color="text.secondary">Aucun evenement enregistre.</Typography>
                </TableCell>
              </TableRow>
            ) : null}
            {!loading && paged.map((event) => (
              <TableRow key={event.id} hover>
                <TableCell sx={{ whiteSpace: 'nowrap' }}>{new Date(event.createdAt).toLocaleString()}</TableCell>
                <TableCell>#{event.demandeId}</TableCell>
                <TableCell>
                  <Chip
                    size="small"
                    color={actionColor[event.action] ?? 'default'}
                    label={ACTION_HISTORIQUE_LABELS[event.action] ?? event.action}
                    sx={{ fontWeight: 600 }}
                  />
                </TableCell>
                <TableCell>
                  <Typography variant="body2" sx={{ fontWeight: 600 }}>{event.acteurNom}</Typography>
                  <Typography variant="caption" color="text.secondary">{event.acteurEmail}</Typography>
                </TableCell>
                <TableCell>
                  {event.ancienStatut || event.nouveauStatut ? (
                    <Stack direction="row" spacing={1} sx={{ alignItems: 'center', flexWrap: 'wrap' }}>
                      {event.ancienStatut ? <StatusChip status={event.ancienStatut as StatutDemandeDocument} /> : null}
                      {event.ancienStatut && event.nouveauStatut ? <Typography variant="caption">→</Typography> : null}
                      {event.nouveauStatut ? <StatusChip status={event.nouveauStatut as StatutDemandeDocument} /> : null}
                    </Stack>
                  ) : (
                    <Typography variant="caption" color="text.secondary">-</Typography>
                  )}
                </TableCell>
                <TableCell>{event.commentaire ?? '-'}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
        <TablePagination
          component="div"
          count={filtered.length}
          page={filtered.length === 0 ? 0 : Math.min(row, Math.max(0, Math.ceil(filtered.length / rowsPerPage) - 1))}
          onPageChange={(_event, newPage) => setRow(newPage)}
          rowsPerPage={rowsPerPage}
          onRowsPerPageChange={(event) => { setRowsPerPage(parseInt(event.target.value, 10)); setRow(0) }}
          rowsPerPageOptions={[10, 25, 50]}
          labelRowsPerPage="Lignes par page"
          labelDisplayedRows={({ from, to, count }) => `${from}–${to} sur ${count}`}
        />
      </TableContainer>
    </Stack>
  )
}

export default AuditPage