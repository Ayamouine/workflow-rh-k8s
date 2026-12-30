import { NavLink, useNavigate } from 'react-router-dom'
import { Avatar, Badge, Box, List, ListItemButton, ListItemIcon, ListItemText, Typography, Divider } from '@mui/material'
import { useEffect, useState } from 'react'
import { useAuth } from '@/auth/AuthContext'
import { FstLogo } from '@/components/FstLogo'
import { notificationApi } from '@/api/notificationApi'
import { MenuIcons, menuSections } from '@/utils/menu'
import { ROLE_LABELS } from '@/utils/referenceData'

export const Sidebar = ({ onNavigate }: { onNavigate?: () => void }) => {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [unreadCount, setUnreadCount] = useState(0)

  useEffect(() => {
    if (!user) {
      return
    }
    notificationApi
      .mine()
      .then((notifications) => setUnreadCount(notifications.filter((n) => !n.lu).length))
      .catch(() => {})
  }, [user])

  const sections = menuSections[user?.role ?? 'EMPLOYE'] ?? []

  return (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <Box
        sx={{
          p: 2.5,
          display: 'flex',
          flexDirection: 'column',
          gap: 1.5,
          background: 'linear-gradient(160deg, rgba(7, 27, 54, 0.96) 0%, rgba(11, 74, 139, 0.94) 100%)',
          borderBottom: '3px solid var(--fsts-gold)',
          cursor: 'pointer',
        }}
        onClick={() => { navigate('/dashboard'); onNavigate?.() }}
      >
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.25 }}>
          <FstLogo variant="sidebar" />
          <Box>
            <Typography variant="subtitle2" sx={{ color: 'var(--fsts-gold-light)', fontWeight: 700, fontSize: '0.65rem', letterSpacing: '0.1em', textTransform: 'uppercase' }}>
              Portail Personnel
            </Typography>
            <Typography variant="body2" sx={{ color: '#ffffff', fontWeight: 700, lineHeight: 1.2, fontSize: '0.8125rem' }}>
              FST Settat
            </Typography>
          </Box>
        </Box>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.25, mt: 0.5, width: '100%' }}>
          <Avatar
            sx={{
              width: 36,
              height: 36,
              bgcolor: 'var(--fsts-gold)',
              color: 'var(--fsts-blue-dark)',
              fontWeight: 800,
              fontSize: 14,
            }}
          >
            {user?.firstName?.charAt(0)}{user?.lastName?.charAt(0)}
          </Avatar>
          <Box sx={{ minWidth: 0 }}>
            <Typography variant="subtitle2" sx={{ color: '#ffffff', fontWeight: 700, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis', fontSize: '0.8125rem' }}>
              {user?.firstName} {user?.lastName}
            </Typography>
            <Typography variant="caption" sx={{ color: 'rgba(255,255,255,0.7)', fontSize: '0.6875rem' }}>
              {user ? ROLE_LABELS[user.role] ?? user.role : ''}
            </Typography>
          </Box>
        </Box>
      </Box>

      <List sx={{ flex: 1, py: 1, px: 0.75, overflowY: 'auto' }}>
        {sections.map((section, idx) => (
          <Box key={section.title}>
            {idx > 0 ? <Divider sx={{ my: 1, mx: 1.5, opacity: 0.5 }} /> : null}
            <Typography
              variant="overline"
              sx={{
                px: 1.5,
                py: 0.75,
                display: 'block',
                color: 'var(--fsts-text-light)',
                fontSize: '0.625rem',
                letterSpacing: '0.1em',
                fontWeight: 700,
              }}
            >
              {section.title}
            </Typography>
            {section.items.map((item) => (
              <ListItemButton
                component={NavLink}
                to={item.to}
                key={item.to}
                onClick={onNavigate}
                sx={{
                  mx: 0.75,
                  my: 0.25,
                  px: 1.5,
                  py: 0.85,
                  borderRadius: 1.5,
                  color: 'var(--fsts-text)',
                  fontSize: '0.8125rem',
                  transition: 'all 0.15s ease',
                  '& .MuiListItemIcon-root': { color: 'var(--fsts-text-muted)', minWidth: 34 },
                  '&:hover': {
                    bgcolor: 'rgba(11, 74, 139, 0.05)',
                  },
                  '&.active': {
                    color: 'var(--fsts-blue)',
                    bgcolor: 'rgba(11, 74, 139, 0.07)',
                    fontWeight: 600,
                    boxShadow: 'inset 3px 0 0 var(--fsts-gold)',
                    '& .MuiListItemIcon-root': { color: 'var(--fsts-blue)' },
                  },
                }}
              >
                <ListItemIcon sx={{ minWidth: 34 }}>
                  {item.label === 'Notifications' && unreadCount > 0 ? (
                    <Badge badgeContent={unreadCount} color="error" overlap="circular" sx={{ '& .MuiBadge-badge': { fontSize: '0.5625rem', minWidth: 16, height: 16 } }}>
                      {MenuIcons[item.label]}
                    </Badge>
                  ) : (
                    MenuIcons[item.label]
                  )}
                </ListItemIcon>
                <ListItemText
                  primary={item.label}
                  slotProps={{ primary: { sx: { fontWeight: 500, fontSize: '0.8125rem' } } }}
                />
                {item.label === 'Notifications' && unreadCount > 0 ? (
                  <Typography
                    variant="caption"
                    sx={{
                      bgcolor: 'var(--fsts-danger)',
                      color: '#fff',
                      fontWeight: 700,
                      fontSize: '0.625rem',
                      px: 1,
                      py: 0.25,
                      borderRadius: 999,
                    }}
                  >
                    {unreadCount}
                  </Typography>
                ) : null}
              </ListItemButton>
            ))}
          </Box>
        ))}
      </List>

      <Box sx={{
        p: 1.5,
        borderTop: '1px solid var(--fsts-border)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
      }}>
        <Typography variant="caption" sx={{ color: 'var(--fsts-text-light)', fontSize: '0.625rem', textAlign: 'center' }}>
          © 2026 FST Settat — UH1
        </Typography>
      </Box>
    </Box>
  )
}

export default Sidebar