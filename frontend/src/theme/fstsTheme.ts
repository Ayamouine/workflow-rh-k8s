import { createTheme } from '@mui/material/styles'

/**
 * Identité visuelle officielle FST Settat — palette institutionnelle.
 * Couleurs principales : bleu FST + turquoise/vert FST + or institutionnel.
 */
export const FSTS_COLORS = {
  blue: '#0B4A8B',
  blueDark: '#082F5E',
  blueLight: '#1A6CC8',
  teal: '#0E8A6E',
  tealLight: '#12B890',
  tealDark: '#096B55',
  gold: '#D4A843',
  goldLight: '#E8C96A',
  goldDark: '#B8912E',
  indigo: '#071B36',
  bg: '#F5F7FA',
  bgAlt: '#EDF1F7',
  surface: '#FFFFFF',
  text: '#1A2332',
  textMuted: '#5C6B7A',
  textLight: '#8896A6',
  white: '#FFFFFF',
  success: '#16803C',
  warning: '#D97706',
  danger: '#DC2626',
  info: '#0284C7',
  border: 'rgba(26, 35, 50, 0.08)',
  borderHover: 'rgba(26, 35, 50, 0.15)',
} as const

export const FSTS_FONTS = {
  body: "'Inter', 'Source Sans 3', system-ui, -apple-system, 'Segoe UI', sans-serif",
  display: "'Playfair Display', Georgia, 'Times New Roman', serif",
} as const

export const FSTS_RADIUS = {
  xs: 6,
  sm: 8,
  md: 12,
  lg: 16,
  xl: 20,
} as const

