import { useEffect, useMemo, useState } from 'react'
import { Controller, useForm } from 'react-hook-form'
import { useNavigate, useParams } from 'react-router-dom'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert, Box, Button, Chip, IconButton, MenuItem, Paper, Stack, Stepper, Step, StepLabel, TextField, Typography } from '@mui/material'
import { demandeApi } from '@/api/demandeApi'
import { AIDE_PAR_TYPE, CHAMPS_PAR_TYPE, TYPE_LABELS, genererObjetAutomatique, formaterDate, formaterHeure, piecesRequises } from '@/utils/demandeFormConfig'
import type { ChampConfig } from '@/utils/demandeFormConfig'
import { TYPE_DOCUMENT_OPTIONS } from '@/utils/referenceData'
import { PageHeader } from '@/components/PageHeader'
import type { CreateDemandeDocumentDTO, UpdateDemandeDocumentDTO } from '@/types/demandes'

const schema = z.object({
  typeDocument: z.enum(['ATTESTATION_TRAVAIL', 'ATTESTATION_SALAIRE', 'CONGE_ANNUEL', 'CONGE_EXCEPTIONNEL', 'CONGE_MALADIE', 'ORDRE_MISSION', 'AUTORISATION_ABSENCE', 'DOCUMENT_ADMINISTRATIF']),
  objet: z.string().max(150).optional().or(z.literal('')),
  description: z.string().max(1000).optional().or(z.literal('')),
  dateDebut: z.string().optional().or(z.literal('')),
  dateFin: z.string().optional().or(z.literal('')),
  motifConge: z.string().max(100).optional().or(z.literal('')),
  dateAbsence: z.string().optional().or(z.literal('')),
  heureDebut: z.string().optional().or(z.literal('')),
  heureFin: z.string().optional().or(z.literal('')),
  destination: z.string().max(150).optional().or(z.literal('')),
  dateDepart: z.string().optional().or(z.literal('')),
  dateRetour: z.string().optional().or(z.literal('')),
  objetMission: z.string().max(500).optional().or(z.literal('')),
  moyenTransport: z.string().max(150).optional().or(z.literal('')),
  nombreExemplaires: z.union([z.literal(''), z.number().int().min(1).max(10)]).optional(),
  motifDemande: z.string().max(500).optional().or(z.literal('')),
  periodeConcernee: z.string().optional().or(z.literal('')),
  natureDocument: z.string().max(200).optional().or(z.literal('')),
  observation: z.string().max(1000).optional().or(z.literal('')),
}).superRefine((values, ctx) => {
  const ajoute = (path: string, message: string) => ctx.addIssue({ code: z.ZodIssueCode.custom, path: [path], message })
  const obligatoire = (path: string, label: string) => {
    if (!values[path as keyof FormValues]) ajoute(path, `${label} est obligatoire`)
  }

  switch (values.typeDocument) {
    case 'CONGE_ANNUEL':
    case 'CONGE_EXCEPTIONNEL':
    case 'CONGE_MALADIE': {
      obligatoire('dateDebut', 'La date de début')
      obligatoire('dateFin', 'La date de fin')
      if (values.dateDebut && values.dateFin && values.dateFin < values.dateDebut) ajoute('dateFin', 'La date de fin doit être postérieure ou égale à la date de début')
      if (values.typeDocument === 'CONGE_EXCEPTIONNEL') obligatoire('motifConge', 'Le motif du congé')
      break
    }
    case 'ORDRE_MISSION': {
      obligatoire('destination', 'La destination')
      obligatoire('dateDepart', 'La date de départ')
      obligatoire('dateRetour', 'La date de retour')
      obligatoire('objetMission', "L'objet de la mission")
      if (values.dateDepart && values.dateRetour && values.dateRetour < values.dateDepart) ajoute('dateRetour', 'La date de retour doit être postérieure ou égale à la date de départ')
      break
    }
    case 'AUTORISATION_ABSENCE': {
      obligatoire('dateAbsence', "La date d'absence")
      obligatoire('heureDebut', "L'heure de début")
      obligatoire('heureFin', "L'heure de fin")
      obligatoire('motifDemande', "Le motif de l'absence")
      if (values.heureDebut && values.heureFin && values.heureFin <= values.heureDebut) ajoute('heureFin', "L'heure de fin doit être postérieure à l'heure de début")
      break
    }
    case 'ATTESTATION_TRAVAIL':
    case 'ATTESTATION_SALAIRE':
      obligatoire('motifDemande', 'Le motif de la demande')
      break
    case 'DOCUMENT_ADMINISTRATIF':
      obligatoire('natureDocument', 'La nature du document')
      obligatoire('objet', 'Le motif de la demande')
      break
    default:
      break
  }
})

