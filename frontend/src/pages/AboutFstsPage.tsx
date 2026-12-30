import { Box, Card, CardContent, Divider, Stack, Typography } from '@mui/material'
import { MonogramFsts } from '@/components/FstLogo'

const iconProps = {
  width: 22,
  height: 22,
  fill: 'none',
  stroke: 'currentColor',
  strokeWidth: 1.8,
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
  viewBox: '0 0 24 24',
} as const

const GraduationCapIcon = () => (
  <svg {...iconProps} aria-hidden="true">
    <path d="M22 10L12 5 2 10l10 5 10-5z" />
    <path d="M6 12v5c0 1.657 2.686 3 6 3s6-1.343 6-3v-5" />
    <path d="M22 10v6" />
  </svg>
)

const AwardIcon = () => (
  <svg {...iconProps} aria-hidden="true">
    <circle cx="12" cy="8" r="6" />
    <path d="M15.477 12.89L17 22l-5-3-5 3 1.523-9.11" />
  </svg>
)

const BuildingIcon = () => (
  <svg {...iconProps} aria-hidden="true">
    <path d="M3 21h18" />
    <path d="M5 21V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16" />
    <path d="M9 7h2M13 7h2M9 11h2M13 11h2M9 15h2M13 15h2" />
  </svg>
)

const AcademicIcon = () => (
  <svg {...iconProps} aria-hidden="true">
    <circle cx="12" cy="8" r="4" />
    <path d="M5 21v-1a7 7 0 0 1 14 0v1" />
  </svg>
)

/**
 * Chiffres officiels de la FST Settat — source fsts.ac.ma.
 * Dernière publication officielle : bloc « FSTS en chiffres (2023/2024) »
 * de la page d'accueil (fsts.ac.ma), capturé le 03/12/2024 — année
 * universitaire 2023/2024. Aucune mise à jour 2026 n'est publiée (le site
 * actuel affiche des compteurs à zéro) : on conserve donc la dernière donnée
 * officielle avec sa référence réelle. « 7 Départements » est par ailleurs
 * re-confirmé en 2026 sur la page fsts.ac.ma/departements.
 */
const CHIFFRES = [
  { value: '4 262', label: 'Étudiants', hint: 'Effectifs inscrits — A.U. 2023/2024', icon: <GraduationCapIcon /> },
  { value: '928', label: 'Lauréats', hint: 'Diplômés — A.U. 2023/2024', icon: <AwardIcon /> },
  { value: '7', label: 'Départements', hint: 'Confirmé en 2026 (fsts.ac.ma/departements)', icon: <BuildingIcon /> },
  { value: '205', label: 'Enseignants', hint: 'Corps enseignant — A.U. 2023/2024', icon: <AcademicIcon /> },
]

