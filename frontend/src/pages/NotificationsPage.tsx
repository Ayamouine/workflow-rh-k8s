import { useEffect, useState } from 'react'
import { Alert, Avatar, Box, Button, Card, CardContent, Divider, Stack, Typography } from '@mui/material'
import { notificationApi } from '@/api/notificationApi'
import type { NotificationDTO } from '@/types/notifications'
import { PageHeader } from '@/components/PageHeader'

const typeIcons: Record<string, string> = {
  NOUVELLE_DEMANDE: 'Nouvelle demande',
  MODIFICATION_DEMANDEE: 'Modification demandée',
  VALIDEE: 'Validation',
  REJETEE: 'Rejet',
  DOCUMENT_DISPONIBLE: 'Document prêt',
  SIGNEE: 'Document signé',
  RAPPEL: 'Rappel',
}

const formatDateFr = (date: string) =>
  new Date(date).toLocaleDateString('fr-FR', {
    day: 'numeric',
    month: 'long',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })

export const NotificationsPage = () => {
  const [notifications, setNotifications] = useState<NotificationDTO[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loaded, setLoaded] = useState(false)
  const [markingAll, setMarkingAll] = useState(false)

  useEffect(() => {
    notificationApi
      .mine()
      .then(setNotifications)
      .catch((e) => setError(e instanceof Error ? e.message : 'Erreur de chargement'))
      .finally(() => setLoaded(true))
  }, [])

  const unreadCount = notifications.filter((n) => !n.lu).length

  const handleMarkAllRead = async () => {
    if (unreadCount === 0) return
    setMarkingAll(true)
    try {
      await notificationApi.markAllRead()
      setNotifications((prev) => prev.map((n) => ({ ...n, lu: true })))
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Erreur de mise à jour')
    } finally {
      setMarkingAll(false)
    }
  }

  const handleMarkOneRead = async (notification: NotificationDTO) => {
    if (notification.lu) return
    try {
      await notificationApi.markOneRead(notification.id)
      setNotifications((prev) => prev.map((n) => (n.id === notification.id ? { ...n, lu: true } : n)))
    } catch {
      // silencieux
    }
  }

  return (
    <Stack spacing={3}>
      <PageHeader
        title="Notifications"
        subtitle={unreadCount > 0 ? `${unreadCount} non lue${unreadCount > 1 ? 's' : ''}` : 'Tout est lu'}
        actions={
          <Button
            variant="outlined"
            size="small"
            disabled={markingAll || unreadCount === 0}
            onClick={() => void handleMarkAllRead()}
          >
            Tout marquer comme lu
          </Button>
        }
      />

      {error ? <Alert severity="error" sx={{ borderRadius: 2 }}>{error}</Alert> : null}

      {!loaded ? (
        <Typography variant="body2" color="text.secondary" sx={{ py: 3, textAlign: 'center' }}>
          Chargement…
        </Typography>
      ) : null}

      {loaded && notifications.length === 0 ? (
        <Card className="glass-panel" elevation={0}>
          <CardContent sx={{ py: 6, textAlign: 'center' }}>
            <Typography variant="h6" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 1 }}>
              Aucune notification
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Vous n&apos;avez aucune notification pour le moment.
            </Typography>
          </CardContent>
        </Card>
      ) : null}

      {notifications.length > 0 ? (
        <Card className="glass-panel" elevation={0}>
          <CardContent sx={{ p: 0 }}>
            {notifications.map((notification, index) => (
              <Box key={notification.id}>
                {index > 0 ? <Divider /> : null}
                <Box
                  onClick={() => void handleMarkOneRead(notification)}
                  sx={{
                    display: 'flex',
                    alignItems: 'flex-start',
                    gap: 1.5,
                    px: { xs: 2, md: 3 },
                    py: 2,
                    cursor: notification.lu ? 'default' : 'pointer',
                    bgcolor: notification.lu ? 'transparent' : 'rgba(11, 74, 139, 0.04)',
                    transition: 'background-color 0.15s',
                    '&:hover': { bgcolor: 'rgba(11, 74, 139, 0.08)' },
                  }}
                >
                  <Avatar
                    sx={{
                      width: 40,
                      height: 40,
                      fontSize: '0.875rem',
                      bgcolor: notification.lu ? 'rgba(11,74,139,0.12)' : 'var(--fsts-blue)',
                      color: notification.lu ? 'var(--fsts-blue)' : '#fff',
                      flexShrink: 0,
                    }}
                  >
                    {typeIcons[notification.type]?.charAt(0) ?? 'N'}
                  </Avatar>
                  <Box sx={{ flex: 1, minWidth: 0 }}>
                    <Typography variant="body2" sx={{ fontWeight: notification.lu ? 500 : 700 }}>
                      {notification.message}
                    </Typography>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mt: 0.5 }}>
                      <Typography variant="caption" color="text.secondary">
                        {formatDateFr(notification.createdAt)}
                      </Typography>
                      {typeIcons[notification.type] ? (
                        <Typography variant="caption" sx={{ color: 'var(--fsts-blue)', fontWeight: 600 }}>
                          {typeIcons[notification.type]}
                        </Typography>
                      ) : null}
                    </Box>
                  </Box>
                  {!notification.lu ? (
                    <Box sx={{ width: 8, height: 8, borderRadius: '50%', bgcolor: 'var(--fsts-blue)', flexShrink: 0, mt: 1 }} />
                  ) : null}
                </Box>
              </Box>
            ))}
          </CardContent>
        </Card>
      ) : null}
    </Stack>
  )
}

export default NotificationsPage