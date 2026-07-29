import React from 'react';
import {
  Drawer,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Box,
  Typography,
  Divider,
} from '@mui/material';
import DashboardIcon from '@mui/icons-material/Dashboard';
import DirectionsCarIcon from '@mui/icons-material/DirectionsCar';
import PersonIcon from '@mui/icons-material/Person';
import AssignmentIcon from '@mui/icons-material/Assignment';
import ExploreIcon from '@mui/icons-material/Explore';
import BuildIcon from '@mui/icons-material/Build';
import AdminPanelSettingsIcon from '@mui/icons-material/AdminPanelSettings';
import HistoryIcon from '@mui/icons-material/History';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../store/useAuthStore';
import { Role } from '../../types';

interface NavItem {
  label: string;
  path: string;
  icon: React.ReactNode;
  allowedRoles: Role[];
}

const navItems: NavItem[] = [
  {
    label: 'Dashboard',
    path: '/dashboard',
    icon: <DashboardIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER', 'DRIVER', 'CLIENT'],
  },
  {
    label: 'Vehicles Fleet',
    path: '/vehicles',
    icon: <DirectionsCarIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER'],
  },
  {
    label: 'Driver Profiles',
    path: '/drivers',
    icon: <PersonIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER'],
  },
  {
    label: 'Transport Requests',
    path: '/requests',
    icon: <AssignmentIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER', 'CLIENT'],
  },
  {
    label: 'Missions Dispatch',
    path: '/missions',
    icon: <ExploreIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER', 'DRIVER', 'CLIENT'],
  },
  {
    label: 'Maintenance',
    path: '/maintenance',
    icon: <BuildIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'MECHANIC'],
  },
  {
    label: 'User Management',
    path: '/users',
    icon: <AdminPanelSettingsIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN'],
  },
  {
    label: 'Audit Logs',
    path: '/audit-logs',
    icon: <HistoryIcon />,
    allowedRoles: ['SUPER_ADMIN', 'ADMIN'],
  },
];

interface CollapsibleSidebarProps {
  mobileOpen: boolean;
  onCloseMobile: () => void;
  drawerWidth?: number;
}

export const CollapsibleSidebar: React.FC<CollapsibleSidebarProps> = ({
  mobileOpen,
  onCloseMobile,
  drawerWidth = 260,
}) => {
  const location = useLocation();
  const navigate = useNavigate();
  const { user } = useAuthStore();

  const userRole = user?.role as Role;
  const filteredNavItems = navItems.filter((item) => userRole && item.allowedRoles.includes(userRole));

  const drawerContent = (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <Box sx={{ p: 2.5, display: 'flex', alignItems: 'center' }}>
        <Typography variant="overline" color="text.secondary" sx={{ letterSpacing: 1.5, fontWeight: 700 }}>
          Main Navigation
        </Typography>
      </Box>

      <Divider />

      <List sx={{ px: 1.5, py: 2, flexGrow: 1 }}>
        {filteredNavItems.map((item) => {
          const isActive = location.pathname === item.path || location.pathname.startsWith(`${item.path}/`);

          return (
            <ListItemButton
              key={item.path}
              onClick={() => {
                navigate(item.path);
                onCloseMobile();
              }}
              selected={isActive}
              sx={{
                borderRadius: 2,
                mb: 0.5,
                '&.Mui-selected': {
                  backgroundColor: 'primary.main',
                  color: 'primary.contrastText',
                  '& .MuiListItemIcon-root': {
                    color: 'primary.contrastText',
                  },
                  '&:hover': {
                    backgroundColor: 'primary.dark',
                  },
                },
              }}
            >
              <ListItemIcon sx={{ minWidth: 40, color: isActive ? 'inherit' : 'text.secondary' }}>
                {item.icon}
              </ListItemIcon>
              <ListItemText
                primary={item.label}
                slotProps={{
                  primary: {
                    sx: {
                      fontSize: '0.9rem',
                      fontWeight: isActive ? 700 : 500,
                    },
                  },
                }}
              />
            </ListItemButton>
          );
        })}
      </List>

      <Divider />

      <Box sx={{ p: 2, textAlign: 'center' }}>
        <Typography variant="caption" color="text.secondary" sx={{ display: 'block' }}>
          TMS Enterprise v1.0
        </Typography>
        <Typography variant="caption" color="text.secondary">
          © 2026 Transport Systems
        </Typography>
      </Box>
    </Box>
  );

  return (
    <>
      <Drawer
        variant="temporary"
        open={mobileOpen}
        onClose={onCloseMobile}
        ModalProps={{ keepMounted: true }}
        sx={{
          display: { xs: 'block', lg: 'none' },
          '& .MuiDrawer-paper': { boxSizing: 'border-box', width: drawerWidth },
        }}
      >
        {drawerContent}
      </Drawer>

      <Drawer
        variant="permanent"
        sx={{
          display: { xs: 'none', lg: 'block' },
          width: drawerWidth,
          flexShrink: 0,
          '& .MuiDrawer-paper': {
            boxSizing: 'border-box',
            width: drawerWidth,
            borderRight: (theme) => `1px solid ${theme.palette.divider}`,
          },
        }}
        open
      >
        {drawerContent}
      </Drawer>
    </>
  );
};
