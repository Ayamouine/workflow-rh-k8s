import { Box, Typography } from '@mui/material'

const PhoneIcon = () => (
  <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.13.96.36 1.9.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.91.34 1.85.57 2.81.7A2 2 0 0 1 22 16.92z" />
  </svg>
)

const MailIcon = () => (
  <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <rect x="2" y="4" width="20" height="16" rx="2" />
    <path d="m22 7-10 6L2 7" />
  </svg>
)

export const TopBar = () => (
  <Box
    className="fsts-topbar"
    sx={{
      px: { xs: 2, md: 4 },
      display: 'flex',
      justifyContent: 'flex-end',
      alignItems: 'center',
      gap: { xs: 1.5, md: 3 },
      fontSize: '0.7rem',
      color: 'rgba(255,255,255,0.75)',
      borderBottom: '1px solid rgba(255,255,255,0.08)',
    }}
  >
    <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
      <PhoneIcon />
      <Typography variant="caption" sx={{ color: 'inherit', fontSize: 'inherit' }}>+212 5 23 40 12 00</Typography>
    </Box>
    <Box sx={{ display: { xs: 'none', sm: 'flex' }, alignItems: 'center', gap: 0.5 }}>
      <MailIcon />
      <Typography variant="caption" sx={{ color: 'inherit', fontSize: 'inherit' }}>contact_fsts@uhp.ac.ma</Typography>
    </Box>
    <Typography variant="caption" sx={{ color: 'inherit', fontSize: 'inherit', display: { xs: 'none', md: 'block' } }}>
      Faculté des Sciences et Techniques · Settat
    </Typography>
  </Box>
)

export default TopBar
