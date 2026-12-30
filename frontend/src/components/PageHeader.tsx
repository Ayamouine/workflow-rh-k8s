import type { ReactNode } from 'react'
import { Box, Stack, Typography } from '@mui/material'

/**
 * En-tête de page institutionnel : titre, sous-titre et zone d'actions.
 */
export const PageHeader = ({
  title,
  subtitle,
  actions,
}: {
  title: string
  subtitle?: string
  actions?: ReactNode
}) => (
  <Stack
    direction={{ xs: 'column', md: 'row' }}
    spacing={2}
    sx={{ alignItems: { xs: 'flex-start', md: 'center' }, justifyContent: 'space-between', gap: 2, flexWrap: 'wrap' }}
  >
    <Box>
      <Box component="span" className="fsts-gold-rule" sx={{ display: 'block', mb: 1.25 }} />
      <Typography variant="h3" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)', lineHeight: 1.2 }}>
        {title}
      </Typography>
      {subtitle ? (
        <Typography variant="body2" sx={{ mt: 0.5, maxWidth: 640, color: 'var(--fsts-text-muted)' }}>
          {subtitle}
        </Typography>
      ) : null}
    </Box>
    {actions ? (
      <Stack direction="row" spacing={1} sx={{ flexWrap: 'wrap' }}>
        {actions}
      </Stack>
    ) : null}
  </Stack>
)

export default PageHeader