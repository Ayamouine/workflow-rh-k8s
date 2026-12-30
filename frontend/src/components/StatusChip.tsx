import type { ReactNode } from 'react'
import { Box, Chip, Tooltip } from '@mui/material'
import { STATUT_LABELS } from '@/utils/referenceData'
import type { StatutDemandeDocument } from '@/types/demandes'

interface StatusVisual {
  bg: string
  fg: string
  dot: string
  ring: string
  icon: ReactNode
  description: string
}

/** Icône générique (pastille de statut) — point avec halo discret. */
const Dot = ({ color }: { color: string }) => (
  <Box component="span" sx={{ display: 'inline-flex', alignItems: 'center' }} aria-hidden="true">
    <Box
      component="span"
      sx={{
        width: 9,
        height: 9,
        borderRadius: '50%',
        bgcolor: color,
        boxShadow: `0 0 0 3px ${color}22`,
        flexShrink: 0,
      }}
    />
  </Box>
)

/**
 * Identité visuelle des statuts — source de vérité centralisée.
 * Chaque statut du backend a une couleur, un libellé et une description.
 */
export const STATUS_VISUALS: Record<StatutDemandeDocument, StatusVisual> = {
  EN_ATTENTE: {
    bg: '#FFF4E0',
    fg: '#8A5A00',
    dot: '#F2A313',
    ring: 'rgba(242, 163, 19, 0.25)',
    icon: <Dot color="#F2A313" />,
    description: 'Demande déposée, en attente de prise en charge.',
  },
  EN_COURS_TRAITEMENT: {
    bg: '#E6F0FA',
    fg: '#0B4A8B',
    dot: '#1A6CC8',
    ring: 'rgba(26, 108, 200, 0.25)',
    icon: <Dot color="#1A6CC8" />,
    description: 'Demande en cours de traitement dans le circuit de validation.',
  },
  MODIFICATION_DEMANDEE: {
    bg: '#F3ECFC',
    fg: '#6B21A8',
    dot: '#9D6FD1',
    ring: 'rgba(157, 111, 209, 0.25)',
    icon: <Dot color="#9D6FD1" />,
    description: 'Des modifications ont été demandées au demandeur.',
  },
  VALIDEE: {
    bg: '#E4F2E9',
    fg: '#14532D',
    dot: '#1B7F3B',
    ring: 'rgba(27, 127, 59, 0.25)',
    icon: <Dot color="#1B7F3B" />,
    description: 'Demande validée par le circuit de validation.',
  },
  REJETEE: {
    bg: '#FCE9E4',
    fg: '#9A3412',
    dot: '#D6451A',
    ring: 'rgba(214, 69, 26, 0.25)',
    icon: <Dot color="#D6451A" />,
    description: 'Demande rejetée pendant le traitement.',
  },
  DOCUMENT_DISPONIBLE: {
    bg: '#E0F2FE',
    fg: '#075985',
    dot: '#0369A1',
    ring: 'rgba(3, 105, 161, 0.25)',
    icon: <Dot color="#0369A1" />,
    description: 'Le document final est disponible au téléchargement.',
  },
  ANNULEE: {
    bg: '#EEF1F5',
    fg: '#5A6978',
    dot: '#9CA9B8',
    ring: 'rgba(156, 169, 184, 0.25)',
    icon: <Dot color="#9CA9B8" />,
    description: 'Demande annulée.',
  },
}

const DEFAULT_VISUAL = STATUS_VISUALS.ANNULEE

/**
 * Badge de statut centralisé : libellé, couleur, icône et info-bulle.
 * Utiliser ce composable partout (tableaux, détail, historique, notifications).
 */
export const StatusBadge = ({
  status,
  showTooltip = true,
  size = 'medium',
}: {
  status: StatutDemandeDocument
  showTooltip?: boolean
  size?: 'small' | 'medium'
}) => {
  const visual = STATUS_VISUALS[status] ?? DEFAULT_VISUAL
  const label = STATUT_LABELS[status] ?? status

  const chip = (
    <Chip
      size={size === 'small' ? 'small' : 'medium'}
      label={label}
      icon={visual.icon as never}
      sx={{
        bgcolor: visual.bg,
        color: visual.fg,
        fontWeight: 700,
        fontSize: size === 'small' ? '0.6875rem' : '0.75rem',
        borderRadius: 999,
        px: 0.5,
        border: 'none',
        boxShadow: `inset 0 0 0 1px ${visual.ring}`,
        '& .MuiChip-label': { display: 'flex', alignItems: 'center', gap: 0.75, pl: 1, pr: 0.75 },
      }}
    />
  )

  if (!showTooltip) return chip

  return (
    <Tooltip title={visual.description} arrow placement="top">
      {chip}
    </Tooltip>
  )
}

/** Variante compacte sans info-bulle (listes denses). */
export const StatusChip = StatusBadge

export default StatusBadge