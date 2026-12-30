import { Box, Card, CardContent, Typography } from '@mui/material'
import type { ReactNode } from 'react'

/**
 * Carte de statistique — valeur, libellé, icône.
 */
export const StatCard = ({
  label,
  value,
  hint,
  icon,
  color = 'var(--fsts-blue)',
  bg = 'rgba(11, 74, 139, 0.07)',
}: {
  label: string
  value: ReactNode
  hint?: string
  icon?: ReactNode
  color?: string
  bg?: string
}) => (
  <Card className="glass-panel" elevation={0} sx={{ height: '100%', borderRadius: 3 }}>
    <CardContent sx={{ p: { xs: 2, md: 2.5 } }}>
      <Box sx={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: 1.5 }}>
        <Box sx={{ minWidth: 0 }}>
          <Typography variant="overline" sx={{ color: 'var(--fsts-text-muted)', fontWeight: 600, letterSpacing: '0.06em', fontSize: '0.65625rem' }}>
            {label}
          </Typography>
          <Typography variant="h4" sx={{ fontWeight: 800, color, mt: 0.5, lineHeight: 1.1 }}>
            {value}
          </Typography>
          {hint ? (
            <Typography variant="caption" color="text.secondary" sx={{ mt: 0.5, display: 'block', fontSize: '0.6875rem' }}>
              {hint}
            </Typography>
          ) : null}
        </Box>
        {icon ? (
          <Box sx={{ width: 40, height: 40, borderRadius: 2, display: 'flex', alignItems: 'center', justifyContent: 'center', bgcolor: bg, color, flexShrink: 0 }}>
            {icon}
          </Box>
        ) : null}
      </Box>
    </CardContent>
  </Card>
)

export default StatCard