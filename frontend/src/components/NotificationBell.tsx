import { useCallback, useEffect, useState } from 'react'
import type { MouseEvent } from 'react'
import { Badge, Box, Button, Divider, IconButton, List, ListItem, ListItemText, Popover, Typography } from '@mui/material'
import { notificationApi } from '@/api/notificationApi'
import { toApiErrorMessage } from '@/api/http'
import type { NotificationDTO } from '@/types/notifications'

export const NotificationBell = () => {
  const [anchor, setAnchor] = useState<HTMLElement | null>(null)
  const [notifications, setNotifications] = useState<NotificationDTO[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const load = useCallback(async () => {
    setLoading(true); setError(null)
    try { setNotifications(await notificationApi.mine()) }
    catch (caught) { setError(toApiErrorMessage(caught)) }
    finally { setLoading(false) }
  }, [])

  useEffect(() => { void load() }, [load])

  useEffect(() => {
    const controller = new AbortController()
    void notificationApi.subscribe(controller.signal, () => { void load() }).catch(() => undefined)
    return () => controller.abort()
  }, [load])

  const unread = notifications.filter((notification) => !notification.lu).length
  const open = Boolean(anchor)

  const handleOpen = (event: MouseEvent<HTMLElement>) => { void load(); setAnchor(event.currentTarget) }
  const handleClose = () => setAnchor(null)

  const handleMarkAllRead = async () => {
    try { await notificationApi.markAllRead(); await load() }
    catch (caught) { setError(toApiErrorMessage(caught)) }
  }

  const handleMarkOneRead = async (notification: NotificationDTO) => {
    if (notification.lu) return
    try { await notificationApi.markOneRead(notification.id); await load() }
    catch (caught) { setError(toApiErrorMessage(caught)) }
  }

  return (
    <>
      <IconButton onClick={handleOpen} aria-label="notifications" sx={{ color: 'text.primary' }}>
        <Badge badgeContent={unread} color="error" sx={{ '& .MuiBadge-badge': { fontSize: '0.625rem', minWidth: 18, height: 18 } }}>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
            <path d="M13.73 21a2 2 0 0 1-3.46 0" />
          </svg>
        </Badge>
      </IconButton>
      <Popover
        open={open}
        anchorEl={anchor}
        onClose={handleClose}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
        transformOrigin={{ vertical: 'top', horizontal: 'right' }}
        slotProps={{ paper: { sx: { borderRadius: 2, boxShadow: 'var(--fsts-shadow-md)', mt: 0.5 } } }}
      >
        <Box sx={{ width: 380, maxWidth: '90vw', p: 1.5 }}>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', px: 0.5 }}>
            <Typography variant="subtitle1" sx={{ fontWeight: 700, fontSize: '0.9375rem' }}>Notifications</Typography>
            {unread > 0 ? <Button size="small" onClick={() => { void handleMarkAllRead() }}>Tout marquer lu</Button> : null}
          </Box>
          <Divider sx={{ my: 1 }} />
          {loading ? <Typography variant="body2" sx={{ p: 1, fontSize: '0.8125rem' }}>Chargement...</Typography> : null}
          {error ? <Typography variant="body2" color="error" sx={{ p: 1, fontSize: '0.8125rem' }}>{error}</Typography> : null}
          {!loading && !error && notifications.length === 0 ? (
            <Box sx={{ py: 3, textAlign: 'center' }}>
              <Typography variant="body2" color="text.secondary" sx={{ fontSize: '0.8125rem' }}>
                Aucune notification. Vous êtes à jour.
              </Typography>
            </Box>
          ) : null}
          <List dense sx={{ maxHeight: 360, overflowY: 'auto', mt: 1 }}>
            {notifications.map((notification) => (
              <ListItem
                key={notification.id}
                onClick={notification.lu ? undefined : () => { void handleMarkOneRead(notification) }}
                sx={{
                  borderRadius: 1.5,
                  mb: 0.5,
                  px: 1.25,
                  bgcolor: notification.lu ? 'transparent' : 'rgba(11,74,139,0.06)',
                  cursor: notification.lu ? 'default' : 'pointer',
                  transition: 'background 0.15s ease',
                  '&:hover': { bgcolor: notification.lu ? 'rgba(11,74,139,0.03)' : 'rgba(11,74,139,0.1)' },
                }}
              >
                <ListItemText
                  primary={notification.message}
                  secondary={new Date(notification.createdAt).toLocaleString()}
                  slotProps={{
                    primary: { sx: { fontWeight: notification.lu ? 400 : 600, fontSize: '0.8125rem' } },
                    secondary: { sx: { fontSize: '0.6875rem' } },
                  }}
                />
              </ListItem>
            ))}
          </List>
          <Divider sx={{ my: 1 }} />
          <Button
            size="small"
            fullWidth
            href="/notifications"
            onClick={handleClose}
            sx={{ justifyContent: 'center', fontWeight: 600 }}
          >
            Voir toutes les notifications
          </Button>
        </Box>
      </Popover>
    </>
  )
}