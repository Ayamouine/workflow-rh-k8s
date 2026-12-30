import { Box, Link, Stack, Tooltip, Typography } from '@mui/material'
import { FstLogo } from '@/components/FstLogo'

const LINK_UH1 = 'https://www.uh1.ac.ma/'
const LINK_MENSUP = 'https://www.enssup.gov.ma/'
const LINK_CNRST = 'https://www.cnrst.ma/'
const LINK_FACEBOOK = 'https://www.facebook.com/fstsettatofficiel'
const LINK_LINKEDIN = 'https://www.linkedin.com/company/facult%C3%A9-des-sciences-et-techniques-de-settat-universit%C3%A9-hassan-premier/'

const FacebookIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    <path d="M22 12a10 10 0 1 0-11.56 9.88v-6.99H7.9V12h2.54V9.8c0-2.5 1.49-3.89 3.78-3.89 1.09 0 2.24.2 2.24.2v2.46h-1.26c-1.24 0-1.63.77-1.63 1.56V12h2.78l-.44 2.89h-2.34v6.99A10 10 0 0 0 22 12" />
  </svg>
)

const LinkedInIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    <path d="M20.45 20.45h-3.55v-5.57c0-1.33-.03-3.04-1.85-3.04-1.85 0-2.13 1.45-2.13 2.94v5.67H9.36V9h3.41v1.56h.05c.48-.9 1.64-1.85 3.37-1.85 3.6 0 4.27 2.37 4.27 5.46v6.28zM5.34 7.43a2.06 2.06 0 1 1 0-4.12 2.06 2.06 0 0 1 0 4.12zM7.13 20.45H3.55V9h3.58v11.45z" />
  </svg>
)

const PhoneIcon = () => (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.13.96.36 1.9.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.91.34 1.85.57 2.81.7A2 2 0 0 1 22 16.92z" />
  </svg>
)

const MailIcon = () => (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <rect x="2" y="4" width="20" height="16" rx="2" />
    <path d="m22 7-10 6L2 7" />
  </svg>
)

const PinIcon = () => (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0z" />
    <circle cx="12" cy="10" r="3" />
  </svg>
)

export const InstitutionFooter = () => (
  <Box
    component="footer"
    sx={{
      mt: 5,
      color: 'rgba(255,255,255,0.85)',
      background: 'var(--fsts-indigo)',
      borderTop: '3px solid var(--fsts-gold)',
    }}
  >
    <Box
      sx={{
        maxWidth: 1280,
        mx: 'auto',
        px: { xs: 3, md: 4 },
        py: { xs: 4, md: 5 },
        display: 'grid',
        gap: { xs: 3, md: 4 },
        gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr', lg: '2fr 1fr 1fr 1fr' },
      }}
    >
      <Box>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, mb: 1.5 }}>
          <FstLogo variant="footer" />
          <Box>
            <Typography variant="subtitle2" sx={{ color: '#ffffff', fontWeight: 800, lineHeight: 1.2, fontSize: '0.875rem' }}>
              Portail RH
            </Typography>
            <Typography variant="caption" sx={{ color: 'var(--fsts-gold-light)', letterSpacing: '0.04em' }}>
              Faculté des Sciences et Techniques de Settat
            </Typography>
          </Box>
        </Box>
        <Typography variant="body2" sx={{ maxWidth: 360, lineHeight: 1.6 }}>
          Plateforme de gestion des demandes administratives du personnel de la Faculté des Sciences et Techniques de Settat — Université Hassan 1er.
        </Typography>
        <Typography variant="body2" sx={{ mt: 1.5, fontStyle: 'italic', color: 'var(--fsts-gold-light)', fontWeight: 600, fontSize: '0.8125rem' }}>
          L'Excellence Scientifique au Service du Progrès
        </Typography>
      </Box>

      <Box>
        <Typography variant="subtitle2" sx={{ color: '#ffffff', fontWeight: 700, mb: 1.5, fontSize: '0.8125rem' }}>
          Contact
        </Typography>
        <Stack spacing={1.25} sx={{ typography: 'body2' }}>
          <Box sx={{ display: 'flex', alignItems: 'flex-start', gap: 1 }}>
            <PinIcon /> <span>Avenue de l'Université, Km 3, Route de Casablanca, Settat 26000, Maroc</span>
          </Box>
          <Stack direction="row" spacing={1} sx={{ alignItems: 'center', flexWrap: 'wrap' }}>
            <PhoneIcon />
            <Link href="tel:+212523401200" color="inherit" underline="hover">+212 5 23 40 12 00</Link>
            <span>·</span>
            <Link href="tel:+212523401201" color="inherit" underline="hover">+212 5 23 40 12 01</Link>
          </Stack>
          <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
            <MailIcon />
            <Link href="mailto:contact_fsts@uhp.ac.ma" color="inherit" underline="hover">contact_fsts@uhp.ac.ma</Link>
          </Stack>
        </Stack>
      </Box>

      <Box>
        <Typography variant="subtitle2" sx={{ color: '#ffffff', fontWeight: 700, mb: 1.5, fontSize: '0.8125rem' }}>
          Liens utiles
        </Typography>
        <Stack spacing={1} sx={{ typography: 'body2' }}>
          <Link href={LINK_UH1} target="_blank" rel="noopener noreferrer" color="inherit" underline="hover">Université Hassan 1er</Link>
          <Link href={LINK_MENSUP} target="_blank" rel="noopener noreferrer" color="inherit" underline="hover">Ministère de l'Enseignement Supérieur</Link>
          <Link href={LINK_CNRST} target="_blank" rel="noopener noreferrer" color="inherit" underline="hover">CNRST</Link>
          <Link href="https://www.fsts.ac.ma" target="_blank" rel="noopener noreferrer" color="inherit" underline="hover">Site officiel FST Settat</Link>
        </Stack>
      </Box>

      <Box>
        <Typography variant="subtitle2" sx={{ color: '#ffffff', fontWeight: 700, mb: 1.5, fontSize: '0.8125rem' }}>
          Réseaux sociaux
        </Typography>
        <Stack direction="row" spacing={1.5}>
          <Tooltip title="Page officielle Facebook">
            <Link href={LINK_FACEBOOK} target="_blank" rel="noopener noreferrer" aria-label="Facebook officiel FST Settat" color="inherit" sx={{ display: 'inline-flex' }}>
              <FacebookIcon />
            </Link>
          </Tooltip>
          <Tooltip title="Page officielle LinkedIn">
            <Link href={LINK_LINKEDIN} target="_blank" rel="noopener noreferrer" aria-label="LinkedIn officiel FST Settat" color="inherit" sx={{ display: 'inline-flex' }}>
              <LinkedInIcon />
            </Link>
          </Tooltip>
        </Stack>
        <Typography variant="body2" sx={{ mt: 1.5, direction: 'rtl' }}>
          كلية العلوم والتقنيات سطات
        </Typography>
      </Box>
    </Box>

    <Box sx={{ borderTop: '1px solid rgba(255,255,255,0.1)', py: 1.5, px: 3, textAlign: 'center' }}>
      <Typography variant="caption" sx={{ color: 'rgba(255,255,255,0.5)' }}>
        © 2026 Faculté des Sciences et Techniques de Settat — Université Hassan 1er. Tous droits réservés.
      </Typography>
    </Box>
  </Box>
)

export default InstitutionFooter
