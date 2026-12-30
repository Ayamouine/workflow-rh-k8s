import { useEffect, useMemo, useState } from 'react'
import { Alert, Avatar, Box, Button, Card, CardContent, Chip, Divider, Link, Stack, Typography } from '@mui/material'
import { useAuth } from '@/auth/AuthContext'
import { userApi } from '@/api/userApi'
import { statistiqueApi } from '@/api/statistiqueApi'
import { demandeApi } from '@/api/demandeApi'
import { notificationApi } from '@/api/notificationApi'
import type { StatistiquesDTO } from '@/types/statistiques'
import type { DemandeDocumentResponseDTO } from '@/types/demandes'
import type { NotificationDTO } from '@/types/notifications'
import type { TypeDocument } from '@/types/demandes'
import { StatCard } from '@/components/StatCard'
import { LoadingState } from '@/components/LoadingState'
import { StatusBadge } from '@/components/StatusChip'
import type { RoleName } from '@/types/auth'

const TYPE_DOCUMENT_LABELS: Record<TypeDocument, string> = {
  ATTESTATION_TRAVAIL: 'Attestation de travail',
  ATTESTATION_SALAIRE: 'Attestation de salaire',
  CONGE_ANNUEL: 'Congé annuel',
  CONGE_EXCEPTIONNEL: 'Congé exceptionnel',
  CONGE_MALADIE: 'Congé maladie',
  ORDRE_MISSION: 'Ordre de mission',
  AUTORISATION_ABSENCE: "Autorisation d'absence",
  DOCUMENT_ADMINISTRATIF: 'Document administratif',
}

const PlusIcon = () => (
  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" aria-hidden="true">
    <path d="M12 5v14M5 12h14" />
  </svg>
)
const ArrowIcon = () => (
  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M5 12h14M13 6l6 6-6 6" />
  </svg>
)

const quickActions: Record<RoleName, Array<{ label: string; to: string; filled?: boolean }>> = {
  EMPLOYE: [
    { label: 'Nouvelle demande', to: '/demandes/new', filled: true },
    { label: 'Mes demandes', to: '/demandes' },
    { label: 'Notifications', to: '/notifications' },
  ],
  CHEF_SERVICE: [
    { label: 'Demandes à traiter', to: '/demandes', filled: true },
  ],
  RH: [
    { label: 'Demandes', to: '/demandes', filled: true },
    { label: 'Modèles de documents', to: '/modeles' },
  ],
  DIRECTION: [
    { label: 'Demandes à valider', to: '/demandes', filled: true },
    { label: 'Mot du Doyen', to: '/mot-du-doyen' },
  ],
  ADMIN: [
    { label: 'Utilisateurs', to: '/users', filled: true },
    { label: 'Journal d\'audit', to: '/audit' },
    { label: 'Modèles de documents', to: '/modeles' },
  ],
}

const greetings = [
  'Bienvenue sur votre espace administratif FSTS.',
  'Portail de gestion des demandes de documents.',
  'Plateforme institutionnelle — FST Settat.',
]

