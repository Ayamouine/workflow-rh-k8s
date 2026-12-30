import { useState } from 'react'
import { Outlet } from 'react-router-dom'
import { Box, Drawer, Toolbar, useMediaQuery } from '@mui/material'
import { useTheme } from '@mui/material/styles'
import { GlobalErrorEvents } from '@/components/GlobalErrorEvents'
import { AppHeader } from '@/components/AppHeader'
import { Sidebar } from '@/components/Sidebar'
import { InstitutionFooter } from '@/components/InstitutionFooter'
import { TopBar } from '@/components/TopBar'

const drawerWidth = 272

export const AppLayout = () => {
  const theme = useTheme()
  const isMobile = useMediaQuery(theme.breakpoints.down('md'))
  const [mobileOpen, setMobileOpen] = useState(false)

  return (
    <Box
      sx={{
        display: 'flex',
        minHeight: '100vh',
        position: 'relative',
        isolation: 'isolate',
        '&::before': {
          content: '""',
          position: 'fixed',
          inset: 0,
          zIndex: -2,
          backgroundImage: 'url(/assets/fst_hero_img.jpg)',
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          backgroundRepeat: 'no-repeat',
          backgroundAttachment: 'fixed',
        },
        '&::after': {
          content: '""',
          position: 'fixed',
          inset: 0,
          zIndex: -1,
          background: 'linear-gradient(160deg, rgba(248,250,253,0.94) 0%, rgba(240,244,250,0.9) 45%, rgba(244,247,252,0.94) 100%)',
        },
      }}
    >
      <GlobalErrorEvents />

      <Box sx={{ position: 'fixed', top: 0, left: 0, right: 0, zIndex: theme.zIndex.drawer + 2 }}>
        <TopBar />
        <AppHeader onMenuClick={isMobile ? () => setMobileOpen(true) : undefined} />
      </Box>

      <Box component="nav" sx={{ width: { md: drawerWidth }, flexShrink: { md: 0 } }}>
        <Drawer
          variant={isMobile ? 'temporary' : 'permanent'}
          open={isMobile ? mobileOpen : true}
          onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted: true }}
          sx={{
            '& .MuiDrawer-paper': {
              width: drawerWidth,
              boxSizing: 'border-box',
              borderRight: '1px solid var(--fsts-border)',
              background: 'var(--fsts-surface)',
              top: 'auto',
            },
          }}
        >
          <Toolbar sx={{ minHeight: { xs: 64, md: 64 } }} />
          <Sidebar onNavigate={() => setMobileOpen(false)} />
        </Drawer>
      </Box>

      <Box component="main" sx={{
        flexGrow: 1,
        minWidth: 0,
        display: 'flex',
        flexDirection: 'column',
        pt: '100px',
      }}>
        <Box sx={{
          flex: 1,
          width: '100%',
          maxWidth: 1280,
          mx: 'auto',
          px: { xs: 2, sm: 3, md: 4 },
          py: { xs: 2.5, md: 3.5 },
        }}>
          <Outlet />
        </Box>
        <InstitutionFooter />
      </Box>
    </Box>
  )
}

export default AppLayout
