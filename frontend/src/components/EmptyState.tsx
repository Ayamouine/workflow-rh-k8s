import type { ReactNode } from 'react'
import { Box, Button, Stack, Typography } from '@mui/material'

const DocumentSearchIcon = () => (
  <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" style={{ flexShrink: 0 }}>
    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
    <path d="M14 2v6h6" />
    <circle cx="11" cy="16" r="2.4" />
    <path d="m13.4 18.4 3 3" />
  </svg>
)

/**
 * État vide uniforme : icône, titre, description, action facultative.
 */
export const EmptyState = ({
  title,
  description,
  actionLabel,
  onAction,
  icon,
}: {
  title: string
  description?: string
  actionLabel?: string
  onAction?: () => void
  icon?: ReactNode
}) => (
  <Stack sx={{ alignItems: 'center', textAlign: 'center', py: { xs: 5, md: 7 }, px: 2 }} spacing={1.5}>
    <Box sx={{
      width: 64,
      height: 64,
      borderRadius: 2.5,
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      bgcolor: 'rgba(11, 74, 139, 0.06)',
      color: 'var(--fsts-blue)',
    }}>
      {icon ? icon : <DocumentSearchIcon />}
    </Box>
    <Box>
      <Typography variant="h6" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)' }}>
        {title}
      </Typography>
      {description ? (
        <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5, maxWidth: 420, mx: 'auto' }}>
          {description}
        </Typography>
      ) : null}
    </Box>
    {actionLabel && onAction ? (
      <Button variant="contained" color="primary" onClick={onAction} sx={{ mt: 1 }}>
        {actionLabel}
      </Button>
    ) : null}
  </Stack>
)

export default EmptyState