import React, { useState } from 'react';
import { Box, Container, CssBaseline, ThemeProvider } from '@mui/material';
import { Outlet } from 'react-router-dom';
import { TopNav } from './TopNav';
import { CollapsibleSidebar } from './CollapsibleSidebar';
import { NotificationToast } from '../common/NotificationToast';
import { ChangePasswordModal } from '../../features/auth/ChangePasswordModal';
import { useThemeStore } from '../../store/useThemeStore';
import { getAppTheme } from '../../theme/theme';

export const AppLayout: React.FC = () => {
  const { mode } = useThemeStore();
  const theme = getAppTheme(mode);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [changePasswordOpen, setChangePasswordOpen] = useState(false);

  const drawerWidth = 260;

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Box sx={{ display: 'flex', minHeight: '100vh', backgroundColor: 'background.default' }}>
        <CollapsibleSidebar
          mobileOpen={mobileOpen}
          onCloseMobile={() => setMobileOpen(false)}
          drawerWidth={drawerWidth}
        />

        <Box sx={{ flexGrow: 1, display: 'flex', flexDirection: 'column', width: { lg: `calc(100% - ${drawerWidth}px)` } }}>
          <TopNav
            onToggleMobileSidebar={() => setMobileOpen(!mobileOpen)}
            onChangePasswordOpen={() => setChangePasswordOpen(true)}
          />

          <Box component="main" sx={{ flexGrow: 1, p: { xs: 2, sm: 3, md: 4 } }}>
            <Container maxWidth="xl" disableGutters>
              <Outlet />
            </Container>
          </Box>
        </Box>
      </Box>

      <NotificationToast />
      <ChangePasswordModal
        open={changePasswordOpen}
        onClose={() => setChangePasswordOpen(false)}
      />
    </ThemeProvider>
  );
};
