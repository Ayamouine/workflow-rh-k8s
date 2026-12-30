import { Box, Card, CardContent, Divider, Stack, Typography } from '@mui/material'
import type { ReactNode } from 'react'

const GoldCapIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M22 10 12 5 2 10l10 5 10-5z" />
    <path d="M6 12v5c0 1.7 2.7 3 6 3s6-1.3 6-3v-5M22 10v6" />
  </svg>
)
const FlaskIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M9 3h6M10 3v6l-5 9a3 3 0 0 0 2.6 4.5h8.8A3 3 0 0 0 19 18l-5-9V3" />
    <path d="M8 14h8" />
  </svg>
)
const GlobeIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <circle cx="12" cy="12" r="10" />
    <path d="M2 12h20M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z" />
  </svg>
)
const UsersIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
    <circle cx="9" cy="7" r="4" />
    <path d="M23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
  </svg>
)
const DesktopIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <rect x="2" y="3" width="20" height="14" rx="2" />
    <path d="M8 21h8M12 17v4" />
  </svg>
)
const ScaleIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M12 3v18M8 21h8M3 7l4-2 4 2M5 7v11M13 7l4-2 4 2M15 7v11" />
    <path d="m3 18 4 2 4-2-4-2-4 2zM13 18l4 2 4-2-4-2-4 2z" />
  </svg>
)

const VISIONS = [
  { icon: <GoldCapIcon />, title: 'Excellence académique', description: "Offrir un environnement d'écoute et d'orientation favorisant la réussite étudiante et la promotion de l'excellence scientifique." },
  { icon: <FlaskIcon />, title: 'Recherche appliquée', description: 'Encourager la recherche scientifique au service du développement socio-économique et de l\'innovation technologique.' },
  { icon: <GlobeIcon />, title: 'Ouverture', description: 'Ouvrir la FSTS sur son environnement socio-économique et renforcer les partenariats institutionnels et industriels.' },
  { icon: <UsersIcon />, title: 'Gouvernance participative', description: 'Promouvoir une gouvernance transparente, participative et éthique au sein de l\'institution.' },
  { icon: <DesktopIcon />, title: 'Digitalisation', description: 'Moderniser les processus administratifs et pédagogiques grâce aux technologies numériques.' },
  { icon: <ScaleIcon />, title: 'Équité et transparence', description: 'Assurer l\'équité de traitement, la transparence des procédures et le respect des droits de chacun.' },
]