export const DashboardPage = () => {
  const { user } = useAuth()
  const [stats, setStats] = useState<StatistiquesDTO | null>(null)
  const [usersCount, setUsersCount] = useState<number | null>(null)
  const [recentDemandes, setRecentDemandes] = useState<DemandeDocumentResponseDTO[]>([])
  const [recentNotifications, setRecentNotifications] = useState<NotificationDTO[]>([])
  const [examplesLoaded, setExamplesLoaded] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [loaded, setLoaded] = useState(false)

  useEffect(() => {
    const load = async () => {
      try {
        setError(null)
        const loadedStats = await statistiqueApi.get()
        setStats(loadedStats)
        if (user?.role === 'ADMIN') {
          const users = await userApi.list()
          setUsersCount(users.length)
        }
        if (user?.role === 'EMPLOYE') {
          try {
            const [demandes, notifications] = await Promise.all([demandeApi.mine(), notificationApi.mine()])
            setRecentDemandes(demandes.slice(0, 3))
            setRecentNotifications(notifications.slice(0, 3))
          } catch {
            // sections optionnelles : ignorées en cas d'échec
          } finally {
            setExamplesLoaded(true)
          }
        }
      } catch (caughtError) {
        setError(caughtError instanceof Error ? caughtError.message : 'Erreur de chargement')
      } finally {
        setLoaded(true)
      }
    }
    void load()
  }, [user?.role])

  const estRoleCircuit = user?.role === 'CHEF_SERVICE' || user?.role === 'RH' || user?.role === 'DIRECTION'

  const totals = useMemo(() => {
    if (!stats) return null
    return {
      total: stats.total,
      enAttente: stats.enAttente,
      enCours: stats.enCoursTraitement,
      finalisees: stats.validees + stats.rejetees + stats.annulees + stats.documentsDisponibles,
    }
  }, [stats])

  const parType = useMemo(
    () => Object.entries(stats?.parType ?? {}) as Array<[TypeDocument, number]>,
    [stats],
  )
  const maxParType = useMemo(() => Math.max(1, ...parType.map(([, count]) => count)), [parType])

  const greetingText = useMemo(() => greetings[Math.floor(Math.random() * greetings.length)], [])

  return (
    <Stack spacing={3.5}>
      <Box sx={{
        p: { xs: 3, md: 5 },
        borderRadius: 3,
        background: 'linear-gradient(135deg, rgba(8, 31, 64, 0.92) 0%, rgba(11, 74, 139, 0.88) 55%, rgba(14, 138, 110, 0.82) 100%)',
        color: '#fff',
        position: 'relative',
        overflow: 'hidden',
        boxShadow: '0 18px 45px -22px rgba(8, 47, 94, 0.55)',
        isolation: 'isolate',
        '&::before': {
          content: '""',
          position: 'absolute',
          inset: 0,
          zIndex: -1,
          backgroundImage: 'url(/assets/fst_hero_img.jpg)',
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          opacity: 0.35,
        },
      }}>
        <Box sx={{
          position: 'absolute',
          inset: 0,
          background: 'radial-gradient(circle at 85% 15%, rgba(212,168,67,0.18), transparent 50%)',
        }} />
        <Box sx={{ position: 'relative' }}>
          <Typography variant="overline" sx={{ color: 'var(--fsts-gold)', fontWeight: 700, letterSpacing: '0.12em', mb: 1, display: 'block' }}>
            Faculté des Sciences et Techniques de Settat
          </Typography>
          <Typography variant="h3" sx={{ fontWeight: 800, mb: 0.5 }}>
            Bonjour, {user?.firstName} {user?.lastName}
          </Typography>
          <Typography variant="body1" sx={{ color: 'rgba(255,255,255,0.8)', mb: 0.5, maxWidth: 720 }}>
            {greetingText}
          </Typography>
          <Stack direction="row" spacing={1} sx={{ flexWrap: 'wrap', mt: 2 }}>
            {user && quickActions[user.role] ? quickActions[user.role].map((action) => (
              <Button
                key={action.to}
                href={action.to}
                variant={action.filled ? 'contained' : 'outlined'}
                startIcon={action.filled ? <PlusIcon /> : <ArrowIcon />}
                sx={{
                  color: action.filled ? 'var(--fsts-blue-dark)' : '#fff',
                  bgcolor: action.filled ? '#fff' : 'rgba(255,255,255,0.12)',
                  borderColor: action.filled ? '#fff' : 'rgba(255,255,255,0.3)',
                  fontWeight: 600,
                  '&:hover': {
                    bgcolor: action.filled ? 'rgba(255,255,255,0.9)' : 'rgba(255,255,255,0.22)',
                    borderColor: '#fff',
                  },
                }}
              >
                {action.label}
              </Button>
            )) : null}
          </Stack>
        </Box>
      </Box>

      {error ? <Alert severity="error" sx={{ borderRadius: 2 }}>{error}</Alert> : null}
      {!loaded ? <LoadingState label="Chargement des statistiques..." /> : null}

      {totals ? (
        <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: 'repeat(4, 1fr)' } }}>
          <StatCard label="Demandes" value={totals.total} color="var(--fsts-blue)" bg="rgba(11, 74, 139, 0.08)" hint="Total enregistré" />
          <StatCard label="En attente" value={totals.enAttente} color="var(--fsts-warning)" bg="rgba(217, 119, 6, 0.08)" hint="À l'étape initiale" />
          <StatCard label="En cours" value={totals.enCours} color="var(--fsts-info)" bg="rgba(2, 132, 199, 0.08)" hint="Dans le circuit" />
          <StatCard label="Finalisées" value={totals.finalisees} color="var(--fsts-success)" bg="rgba(22, 128, 60, 0.08)" hint="Validées, rejetées, annulées ou disponibles" />
          {estRoleCircuit && stats ? (
            <StatCard label="À traiter pour mon rôle" value={stats.aTraiterPourMonRole} color="var(--fsts-blue-dark)" bg="rgba(8, 47, 94, 0.08)" hint="File dédiée à votre rôle" />
          ) : null}
          {stats && stats.delaiMoyenTraitementHeures != null ? (
            <StatCard label="Délai moyen" value={`${stats.delaiMoyenTraitementHeures.toLocaleString('fr-FR')} h`} color="var(--fsts-indigo)" bg="rgba(7, 27, 54, 0.06)" hint="Moyenne globale" />
          ) : null}
          {stats && stats.tauxValidation != null ? (
            <StatCard label="Taux de validation" value={`${stats.tauxValidation.toLocaleString('fr-FR')} %`} color="var(--fsts-teal)" bg="rgba(14, 138, 110, 0.08)" hint="Part des demandes validées" />
          ) : null}
        </Box>
      ) : null}

      {parType.length > 0 ? (
        <Card className="glass-panel" elevation={0}>
          <CardContent sx={{ p: { xs: 2.5, md: 3.5 } }}>
            <Typography variant="overline" gutterBottom component="div" sx={{ fontWeight: 700, letterSpacing: '0.08em', color: 'var(--fsts-text-muted)' }}>
              Répartition par type de document
            </Typography>
            <Stack spacing={2} sx={{ mt: 2 }}>
              {parType.map(([type, count]) => (
                <Box key={type}>
                  <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', mb: 0.5 }}>
                    <Typography variant="body2" sx={{ fontWeight: 600, fontSize: '0.8125rem' }}>{TYPE_DOCUMENT_LABELS[type]}</Typography>
                    <Chip size="small" label={`${count}`} sx={{ fontWeight: 700, bgcolor: 'rgba(11, 74, 139, 0.08)', color: 'var(--fsts-blue-dark)', minWidth: 36 }} />
                  </Box>
                  <Box sx={{ height: 6, borderRadius: 999, bgcolor: 'var(--fsts-bg-alt)', overflow: 'hidden' }}>
                    <Box sx={{
                      height: '100%',
                      borderRadius: 999,
                      width: `${Math.max(6, Math.round((count / maxParType) * 100))}%`,
                      background: 'linear-gradient(90deg, var(--fsts-blue), var(--fsts-teal))',
                      transition: 'width 0.6s ease',
                    }} />
                  </Box>
                </Box>
              ))}
            </Stack>
          </CardContent>
        </Card>
      ) : null}

      {usersCount !== null ? (
        <Card className="glass-panel" elevation={0}>
          <CardContent sx={{ p: { xs: 2.5, md: 3.5 } }}>
            <Typography variant="overline" gutterBottom component="div" sx={{ fontWeight: 700, letterSpacing: '0.08em', color: 'var(--fsts-text-muted)' }}>
              Utilisateurs enregistrés
            </Typography>
            <Box sx={{ display: 'flex', alignItems: 'flex-end', justifyContent: 'space-between', gap: 2 }}>
              <Typography variant="h3" sx={{ fontWeight: 800, color: 'var(--fsts-blue)' }}>{usersCount}</Typography>
              <Link href="/users" sx={{ fontWeight: 600, color: 'var(--fsts-blue)', fontSize: '0.8125rem' }}>
                Gérer les utilisateurs
              </Link>
            </Box>
          </CardContent>
        </Card>
      ) : null}

      {user?.role === 'EMPLOYE' && examplesLoaded ? (
        <Box sx={{ display: 'grid', gap: 2.5, gridTemplateColumns: { xs: '1fr', lg: '1fr 1fr' } }}>
          <Card className="glass-panel" elevation={0} sx={{ display: 'flex', flexDirection: 'column' }}>
            <CardContent sx={{ p: { xs: 2.5, md: 3 }, flex: 1 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', mb: 2 }}>
                <Typography variant="h6" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)' }}>
                  Mes dernières demandes
                </Typography>
                <Link href="/demandes" sx={{ fontWeight: 600, color: 'var(--fsts-blue)', fontSize: '0.8125rem' }}>
                  Tout voir
                </Link>
              </Box>
              {recentDemandes.length === 0 ? (
                <Typography variant="body2" color="text.secondary" sx={{ py: 3, textAlign: 'center' }}>
                  Aucune demande pour le moment.
                </Typography>
              ) : (
                <Stack spacing={1.5} divider={<Divider flexItem />}>
                  {recentDemandes.map((demande) => (
                    <Box key={demande.id} sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 2 }}>
                      <Box sx={{ minWidth: 0 }}>
                        <Typography variant="body2" sx={{ fontWeight: 600, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                          {TYPE_DOCUMENT_LABELS[demande.typeDocument] ?? demande.typeDocument}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          {new Date(demande.createdAt).toLocaleDateString('fr-FR', { day: 'numeric', month: 'long', year: 'numeric' })}
                        </Typography>
                      </Box>
                      <StatusBadge status={demande.statut} size="small" />
                    </Box>
                  ))}
                </Stack>
              )}
            </CardContent>
          </Card>

          <Card className="glass-panel" elevation={0} sx={{ display: 'flex', flexDirection: 'column' }}>
            <CardContent sx={{ p: { xs: 2.5, md: 3 }, flex: 1 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', mb: 2 }}>
                <Typography variant="h6" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)' }}>
                  Notifications récentes
                </Typography>
                <Link href="/notifications" sx={{ fontWeight: 600, color: 'var(--fsts-blue)', fontSize: '0.8125rem' }}>
                  Tout voir
                </Link>
              </Box>
              {recentNotifications.length === 0 ? (
                <Typography variant="body2" color="text.secondary" sx={{ py: 3, textAlign: 'center' }}>
                  Aucune notification récente.
                </Typography>
              ) : (
                <Stack spacing={1.5}>
                  {recentNotifications.map((notification) => (
                    <Box key={notification.id} sx={{ display: 'flex', alignItems: 'flex-start', gap: 1.5 }}>
                      <Avatar sx={{ width: 32, height: 32, fontSize: '0.875rem', bgcolor: notification.lu ? 'rgba(11,74,139,0.12)' : 'var(--fsts-blue)', color: notification.lu ? 'var(--fsts-blue)' : '#fff' }}>
                        {!notification.lu ? '•' : ''}
                      </Avatar>
                      <Box sx={{ minWidth: 0 }}>
                        <Typography variant="body2" sx={{ fontWeight: notification.lu ? 500 : 700 }}>
                          {notification.message}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          {new Date(notification.createdAt).toLocaleDateString('fr-FR', { day: 'numeric', month: 'long', year: 'numeric', hour: '2-digit', minute: '2-digit' })}
                        </Typography>
                      </Box>
                    </Box>
                  ))}
                </Stack>
              )}
            </CardContent>
          </Card>
        </Box>
      ) : null}
    </Stack>
  )
}

export default DashboardPage