export const AboutFstsPage = () => (
  <Stack spacing={4}>
    <Card className="glass-panel" elevation={0} sx={{ overflow: 'hidden' }}>
      <Box
        sx={{
          position: 'relative',
          height: { xs: 220, md: 300 },
          backgroundImage: 'url(/assets/fst_hero_img.jpg)',
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          display: 'flex',
          alignItems: 'flex-end',
        }}
      >
        <Box
          sx={{
            position: 'absolute',
            inset: 0,
            background: 'linear-gradient(180deg, rgba(8,31,64,0.35) 0%, rgba(8,31,64,0.82) 100%)',
          }}
        />
        <Box sx={{ position: 'relative', p: { xs: 3, md: 5 }, width: '100%' }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, mb: 1 }}>
            <Box component="span" className="fsts-gold-rule" />
            <Typography variant="overline" sx={{ color: 'var(--fsts-gold)', fontWeight: 700, letterSpacing: '0.12em' }}>
              Présentation institutionnelle
            </Typography>
          </Box>
          <Typography variant="h3" sx={{ fontWeight: 800, color: '#fff' }}>
            La Faculté des Sciences et Techniques de Settat
          </Typography>
          <Typography variant="body1" sx={{ color: 'rgba(255,255,255,0.85)', mt: 0.5 }}>
            Établissement de l&apos;Université Hassan 1er
          </Typography>
        </Box>
      </Box>
    </Card>

    <Card className="glass-panel" elevation={0}>
      <CardContent sx={{ p: { xs: 3, md: 4.5 } }}>
        <Stack spacing={4}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2.5 }}>
            <MonogramFsts size={56} />
            <Box>
              <Typography variant="h5" sx={{ fontWeight: 800, color: 'var(--fsts-blue-dark)' }}>
                كلية العلوم والتقنيات سطات
              </Typography>
              <Typography variant="subtitle1" sx={{ color: 'var(--fsts-text-muted)' }}>
                Faculté des Sciences et Techniques de Settat
              </Typography>
              <Typography variant="body2" sx={{ color: 'var(--fsts-text-light)', mt: 0.5 }}>
                Université Hassan 1er — Maroc
              </Typography>
            </Box>
          </Box>

          <Box>
            <Typography variant="h5" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 2 }}>
              Présentation
            </Typography>
            <Typography variant="body1" sx={{ lineHeight: 1.8, color: 'var(--fsts-text)' }}>
              La Faculté des Sciences et Techniques de Settat (FSTS) est un établissement public d&apos;enseignement supérieur rattaché à l&apos;Université Hassan 1er. Depuis sa création, elle forme des cadres scientifiques et techniques de haut niveau, en phase avec les besoins du tissu socio-économique.
            </Typography>
            <Typography variant="body1" sx={{ lineHeight: 1.8, color: 'var(--fsts-text)', mt: 1.5 }}>
              La faculté s&apos;organise autour de départements et de laboratoires de recherche actifs. Elle propose des formations en licence, master, ingénierie et doctorat dans les domaines des sciences exactes, des technologies du numérique et des sciences de l&apos;ingénieur.
            </Typography>
          </Box>

          <Divider />

          <Box>
            <Typography variant="h5" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 1 }}>
              La FSTS en chiffres
            </Typography>
            <Typography variant="caption" sx={{ color: 'var(--fsts-text-muted)', display: 'block', mb: 2.5 }}>
              Derniers chiffres officiels publiés par la FST Settat (fsts.ac.ma, bloc « FSTS en chiffres ») :
              année universitaire 2023/2024. Aucune donnée officielle 2026 n&apos;étant publiée, ces effectifs
              conservent leur référence réelle (A.U. 2023/2024).
            </Typography>
            <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: 'repeat(4, 1fr)' } }}>
              {CHIFFRES.map((item) => (
                <Box key={item.label} sx={{
                  p: 2.5,
                  borderRadius: 2,
                  bgcolor: 'var(--fsts-bg-alt)',
                  borderTop: '3px solid var(--fsts-teal)',
                  textAlign: 'center',
                }}>
                  <Box sx={{
                    width: 42,
                    height: 42,
                    mx: 'auto',
                    mb: 1,
                    borderRadius: 2,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    bgcolor: 'rgba(11, 74, 139, 0.08)',
                    color: 'var(--fsts-blue)',
                  }}>
                    {item.icon}
                  </Box>
                  <Typography variant="h4" sx={{ fontWeight: 800, color: 'var(--fsts-blue)' }}>
                    {item.value}
                  </Typography>
                  <Typography variant="subtitle2" sx={{ fontWeight: 700, color: 'var(--fsts-text)', mt: 0.5 }}>
                    {item.label}
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    {item.hint}
                  </Typography>
                </Box>
              ))}
            </Box>
            <Typography variant="caption" sx={{ color: 'var(--fsts-text-light)', display: 'block', mt: 1.5 }}>
              Source officielle : fsts.ac.ma — « FSTS en chiffres (2023/2024) » (page d&apos;accueil,
              dernière version publique) et « Départements » (7 départements, re-confirmé en 2026).
            </Typography>
          </Box>

          <Divider />

          <Box>
            <Typography variant="h5" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 2 }}>
              Missions
            </Typography>
            <Box sx={{ display: 'grid', gap: 0.5, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' } }}>
              {[
                'Formation de cadres compétents dans les sciences et techniques',
                'Recherche scientifique et innovation technologique',
                'Service à la communauté et partenariats socio-économiques',
                'Développement des compétences et professionnalisation',
                'Promotion de la culture scientifique et du numérique',
                'Accompagnement et orientation des étudiants',
              ].map((text) => (
                <Box key={text} sx={{ display: 'flex', alignItems: 'flex-start', gap: 1.5, py: 0.75 }}>
                  <Box sx={{
                    width: 6,
                    height: 6,
                    borderRadius: '50%',
                    bgcolor: 'var(--fsts-teal)',
                    mt: 0.75,
                    flexShrink: 0,
                  }} />
                  <Typography variant="body2" sx={{ color: 'var(--fsts-text)', lineHeight: 1.6 }}>
                    {text}
                  </Typography>
                </Box>
              ))}
            </Box>
          </Box>

          <Divider />

          <Box>
            <Typography variant="h5" sx={{ fontWeight: 700, color: 'var(--fsts-blue-dark)', mb: 2 }}>
              Informations institutionnelles
            </Typography>
            <Box sx={{ display: 'grid', gap: 2, gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: 'repeat(3, 1fr)' } }}>
              <InfoCard label="Université" value="Université Hassan 1er" />
              <InfoCard label="Création" value="1994" />
              <InfoCard label="Localisation" value="Settat, Maroc" />
              <InfoCard label="Adresse" value="Avenue de l'Université, Km 3, Route de Casablanca, Settat 26000" />
              <InfoCard label="Téléphone" value="+212 5 23 40 12 00" />
              <InfoCard label="Email" value="contact_fsts@uhp.ac.ma" />
              <InfoCard label="Site web" value="www.fsts.ac.ma" />
            </Box>
          </Box>
        </Stack>
      </CardContent>
    </Card>
  </Stack>
)

const InfoCard = ({ label, value }: { label: string; value: string }) => (
  <Box sx={{ p: 2, borderRadius: 2, bgcolor: 'var(--fsts-bg-alt)' }}>
    <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.25 }}>{label}</Typography>
    <Typography variant="body2" sx={{ fontWeight: 600, color: 'var(--fsts-text)' }}>{value}</Typography>
  </Box>
)

export default AboutFstsPage