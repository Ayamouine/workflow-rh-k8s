import { useEffect, useState } from 'react'
import { Controller, useForm, type UseFormReturn } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import {
  Alert,
  Box,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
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
import { roleApi } from '@/api/roleApi'
import { userApi } from '@/api/userApi'
import { ROLE_LABELS } from '@/utils/referenceData'
import { toApiErrorMessage } from '@/api/http'
import { PageHeader } from '@/components/PageHeader'
import { RoleBadge } from '@/components/RoleBadge'
import { ConfirmDialog } from '@/components/ConfirmDialog'
import type { CreateUserDTO, RoleResponseDTO, UpdateUserDTO, UserProfileDTO, UserResponseDTO } from '@/types/users'
import type { PageResponseDTO } from '@/types/api'

const EMPTY_PROFILE: ProfileForm = {
  telephone: '',
  cin: '',
  etablissement: '',
}

const profileSchema = {
  telephone: z.string().max(30).optional().or(z.literal('')),
  cin: z.string().max(20).optional().or(z.literal('')),
  etablissement: z.string().max(200).optional().or(z.literal('')),
}

const createSchema = z.object({
  firstName: z.string().min(2).max(100),
  lastName: z.string().min(2).max(100),
  email: z.string().email(),
  password: z.string().min(6),
  roleId: z.number().int().positive(),
  ...profileSchema,
})

const updateSchema = z.object({
  firstName: z.string().min(2).max(100).optional().or(z.literal('')),
  lastName: z.string().min(2).max(100).optional().or(z.literal('')),
  email: z.string().email().optional().or(z.literal('')),
  password: z.string().min(6).optional().or(z.literal('')),
  roleId: z.number().int().positive().optional(),
  ...profileSchema,
})

type ProfileForm = {
  telephone?: string
  cin?: string
  etablissement?: string
}

type CreateForm = z.infer<typeof createSchema>
type UpdateForm = z.infer<typeof updateSchema>

const emptyCreateValues: CreateForm = { ...EMPTY_PROFILE, firstName: '', lastName: '', email: '', password: '', roleId: 0 }

/** Construit l'objet profil envoyé au backend (uniquement les champs non vides). */
const PROFILE_FIELDS = ['telephone', 'cin', 'etablissement'] as const

const toProfilePayload = (values: ProfileForm): UserProfileDTO | undefined => {
  const entries = PROFILE_FIELDS
    .map((key) => [key, values[key]] as const)
    .filter(([, value]) => value != null && String(value).trim() !== '')
  if (entries.length === 0) {
    return undefined
  }
  return Object.fromEntries(entries) as UserProfileDTO
}

export const UsersPage = () => {
  const [result, setResult] = useState<PageResponseDTO<UserResponseDTO> | null>(null)
  const [roles, setRoles] = useState<RoleResponseDTO[]>([])
  const [selectedUser, setSelectedUser] = useState<UserResponseDTO | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [editMode, setEditMode] = useState(false)
  const [isSaving, setIsSaving] = useState(false)
  const [deleteTarget, setDeleteTarget] = useState<UserResponseDTO | null>(null)
  const [deleting, setDeleting] = useState(false)
  const [recherche, setRecherche] = useState('')
  const [roleFilter, setRoleFilter] = useState('')
  const [row, setRow] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)

  const createForm = useForm<CreateForm>({ resolver: zodResolver(createSchema) as never, defaultValues: emptyCreateValues })
  const updateForm = useForm<UpdateForm>({ resolver: zodResolver(updateSchema) as never, defaultValues: { ...EMPTY_PROFILE, firstName: '', lastName: '', email: '', password: '', roleId: undefined } })

  const loadData = async () => {
    try {
      setError(null)
      const [roleResponse, userResponse] = await Promise.all([
        roleApi.list(),
        userApi.recherche({
          recherche: recherche.trim() || undefined,
          role: roleFilter || undefined,
          page: row,
          size: rowsPerPage,
        }),
      ])
      setRoles(roleResponse ?? [])
      setResult(userResponse)
    } catch (caughtError) {
      setError(caughtError instanceof Error ? caughtError.message : 'Erreur de chargement des utilisateurs')
    }
  }

  useEffect(() => {
    void loadData()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [row, rowsPerPage, roleFilter])

  useEffect(() => {
    if (!editMode && roles.length > 0) {
      createForm.setValue('roleId', roles[0].id, { shouldValidate: true })
    }
  }, [createForm, editMode, roles])

  const submitRecherche = () => {
    if (row !== 0) {
      setRow(0)
    } else {
      void loadData()
    }
  }

  const openCreate = () => {
    setEditMode(false)
    setSelectedUser(null)
    setError(null)
    createForm.reset({ ...emptyCreateValues, roleId: roles[0]?.id ?? 0 })
    setDialogOpen(true)
  }

  const openEdit = (user: UserResponseDTO) => {
    setEditMode(true)
    setSelectedUser(user)
    setError(null)
    const profile = user.profile ?? {}
    updateForm.reset({
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email,
      password: '',
      roleId: roles.find((role) => role.name === user.role)?.id,
      telephone: profile.telephone ?? '',
      cin: profile.cin ?? '',
      etablissement: profile.etablissement ?? '',
    })
    setDialogOpen(true)
  }

  const closeDialog = () => {
    setDialogOpen(false)
    setSelectedUser(null)
  }

  const submitCreate = async (values: CreateForm) => {
    setIsSaving(true)
    setError(null)

    try {
      const profile = toProfilePayload(values)
      const payload: CreateUserDTO = {
        firstName: values.firstName,
        lastName: values.lastName,
        email: values.email,
        password: values.password,
        roleId: values.roleId,
        ...(profile ? { profile } : {}),
      }
      await userApi.create(payload)
      closeDialog()
      await loadData()
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    } finally {
      setIsSaving(false)
    }
  }

  const submitUpdate = async (values: UpdateForm) => {
    if (!selectedUser) {
      return
    }

    setIsSaving(true)
    setError(null)

    try {
      const profile = toProfilePayload(values)
      const payload: UpdateUserDTO = {
        firstName: values.firstName || undefined,
        lastName: values.lastName || undefined,
        email: values.email || undefined,
        password: values.password || undefined,
        roleId: values.roleId && !Number.isNaN(values.roleId) ? values.roleId : undefined,
        ...(profile ? { profile } : {}),
      }

      await userApi.update(selectedUser.id, payload)
      closeDialog()
      await loadData()
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    } finally {
      setIsSaving(false)
    }
  }

  const confirmDelete = async () => {
    if (!deleteTarget) {
      return
    }
    setDeleting(true)
    setError(null)
    try {
      await userApi.remove(deleteTarget.id)
      setDeleteTarget(null)
      await loadData()
    } catch (caughtError) {
      setError(toApiErrorMessage(caughtError))
    } finally {
      setDeleting(false)
    }
  }

  return (
    <Stack spacing={3}>
      <PageHeader
        title="Gestion des utilisateurs"
        subtitle="CRUD complet pour les comptes ADMIN."
        actions={
          <Button variant="contained" onClick={openCreate} size="large" sx={{ px: 3 }}>
            Nouvel utilisateur
          </Button>
        }
      />

      {error ? <Alert severity="error">{error}</Alert> : null}

      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2, md: 2.5 } }}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ alignItems: { xs: 'stretch', md: 'center' } }}>
          <TextField
            label="Rechercher"
            placeholder="Nom, prénom ou email"
            value={recherche}
            onChange={(event) => setRecherche(event.target.value)}
            onKeyDown={(event) => { if (event.key === 'Enter') submitRecherche() }}
            fullWidth
          />
          <TextField select label="Rôle" value={roleFilter} onChange={(event) => setRoleFilter(event.target.value)} sx={{ minWidth: { md: 250 } }}>
            <MenuItem value="">Tous</MenuItem>
            {roles.map((role) => (
              <MenuItem key={role.id} value={role.name}>{role.name} - {ROLE_LABELS[role.name]}</MenuItem>
            ))}
          </TextField>
          <Button variant="contained" onClick={submitRecherche} sx={{ px: 3 }}>Rechercher</Button>
        </Stack>
      </Paper>

      <TableContainer component={Paper} className="glass-panel" elevation={0}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Nom</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Rôle</TableCell>
              <TableCell>Actif</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {(result?.content ?? []).map((user) => (
              <TableRow key={user.id} hover>
                <TableCell sx={{ fontWeight: 500, whiteSpace: 'nowrap' }}>{user.firstName} {user.lastName}</TableCell>
                <TableCell>{user.email}</TableCell>
                <TableCell><RoleBadge role={user.role} /></TableCell>
                <TableCell>
                  <Typography variant="body2" sx={{ fontWeight: 600, color: user.active ? 'var(--fsts-success)' : 'var(--fsts-text-muted)' }}>
                    {user.active ? 'Oui' : 'Non'}
                  </Typography>
                </TableCell>
                <TableCell align="right">
                  <Stack direction="row" spacing={1} sx={{ justifyContent: 'flex-end' }}>
                    <Button size="small" onClick={() => openEdit(user)}>Modifier</Button>
                    <Button size="small" color="error" variant="outlined" onClick={() => setDeleteTarget(user)}>Supprimer</Button>
                  </Stack>
                </TableCell>
              </TableRow>
            ))}
            {(result?.content ?? []).length === 0 ? (
              <TableRow>
                <TableCell colSpan={5} align="center">
                  <Typography color="text.secondary">Aucun utilisateur ne correspond aux critères.</Typography>
                </TableCell>
              </TableRow>
            ) : null}
          </TableBody>
        </Table>
        <TablePagination
          component="div"
          count={result?.totalElements ?? 0}
          page={result && result.totalPages > 0 ? Math.min(row, result.totalPages - 1) : 0}
          onPageChange={(_event, newPage) => setRow(newPage)}
          rowsPerPage={rowsPerPage}
          onRowsPerPageChange={(event) => setRowsPerPage(parseInt(event.target.value, 10))}
          rowsPerPageOptions={[10, 25, 50]}
          labelRowsPerPage="Lignes par page"
          labelDisplayedRows={({ from, to, count }) => `${from}–${to} sur ${count}`}
        />
      </TableContainer>

      <Dialog open={dialogOpen} onClose={closeDialog} fullWidth maxWidth="sm">
        <DialogTitle>{editMode ? 'Modifier utilisateur' : 'Créer un utilisateur'}</DialogTitle>
        <DialogContent>
          {!editMode ? (
            <Box component="form" id="create-user-form" onSubmit={createForm.handleSubmit(submitCreate)} sx={{ display: 'grid', gap: 2, mt: 1 }}>
              <TextField label="Prénom" {...createForm.register('firstName')} error={Boolean(createForm.formState.errors.firstName)} helperText={createForm.formState.errors.firstName?.message} />
              <TextField label="Nom" {...createForm.register('lastName')} error={Boolean(createForm.formState.errors.lastName)} helperText={createForm.formState.errors.lastName?.message} />
              <TextField label="Email" {...createForm.register('email')} error={Boolean(createForm.formState.errors.email)} helperText={createForm.formState.errors.email?.message} />
              <TextField label="Mot de passe" type="password" {...createForm.register('password')} error={Boolean(createForm.formState.errors.password)} helperText={createForm.formState.errors.password?.message} />
              <Controller
                control={createForm.control}
                name="roleId"
                render={({ field }) => (
                  <TextField select label="Rôle" value={field.value} onChange={(event) => field.onChange(Number(event.target.value))} error={Boolean(createForm.formState.errors.roleId)} helperText={createForm.formState.errors.roleId?.message}>
                    {roles.map((role) => (
                      <MenuItem key={role.id} value={role.id}>
                        {role.name} - {ROLE_LABELS[role.name]}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
              <Divider sx={{ my: 1 }}>
                <Typography variant="caption" color="text.secondary">Informations profil (optionnelles)</Typography>
              </Divider>
              <ProfileFields form={createForm} />
            </Box>
          ) : (
            <Box component="form" id="update-user-form" onSubmit={updateForm.handleSubmit(submitUpdate)} sx={{ display: 'grid', gap: 2, mt: 1 }}>
              <TextField label="Prénom" {...updateForm.register('firstName')} />
              <TextField label="Nom" {...updateForm.register('lastName')} />
              <TextField label="Email" {...updateForm.register('email')} />
              <TextField label="Mot de passe" type="password" {...updateForm.register('password')} />
              <Controller
                control={updateForm.control}
                name="roleId"
                render={({ field }) => (
                  <TextField select label="Rôle" value={field.value ?? ''} onChange={(event) => field.onChange(event.target.value === '' ? undefined : Number(event.target.value))}>
                    <MenuItem value="">Conserver</MenuItem>
                    {roles.map((role) => (
                      <MenuItem key={role.id} value={role.id}>
                        {role.name} - {ROLE_LABELS[role.name]}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
              <Divider sx={{ my: 1 }}>
                <Typography variant="caption" color="text.secondary">Informations profil (optionnelles)</Typography>
              </Divider>
              <ProfileFields form={updateForm} />
            </Box>
          )}
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2.5, gap: 1 }}>
          <Button onClick={closeDialog}>Annuler</Button>
          {!editMode ? (
            <Button type="button" onClick={createForm.handleSubmit(submitCreate)} variant="contained" disabled={isSaving || roles.length === 0}>Créer</Button>
          ) : (
            <Button type="button" onClick={updateForm.handleSubmit(submitUpdate)} variant="contained" disabled={isSaving}>Enregistrer</Button>
          )}
        </DialogActions>
      </Dialog>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Supprimer l'utilisateur"
        description={deleteTarget ? `Voulez-vous vraiment supprimer l'utilisateur ${deleteTarget.firstName} ${deleteTarget.lastName} (${deleteTarget.email}) ?` : ''}
        confirmLabel={deleting ? 'Suppression...' : 'Supprimer'}
        danger
        loading={deleting}
        onConfirm={() => { void confirmDelete() }}
        onCancel={() => setDeleteTarget(null)}
      />
    </Stack>
  )
}

const ProfileFields = ({ form }: { form: UseFormReturn<CreateForm> | UseFormReturn<UpdateForm> }) => (
  <>
    <TextField label="CIN" {...form.register('cin')} />
    <TextField label="Téléphone" {...form.register('telephone')} />
    <TextField label="Établissement" {...form.register('etablissement')} />
  </>
)

export default UsersPage