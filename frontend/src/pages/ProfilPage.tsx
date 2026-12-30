import { useEffect, useState } from 'react'
import { Box, Card, CardContent, Divider, Stack, Typography } from '@mui/material'
import { useAuth } from '@/auth/AuthContext'
import { statistiqueApi } from '@/api/statistiqueApi'
import { userApi } from '@/api/userApi'
import type { StatistiquesDTO } from '@/types/statistiques'
import type { UserResponseDTO } from '@/types/users'
import { MonogramFsts } from '@/components/FstLogo'
import { RoleBadge } from '@/components/RoleBadge'

const ROLE_LABELS: Record<string, string> = {
  ADMIN: 'Administrateur',
  EMPLOYE: 'Employé',
  CHEF_SERVICE: 'Chef de service',
  RH: 'Ressources humaines',
  DIRECTION: 'Direction',
}

export const ProfilPage = () => {
  const { user } = useAuth()
  const [profile, setProfile] = useState<UserResponseDTO | null>(null)
  const [stats, setStats] = useState<StatistiquesDTO | null>(null)

  useEffect(() => {
    void userApi
      .me()
      .then(setProfile)
      .catch(() => {
        // le profil de l'API est facultatif : on garde l'utilisateur de la session
        setProfile(null)
      })
    void statistiqueApi.get().then(setStats).catch(() => {})
  }, [])

  if (!user) return null

  const initials = `${user.firstName?.charAt(0) ?? ''}${user.lastName?.charAt(0) ?? ''}`
  const data = profile ?? {
    firstName: user.firstName,
    lastName: user.lastName,
    email: user.email,
    role: user.role,
    active: user.active,
    createdAt: '',
    profile: null,
  } as UserResponseDTO
  const profileInfo = data.profile ?? {}

  return (
    <Stack spacing={3}>
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
        <Box component="span" className="fsts-gold-rule" />
        <Typography variant="h4" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)' }}>
          Mon profil
        </Typography>
      </Box>

      <Card className="glass-panel" elevation={0} sx={{ overflow: 'visible' }}>
        <CardContent sx={{ pt: { xs: 2.5, md: 3.5 }, pb: 3, px: { xs: 2.5, md: 3.5 } }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2.5, flexWrap: { xs: 'wrap', sm: 'nowrap' } }}>
            <Box
              sx={{
                width: 80,
                height: 80,
                borderRadius: 3,
                background: 'linear-gradient(135deg, var(--fsts-blue), var(--fsts-teal))',
                color: '#fff',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                fontWeight: 800,
                fontSize: 28,
                border: '4px solid var(--fsts-surface)',
                boxShadow: 'var(--fsts-shadow-sm)',
                flexShrink: 0,
              }}
            >
              {initials}
            </Box>
            <Box sx={{ minWidth: 0 }}>
              <Typography variant="h4" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)' }}>
                {data.firstName} {data.lastName}
              </Typography>
              <Typography variant="body2" color="text.secondary">{data.email}</Typography>
              <Stack direction="row" spacing={1} sx={{ mt: 1, flexWrap: 'wrap' }}>
                <RoleBadge role={data.role} />
              </Stack>
            </Box>
          </Box>

          <Divider sx={{ my: 3 }} />

          <Typography variant="overline" sx={{ color: 'var(--fsts-text-muted)', fontWeight: 700, letterSpacing: '0.08em' }} component="div">
            Informations personnelles
          </Typography>
          <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, mt: 1.5 }}>
            <InfoField label="Prénom" value={data.firstName} />
            <InfoField label="Nom" value={data.lastName} />
            <InfoField label="Email" value={data.email} />
            <InfoField label="Téléphone" value={profileInfo.telephone} />
            <InfoField label="CIN" value={profileInfo.cin} />
          </Box>

          <Divider sx={{ my: 3 }} />

          <Typography variant="overline" sx={{ color: 'var(--fsts-text-muted)', fontWeight: 700, letterSpacing: '0.08em' }} component="div">
            Informations institutionnelles
          </Typography>
          <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, mt: 1.5 }}>
            <InfoField label="Établissement" value={profileInfo.etablissement} />
          </Box>

          <Divider sx={{ my: 3 }} />

          <Typography variant="overline" sx={{ color: 'var(--fsts-text-muted)', fontWeight: 700, letterSpacing: '0.08em' }} component="div">
            Compte
          </Typography>
          <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, mt: 1.5 }}>
            <InfoField label="Rôle" value={ROLE_LABELS[data.role] ?? data.role} />
            <InfoField label="Statut" value={data.active === false ? 'Désactivé' : 'Actif'} />
          </Box>
        </CardContent>
      </Card>

      {stats ? (
        <Card className="glass-panel" elevation={0}>
          <CardContent sx={{ p: { xs: 2.5, md: 3.5 } }}>
            <Typography variant="overline" sx={{ color: 'var(--fsts-text-muted)', fontWeight: 700, letterSpacing: '0.08em' }} component="div">
              Activité sur le portail
            </Typography>
            <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr 1fr', lg: 'repeat(4, 1fr)' }, mt: 2 }}>
              <MiniStat label="Demandes" value={stats.total} />
              <MiniStat label="En attente" value={stats.enAttente} />
              <MiniStat label="Validées" value={stats.validees} />
              <MiniStat label="Rejetées" value={stats.rejetees} />
            </Box>
          </CardContent>
        </Card>
      ) : null}

      <Box sx={{ display: 'flex', justifyContent: 'center', py: 2 }}>
        <MonogramFsts size={48} />
      </Box>
    </Stack>
  )
}

const InfoField = ({ label, value }: { label: string; value?: string | null }) => (
  <Box>
    <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>{label}</Typography>
    <Typography variant="body2" sx={{ fontWeight: 600, color: value ? 'var(--fsts-text)' : 'var(--fsts-text-light)' }}>
      {value || 'Non renseigné'}
    </Typography>
  </Box>
)

const MiniStat = ({ label, value }: { label: string; value: number }) => (
  <Box sx={{ textAlign: 'center', py: 1.5, borderRadius: 2, bgcolor: 'var(--fsts-bg-alt)' }}>
    <Typography variant="h5" sx={{ fontWeight: 800, color: 'var(--fsts-blue)' }}>{value}</Typography>
    <Typography variant="caption" color="text.secondary">{label}</Typography>
  </Box>
)

export default ProfilPage