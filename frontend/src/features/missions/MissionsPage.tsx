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
  IconButton,
  Tooltip,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { missionApi, requestApi, vehicleApi, driverApi } from '../../services/domainApi';
import { MissionDto, MissionCreateRequest, MissionStatus } from '../../types';
import { PageHeader } from '../../components/common/PageHeader';
import { DataTable, Column } from '../../components/common/StatisticsCard';
import { StatusBadge } from '../../components/common/PageHeader';
import { useAuthStore } from '../../store/useAuthStore';
import { useNotificationStore } from '../../store/useThemeStore';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const missionSchema = z
  .object({
    transportRequestId: z.number().min(1, 'Please select a transport request'),
    vehicleId: z.number().min(1, 'Please select a vehicle'),
    driverProfileId: z.number().min(1, 'Please select a driver'),
    plannedStartDate: z.string().min(1, 'Planned start date is required'),
    plannedEndDate: z.string().min(1, 'Planned end date is required'),
  })
  .refine(
    (data) => {
      const start = new Date(data.plannedStartDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      return start >= today;
    },
    {
      message: 'Planned start date cannot be in the past',
      path: ['plannedStartDate'],
    }
  )
  .refine(
    (data) => {
      const start = new Date(data.plannedStartDate);
      const end = new Date(data.plannedEndDate);
      return end >= start;
    },
    {
      message: 'Planned end date must be on or after planned start date',
      path: ['plannedEndDate'],
    }
  );

type FormValues = z.infer<typeof missionSchema>;

export const MissionsPage: React.FC = () => {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();
  const showNotification = useNotificationStore((state) => state.showNotification);

  const isDriver = user?.role === 'DRIVER';
  const isClient = user?.role === 'CLIENT';
  const canDispatch = user?.role === 'SUPER_ADMIN' || user?.role === 'ADMIN' || user?.role === 'OPERATIONS_MANAGER';

  const [createModalOpen, setCreateModalOpen] = useState(false);

  const { data: missions = [], isLoading } = useQuery({
    queryKey: ['missions', isDriver || isClient],
    queryFn: (isDriver || isClient) ? missionApi.getMyMissions : missionApi.getAll,
  });

  const { data: requests = [] } = useQuery({
    queryKey: ['approvedRequests', missions],
    queryFn: async () => {
      const res = await requestApi.getAll();
      const dispatchedRequestIds = new Set(
        missions.filter((m) => m.status !== 'CANCELLED').map((m) => m.transportRequestId)
      );
      return res.filter((r) => r.status === 'APPROVED' && !dispatchedRequestIds.has(r.id));
    },
    enabled: canDispatch,
  });

  const { data: vehicles = [] } = useQuery({
    queryKey: ['availableVehicles'],
    queryFn: async () => {
      const res = await vehicleApi.getAll();
      return res.filter((v) => v.status === 'AVAILABLE');
    },
    enabled: canDispatch,
  });

  const { data: drivers = [] } = useQuery({
    queryKey: ['availableDrivers'],
    queryFn: async () => {
      const res = await driverApi.getAll();
      return res.filter((d) => d.availabilityStatus === 'AVAILABLE');
    },
    enabled: canDispatch,
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(missionSchema),
  });

  const createMutation = useMutation({
    mutationFn: missionApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['missions'] });
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      queryClient.invalidateQueries({ queryKey: ['drivers'] });
      showNotification('success', 'Mission dispatched successfully!');
      setCreateModalOpen(false);
      reset();
    },
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: MissionStatus }) =>
      missionApi.updateStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['missions'] });
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      queryClient.invalidateQueries({ queryKey: ['drivers'] });
      showNotification('success', 'Mission status updated successfully!');
    },
  });

  const onSubmit = (data: FormValues) => {
    // Append time and ensure plannedStartDate is in the future for Spring Boot @Future validation
    const now = new Date();
    const futureHour = (now.getHours() + 2) % 24;
    const hourStr = String(futureHour).padStart(2, '0');
    
    const formattedData: MissionCreateRequest = {
      ...data,
      plannedStartDate: `${data.plannedStartDate}T${hourStr}:00:00`,
      plannedEndDate: `${data.plannedEndDate}T23:59:59`,
    };
    createMutation.mutate(formattedData);
  };

  const columns: Column<MissionDto>[] = [
    { id: 'id', label: 'Mission #' },
    { id: 'clientName', label: 'Client' },
    { id: 'driverName', label: 'Assigned Driver' },
    { id: 'vehicleRegistration', label: 'Vehicle' },
    { id: 'departureLocation', label: 'Departure' },
    { id: 'destinationLocation', label: 'Destination' },
    { id: 'plannedStartDate', label: 'Start Date', render: (row) => row.plannedStartDate?.substring(0, 10) },
    {
      id: 'status',
      label: 'Status',
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      id: 'actions',
      label: 'Actions',
      align: 'right',
      render: (row) => (
        <Stack direction="row" spacing={1} sx={{ justifyContent: 'flex-end' }}>
          {row.status === 'ASSIGNED' && (isDriver || canDispatch) && (
            <Tooltip title="Start Mission">
              <IconButton
                size="small"
                color="primary"
                onClick={() => updateStatusMutation.mutate({ id: row.id, status: 'IN_PROGRESS' })}
              >
                <PlayArrowIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          )}

          {row.status === 'IN_PROGRESS' && (isDriver || canDispatch) && (
            <Tooltip title="Complete Mission">
              <IconButton
                size="small"
                color="success"
                onClick={() => updateStatusMutation.mutate({ id: row.id, status: 'COMPLETED' })}
              >
                <CheckCircleIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          )}
        </Stack>
      ),
    },
  ];

  return (
    <Box>
      <PageHeader
        title="Mission Operations & Dispatching"
        subtitle="Schedule missions, assign vehicles & drivers, and track active transit trips"
        action={
          canDispatch ? (
            <Button variant="contained" startIcon={<AddIcon />} onClick={() => setCreateModalOpen(true)}>
              Dispatch New Mission
            </Button>
          ) : undefined
        }
      />

      <DataTable
        columns={columns}
        rows={missions}
        loading={isLoading}
        getRowId={(row) => row.id}
        searchPlaceholder="Search by driver, vehicle, client, location..."
      />

      <Dialog open={createModalOpen} onClose={() => setCreateModalOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700 }}>Dispatch New Transport Mission</DialogTitle>
        <form onSubmit={handleSubmit(onSubmit)}>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              <TextField
                select
                label="Select Approved Transport Request"
                fullWidth
                defaultValue=""
                {...register('transportRequestId', { valueAsNumber: true })}
                error={!!errors.transportRequestId}
                helperText={errors.transportRequestId?.message}
              >
                {requests.map((r) => (
                  <MenuItem key={r.id} value={r.id}>
                    Req #{r.id} - {r.clientName} ({r.cargoDescription} to {r.deliveryLocation})
                  </MenuItem>
                ))}
              </TextField>

              <Stack direction="row" spacing={2}>
                <TextField
                  select
                  label="Select Available Vehicle"
                  fullWidth
                  defaultValue=""
                  {...register('vehicleId', { valueAsNumber: true })}
                  error={!!errors.vehicleId}
                  helperText={errors.vehicleId?.message}
                >
                  {vehicles.map((v) => (
                    <MenuItem key={v.id} value={v.id}>
                      {v.registrationNumber} - {v.brand} {v.model} ({v.payloadCapacity} kg)
                    </MenuItem>
                  ))}
                </TextField>

                <TextField
                  select
                  label="Select Available Driver"
                  fullWidth
                  defaultValue=""
                  {...register('driverProfileId', { valueAsNumber: true })}
                  error={!!errors.driverProfileId}
                  helperText={errors.driverProfileId?.message}
                >
                  {drivers.map((d) => (
                    <MenuItem key={d.id} value={d.id}>
                      {d.driverName || d.fullName || d.matricule} ({d.licenseCategory})
                    </MenuItem>
                  ))}
                </TextField>
              </Stack>

              <Stack direction="row" spacing={2}>
                <TextField
                  label="Planned Start Date"
                  type="date"
                  fullWidth
                  slotProps={{ 
                    htmlInput: { min: new Date().toISOString().split('T')[0] },
                    inputLabel: { shrink: true } 
                  }}
                  {...register('plannedStartDate')}
                  error={!!errors.plannedStartDate}
                  helperText={errors.plannedStartDate?.message}
                />

                <TextField
                  label="Planned End Date"
                  type="date"
                  fullWidth
                  slotProps={{ 
                    htmlInput: { min: new Date().toISOString().split('T')[0] },
                    inputLabel: { shrink: true } 
                  }}
                  {...register('plannedEndDate')}
                  error={!!errors.plannedEndDate}
                  helperText={errors.plannedEndDate?.message}
                />
              </Stack>
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setCreateModalOpen(false)} color="inherit">
              Cancel
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              Confirm Dispatch
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};