type FormValues = z.infer<typeof schema>

const afficherValeur = (champ: ChampConfig, valeur: unknown): string => {
  if (champ.kind === 'date') return formaterDate(valeur as string)
  if (champ.kind === 'time') return formaterHeure(valeur as string)
  return valeur === undefined || valeur === '' || valeur === null ? '' : String(valeur)
}

const MAX_PIECE_SIZE = 2 * 1024 * 1024

export const DemandeFormPage = ({ mode }: { mode: 'create' | 'edit' }) => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [etape, setEtape] = useState(0)
  const [error, setError] = useState<string | null>(null)
  const [erreurFichier, setErreurFichier] = useState<string | null>(null)
  const [loading, setLoading] = useState(mode === 'edit')
  const [submitting, setSubmitting] = useState(false)
  const [files, setFiles] = useState<File[]>([])

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      typeDocument: 'ATTESTATION_TRAVAIL', objet: '', description: '', dateDebut: '', dateFin: '',
      motifConge: '', dateAbsence: '', heureDebut: '', heureFin: '', destination: '', dateDepart: '',
      dateRetour: '', objetMission: '', moyenTransport: '', nombreExemplaires: '', motifDemande: '',
      periodeConcernee: '', natureDocument: '', observation: '',
    },
  })
  const valeurs = form.watch()
  const typeDocument = valeurs.typeDocument
  const champs = useMemo(() => CHAMPS_PAR_TYPE[typeDocument] ?? [], [typeDocument])
  const objetAuto = useMemo(() => genererObjetAutomatique(typeDocument, valeurs), [typeDocument, valeurs])
  const piecesObligatoires = piecesRequises(typeDocument)

  const errorDe = (name: string) => (form.formState.errors as Record<string, { message?: string }>)[name]?.message

  const rendreChamp = (champ: ChampConfig) => {
    const erreur = errorDe(champ.name)
    const commun = { label: champ.label, fullWidth: true, disabled: mode === 'edit' && champ.readOnlyInEdit, error: Boolean(erreur), helperText: erreur ?? champ.helper ?? ' ' }

    if (champ.kind === 'date' || champ.kind === 'time') {
      return <Controller key={champ.name} name={champ.name as keyof FormValues} control={form.control} render={({ field }) => <TextField {...field} type={champ.kind} slotProps={{ inputLabel: { shrink: true } }} {...commun} />} />
    }
    if (champ.kind === 'number') {
      return <Controller key={champ.name} name={champ.name as keyof FormValues} control={form.control} render={({ field }) => <TextField {...field} type="number" slotProps={{ htmlInput: { min: champ.min, max: champ.max } }} onChange={(event) => field.onChange(event.target.value === '' ? '' : Number(event.target.value))} {...commun} />} />
    }
    if (champ.kind === 'select') {
      return <Controller key={champ.name} name={champ.name as keyof FormValues} control={form.control} render={({ field }) => <TextField select {...field} {...commun}><MenuItem value="">Aucun</MenuItem>{champ.options?.map((option) => <MenuItem key={option.value} value={option.value}>{option.label}</MenuItem>)}</TextField>} />
    }
    if (champ.kind === 'textarea') return <TextField key={champ.name} multiline minRows={3} {...form.register(champ.name as keyof FormValues)} {...commun} />
    return <TextField key={champ.name} {...form.register(champ.name as keyof FormValues)} {...commun} />
  }

  const etapeSuivante = async () => {
    setError(null)
    let ok = true
    if (etape === 1) ok = await form.trigger(champs.map((c) => c.name) as (keyof FormValues)[])
    if (etape === 2) {
      ok = !piecesObligatoires || files.length > 0
      if (!ok) setError('Le certificat médical (PDF) est obligatoire pour un congé maladie.')
    }
    if (ok) setEtape((current) => current + 1)
  }

  const ajouterFichiers = (selection: FileList | null) => {
    setErreurFichier(null)
    if (!selection) return
    const valides: File[] = []
    for (const fichier of Array.from(selection)) {
      if (fichier.type !== 'application/pdf') { setErreurFichier(`« ${fichier.name} » doit être un fichier PDF.`); continue }
      if (fichier.size > MAX_PIECE_SIZE) { setErreurFichier(`« ${fichier.name} » dépasse la taille maximale de 2 Mo.`); continue }
      valides.push(fichier)
    }
    setFiles((current) => [...current, ...valides])
  }

  const toNombreExemplaires = (value: FormValues['nombreExemplaires'], defaut?: number): number | undefined => {
    const nombre = typeof value === 'number' ? value : Number(value)
    return Number.isFinite(nombre) && nombre >= 1 ? nombre : defaut
  }

  const construirePayload = (values: FormValues): CreateDemandeDocumentDTO => {
    const avecExemplaires = ['ATTESTATION_TRAVAIL', 'ATTESTATION_SALAIRE', 'DOCUMENT_ADMINISTRATIF'].includes(values.typeDocument)
    const payload: CreateDemandeDocumentDTO = {
      typeDocument: values.typeDocument, description: values.description || undefined, dateDebut: values.dateDebut || undefined,
      dateFin: values.dateFin || undefined, motifConge: values.motifConge || undefined, dateAbsence: values.dateAbsence || undefined,
      heureDebut: values.heureDebut || undefined, heureFin: values.heureFin || undefined, destination: values.destination || undefined,
      dateDepart: values.dateDepart || undefined, dateRetour: values.dateRetour || undefined, objetMission: values.objetMission || undefined,
      moyenTransport: values.moyenTransport || undefined, motifDemande: values.motifDemande || undefined,
      periodeConcernee: values.periodeConcernee || undefined, natureDocument: values.natureDocument || undefined,
      observation: values.observation || undefined,
    }
    if (avecExemplaires) payload.nombreExemplaires = toNombreExemplaires(values.nombreExemplaires, 1)
    if (values.typeDocument === 'DOCUMENT_ADMINISTRATIF') payload.objet = values.objet
    return payload
  }

  const onSubmit = async (values: FormValues) => {
    setError(null); setSubmitting(true)
    try {
      if (mode === 'create') {
        const payload = construirePayload(values)
        const created = files.length > 0 ? await demandeApi.createAvecPieces(payload, files) : await demandeApi.create(payload)
        navigate(`/demandes/${created.id}`)
        return
      }
      if (!id) return
      const payload: UpdateDemandeDocumentDTO = {
        objet: genererObjetAutomatique(values.typeDocument, values) || values.objet || ' ', description: values.description || undefined,
        motifConge: values.motifConge || undefined, dateAbsence: values.dateAbsence || undefined, heureDebut: values.heureDebut || undefined,
        heureFin: values.heureFin || undefined, destination: values.destination || undefined, objetMission: values.objetMission || undefined,
        moyenTransport: values.moyenTransport || undefined, motifDemande: values.motifDemande || undefined,
        periodeConcernee: values.periodeConcernee || undefined, natureDocument: values.natureDocument || undefined,
        observation: values.observation || undefined,
      }
      if (['ATTESTATION_TRAVAIL', 'ATTESTATION_SALAIRE', 'DOCUMENT_ADMINISTRATIF'].includes(values.typeDocument)) payload.nombreExemplaires = toNombreExemplaires(values.nombreExemplaires, 1)
      const updated = await demandeApi.update(Number(id), payload)
      navigate(`/demandes/${updated.id}`)
    } catch (caughtError) {
      setError(caughtError instanceof Error ? caughtError.message : 'Erreur de sauvegarde')
    } finally { setSubmitting(false) }
  }

  const chargerDemande = async () => {
    if (mode === 'edit' && id) {
      const demande = await demandeApi.getById(Number(id))
      form.reset({
        typeDocument: demande.typeDocument, objet: demande.objet ?? '', description: demande.description ?? '',
        dateDebut: demande.dateDebut ?? '', dateFin: demande.dateFin ?? '', motifConge: demande.motifConge ?? '',
        dateAbsence: demande.dateAbsence ?? '', heureDebut: demande.heureDebut ?? '', heureFin: demande.heureFin ?? '',
        destination: demande.destination ?? '', dateDepart: demande.dateDepart ?? '', dateRetour: demande.dateRetour ?? '',
        objetMission: demande.objetMission ?? '', moyenTransport: demande.moyenTransport ?? '',
        nombreExemplaires: demande.nombreExemplaires ?? '', motifDemande: demande.motifDemande ?? '',
        periodeConcernee: demande.periodeConcernee ?? '', natureDocument: demande.natureDocument ?? '',
        observation: demande.observation ?? '',
      })
    }
  }

  useEffect(() => {
    if (mode === 'edit' && id) void chargerDemande().catch((caughtError) => setError(caughtError instanceof Error ? caughtError.message : 'Erreur de chargement')).finally(() => setLoading(false))
  }, [form, id, mode])

  const boutonsNavigation = (
    <>
      {etape > 0 ? <Button variant="text" disabled={submitting} onClick={() => setEtape((current) => current - 1)}>Retour</Button>
        : <Button variant="text" onClick={() => navigate(mode === 'edit' && id ? `/demandes/${id}` : '/demandes')}>Annuler</Button>}
      {etape < 3 ? <Button variant="contained" onClick={() => void etapeSuivante()}>Suivant</Button>
        : <Button type="submit" variant="contained" size="large" disabled={submitting} sx={{ px: 4 }}>{submitting ? 'Enregistrement…' : mode === 'create' ? 'Soumettre la demande' : 'Enregistrer'}</Button>}
    </>
  )

  return (
    <Stack spacing={3}>
      <PageHeader title={mode === 'create' ? 'Nouvelle demande' : 'Modifier demande'} subtitle="Un formulaire adapté au type de document demandé." />

      {loading ? <Typography color="text.secondary">Chargement de la demande...</Typography> : (
        <>
          <Stepper activeStep={etape} sx={{ maxWidth: 640 }}>
            {['Type de demande', 'Détails', 'Pièces justificatives', 'Résumé'].map((label) => (
              <Step key={label}><StepLabel>{label}</StepLabel></Step>
            ))}
          </Stepper>

          <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', lg: '1.2fr 0.8fr' }, alignItems: 'start' }}>
            <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
              <Box component="form" onSubmit={form.handleSubmit(onSubmit)} sx={{ display: 'grid', gap: 2.5 }}>
                {error ? <Alert severity="error" sx={{ borderRadius: 2 }}>{error}</Alert> : null}

                {etape === 0 && (
                  <Stack spacing={2}>
                    <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>Type de document</Typography>
                    <Controller name="typeDocument" control={form.control} render={({ field }) => (
                      <TextField select label="Type document" {...field} disabled={mode === 'edit'}>
                        {TYPE_DOCUMENT_OPTIONS.map((item) => <MenuItem key={item.value} value={item.value}>{item.label}</MenuItem>)}
                      </TextField>
                    )} />
                    <Alert severity="info" variant="outlined" sx={{ borderRadius: 2 }}>{AIDE_PAR_TYPE[typeDocument]}</Alert>
                  </Stack>
                )}

                {etape === 1 && (
                  <Stack spacing={2.5}>
                    <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>Informations pour « {TYPE_LABELS[typeDocument]} »</Typography>
                    {champs.map(rendreChamp)}
                    {['CONGE_ANNUEL', 'CONGE_EXCEPTIONNEL', 'CONGE_MALADIE', 'ORDRE_MISSION', 'AUTORISATION_ABSENCE', 'ATTESTATION_TRAVAIL', 'ATTESTATION_SALAIRE'].includes(typeDocument) && (
                      <Alert severity="info" variant="outlined" sx={{ borderRadius: 2 }}>
                        L'objet de la demande sera généré automatiquement : <strong>{objetAuto}</strong>
                      </Alert>
                    )}
                  </Stack>
                )}

                {etape === 2 && (
                  <Stack spacing={2}>
                    <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>Pièces justificatives</Typography>
                    <Typography variant="body2" color="text.secondary">
                      PDF uniquement, 2 Mo maximum par fichier{piecesObligatoires ? ' (obligatoire pour un congé maladie).' : ' (optionnel).'}
                    </Typography>
                    <input id="fichiers-pieces" type="file" accept="application/pdf" multiple hidden onChange={(event) => ajouterFichiers(event.target.files)} />
                    <label htmlFor="fichiers-pieces">
                      <Button component="span" variant="outlined" disabled={mode === 'edit'}>Ajouter des pièces (PDF)</Button>
                    </label>
                    {erreurFichier ? <Alert severity="error" sx={{ borderRadius: 2 }}>{erreurFichier}</Alert> : null}
                    {files.length > 0 ? (
                      <Stack spacing={1}>
                        {files.map((fichier, index) => (
                          <Paper key={`${fichier.name}-${index}`} variant="outlined" sx={{ p: 1.5, display: 'flex', alignItems: 'center', gap: 1, borderRadius: 2 }}>
                            <Typography variant="body2" sx={{ flex: 1, fontSize: '0.8125rem' }}>{fichier.name}</Typography>
                            <Chip label={`${(fichier.size / 1024).toFixed(0)} Ko`} size="small" />
                            <IconButton size="small" aria-label={`Retirer ${fichier.name}`} onClick={() => setFiles((current) => current.filter((_, i) => i !== index))}>✕</IconButton>
                          </Paper>
                        ))}
                      </Stack>
                    ) : <Typography variant="body2" color="text.secondary">Aucun fichier sélectionné.</Typography>}
                    {mode === 'edit' && <Alert severity="info" variant="outlined" sx={{ borderRadius: 2 }}>Les pièces justificatives se gèrent depuis la page de détail de la demande.</Alert>}
                  </Stack>
                )}

                {etape === 3 && (
                  <Stack spacing={2}>
                    <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>Résumé de votre demande</Typography>
                    <Box sx={{ display: 'grid', gap: 1.5 }}>
                      <Box>
                        <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Type de document</Typography>
                        <Typography variant="body2" sx={{ fontWeight: 600 }}>{TYPE_LABELS[typeDocument]}</Typography>
                      </Box>
                      <Box>
                        <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Objet</Typography>
                        <Typography variant="body2" sx={{ fontWeight: 600 }}>{objetAuto || '—'}</Typography>
                      </Box>
                      {champs.map((champ) => {
                        const affiche = afficherValeur(champ, valeurs[champ.name as keyof FormValues])
                        if (['dateDebut', 'dateFin', 'dateDepart', 'dateRetour'].includes(champ.name)) return null
                        if (champ.name === 'objet' && typeDocument !== 'DOCUMENT_ADMINISTRATIF') return null
                        if (!affiche) return null
                        return <Box key={champ.name}><Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>{champ.label}</Typography><Typography variant="body2">{affiche}</Typography></Box>
                      })}
                      <Box>
                        <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Pièces justificatives</Typography>
                        <Typography variant="body2" sx={{ fontWeight: 600 }}>{files.length > 0 ? files.map((f) => f.name).join(', ') : 'Aucune'}</Typography>
                      </Box>
                    </Box>
                    <Typography variant="caption" color="text.secondary">Votre demande sera transmise au circuit de validation après enregistrement.</Typography>
                  </Stack>
                )}

                <Stack direction="row" spacing={2} sx={{ justifyContent: 'flex-end' }}>{boutonsNavigation}</Stack>
              </Box>
            </Paper>

            <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
              <Typography variant="overline" sx={{ fontWeight: 700, letterSpacing: '0.08em', color: 'var(--fsts-text-muted)' }} component="div">Aperçu en direct</Typography>
              <Stack spacing={1.5} sx={{ mt: 1.5 }}>
                <Box>
                  <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Type de document</Typography>
                  <Typography variant="body2" sx={{ fontWeight: 600 }}>{TYPE_LABELS[typeDocument]}</Typography>
                </Box>
                <Box>
                  <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Objet (généré automatiquement)</Typography>
                  <Typography variant="body2" sx={{ fontWeight: 600 }}>{objetAuto || '—'}</Typography>
                </Box>
                <Typography variant="caption" color="text.secondary" sx={{ mt: 1 }}>
                  Les pièces justificatives PDF sont déposées à la création et restent modifiables tant que la demande est en attente.
                </Typography>
              </Stack>
            </Paper>
          </Box>
        </>
      )}
    </Stack>
  )
}

export default DemandeFormPage
