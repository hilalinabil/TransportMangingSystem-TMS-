import React, { useState, useMemo } from 'react';
import {
  Box,
  Card,
  Chip,
  Stack,
  Typography,
  Avatar,
  IconButton,
  Tooltip,
  Drawer,
  Divider,
  InputAdornment,
  TextField,
  Button,
} from '@mui/material';
import HistoryIcon from '@mui/icons-material/History';
import SecurityIcon from '@mui/icons-material/Security';
import PeopleIcon from '@mui/icons-material/People';
import SearchIcon from '@mui/icons-material/Search';
import CloseIcon from '@mui/icons-material/Close';
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos';
import PersonIcon from '@mui/icons-material/Person';
import BusinessIcon from '@mui/icons-material/Business';
import FilterListIcon from '@mui/icons-material/FilterList';

import { useQuery } from '@tanstack/react-query';
import { auditLogApi } from '../../services/domainApi';
import { authApi } from '../../services/authApi';
import { PageHeader, StatusBadge } from '../../components/common/PageHeader';
import { DataTable, Column, StatisticsCard } from '../../components/common/StatisticsCard';
import { AuditLogDto, StaffUserDto, ClientUserDto } from '../../types';

interface UnifiedUser {
  id: string; // Unique string key
  username: string; // Used to filter audit logs (matricule for staff, email for client)
  name: string;
  email: string;
  role: string;
  userType: 'STAFF' | 'CLIENT';
  enabled: boolean;
  activityCount: number;
  lastActive?: string;
}

