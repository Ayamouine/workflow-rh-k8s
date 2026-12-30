import { useEffect, useMemo, useState } from 'react'
import { Controller, useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import {
  Alert,
  Box,
  Button,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  MenuItem,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material'
import { modeleApi } from '@/api/modeleApi'
import { toApiErrorMessage } from '@/api/http'
import { PageHeader } from '@/components/PageHeader'
import { ConfirmDialog } from '@/components/ConfirmDialog'
import { TYPE_DOCUMENT_OPTIONS, VARIABLES_MODELE } from '@/utils/referenceData'
import type { CreateModeleDocumentDTO, ModeleDocumentDTO, UpdateModeleDocumentDTO } from '@/types/modeles'

const schema = z.object({
  code: z.string().min(3).max(80).regex(/^[A-Z0-9_]+$/, 'Majuscules, chiffres ou tirets bas uniquement'),
  nom: z.string().min(2).max(150),
  typeDocument: z.string().min(1, 'Choisissez un type de document'),
  contenu: z.string().min(1).max(20000),
})

type FormValues = z.infer<typeof schema>

const emptyValues: FormValues = { code: '', nom: '', typeDocument: '', contenu: '' }

const variablesHelp = VARIABLES_MODELE.map((v) => v.token).join('  ')

export const ModelesPage = () => {
  const [modeles, setModeles] = useState<ModeleDocumentDTO[]>([])
  const [selected, setSelected] = useState<ModeleDocumentDTO | null>(null)
  const [deleteTarget, setDeleteTarget] = useState<ModeleDocumentDTO | null>(null)
  const [deleting, setDeleting] = useState(false)
  const [editMode, setEditMode] = useState(false)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [isSaving, setIsSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [recherche, setRecherche] = useState('')
  const [typeFilter, setTypeFilter] = useState('')

  const form = useForm<FormValues>({ resolver: zodResolver(schema) as never, defaultValues: emptyValues })

  const loadData = async () => {
    try {
      setError(null)
      const data = await modeleApi.lister()
      setModeles(data ?? [])
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    }
  }

  useEffect(() => {
    void loadData()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const openCreate = () => {
    setEditMode(false)
    setSelected(null)
    setError(null)
    form.reset({ ...emptyValues, typeDocument: TYPE_DOCUMENT_OPTIONS[0]?.value ?? '' })
    setDialogOpen(true)
  }

  const openEdit = (modele: ModeleDocumentDTO) => {
    setEditMode(true)
    setSelected(modele)
    setError(null)
    form.reset({
      code: modele.code,
      nom: modele.nom,
      typeDocument: modele.typeDocument,
      contenu: modele.contenu,
    })
    setDialogOpen(true)
  }

  const closeDialog = () => {
    setDialogOpen(false)
    setSelected(null)
  }

  const submit = async (values: FormValues) => {
    setIsSaving(true)
    setError(null)
    try {
      if (editMode && selected) {
        const payload: UpdateModeleDocumentDTO = {
          code: values.code,
          nom: values.nom,
          typeDocument: values.typeDocument as UpdateModeleDocumentDTO['typeDocument'],
          contenu: values.contenu,
        }
        await modeleApi.modifier(selected.id, payload)
      } else {
        await modeleApi.creer(values as CreateModeleDocumentDTO)
      }
      closeDialog()
      await loadData()
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    } finally {
      setIsSaving(false)
    }
  }

  const onToggleActivation = async (modele: ModeleDocumentDTO) => {
    try {
      setError(null)
      await modeleApi.changerActivation(modele.id, !modele.active)
      await loadData()
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    }
  }

  const confirmDelete = async () => {
    if (!deleteTarget) {
      return
    }
    setDeleting(true)
    setError(null)
    try {
      await modeleApi.supprimer(deleteTarget.id)
      setDeleteTarget(null)
      await loadData()
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    } finally {
      setDeleting(false)
    }
  }

  const filtered = useMemo(() => {
    const needle = recherche.trim().toLowerCase()
    return modeles.filter((modele) => {
      if (typeFilter && modele.typeDocument !== typeFilter) {
        return false
      }
      if (!needle) {
        return true
      }
      return (
        modele.code.toLowerCase().includes(needle) ||
        modele.nom.toLowerCase().includes(needle)
      )
    })
  }, [modeles, recherche, typeFilter])

  return (
    <Stack spacing={3}>
      <PageHeader
        title="Bibliothèque des modèles"
        subtitle="Gabarits de documents associés à un type, utilisés pour la génération des documents PDF."
        actions={
          <Button variant="contained" onClick={openCreate} size="large" sx={{ px: 3 }}>
            Nouveau modèle
          </Button>
        }
      />

      {error ? <Alert severity="error">{error}</Alert> : null}

      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2, md: 2.5 } }}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ alignItems: { xs: 'stretch', md: 'center' } }}>
          <TextField
            label="Rechercher"
            placeholder="Code ou nom du modèle"
            value={recherche}
            onChange={(event) => setRecherche(event.target.value)}
            fullWidth
          />
          <TextField select label="Type de document" value={typeFilter} onChange={(event) => setTypeFilter(event.target.value)} sx={{ minWidth: { md: 260 } }}>
            <MenuItem value="">Tous</MenuItem>
            {TYPE_DOCUMENT_OPTIONS.map((option) => (
              <MenuItem key={option.value} value={option.value}>{option.label}</MenuItem>
            ))}
          </TextField>
          <Typography variant="body2" color="text.secondary" sx={{ whiteSpace: 'nowrap' }}>
            {filtered.length} modèle{filtered.length > 1 ? 's' : ''}
          </Typography>
        </Stack>
      </Paper>

      <TableContainer component={Paper} className="glass-panel" elevation={0}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Code</TableCell>
              <TableCell>Nom</TableCell>
              <TableCell>Type de document</TableCell>
              <TableCell>Actif</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {filtered.map((modele) => (
              <TableRow key={modele.id} hover>
                <TableCell>
                  <Typography variant="body2" sx={{ fontWeight: 700 }}>{modele.code}</Typography>
                </TableCell>
                <TableCell>{modele.nom}</TableCell>
                <TableCell>{TYPE_DOCUMENT_OPTIONS.find((opt) => opt.value === modele.typeDocument)?.label ?? modele.typeDocument}</TableCell>
                <TableCell>
                  <Chip
                    label={modele.active ? 'Actif' : 'Inactif'}
                    color={modele.active ? 'success' : 'default'}
                    size="small"
                    sx={{ fontWeight: 600, border: 'none' }}
                  />
                </TableCell>
                <TableCell align="right">
                  <Stack direction="row" spacing={1} sx={{ justifyContent: 'flex-end' }}>
                    <Button size="small" onClick={() => openEdit(modele)}>Modifier</Button>
                    <Button size="small" onClick={() => onToggleActivation(modele)}>
                      {modele.active ? 'Désactiver' : 'Activer'}
                    </Button>
                    <Button size="small" color="error" variant="outlined" onClick={() => setDeleteTarget(modele)}>Supprimer</Button>
                  </Stack>
                </TableCell>
              </TableRow>
            ))}
            {filtered.length === 0 ? (
              <TableRow>
                <TableCell colSpan={5} align="center">
                  <Typography color="text.secondary">Aucun modèle ne correspond.</Typography>
                </TableCell>
              </TableRow>
            ) : null}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={dialogOpen} onClose={closeDialog} fullWidth maxWidth="sm">
        <DialogTitle>{editMode ? 'Modifier le modèle' : 'Nouveau modèle'}</DialogTitle>
        <DialogContent>
          <Box component="form" id="modele-form" onSubmit={form.handleSubmit(submit)} sx={{ display: 'grid', gap: 2, mt: 1 }}>
            <TextField
              label="Code"
              placeholder="ATTESTATION_TRAVAIL"
              {...form.register('code')}
              error={Boolean(form.formState.errors.code)}
              helperText={form.formState.errors.code?.message ?? variablesHelp}
            />
            <TextField
              label="Nom"
              {...form.register('nom')}
              error={Boolean(form.formState.errors.nom)}
              helperText={form.formState.errors.nom?.message}
            />
            <Controller
              control={form.control}
              name="typeDocument"
              render={({ field }) => (
                <TextField
                  select
                  label="Type de document"
                  value={field.value}
                  onChange={(event) => field.onChange(event.target.value)}
                  error={Boolean(form.formState.errors.typeDocument)}
                  helperText={form.formState.errors.typeDocument?.message}
                >
                  {TYPE_DOCUMENT_OPTIONS.map((option) => (
                    <MenuItem key={option.value} value={option.value}>{option.label}</MenuItem>
                  ))}
                </TextField>
              )}
            />
            <TextField
              label="Contenu du modèle"
              multiline
              minRows={6}
              {...form.register('contenu')}
              error={Boolean(form.formState.errors.contenu)}
              helperText={
                form.formState.errors.contenu?.message ??
                `Variables disponibles : ${variablesHelp} (remplacées à la génération PDF)`
              }
            />
          </Box>
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2.5, gap: 1 }}>
          <Button onClick={closeDialog}>Annuler</Button>
          <Button type="button" onClick={form.handleSubmit(submit)} variant="contained" disabled={isSaving}>
            {editMode ? 'Enregistrer' : 'Créer'}
          </Button>
        </DialogActions>
      </Dialog>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Supprimer le modèle"
        description={deleteTarget ? `Supprimer définitivement le modèle « ${deleteTarget.nom} » ?` : ''}
        confirmLabel={deleting ? 'Suppression...' : 'Supprimer'}
        danger
        loading={deleting}
        onConfirm={() => { void confirmDelete() }}
        onCancel={() => setDeleteTarget(null)}
      />
    </Stack>
  )
}

export default ModelesPage