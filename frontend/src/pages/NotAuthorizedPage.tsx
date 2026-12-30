import { Box, Button, Paper, Typography } from '@mui/material'
import { Link } from 'react-router-dom'
import { MonogramFsts } from '@/components/FstLogo'

export const NotAuthorizedPage = () => (
  <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center', p: { xs: 3, md: 6 }, bgcolor: 'var(--fsts-bg)' }}>
    <Paper className="glass-panel" elevation={0} sx={{ p: { xs: 4, md: 6 }, borderRadius: 3, maxWidth: 520, width: '100%', textAlign: 'center' }}>
      <Box sx={{ display: 'flex', justifyContent: 'center', mb: 2 }}>
        <MonogramFsts size={64} />
      </Box>
      <Typography variant="h4" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)' }} gutterBottom>
        Accès refusé
      </Typography>
      <Typography color="text.secondary" sx={{ mb: 3 }}>
        Votre rôle ne permet pas l'accès à cette ressource.
      </Typography>
      <Box>
        <Button component={Link} to="/dashboard" variant="contained" sx={{ px: 4 }}>
          Retour au tableau de bord
        </Button>
      </Box>
    </Paper>
  </Box>
)

export default NotAuthorizedPage