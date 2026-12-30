import { Chip } from '@mui/material'
import { ROLE_LABELS } from '@/utils/referenceData'
import type { RoleName } from '@/types/auth'

const ROLE_STYLES: Record<RoleName, { bg: string; fg: string }> = {
  ADMIN: { bg: '#FDE8E8', fg: '#9B1C1C' },
  EMPLOYE: { bg: '#E6F0FA', fg: '#0B4A8B' },
  CHEF_SERVICE: { bg: '#E4F2E9', fg: '#14532D' },
  RH: { bg: '#F1E9FB', fg: '#6B21A8' },
  DIRECTION: { bg: '#FDF1E3', fg: '#8A5A00' },
}

/**
 * Badge de rôle utilisateur — couleurs douces de l'identité FST.
 */
export const RoleBadge = ({ role }: { role: RoleName }) => {
  const style = ROLE_STYLES[role] ?? { bg: '#EEF1F5', fg: '#5A6978' }
  return (
    <Chip
      size="small"
      label={ROLE_LABELS[role] ?? role}
      sx={{ bgcolor: style.bg, color: style.fg, fontWeight: 600, border: 'none', borderRadius: 999 }}
    />
  )
}

export default RoleBadge