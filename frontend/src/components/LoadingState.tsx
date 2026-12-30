import { Box, CircularProgress, Stack, Typography } from '@mui/material'

/**
 * État de chargement uniforme.
 */
export const LoadingState = ({ label = 'Chargement...' }: { label?: string }) => (
  <Stack sx={{ alignItems: 'center', justifyContent: 'center', py: { xs: 5, md: 8 } }} spacing={1.5}>
    <Box sx={{ position: 'relative', width: 40, height: 40, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
      <CircularProgress size={36} thickness={4} sx={{ color: 'var(--fsts-blue)' }} />
    </Box>
    <Typography color="text.secondary" sx={{ fontWeight: 500, fontSize: '0.875rem' }}>
      {label}
    </Typography>
  </Stack>
)

export default LoadingState