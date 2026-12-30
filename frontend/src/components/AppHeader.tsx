import { AppBar, Avatar, Box, Breadcrumbs, Divider, IconButton, ListItemIcon, Menu, MenuItem, Toolbar, Typography } from '@mui/material'
import { useState } from 'react'
import type { MouseEvent } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '@/auth/AuthContext'
import { NotificationBell } from '@/components/NotificationBell'
import { FstLogo, FstWordmark } from '@/components/FstLogo'
import { ROLE_LABELS } from '@/utils/referenceData'

const routeBreadcrumbs: Record<string, string> = {
  dashboard: 'Tableau de bord',
  demandes: 'Demandes',
  'demandes/new': 'Nouvelle demande',
  modeles: 'Modèles de documents',
  users: 'Utilisateurs',
  audit: "Journal d'audit",
  chatbot: 'Assistant RH',
  profil: 'Mon profil',
  notifications: 'Notifications',
  'mot-du-doyen': 'Mot du Doyen',
  'a-propos': 'La faculté',
}

const LogoutIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
    <path d="M16 17l5-5-5-5" />
    <path d="M21 12H9" />
  </svg>
)

const UserIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
    <circle cx="12" cy="7" r="4" />
  </svg>
)

const ChevronIcon = () => (
  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M6 9l6 6 6-6" />
  </svg>
)

export const AppHeader = ({ onMenuClick }: { onMenuClick?: () => void }) => {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [anchorEl, setAnchorEl] = useState<HTMLElement | null>(null)
  const menuOpen = Boolean(anchorEl)

  const segments = location.pathname.split('/').filter(Boolean)
  const crumbs = [{ label: 'Accueil', path: '/' }]
  let current = ''
  for (const segment of segments) {
    current += `/${segment}`
    const label = routeBreadcrumbs[current] ?? routeBreadcrumbs[segment] ?? null
    if (label) {
      crumbs.push({ label, path: current })
    }
  }
  const currentCrumb = crumbs[crumbs.length - 1]?.label ?? 'Accueil'

  const handleMenuOpen = (event: MouseEvent<HTMLElement>) => setAnchorEl(event.currentTarget)
  const handleMenuClose = () => setAnchorEl(null)

  const handleLogout = () => {
    handleMenuClose()
    logout()
  }

  const handleProfile = () => {
    handleMenuClose()
    navigate('/profil')
  }

  return (
    <AppBar
      position="fixed"
      elevation={0}
      sx={{
        zIndex: (theme) => theme.zIndex.drawer + 1,
        background: 'var(--fsts-surface)',
        color: 'var(--fsts-text)',
        borderBottom: '1px solid var(--fsts-border)',
        boxShadow: 'var(--fsts-shadow-xs)',
      }}
    >
      <Toolbar sx={{ gap: { xs: 1, md: 2 }, minHeight: { xs: 56 }, px: { xs: 1.5, md: 2.5 } }}>
        {onMenuClick ? (
          <IconButton edge="start" onClick={onMenuClick} aria-label="menu" sx={{ color: 'var(--fsts-blue)' }}>
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
              <path d="M3 6h18M3 12h18M3 18h18" />
            </svg>
          </IconButton>
        ) : null}

        <Box sx={{ display: 'flex', alignItems: 'center', gap: { xs: 1, md: 1.25 } }}>
          <FstLogo variant="header" />
          <Box sx={{ display: { xs: 'none', sm: 'block' } }}>
            <FstWordmark variant="header" />
          </Box>
        </Box>

        <Breadcrumbs
          aria-label="Fil d'Ariane"
          sx={{
            display: { xs: 'none', md: 'flex' },
            ml: 3,
            '& .MuiBreadcrumbs-separator': { mx: 0.75, color: 'var(--fsts-text-muted)' },
          }}
        >
          <Typography
            variant="caption"
            sx={{ color: 'var(--fsts-text-muted)', fontWeight: 600, cursor: 'pointer', '&:hover': { color: 'var(--fsts-blue)' } }}
            onClick={() => navigate('/dashboard')}
          >
            Accueil
          </Typography>
          <Typography variant="caption" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)' }}>
            {currentCrumb}
          </Typography>
        </Breadcrumbs>

        <Box sx={{ flexGrow: 1 }} />

        <NotificationBell />

        <Box
          onClick={handleMenuOpen}
          sx={{
            display: 'flex',
            alignItems: 'center',
            gap: 1,
            cursor: 'pointer',
            borderRadius: 2,
            px: 1.5,
            py: 0.75,
            transition: 'background 0.15s ease',
            '&:hover': { bgcolor: 'rgba(11, 74, 139, 0.06)' },
          }}
        >
          <Avatar
            sx={{
              width: 34,
              height: 34,
              bgcolor: 'var(--fsts-blue)',
              color: '#fff',
              fontWeight: 700,
              fontSize: 13,
            }}
          >
            {user?.firstName?.charAt(0)}{user?.lastName?.charAt(0)}
          </Avatar>
          <Box sx={{ display: { xs: 'none', md: 'flex' }, flexDirection: 'column', alignItems: 'flex-start' }}>
            <Typography variant="subtitle2" sx={{ fontWeight: 700, lineHeight: 1.2, color: 'var(--fsts-text)', fontSize: '0.8125rem' }}>
              {user?.firstName} {user?.lastName}
            </Typography>
            <Typography variant="caption" sx={{ color: 'var(--fsts-text-muted)', lineHeight: 1.2 }}>
              {user ? ROLE_LABELS[user.role] ?? user.role : ''}
            </Typography>
          </Box>
          <Box sx={{ display: { xs: 'none', md: 'flex' }, color: 'var(--fsts-text-muted)' }}>
            <ChevronIcon />
          </Box>
        </Box>

        <Menu
          anchorEl={anchorEl}
          open={menuOpen}
          onClose={handleMenuClose}
          anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
          transformOrigin={{ vertical: 'top', horizontal: 'right' }}
          slotProps={{ paper: { sx: { minWidth: 200, mt: 1, borderRadius: 2, boxShadow: 'var(--fsts-shadow-md)' } } }}
        >
          <Box sx={{ px: 2, py: 1.5 }}>
            <Typography variant="subtitle2" sx={{ fontWeight: 700 }}>{user?.firstName} {user?.lastName}</Typography>
            <Typography variant="caption" color="text.secondary">{user?.email}</Typography>
          </Box>
          <Divider />
          <MenuItem onClick={handleProfile}>
            <ListItemIcon><UserIcon /></ListItemIcon>
            Mon profil
          </MenuItem>
          <MenuItem onClick={handleLogout} sx={{ color: 'var(--fsts-danger)' }}>
            <ListItemIcon><LogoutIcon /></ListItemIcon>
            Déconnexion
          </MenuItem>
        </Menu>

        <IconButton onClick={handleLogout} aria-label="Se déconnecter" title="Se déconnecter" sx={{ color: 'var(--fsts-text-muted)', display: { xs: 'flex', md: 'none' } }}>
          <LogoutIcon />
        </IconButton>
      </Toolbar>
    </AppBar>
  )
}

export default AppHeader
