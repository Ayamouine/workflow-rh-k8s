import { useEffect, useState } from 'react'
import { Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle, Divider, Paper, Stack, Stepper, Step, StepLabel, TextField, Typography } from '@mui/material'
import { useNavigate, useParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { demandeApi } from '@/api/demandeApi'
import { toApiErrorMessage } from '@/api/http'
import { useAuth } from '@/auth/AuthContext'
import { StatusChip } from '@/components/StatusChip'
import { LoadingState } from '@/components/LoadingState'
import { ConfirmDialog } from '@/components/ConfirmDialog'
import type { DemandeDocumentResponseDTO, HistoriqueDemandeResponseDTO, PieceJustificativeResponseDTO, StatutDemandeDocument } from '@/types/demandes'
import { ACTION_HISTORIQUE_LABELS, isEditableParDemandeur, isFinalDemande, ROLE_LABELS } from '@/utils/referenceData'
import { CHAMPS_PAR_TYPE, formaterDate, formaterHeure } from '@/utils/demandeFormConfig'

const commentaireSchema = z.object({ commentaire: z.string().max(1000).optional() })
const modificationSchema = z.object({ commentaireModification: z.string().min(3).max(1000) })
const rejetSchema = z.object({ motifRejet: z.string().min(3).max(1000) })

const formatTaille = (octets: number) => {
  if (octets < 1024) return `${octets} o`
  if (octets < 1024 * 1024) return `${(octets / 1024).toFixed(1)} Ko`
  return `${(octets / (1024 * 1024)).toFixed(1)} Mo`
}

const circuitLabels = ['Dépôt de la demande', 'Étude (Chef de service)', 'Validation (RH/Direction)', 'Édition du document']

const stepIndexFor = (statut: StatutDemandeDocument | undefined, etapeCourante?: number) => {
  if (statut === 'DOCUMENT_DISPONIBLE' || statut === 'ANNULEE') return 4
  if (statut === 'REJETEE') return (etapeCourante ?? 1) + 1
  if (statut === 'VALIDEE') return 3
  if (statut === 'MODIFICATION_DEMANDEE' || statut === 'EN_ATTENTE') return Math.min(etapeCourante ?? 0, 3)
  if (statut === 'EN_COURS_TRAITEMENT') return Math.min((etapeCourante ?? 0) + 1, 3)
  return Math.min(etapeCourante ?? 0, 3)
}

export const DemandeDetailPage = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const [demande, setDemande] = useState<DemandeDocumentResponseDTO | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [dialog, setDialog] = useState<'take' | 'modify' | 'validate' | 'reject' | null>(null)
  const [confirmCancel, setConfirmCancel] = useState(false)
  const [cancelling, setCancelling] = useState(false)
  const [actionError, setActionError] = useState<string | null>(null)
  const [file, setFile] = useState<File | null>(null)
  const [uploading, setUploading] = useState(false)
  const [generating, setGenerating] = useState(false)
  const [signing, setSigning] = useState(false)
  const [signError, setSignError] = useState<string | null>(null)
  const [uploadError, setUploadError] = useState<string | null>(null)
  const [historique, setHistorique] = useState<HistoriqueDemandeResponseDTO[] | null>(null)
  const [historiqueError, setHistoriqueError] = useState<string | null>(null)
  const [pieces, setPieces] = useState<PieceJustificativeResponseDTO[] | null>(null)
  const [piecesError, setPiecesError] = useState<string | null>(null)
  const [pieceFile, setPieceFile] = useState<File | null>(null)
  const [uploadingPiece, setUploadingPiece] = useState(false)

  const takeForm = useForm({ resolver: zodResolver(commentaireSchema), defaultValues: { commentaire: '' } })
  const modifyForm = useForm({ resolver: zodResolver(modificationSchema), defaultValues: { commentaireModification: '' } })
  const rejectForm = useForm({ resolver: zodResolver(rejetSchema), defaultValues: { motifRejet: '' } })

  const load = async () => {
    if (!id) return
    const response = await demandeApi.getById(Number(id))
    setDemande(response)
    void chargerHistorique(Number(id))
    void chargerPieces(Number(id))
  }

  const chargerPieces = async (demandeId: number) => {
    try {
      setPieces(await demandeApi.listPieces(demandeId))
      setPiecesError(null)
    } catch (caughtError) {
      setPiecesError(caughtError instanceof Error ? caughtError.message : 'Erreur de chargement des pièces justificatives')
      setPieces(null)
    }
  }

  const chargerHistorique = async (demandeId: number) => {
    try {
      setHistorique(await demandeApi.historique(demandeId))
      setHistoriqueError(null)
    } catch (caughtError) {
      setHistoriqueError(caughtError instanceof Error ? caughtError.message : 'Erreur de chargement de l\'historique')
    }
  }

  useEffect(() => {
    void load()
      .catch((caughtError) => setError(caughtError instanceof Error ? caughtError.message : 'Erreur de chargement'))
      .finally(() => setLoading(false))
  }, [id])

  const isOwner = user?.email === demande?.demandeurEmail
  const estEtapeCourante = user?.role != null && user.role === demande?.roleAttendu

  const canCancel = Boolean(demande && isOwner && (demande.statut === 'EN_ATTENTE' || demande.statut === 'MODIFICATION_DEMANDEE'))
  const canTake = Boolean(demande && estEtapeCourante && ['EN_ATTENTE', 'MODIFICATION_DEMANDEE'].includes(demande.statut))
  const canModify = Boolean(demande && estEtapeCourante && !isFinalDemande(demande.statut))
  const canValidate = canModify
  const canReject = canModify
  const canUploadDocument = Boolean(demande && ['RH', 'DIRECTION'].includes(user?.role ?? '') && demande.statut === 'VALIDEE')
  const canDownloadDocument = Boolean(demande && demande.statut === 'DOCUMENT_DISPONIBLE' && (isOwner || ['RH', 'DIRECTION', 'ADMIN'].includes(user?.role ?? '')))
  const canSignCachet = Boolean(demande && demande.statut === 'DOCUMENT_DISPONIBLE' && !demande.signeLe && ['RH', 'DIRECTION'].includes(user?.role ?? ''))
  const canEditOwner = Boolean(demande && isOwner && isEditableParDemandeur(demande.statut, demande.etapeCourante))
  const canNewPiece = Boolean(demande && isOwner && isEditableParDemandeur(demande.statut, demande.etapeCourante))
  const canSeePieces = Boolean(demande && (isOwner || ['ADMIN', 'CHEF_SERVICE', 'RH', 'DIRECTION'].includes(user?.role ?? '')))

  const closeDialogs = () => { setActionError(null); setDialog(null) }
  const openDialog = (next: 'take' | 'modify' | 'validate' | 'reject') => { setActionError(null); setDialog(next) }

  const submitAction = async (action: () => Promise<unknown>) => {
    setActionError(null)
    try {
      await action()
      await load()
      setDialog(null)
    } catch (caughtError) {
      setActionError(toApiErrorMessage(caughtError))
    }
  }

  const handleCancel = async () => {
    if (!demande) return
    setCancelling(true)
    setConfirmCancel(true)
    await submitAction(() => demandeApi.cancel(demande.id))
    setCancelling(false)
    setConfirmCancel(false)
  }

  const handleUpload = async () => {
    if (!demande || !file) return
    setUploading(true); setUploadError(null)
    try { await demandeApi.uploadDocument(demande.id, file); setFile(null); await load() }
    catch (caughtError) { setUploadError(toApiErrorMessage(caughtError)) }
    finally { setUploading(false) }
  }

  const handleGenerate = async () => {
    if (!demande) return
    setGenerating(true); setUploadError(null)
    try { await demandeApi.genererPdf(demande.id); await load() }
    catch (caughtError) { setUploadError(toApiErrorMessage(caughtError)) }
    finally { setGenerating(false) }
  }

  const handleDownload = async () => {
    if (!demande) return
    try {
      const blob = await demandeApi.downloadDocument(demande.id)
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url; link.download = demande.nomFichierDocument ?? 'document.pdf'; link.style.display = 'none'
      document.body.appendChild(link); link.click(); document.body.removeChild(link)
      window.setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch (caughtError) { setError(toApiErrorMessage(caughtError)) }
  }

  const handleSign = async () => {
    if (!demande) return
    setSigning(true); setSignError(null)
    try { await demandeApi.apposerCachet(demande.id); await load() }
    catch (caughtError) { setSignError(toApiErrorMessage(caughtError)) }
    finally { setSigning(false) }
  }

  const triggerPieceDownload = async (urlBlob: string, nomOriginal: string) => {
    const link = document.createElement('a')
    link.href = urlBlob; link.download = nomOriginal; link.style.display = 'none'
    document.body.appendChild(link); link.click(); document.body.removeChild(link)
    window.setTimeout(() => URL.revokeObjectURL(urlBlob), 1000)
  }

  const handleDownloadPiece = async (piece: PieceJustificativeResponseDTO) => {
    if (!demande) return
    try { const blob = await demandeApi.downloadPiece(demande.id, piece.id); triggerPieceDownload(URL.createObjectURL(blob), piece.nomOriginal) }
    catch (caughtError) { setPiecesError(toApiErrorMessage(caughtError)) }
  }

  const handleUploadPiece = async () => {
    if (!demande || !pieceFile) return
    setUploadingPiece(true); setPiecesError(null)
    try { await demandeApi.uploadPiece(demande.id, pieceFile); setPieceFile(null); await chargerPieces(demande.id) }
    catch (caughtError) { setPiecesError(toApiErrorMessage(caughtError)) }
    finally { setUploadingPiece(false) }
  }

  const handleDeletePiece = async (piece: PieceJustificativeResponseDTO) => {
    if (!demande) return
    setPiecesError(null)
    try { await demandeApi.deletePiece(demande.id, piece.id); await chargerPieces(demande.id) }
    catch (caughtError) { setPiecesError(toApiErrorMessage(caughtError)) }
  }

  if (loading) return <LoadingState label="Chargement de la demande..." />
  if (!demande) return <Alert severity="info">Demande introuvable.</Alert>

  const activeStep = stepIndexFor(demande.statut, demande.etapeCourante)

  return (
    <Stack spacing={3}>
      {error ? <Alert severity="error" sx={{ borderRadius: 2 }}>{error}</Alert> : null}
      {actionError ? <Alert severity="error" sx={{ borderRadius: 2 }}>{actionError}</Alert> : null}

      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
        <Stack spacing={2.5}>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', gap: 2, flexWrap: 'wrap', alignItems: 'flex-start' }}>
            <Box>
              <Typography variant="h4" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)' }}>{demande.objet}</Typography>
              <Typography color="text.secondary" sx={{ mt: 0.5, fontSize: '0.8125rem' }}>
                Demande #{demande.id} · déposée le {new Date(demande.submittedAt ?? demande.createdAt).toLocaleDateString('fr-FR')}
              </Typography>
            </Box>
            <StatusChip status={demande.statut} />
          </Box>

          <Typography sx={{ fontSize: '0.9375rem', lineHeight: 1.7 }}>{demande.description || 'Aucune description'}</Typography>

          <Box sx={{ display: 'grid', gap: 1.5, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: '1fr 1fr 1fr' } }}>
            {(CHAMPS_PAR_TYPE[demande.typeDocument] ?? [])
              .filter((champ) => champ.name !== 'description' && champ.name !== 'objet')
              .filter((champ) => demande[champ.name as keyof DemandeDocumentResponseDTO] != null && demande[champ.name as keyof DemandeDocumentResponseDTO] !== '')
              .map((champ) => {
                const brut = demande[champ.name as keyof DemandeDocumentResponseDTO]
                const valeur = champ.kind === 'date' ? formaterDate(String(brut)) : champ.kind === 'time' ? formaterHeure(String(brut)) : String(brut)
                return (
                  <Box key={champ.name}>
                    <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>{champ.label}</Typography>
                    <Typography variant="body2" sx={{ fontWeight: 600 }}>{valeur}</Typography>
                  </Box>
                )
              })}
            {demande.nombreJours != null ? (
              <Box>
                <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Nombre de jours</Typography>
                <Typography variant="body2" sx={{ fontWeight: 600 }}>{demande.nombreJours}</Typography>
              </Box>
            ) : null}
          </Box>

          <Box sx={{ display: 'grid', gap: 1.5, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: '1fr 1fr 1fr' } }}>
            <Box>
              <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Demandeur</Typography>
              <Typography variant="body2" sx={{ fontWeight: 600 }}>{demande.demandeurNomComplet}</Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Traité par</Typography>
              <Typography variant="body2" sx={{ fontWeight: 600 }}>{demande.traiteParEmail || '-'}</Typography>
            </Box>
            {demande.roleAttendu ? (
              <Box>
                <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>Étape actuelle du circuit</Typography>
                <Typography variant="body2" sx={{ fontWeight: 600 }}>
                  {ROLE_LABELS[demande.roleAttendu] ?? demande.roleAttendu}
                </Typography>
              </Box>
            ) : null}
          </Box>

          <Stack direction="row" spacing={1} sx={{ flexWrap: 'wrap' }}>
            {canEditOwner ? <Button variant="contained" onClick={() => navigate(`/demandes/${demande.id}/edit`)}>Modifier</Button> : null}
            {canCancel ? <Button color="warning" variant="outlined" onClick={() => setConfirmCancel(true)}>Annuler</Button> : null}
            {canTake ? <Button variant="outlined" onClick={() => openDialog('take')}>Prendre en charge</Button> : null}
            {canModify ? <Button color="secondary" variant="outlined" onClick={() => openDialog('modify')}>Demander modification</Button> : null}
            {canValidate ? <Button color="success" variant="contained" onClick={() => openDialog('validate')}>Valider</Button> : null}
            {canReject ? <Button color="error" variant="outlined" onClick={() => openDialog('reject')}>Rejeter</Button> : null}
          </Stack>
        </Stack>
      </Paper>

      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
        <Typography variant="overline" sx={{ fontWeight: 700, letterSpacing: '0.08em', color: 'var(--fsts-text-muted)' }} component="div">
          Circuit de traitement
        </Typography>
        <Stepper activeStep={activeStep} alternativeLabel sx={{ mt: 2, '& .MuiStepConnector-line': { borderTopColor: 'var(--fsts-blue-light)' } }}>
          {circuitLabels.map((label) => (
            <Step key={label}>
              <StepLabel sx={{ '& .MuiStepLabel-label': { fontWeight: 600, fontSize: '.8125rem' } }}>{label}</StepLabel>
            </Step>
          ))}
        </Stepper>
      </Paper>

      {canUploadDocument ? (
        <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
          <Stack spacing={2}>
            <Typography variant="h6" sx={{ fontWeight: 700 }}>Déposer le document final</Typography>
            {uploadError ? <Alert severity="error" sx={{ borderRadius: 2 }}>{uploadError}</Alert> : null}
            <Stack direction="row" spacing={1} sx={{ alignItems: 'center', flexWrap: 'wrap', gap: 1 }}>
              <Button variant="contained" disabled={generating} onClick={() => { void handleGenerate() }}>
                {generating ? 'Génération...' : 'Générer le document PDF'}
              </Button>
              <Typography variant="body2" color="text.secondary">
                ou déposer un fichier PDF généré manuellement :
              </Typography>
            </Stack>
            <Box component="label" htmlFor="document-upload">
              <input id="document-upload" type="file" accept="application/pdf" hidden onChange={(event) => setFile(event.target.files?.[0] ?? null)} />
              <Button component="span" variant="outlined">{file ? file.name : 'Choisir un fichier PDF'}</Button>
            </Box>
            <Stack direction="row" spacing={1}>
              <Button variant="contained" color="success" disabled={!file || uploading} onClick={() => { void handleUpload() }}>
                {uploading ? 'Upload…' : 'Déposer le document'}
              </Button>
              {file ? <Button onClick={() => setFile(null)} disabled={uploading}>Annuler</Button> : null}
            </Stack>
          </Stack>
        </Paper>
      ) : null}

      {demande.statut === 'DOCUMENT_DISPONIBLE' && demande.nomFichierDocument ? (
        <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
          <Stack spacing={2}>
            <Typography variant="h6" sx={{ fontWeight: 700 }}>Document</Typography>
            <Typography variant="body2" color="text.secondary">
              {demande.nomFichierDocument}
              {demande.tailleDocument != null ? ` - ${formatTaille(demande.tailleDocument)}` : ''}
              {demande.dateDepotDocument ? ` - déposé le ${new Date(demande.dateDepotDocument).toLocaleString()}` : ''}
            </Typography>
            {demande.signeLe ? (
              <Typography variant="body2" sx={{ color: 'success.main', fontWeight: 700 }}>
                Document signé / cacheté par {demande.signeParNomComplet}
                {demande.signeParRole ? ` (${ROLE_LABELS[demande.signeParRole] ?? demande.signeParRole})` : ''}
                {' le '}{new Date(demande.signeLe).toLocaleString()}
              </Typography>
            ) : null}
            {canDownloadDocument ? (
              <Box><Button variant="contained" onClick={() => { void handleDownload() }}>Télécharger</Button></Box>
            ) : null}
            {canSignCachet ? (
              <Box>
                <Button variant="contained" color="secondary" disabled={signing} onClick={() => { void handleSign() }}
                  title="Appose le cachet numérique officiel sur le document final">
                  {signing ? 'Signature en cours...' : 'Apposer le cachet numérique (signature)'}
                </Button>
              </Box>
            ) : null}
            {signError ? <Alert severity="error" sx={{ borderRadius: 2 }}>{signError}</Alert> : null}
          </Stack>
        </Paper>
      ) : null}

      {canSeePieces ? (
        <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
          <Stack spacing={2}>
            <Typography variant="h6" sx={{ fontWeight: 700 }}>Pièces justificatives</Typography>
            {piecesError ? <Alert severity="error" sx={{ borderRadius: 2 }}>{piecesError}</Alert> : null}
            {canNewPiece ? (
              <Stack spacing={1}>
                <Box component="label" htmlFor="piece-upload">
                  <input id="piece-upload" type="file" accept="application/pdf" hidden onChange={(event) => setPieceFile(event.target.files?.[0] ?? null)} />
                  <Button component="span" variant="outlined" size="small">{pieceFile ? pieceFile.name : 'Choisir un fichier PDF à joindre'}</Button>
                </Box>
                <Stack direction="row" spacing={1}>
                  <Button variant="contained" color="success" size="small" disabled={!pieceFile || uploadingPiece} onClick={() => { void handleUploadPiece() }}>
                    {uploadingPiece ? 'Ajout...' : 'Ajouter la pièce'}
                  </Button>
                  {pieceFile ? <Button size="small" onClick={() => setPieceFile(null)} disabled={uploadingPiece}>Annuler</Button> : null}
                </Stack>
              </Stack>
            ) : null}
            {!piecesError && pieces && pieces.length === 0 ? (
              <Typography variant="body2" color="text.secondary">Aucune pièce justificative.</Typography>
            ) : null}
            {pieces ? (
              <Stack divider={<Divider />} spacing={1}>
                {pieces.map((piece) => (
                  <Box key={piece.id} sx={{ display: 'flex', justifyContent: 'space-between', gap: 2, flexWrap: 'wrap', alignItems: 'center' }}>
                    <Box>
                      <Typography sx={{ fontWeight: 700, fontSize: '0.875rem' }}>{piece.nomOriginal}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        {formatTaille(piece.tailleOctets)} - déposé le {new Date(piece.dateDepot).toLocaleString()}
                      </Typography>
                    </Box>
                    <Stack direction="row" spacing={1}>
                      <Button size="small" onClick={() => { void handleDownloadPiece(piece) }}>Télécharger</Button>
                      {canNewPiece ? <Button size="small" color="error" onClick={() => { void handleDeletePiece(piece) }}>Supprimer</Button> : null}
                    </Stack>
                  </Box>
                ))}
              </Stack>
            ) : null}
          </Stack>
        </Paper>
      ) : null}

      <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 2.5, md: 3.5 } }}>
        <Stack spacing={2}>
          <Typography variant="h6" sx={{ fontWeight: 700 }}>Historique / Activité</Typography>
          {historiqueError ? <Alert severity="error" sx={{ borderRadius: 2 }}>{historiqueError}</Alert> : null}
          {!historiqueError && historique && historique.length === 0 ? (
            <Typography variant="body2" color="text.secondary">Aucune activité enregistrée.</Typography>
          ) : null}
          {historique ? (
            <Stack divider={<Divider />} spacing={2}>
              {historique.map((event) => (
                <Box key={event.id} sx={{ background: 'rgba(237, 241, 247, 0.5)', borderRadius: 2, p: 1.5 }}>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', gap: 2, flexWrap: 'wrap' }}>
                    <Typography sx={{ fontWeight: 700, fontSize: '0.875rem' }}>{ACTION_HISTORIQUE_LABELS[event.action] ?? event.action}</Typography>
                    <Typography variant="body2" color="text.secondary">{new Date(event.createdAt).toLocaleString()}</Typography>
                  </Box>
                  <Typography variant="body2" color="text.secondary">Par {event.acteurNom} ({event.acteurEmail})</Typography>
                  <Stack direction="row" spacing={1} sx={{ alignItems: 'center', mt: 1, flexWrap: 'wrap' }}>
                    {event.ancienStatut ? <StatusChip status={event.ancienStatut} /> : null}
                    {event.ancienStatut && event.nouveauStatut ? <Typography color="text.secondary">→</Typography> : null}
                    {event.nouveauStatut ? <StatusChip status={event.nouveauStatut} /> : null}
                  </Stack>
                  {event.commentaire ? <Typography variant="body2" sx={{ mt: 1, fontStyle: 'italic', color: 'var(--fsts-text-muted)' }}>{event.commentaire}</Typography> : null}
                </Box>
              ))}
            </Stack>
          ) : null}
        </Stack>
      </Paper>

      <Dialog open={dialog === 'take'} onClose={closeDialogs} fullWidth>
        <DialogTitle>Prendre en charge</DialogTitle>
        <DialogContent>
          <Box component="form" id="take-form" onSubmit={takeForm.handleSubmit((values) => submitAction(() => demandeApi.takeInCharge(demande.id, values)))} sx={{ mt: 1 }}>
            <TextField fullWidth label="Commentaire" {...takeForm.register('commentaire')} />
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={closeDialogs}>Fermer</Button><Button type="submit" form="take-form" variant="contained">Confirmer</Button></DialogActions>
      </Dialog>

      <Dialog open={dialog === 'modify'} onClose={closeDialogs} fullWidth>
        <DialogTitle>Demander modification</DialogTitle>
        <DialogContent>
          <Box component="form" id="modify-form" onSubmit={modifyForm.handleSubmit((values) => submitAction(() => demandeApi.requestModification(demande.id, values)))} sx={{ mt: 1 }}>
            <TextField fullWidth multiline minRows={4} label="Commentaire de modification" {...modifyForm.register('commentaireModification')} />
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={closeDialogs}>Fermer</Button><Button type="submit" form="modify-form" variant="contained">Confirmer</Button></DialogActions>
      </Dialog>

      <Dialog open={dialog === 'validate'} onClose={closeDialogs} fullWidth>
        <DialogTitle>Valider</DialogTitle>
        <DialogContent>
          <Box component="form" id="validate-form" onSubmit={takeForm.handleSubmit((values) => submitAction(() => demandeApi.validate(demande.id, values)))} sx={{ mt: 1 }}>
            <TextField fullWidth label="Commentaire" {...takeForm.register('commentaire')} />
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={closeDialogs}>Fermer</Button><Button type="submit" form="validate-form" variant="contained">Confirmer</Button></DialogActions>
      </Dialog>

      <Dialog open={dialog === 'reject'} onClose={closeDialogs} fullWidth>
        <DialogTitle>Rejeter</DialogTitle>
        <DialogContent>
          <Box component="form" id="reject-form" onSubmit={rejectForm.handleSubmit((values) => submitAction(() => demandeApi.reject(demande.id, values)))} sx={{ mt: 1 }}>
            <TextField fullWidth multiline minRows={4} label="Motif de rejet" {...rejectForm.register('motifRejet')} />
          </Box>
        </DialogContent>
        <DialogActions><Button onClick={closeDialogs}>Fermer</Button><Button type="submit" form="reject-form" variant="contained" color="error">Confirmer</Button></DialogActions>
      </Dialog>

      <ConfirmDialog
        open={confirmCancel}
        title="Annuler la demande"
        description="Cette action annule définitivement la demande. Confirmez-vous l'annulation ?"
        confirmLabel={cancelling ? 'Annulation...' : 'Annuler la demande'}
        danger
        loading={cancelling}
        onConfirm={() => { void handleCancel() }}
        onCancel={() => setConfirmCancel(false)}
      />
    </Stack>
  )
}

export default DemandeDetailPage
