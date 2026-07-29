import React, { useState } from 'react';
import {
  Box,
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  MenuItem,
  Stack,
  Tabs,
  Tab,
  Chip,
  Typography,
  IconButton,
  Tooltip,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import BlockIcon from '@mui/icons-material/Block';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import PeopleIcon from '@mui/icons-material/People';
import BusinessIcon from '@mui/icons-material/Business';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { authApi } from '../../services/authApi';
import { PageHeader } from '../../components/common/PageHeader';
import { DataTable, Column, StatisticsCard } from '../../components/common/StatisticsCard';
import { useNotificationStore } from '../../store/useThemeStore';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { StaffUserDto, ClientUserDto } from '../../types';

const staffSchema = z.object({
  matricule: z.string().min(2, 'Matricule is required'),
  email: z.string().email('Invalid email address'),
  firstName: z.string().min(1, 'First name is required'),
  lastName: z.string().min(1, 'Last name is required'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
  role: z.enum(['ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER', 'DRIVER', 'MECHANIC']),
});

type StaffForm = z.infer<typeof staffSchema>;

export const UsersPage: React.FC = () => {
  const queryClient = useQueryClient();
  const showNotification = useNotificationStore((state) => state.showNotification);
  const [modalOpen, setModalOpen] = useState(false);
  const [currentTab, setCurrentTab] = useState(0);

  const { data: staffList = [], isLoading: isLoadingStaff } = useQuery<StaffUserDto[]>({
    queryKey: ['staff-list'],
    queryFn: authApi.getAllStaff,
  });

  const { data: clientList = [], isLoading: isLoadingClients } = useQuery<ClientUserDto[]>({
    queryKey: ['client-list'],
    queryFn: authApi.getAllClients,
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<StaffForm>({
    resolver: zodResolver(staffSchema),
    defaultValues: { role: 'OPERATIONS_MANAGER' },
  });

  const createStaffMutation = useMutation({
    mutationFn: authApi.createStaff,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['staff-list'] });
      showNotification('success', 'Staff account provisioned successfully!');
      setModalOpen(false);
      reset();
    },
  });

  const disableAccountMutation = useMutation({
    mutationFn: ({ id, isClient }: { id: number; isClient: boolean }) =>
      authApi.disableAccount(id, isClient),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: variables.isClient ? ['client-list'] : ['staff-list'] });
      showNotification('success', 'Account disabled successfully');
    },
  });

  const enableAccountMutation = useMutation({
    mutationFn: ({ id, isClient }: { id: number; isClient: boolean }) =>
      authApi.enableAccount(id, isClient),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: variables.isClient ? ['client-list'] : ['staff-list'] });
      showNotification('success', 'Account enabled successfully');
    },
  });

  const onSubmit = (data: StaffForm) => {
    createStaffMutation.mutate(data);
  };

  const staffColumns: Column<StaffUserDto>[] = [
    {
      id: 'matricule',
      label: 'Matricule',
      minWidth: 120,
      render: (row) => (
        <Typography variant="body2" sx={{ fontWeight: 700, fontFamily: 'monospace' }}>
          {row.matricule}
        </Typography>
      ),
    },
    {
      id: 'firstName',
      label: 'Staff Member Name',
      minWidth: 160,
      render: (row) => (
        <Typography variant="body2" sx={{ fontWeight: 600 }}>
          {row.firstName} {row.lastName}
        </Typography>
      ),
    },
    { id: 'email', label: 'Email Address', minWidth: 180 },
    {
      id: 'role',
      label: 'Role',
      minWidth: 140,
      render: (row) => <Chip label={row.role} size="small" color="primary" sx={{ fontWeight: 600 }} />,
    },
    {
      id: 'enabled',
      label: 'Account Status',
      minWidth: 130,
      render: (row) => (
        <Chip
          label={row.enabled ? 'ACTIVE' : 'DISABLED'}
          size="small"
          color={row.enabled ? 'success' : 'error'}
          sx={{ fontWeight: 700 }}
        />
      ),
    },
    {
      id: 'createdAt',
      label: 'Provision Date',
      minWidth: 140,
      render: (row) => new Date(row.createdAt).toLocaleDateString(),
    },
    {
      id: 'actions',
      label: 'Actions',
      minWidth: 100,
      align: 'right',
      render: (row) => (
        <Box>
          {row.enabled ? (
            <Tooltip title="Disable Account">
              <IconButton
                color="error"
                size="small"
                onClick={() => disableAccountMutation.mutate({ id: row.id, isClient: false })}
              >
                <BlockIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          ) : (
            <Tooltip title="Enable Account">
              <IconButton
                color="success"
                size="small"
                onClick={() => enableAccountMutation.mutate({ id: row.id, isClient: false })}
              >
                <CheckCircleIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          )}
        </Box>
      ),
    },
  ];

  const clientColumns: Column<ClientUserDto>[] = [
    {
      id: 'companyName',
      label: 'Company Name',
      minWidth: 180,
      render: (row) => (
        <Typography variant="body2" sx={{ fontWeight: 700 }}>
          {row.companyName}
        </Typography>
      ),
    },
    {
      id: 'responsibleFirstName',
      label: 'Representative',
      minWidth: 160,
      render: (row) => `${row.responsibleFirstName} ${row.responsibleLastName}`,
    },
    { id: 'email', label: 'Corporate Email', minWidth: 180 },
    {
      id: 'enabled',
      label: 'Status',
      minWidth: 120,
      render: (row) => (
        <Chip
          label={row.enabled ? 'ACTIVE' : 'DISABLED'}
          size="small"
          color={row.enabled ? 'success' : 'error'}
          sx={{ fontWeight: 700 }}
        />
      ),
    },
    {
      id: 'createdAt',
      label: 'Registration Date',
      minWidth: 140,
      render: (row) => new Date(row.createdAt).toLocaleDateString(),
    },
    {
      id: 'actions',
      label: 'Actions',
      minWidth: 100,
      align: 'right',
      render: (row) => (
        <Box>
          {row.enabled ? (
            <Tooltip title="Disable Client Account">
              <IconButton
                color="error"
                size="small"
                onClick={() => disableAccountMutation.mutate({ id: row.id, isClient: true })}
              >
                <BlockIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          ) : (
            <Tooltip title="Enable Client Account">
              <IconButton
                color="success"
                size="small"
                onClick={() => enableAccountMutation.mutate({ id: row.id, isClient: true })}
              >
                <CheckCircleIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          )}
        </Box>
      ),
    },
  ];

  return (
    <Box>
      <PageHeader
        title="User & Staff Administration"
        subtitle="Manage staff user credentials, monitor registered client companies, and configure system permissions"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setModalOpen(true)}>
            Provision Staff User
          </Button>
        }
      />

      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ mb: 3 }}>
        <Box sx={{ flex: 1 }}>
          <StatisticsCard
            title="Total Staff Users"
            value={staffList.length}
            icon={<PeopleIcon color="primary" />}
            color="#3b82f6"
            subtitle="Registered employees & dispatchers"
          />
        </Box>
        <Box sx={{ flex: 1 }}>
          <StatisticsCard
            title="Total Corporate Clients"
            value={clientList.length}
            icon={<BusinessIcon color="secondary" />}
            color="#8b5cf6"
            subtitle="Registered client companies"
          />
        </Box>
      </Stack>

      <Box sx={{ borderBottom: 1, borderColor: 'divider', mb: 2 }}>
        <Tabs value={currentTab} onChange={(_, newVal) => setCurrentTab(newVal)}>
          <Tab label={`Staff Roster (${staffList.length})`} />
          <Tab label={`Corporate Clients (${clientList.length})`} />
        </Tabs>
      </Box>

      {currentTab === 0 && (
        <DataTable
          columns={staffColumns}
          rows={staffList}
          loading={isLoadingStaff}
          searchPlaceholder="Search staff by matricule, name, email, or role..."
          getRowId={(row) => row.id}
          emptyMessage="No staff members registered"
        />
      )}

      {currentTab === 1 && (
        <DataTable
          columns={clientColumns}
          rows={clientList}
          loading={isLoadingClients}
          searchPlaceholder="Search corporate clients by company, name, or email..."
          getRowId={(row) => row.id}
          emptyMessage="No corporate clients registered"
        />
      )}

      <Dialog open={modalOpen} onClose={() => setModalOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700 }}>Provision New Staff Account</DialogTitle>
        <form onSubmit={handleSubmit(onSubmit)}>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              <Stack direction="row" spacing={2}>
                <TextField
                  label="Staff Matricule"
                  placeholder="e.g. STF-00100 or DRV-0020"
                  fullWidth
                  {...register('matricule')}
                  error={!!errors.matricule}
                  helperText={errors.matricule?.message}
                />
                <TextField
                  select
                  label="System Role"
                  fullWidth
                  defaultValue="OPERATIONS_MANAGER"
                  {...register('role')}
                >
                  <MenuItem value="ADMIN">ADMIN</MenuItem>
                  <MenuItem value="FLEET_MANAGER">FLEET_MANAGER</MenuItem>
                  <MenuItem value="OPERATIONS_MANAGER">OPERATIONS_MANAGER</MenuItem>
                  <MenuItem value="DRIVER">DRIVER</MenuItem>
                  <MenuItem value="MECHANIC">MECHANIC</MenuItem>
                </TextField>
              </Stack>

              <Stack direction="row" spacing={2}>
                <TextField
                  label="First Name"
                  fullWidth
                  {...register('firstName')}
                  error={!!errors.firstName}
                  helperText={errors.firstName?.message}
                />
                <TextField
                  label="Last Name"
                  fullWidth
                  {...register('lastName')}
                  error={!!errors.lastName}
                  helperText={errors.lastName?.message}
                />
              </Stack>

              <TextField
                label="Staff Email Address"
                type="email"
                fullWidth
                {...register('email')}
                error={!!errors.email}
                helperText={errors.email?.message}
              />

              <TextField
                label="Temporary Password"
                type="password"
                fullWidth
                {...register('password')}
                error={!!errors.password}
                helperText={errors.password?.message}
              />
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setModalOpen(false)} color="inherit">
              Cancel
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              Provision Staff
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};