export const MotDuDoyenPage = () => (
  <Stack spacing={4}>
    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
      <Box component="span" className="fsts-gold-rule" />
      <Typography variant="h4" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)' }}>
        Mot du Doyen
      </Typography>
    </Box>

    <Card className="glass-panel" elevation={0} sx={{ overflow: 'hidden' }}>
      <Box sx={{
        height: 8,
        background: 'linear-gradient(90deg, var(--fsts-blue), var(--fsts-teal), var(--fsts-gold))',
      }} />
      <CardContent sx={{ p: { xs: 3, md: 5 } }}>
        <Stack spacing={4}>
          <Box sx={{ display: 'flex', flexDirection: { xs: 'column', md: 'row' }, gap: 4, alignItems: { md: 'flex-start' } }}>
            <Box
              component="img"
              src="/assets/doyen.jpg"
              alt="Professeur Abdelmajid FARCHI, doyen de la FST Settat"
              sx={{
                width: { xs: '100%', md: 180 },
                maxWidth: 300,
                aspectRatio: '3 / 4',
                objectFit: 'cover',
                borderRadius: 3,
                flexShrink: 0,
                boxShadow: 'var(--fsts-shadow-md)',
                border: '3px solid var(--fsts-gold)',
              }}
            />

            <Box sx={{ flex: 1 }}>
              <Typography variant="overline" sx={{ color: 'var(--fsts-teal)', fontWeight: 700, letterSpacing: '0.08em' }} component="div">
                Direction de la Faculté
              </Typography>
              <Typography variant="h3" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)', mt: 0.5, lineHeight: 1.2 }}>
                Professeur Abdelmajid FARCHI
              </Typography>
              <Typography variant="subtitle1" sx={{ color: 'var(--fsts-text-muted)', fontWeight: 500, mt: 0.5 }}>
                Doyen de la Faculté des Sciences et Techniques de Settat
              </Typography>
            </Box>
          </Box>

          <Box sx={{
            p: { xs: 3, md: 4 },
            borderRadius: 3,
            bgcolor: 'rgba(11, 74, 139, 0.04)',
            borderLeft: '4px solid var(--fsts-gold)',
            position: 'relative',
          }}>
            <Typography
              sx={{
                position: 'absolute',
                top: -8,
                left: 16,
                fontSize: '3rem',
                color: 'var(--fsts-gold)',
                fontFamily: 'var(--fsts-font-display)',
                lineHeight: 1,
                opacity: 0.6,
              }}
            >
              «
            </Typography>
            <Typography
              variant="h6"
              sx={{
                fontFamily: 'var(--fsts-font-display)',
                fontStyle: 'italic',
                color: 'var(--fsts-blue-dark)',
                lineHeight: 1.6,
                pt: 1,
              }}
            >
              Mettre l&apos;étudiant au centre, promouvoir l&apos;excellence scientifique et ouvrir la FSTS sur son environnement socio-économique sont les piliers de notre action.
            </Typography>
            <Typography
              sx={{
                position: 'absolute',
                bottom: -12,
                right: 16,
                fontSize: '3rem',
                color: 'var(--fsts-gold)',
                fontFamily: 'var(--fsts-font-display)',
                lineHeight: 1,
                opacity: 0.6,
              }}
            >
              »
            </Typography>
          </Box>

          <Box>
            <Typography variant="h5" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 2 }}>
              Message du Doyen
            </Typography>
            <Stack spacing={2}>
              <Typography variant="body1" sx={{ lineHeight: 1.8, color: 'var(--fsts-text)' }}>
                La Faculté des Sciences et Techniques de Settat, créée en 1994, est un établissement public d&apos;enseignement supérieur rattaché à l&apos;Université Hassan 1er. Elle constitue un pôle majeur de formation scientifique et technique au cœur du Maroc. Depuis sa création, elle s&apos;est engagée dans une démarche d&apos;excellence académique et de professionnalisation des parcours étudiants.
              </Typography>
              <Typography variant="body1" sx={{ lineHeight: 1.8, color: 'var(--fsts-text)' }}>
                Notre mission consiste à former des cadres compétents et responsables, capables de répondre aux défis du marché du travail tout en contribuant au développement scientifique et technologique du pays. Nous offrons des formations diversifiées dans les domaines des sciences exactes, des sciences de l&apos;ingénieur et des technologies du numérique.
              </Typography>
              <Typography variant="body1" sx={{ lineHeight: 1.8, color: 'var(--fsts-text)' }}>
                La digitalisation de nos processus administratifs, illustrée par cette plateforme de gestion des demandes, s&apos;inscrit dans notre volonté de moderniser l&apos;accompagnement du personnel et de l&apos;étudiantat. Elle témoigne de notre engagement en faveur de la transparence, de l&apos;efficacité et de la qualité de service.
              </Typography>
            </Stack>
          </Box>

          <Divider />

          <Box>
            <Typography variant="h5" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 2 }}>
              Vision & Engagements
            </Typography>
            <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: 'repeat(3, 1fr)' } }}>
              {VISIONS.map((vision) => (
                <VisionCard key={vision.title} icon={vision.icon} title={vision.title} description={vision.description} />
              ))}
            </Box>
          </Box>
        </Stack>
      </CardContent>
    </Card>
  </Stack>
)

const VisionCard = ({ icon, title, description }: { icon: ReactNode; title: string; description: string }) => (
  <Box sx={{
    p: 2.5,
    borderRadius: 2,
    bgcolor: 'var(--fsts-bg)',
    border: '1px solid var(--fsts-border)',
    transition: 'all 0.2s ease',
    '&:hover': { borderColor: 'var(--fsts-teal)', boxShadow: 'var(--fsts-shadow-sm)' },
  }}>
    <Box sx={{ color: 'var(--fsts-teal)', mb: 1 }}>{icon}</Box>
    <Typography variant="subtitle2" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 0.5 }}>
      {title}
    </Typography>
    <Typography variant="body2" color="text.secondary" sx={{ lineHeight: 1.6 }}>
      {description}
    </Typography>
  </Box>
)

export default MotDuDoyenPage