export const AuditLogsPage: React.FC = () => {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedUser, setSelectedUser] = useState<UnifiedUser | null>(null);
  const [logFilterQuery, setLogFilterQuery] = useState('');

  // Fetch audit logs
  const { data: allLogs = [], isLoading: isLoadingLogs } = useQuery<AuditLogDto[]>({
    queryKey: ['audit-logs'],
    queryFn: auditLogApi.getAll,
    refetchInterval: 10000,
  });

  // Fetch staff users
  const { data: staffList = [], isLoading: isLoadingStaff } = useQuery<StaffUserDto[]>({
    queryKey: ['all-staff'],
    queryFn: authApi.getAllStaff,
  });

  // Fetch client users
  const { data: clientList = [], isLoading: isLoadingClients } = useQuery<ClientUserDto[]>({
    queryKey: ['all-clients'],
    queryFn: authApi.getAllClients,
  });

  // Combine staff and clients into a unified user list with activity counts
  const unifiedUsers = useMemo<UnifiedUser[]>(() => {
    const logCounts: Record<string, { count: number; lastTimestamp: string }> = {};

    allLogs.forEach((log) => {
      if (!logCounts[log.actorUsername]) {
        logCounts[log.actorUsername] = { count: 0, lastTimestamp: log.timestamp };
      }
      logCounts[log.actorUsername].count += 1;
    });

    const staffUsers: UnifiedUser[] = staffList.map((s) => ({
      id: `staff-${s.id}`,
      username: s.matricule,
      name: `${s.firstName} ${s.lastName}`,
      email: s.email,
      role: s.role,
      userType: 'STAFF',
      enabled: s.enabled,
      activityCount: logCounts[s.matricule]?.count || 0,
      lastActive: logCounts[s.matricule]?.lastTimestamp || s.lastLoginAt,
    }));

    const clientUsers: UnifiedUser[] = clientList.map((c) => ({
      id: `client-${c.id}`,
      username: c.email,
      name: c.companyName || `${c.responsibleFirstName} ${c.responsibleLastName}`,
      email: c.email,
      role: 'CLIENT',
      userType: 'CLIENT',
      enabled: c.enabled,
      activityCount: logCounts[c.email]?.count || 0,
      lastActive: logCounts[c.email]?.lastTimestamp || c.lastLoginAt,
    }));

    return [...staffUsers, ...clientUsers];
  }, [allLogs, staffList, clientList]);

  // Query logs for selected user when drawer opens
  const { data: userLogs = [], isLoading: isLoadingUserLogs } = useQuery<AuditLogDto[]>({
    queryKey: ['user-audit-logs', selectedUser?.username],
    queryFn: () => auditLogApi.getByUser(selectedUser!.username),
    enabled: !!selectedUser,
  });

  const getActionColor = (action: string) => {
    if (action.includes('LOGIN')) return 'info';
    if (action.includes('CREATE') || action.includes('REGISTER')) return 'success';
    if (action.includes('DISABLE') || action.includes('DELETE')) return 'error';
    if (action.includes('ENABLE') || action.includes('UPDATE')) return 'warning';
    return 'default';
  };

  const getRoleColor = (role: string) => {
    switch (role) {
      case 'SUPER_ADMIN':
        return '#ef4444';
      case 'ADMIN':
        return '#f97316';
      case 'FLEET_MANAGER':
        return '#3b82f6';
      case 'OPERATIONS_MANAGER':
        return '#8b5cf6';
      case 'DRIVER':
        return '#10b981';
      case 'MECHANIC':
        return '#14b8a6';
      case 'CLIENT':
        return '#ec4899';
      default:
        return '#6b7280';
    }
  };

  const userDirectoryColumns: Column<UnifiedUser>[] = [
    {
      id: 'name',
      label: 'App User',
      minWidth: 200,
      render: (row) => (
        <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center' }}>
          <Avatar
            sx={{
              bgcolor: getRoleColor(row.role),
              width: 38,
              height: 38,
              fontSize: '0.9rem',
              fontWeight: 700,
            }}
          >
            {row.userType === 'CLIENT' ? <BusinessIcon fontSize="small" /> : row.name.charAt(0)}
          </Avatar>
          <Box>
            <Typography variant="subtitle2" sx={{ fontWeight: 700 }}>
              {row.name}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              {row.email} • ID: <span style={{ fontFamily: 'monospace' }}>{row.username}</span>
            </Typography>
          </Box>
        </Stack>
      ),
    },
    {
      id: 'userType',
      label: 'Type',
      minWidth: 100,
      render: (row) => (
        <Chip
          icon={row.userType === 'STAFF' ? <PersonIcon fontSize="small" /> : <BusinessIcon fontSize="small" />}
          label={row.userType}
          size="small"
          variant="outlined"
          color={row.userType === 'STAFF' ? 'primary' : 'secondary'}
        />
      ),
    },
    {
      id: 'role',
      label: 'System Role',
      minWidth: 140,
      render: (row) => (
        <Chip
          label={row.role}
          size="small"
          sx={{
            fontWeight: 700,
            bgcolor: `${getRoleColor(row.role)}15`,
            color: getRoleColor(row.role),
            border: `1px solid ${getRoleColor(row.role)}40`,
          }}
        />
      ),
    },
    {
      id: 'activityCount',
      label: 'Audit Log Entries',
      align: 'center',
      minWidth: 140,
      render: (row) => (
        <Chip
          label={`${row.activityCount} Activities`}
          size="small"
          color={row.activityCount > 0 ? 'primary' : 'default'}
          sx={{ fontWeight: 600 }}
        />
      ),
    },
    {
      id: 'enabled',
      label: 'Account Status',
      minWidth: 120,
      render: (row) => <StatusBadge status={row.enabled ? 'ACTIVE' : 'DISABLED'} />,
    },
    {
      id: 'actions',
      label: 'Inspect Audit Trail',
      align: 'right',
      minWidth: 150,
      render: (row) => (
        <Button
          variant="outlined"
          size="small"
          endIcon={<ArrowForwardIosIcon sx={{ fontSize: '10px !important' }} />}
          onClick={() => setSelectedUser(row)}
          sx={{ borderRadius: 2 }}
        >
          View Activity
        </Button>
      ),
    },
  ];

  const userAuditLogColumns: Column<AuditLogDto>[] = [
    {
      id: 'timestamp',
      label: 'Timestamp',
      minWidth: 170,
      render: (row) => (
        <Typography variant="body2" sx={{ fontWeight: 600, fontFamily: 'monospace' }}>
          {new Date(row.timestamp).toLocaleString()}
        </Typography>
      ),
    },
    {
      id: 'action',
      label: 'Action Performed',
      minWidth: 150,
      render: (row) => <Chip label={row.action} size="small" color={getActionColor(row.action)} sx={{ fontWeight: 700 }} />,
    },
    {
      id: 'module',
      label: 'Module',
      minWidth: 110,
      render: (row) => <Chip label={row.module} size="small" variant="filled" sx={{ bgcolor: 'action.hover' }} />,
    },
    {
      id: 'details',
      label: 'Recorded Activity Details',
      minWidth: 260,
      render: (row) => <Typography variant="body2" sx={{ color: 'text.primary' }}>{row.details}</Typography>,
    },
  ];

  return (
    <Box>
      <PageHeader
        title="User Audit Directory & Security Activity"
        subtitle="Select any registered application user to inspect their individual security audit log and activity history"
      />

      <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ mb: 3 }}>
        <Box sx={{ flex: 1 }}>
          <StatisticsCard
            title="Monitored App Users"
            value={unifiedUsers.length}
            icon={<PeopleIcon color="primary" />}
            color="#3b82f6"
            subtitle={`${staffList.length} Staff • ${clientList.length} Clients`}
          />
        </Box>
        <Box sx={{ flex: 1 }}>
          <StatisticsCard
            title="Total Recorded Activities"
            value={allLogs.length}
            icon={<HistoryIcon color="info" />}
            color="#8b5cf6"
            subtitle="Immutable activity logs in auth_db"
          />
        </Box>
        <Box sx={{ flex: 1 }}>
          <StatisticsCard
            title="Security Audit State"
            value="PROTECTED"
            icon={<SecurityIcon color="success" />}
            color="#10b981"
            subtitle="Granular user-level tracking enabled"
          />
        </Box>
      </Stack>

      <Card sx={{ p: 1 }}>
        <DataTable
          columns={userDirectoryColumns}
          rows={unifiedUsers}
          loading={isLoadingStaff || isLoadingClients || isLoadingLogs}
          searchPlaceholder="Search users by name, matricule, email, or role..."
          onSearchChange={setSearchQuery}
          getRowId={(row) => row.id}
          emptyMessage="No application users found"
        />
      </Card>

      {/* Slide-out User Activity Inspection Drawer */}
      <Drawer
        anchor="right"
        open={!!selectedUser}
        onClose={() => setSelectedUser(null)}
        slotProps={{
          paper: {
            sx: {
              width: { xs: '100%', md: 750 },
              p: 3,
              boxSizing: 'border-box',
            },
          },
        }}
      >
        {selectedUser && (
          <Box>
            <Stack direction="row" sx={{ alignItems: 'center', justifyContent: 'space-between', mb: 2 }}>
              <Typography variant="h6" sx={{ fontWeight: 700 }}>
                User Activity Audit Trail
              </Typography>
              <IconButton onClick={() => setSelectedUser(null)} size="small">
                <CloseIcon />
              </IconButton>
            </Stack>

            <Divider sx={{ mb: 3 }} />

            {/* Selected User Header Card */}
            <Card
              variant="outlined"
              sx={{
                p: 2.5,
                mb: 3,
                bgcolor: 'background.default',
                borderRadius: 3,
                border: `1.5px solid ${getRoleColor(selectedUser.role)}30`,
              }}
            >
              <Stack direction="row" spacing={2} sx={{ alignItems: 'center' }}>
                <Avatar
                  sx={{
                    bgcolor: getRoleColor(selectedUser.role),
                    width: 52,
                    height: 52,
                    fontSize: '1.2rem',
                    fontWeight: 700,
                  }}
                >
                  {selectedUser.name.charAt(0)}
                </Avatar>
                <Box sx={{ flex: 1 }}>
                  <Stack direction="row" spacing={1} sx={{ alignItems: 'center', mb: 0.5 }}>
                    <Typography variant="h6" sx={{ fontWeight: 700 }}>
                      {selectedUser.name}
                    </Typography>
                    <Chip
                      label={selectedUser.role}
                      size="small"
                      sx={{
                        fontWeight: 700,
                        bgcolor: `${getRoleColor(selectedUser.role)}20`,
                        color: getRoleColor(selectedUser.role),
                      }}
                    />
                  </Stack>
                  <Typography variant="body2" color="text.secondary">
                    Identifier: <span style={{ fontFamily: 'monospace', fontWeight: 600 }}>{selectedUser.username}</span> • Email: {selectedUser.email}
                  </Typography>
                </Box>
              </Stack>
            </Card>

            {/* Audit Logs Table for Selected User */}
            <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 1.5, display: 'flex', alignItems: 'center', gap: 1 }}>
              <HistoryIcon fontSize="small" color="primary" />
              Recorded Actions & Activity Timeline ({userLogs.length})
            </Typography>

            <DataTable
              columns={userAuditLogColumns}
              rows={userLogs}
              loading={isLoadingUserLogs}
              searchPlaceholder="Filter activities by action, module, or details..."
              onSearchChange={setLogFilterQuery}
              getRowId={(row) => row.id}
              emptyMessage={`No recorded activity logs found for user ${selectedUser.name}`}
            />
          </Box>
        )}
      </Drawer>
    </Box>
  );
};
