import type { ReactNode } from 'react'
import { Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle, CircularProgress } from '@mui/material'

/**
 * Boîte de confirmation uniforme — remplace window.confirm() / window.alert().
 */
export const ConfirmDialog = ({
  open,
  title,
  description,
  confirmLabel = 'Confirmer',
  cancelLabel = 'Annuler',
  danger = false,
  loading = false,
  icon,
  onConfirm,
  onCancel,
}: {
  open: boolean
  title: string
  description?: ReactNode
  confirmLabel?: string
  cancelLabel?: string
  danger?: boolean
  loading?: boolean
  icon?: ReactNode
  onConfirm: () => void
  onCancel: () => void
}) => (
  <Dialog open={open} onClose={loading ? undefined : onCancel} aria-labelledby="confirm-dialog-title" maxWidth="xs" fullWidth>
    {icon ? <DialogTitle sx={{ pb: 0 }}>{icon}</DialogTitle> : null}
    <DialogTitle id="confirm-dialog-title" sx={{ pt: icon ? 1 : undefined }}>
      {title}
    </DialogTitle>
    {description ? <DialogContent><DialogContentText>{description}</DialogContentText></DialogContent> : null}
    <DialogActions sx={{ px: 3, pb: 2.5, gap: 1 }}>
      <Button onClick={onCancel} disabled={loading} variant="outlined" color="inherit">
        {cancelLabel}
      </Button>
      <Button onClick={onConfirm} disabled={loading} variant="contained" color={danger ? 'error' : 'primary'}>
        {loading ? <CircularProgress size={18} color="inherit" sx={{ mr: 1 }} /> : null}
        {confirmLabel}
      </Button>
    </DialogActions>
  </Dialog>
)

export default ConfirmDialog