import { useState } from 'react'

/**
 * Assets institutionnels officiels FST Settat — stockés localement
 * dans `public/assets/` (téléchargés depuis le site institutionnel
 * https://www.fsts.ac.ma pour un rendu fiable hors-ligne).
 */

export const FSTS_ASSETS = {
  logo: '/assets/fsts_logo.png',
  hero: '/assets/fst_hero_img.jpg',
  doyen: '/assets/doyen.jpg',
} as const

const OFFICIAL_LOGO_URL = FSTS_ASSETS.logo

export type FstLogoVariant = 'header' | 'login' | 'footer' | 'sidebar'

const sizes: Record<FstLogoVariant, { height: number; monogram: number }> = {
  header: { height: 42, monogram: 40 },
  login: { height: 110, monogram: 80 },
  footer: { height: 40, monogram: 40 },
  sidebar: { height: 40, monogram: 40 },
}

/** Monogramme « FSTS » SVG — repli élégant si l'image officielle est indisponible. */
export const MonogramFsts = ({ size = 40, inverted = false }: { size?: number; inverted?: boolean }) => (
  <svg width={size} height={size} viewBox="0 0 64 64" role="img" aria-label="FSTS" style={{ flexShrink: 0 }}>
    <rect x="2" y="2" width="60" height="60" rx="14" fill={inverted ? '#FFFFFF' : '#0B4A8B'} />
    <path d="M12 46a20 20 0 1 1 40 0z" fill="none" stroke="#F2B300" strokeWidth="3.2" strokeLinecap="round" />
    <path d="M20 46a12 12 0 0 1 24 0z" fill="#F2B300" />
    <circle cx="45" cy="17" r="3" fill="#FFD54F" />
    <circle cx="50" cy="25" r="2.2" fill="#FFD54F" />
  </svg>
)

/**
 * Logo officiel FST Settat (asset local). En cas d'échec de
 * chargement, bascule automatiquement sur le monogramme SVG.
 */
export const FstLogo = ({ variant = 'header', inverted = false }: { variant?: FstLogoVariant; inverted?: boolean }) => {
  const [failed, setFailed] = useState(false)
  const size = sizes[variant]

  if (failed) {
    return <MonogramFsts size={size.monogram} />
  }

  return (
    <img
      src={OFFICIAL_LOGO_URL}
      alt="Logo de la Faculté des Sciences et Techniques de Settat"
      height={size.height}
      style={{
        objectFit: 'contain',
        flexShrink: 0,
        filter: inverted ? 'none' : 'drop-shadow(0 1px 2px rgba(7, 27, 54, 0.18))',
      }}
      onError={() => setFailed(true)}
      loading="lazy"
    />
  )
}

/** Bloc « Faculté des Sciences et Techniques de Settat » + Université. */
export const FstWordmark = ({ variant = 'header', inverted = false, compact = false }: { variant?: FstLogoVariant; inverted?: boolean; compact?: boolean }) => {
  const primary = inverted ? '#FFFFFF' : '#1E2A38'
  return (
    <span
      style={{
        fontFamily: 'var(--fsts-font-body)',
        display: 'inline-flex',
        flexDirection: 'column',
        lineHeight: 1.2,
      }}
    >
      <span style={{ fontWeight: 800, color: variant === 'login' ? 'var(--fsts-blue-dark)' : primary, fontSize: variant === 'login' ? 21 : compact ? 13 : 15 }}>
        Faculté des Sciences et Techniques
      </span>
      <span style={{ fontWeight: 600, color: inverted ? 'rgba(255,255,255,0.82)' : 'var(--fsts-text-muted)', fontSize: variant === 'login' ? 13 : compact ? 10.5 : 11.5, letterSpacing: '0.05em', textTransform: 'uppercase' }}>
        Settat · Université Hassan 1er
      </span>
    </span>
  )
}

export default FstLogo