export const fstsTheme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: FSTS_COLORS.blue,
      dark: FSTS_COLORS.blueDark,
      light: FSTS_COLORS.blueLight,
      contrastText: FSTS_COLORS.white,
    },
    secondary: {
      main: FSTS_COLORS.teal,
      dark: FSTS_COLORS.tealDark,
      light: FSTS_COLORS.tealLight,
      contrastText: FSTS_COLORS.white,
    },
    success: { main: FSTS_COLORS.success },
    warning: { main: FSTS_COLORS.warning },
    error: { main: FSTS_COLORS.danger },
    info: { main: FSTS_COLORS.info },
    background: {
      default: FSTS_COLORS.bg,
      paper: FSTS_COLORS.surface,
    },
    text: {
      primary: FSTS_COLORS.text,
      secondary: FSTS_COLORS.textMuted,
    },
    divider: FSTS_COLORS.border,
  },
  shape: {
    borderRadius: FSTS_RADIUS.sm,
  },
  typography: {
    fontFamily: FSTS_FONTS.body,
    h1: { fontWeight: 800, letterSpacing: '-0.025em', fontSize: '2.25rem', lineHeight: 1.2 },
    h2: { fontWeight: 800, letterSpacing: '-0.02em', fontSize: '1.875rem', lineHeight: 1.25 },
    h3: { fontWeight: 700, letterSpacing: '-0.015em', fontSize: '1.5rem', lineHeight: 1.3 },
    h4: { fontWeight: 700, letterSpacing: '-0.01em', fontSize: '1.25rem', lineHeight: 1.35 },
    h5: { fontWeight: 600, fontSize: '1.125rem', lineHeight: 1.4 },
    h6: { fontWeight: 600, fontSize: '1rem', lineHeight: 1.45 },
    subtitle1: { fontWeight: 600, fontSize: '1rem' },
    subtitle2: { fontWeight: 600, fontSize: '0.875rem' },
    body1: { fontSize: '0.9375rem', lineHeight: 1.6 },
    body2: { fontSize: '0.8125rem', lineHeight: 1.55 },
    caption: { fontSize: '0.75rem', lineHeight: 1.5, color: FSTS_COLORS.textMuted },
    overline: { fontSize: '0.6875rem', fontWeight: 700, letterSpacing: '0.08em', textTransform: 'uppercase' as const },
    button: { textTransform: 'none' as const, fontWeight: 600, letterSpacing: '0.01em', fontSize: '0.875rem' },
  },
  shadows: [
    'none',
    '0 1px 2px rgba(7, 27, 54, 0.04), 0 1px 3px rgba(7, 27, 54, 0.06)',
    '0 1px 3px rgba(7, 27, 54, 0.06), 0 4px 12px rgba(7, 27, 54, 0.05)',
    '0 2px 6px rgba(7, 27, 54, 0.06), 0 8px 24px rgba(7, 27, 54, 0.07)',
    '0 4px 12px rgba(7, 27, 54, 0.08), 0 16px 40px rgba(7, 27, 54, 0.08)',
    '0 8px 24px rgba(7, 27, 54, 0.1), 0 20px 56px rgba(7, 27, 54, 0.09)',
    '0 12px 32px rgba(7, 27, 54, 0.12), 0 24px 64px rgba(7, 27, 54, 0.1)',
    '0 16px 40px rgba(7, 27, 54, 0.14), 0 28px 72px rgba(7, 27, 54, 0.11)',
    '0 20px 48px rgba(7, 27, 54, 0.16), 0 32px 80px rgba(7, 27, 54, 0.12)',
    '0 24px 56px rgba(7, 27, 54, 0.18), 0 36px 88px rgba(7, 27, 54, 0.13)',
    '0 28px 64px rgba(7, 27, 54, 0.2), 0 40px 96px rgba(7, 27, 54, 0.14)',
    '0 32px 72px rgba(7, 27, 54, 0.22), 0 44px 104px rgba(7, 27, 54, 0.15)',
    '0 36px 80px rgba(7, 27, 54, 0.24), 0 48px 112px rgba(7, 27, 54, 0.16)',
    '0 40px 88px rgba(7, 27, 54, 0.26), 0 52px 120px rgba(7, 27, 54, 0.17)',
    '0 44px 96px rgba(7, 27, 54, 0.28), 0 56px 128px rgba(7, 27, 54, 0.18)',
    '0 48px 104px rgba(7, 27, 54, 0.3), 0 60px 136px rgba(7, 27, 54, 0.19)',
    '0 52px 112px rgba(7, 27, 54, 0.32), 0 64px 144px rgba(7, 27, 54, 0.2)',
    '0 56px 120px rgba(7, 27, 54, 0.34), 0 68px 152px rgba(7, 27, 54, 0.21)',
    '0 60px 128px rgba(7, 27, 54, 0.36), 0 72px 160px rgba(7, 27, 54, 0.22)',
    '0 64px 136px rgba(7, 27, 54, 0.38), 0 76px 168px rgba(7, 27, 54, 0.23)',
    '0 68px 144px rgba(7, 27, 54, 0.4), 0 80px 176px rgba(7, 27, 54, 0.24)',
    '0 72px 152px rgba(7, 27, 54, 0.42), 0 84px 184px rgba(7, 27, 54, 0.25)',
    '0 76px 160px rgba(7, 27, 54, 0.44), 0 88px 192px rgba(7, 27, 54, 0.26)',
    '0 80px 168px rgba(7, 27, 54, 0.46), 0 92px 200px rgba(7, 27, 54, 0.27)',
    '0 84px 176px rgba(7, 27, 54, 0.48), 0 96px 208px rgba(7, 27, 54, 0.28)',
  ],
  components: {
    MuiButton: {
      defaultProps: { disableElevation: true },
      styleOverrides: {
        root: {
          borderRadius: FSTS_RADIUS.sm,
          fontWeight: 600,
          padding: '8px 20px',
          fontSize: '0.875rem',
          transition: 'all 0.2s ease',
        },
        contained: {
          '&:hover': { transform: 'translateY(-1px)' },
        },
        outlined: {
          borderWidth: 1.5,
          '&:hover': { borderWidth: 1.5 },
        },
      },
    },
    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: FSTS_RADIUS.lg,
          boxShadow: '0 1px 3px rgba(7, 27, 54, 0.04), 0 4px 16px rgba(7, 27, 54, 0.05)',
          border: `1px solid ${FSTS_COLORS.border}`,
          transition: 'box-shadow 0.2s ease, border-color 0.2s ease',
          '&:hover': {
            boxShadow: '0 2px 8px rgba(7, 27, 54, 0.06), 0 8px 32px rgba(7, 27, 54, 0.07)',
            borderColor: FSTS_COLORS.borderHover,
          },
        },
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: { backgroundImage: 'none' },
        rounded: { borderRadius: FSTS_RADIUS.md },
      },
    },
    MuiChip: {
      styleOverrides: {
        root: { borderRadius: 999, fontWeight: 600, fontSize: '0.75rem' },
      },
    },
    MuiOutlinedInput: {
      styleOverrides: {
        root: {
          borderRadius: FSTS_RADIUS.sm,
          transition: 'border-color 0.2s ease, box-shadow 0.2s ease',
          '&:hover .MuiOutlinedInput-notchedOutline': {
            borderColor: FSTS_COLORS.blueLight,
          },
          '&.Mui-focused .MuiOutlinedInput-notchedOutline': {
            borderColor: FSTS_COLORS.blue,
            borderWidth: 1.5,
          },
        },
      },
    },
    MuiDialog: {
      styleOverrides: {
        paper: { borderRadius: FSTS_RADIUS.lg },
      },
    },
    MuiTextField: {
      defaultProps: {
        slotProps: { input: { sx: { '&:-webkit-autofill': { WebkitBoxShadow: '0 0 0 1000px #ffffff inset' } } } },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          fontWeight: 700,
          color: FSTS_COLORS.blueDark,
          backgroundColor: FSTS_COLORS.bgAlt,
          fontSize: '0.8125rem',
          borderBottom: `2px solid ${FSTS_COLORS.borderHover}`,
        },
        body: {
          fontSize: '0.875rem',
          borderBottom: `1px solid ${FSTS_COLORS.border}`,
        },
      },
    },
    MuiTableRow: {
      styleOverrides: {
        root: {
          '&:hover': { backgroundColor: 'rgba(11, 74, 139, 0.02)' },
        },
      },
    },
    MuiTooltip: {
      styleOverrides: {
        tooltip: {
          backgroundColor: FSTS_COLORS.indigo,
          fontSize: '0.75rem',
          fontWeight: 500,
          borderRadius: FSTS_RADIUS.xs,
        },
      },
    },
    MuiAlert: {
      styleOverrides: {
        root: { borderRadius: FSTS_RADIUS.sm, fontSize: '0.875rem' },
      },
    },
    MuiLinearProgress: {
      styleOverrides: {
        root: { borderRadius: 999, backgroundColor: FSTS_COLORS.bgAlt },
      },
    },
  },
})

export default fstsTheme
