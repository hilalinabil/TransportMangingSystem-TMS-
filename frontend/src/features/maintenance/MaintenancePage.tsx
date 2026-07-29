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
import { maintenanceApi, vehicleApi } from '../../services/domainApi';
import { MaintenanceRecordDto, MaintenanceRecordRequest, MaintenanceStatus } from '../../types';
import { PageHeader } from '../../components/common/PageHeader';
import { DataTable, Column } from '../../components/common/StatisticsCard';
import { StatusBadge } from '../../components/common/PageHeader';
import { useNotificationStore } from '../../store/useThemeStore';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const maintenanceSchema = z.object({
  vehicleId: z.number().min(1, 'Please select a vehicle'),
  maintenanceType: z.enum(['ROUTINE', 'REPAIR', 'INSPECTION']),
  description: z.string().min(2, 'Description is required'),
  cost: z.number().min(0, 'Cost must be >= 0'),
  maintenanceDate: z.string().min(1, 'Maintenance date is required'),
  status: z.enum(['SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED']),
});

type FormValues = z.infer<typeof maintenanceSchema>;

export const MaintenancePage: React.FC = () => {
  const queryClient = useQueryClient();
  const showNotification = useNotificationStore((state) => state.showNotification);

  const [createModalOpen, setCreateModalOpen] = useState(false);

  const { data: records = [], isLoading } = useQuery({
    queryKey: ['maintenanceRecords'],
    queryFn: maintenanceApi.getAll,
  });

  const { data: vehicles = [] } = useQuery({
    queryKey: ['vehicles'],
    queryFn: vehicleApi.getAll,
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(maintenanceSchema),
    defaultValues: {
      maintenanceType: 'ROUTINE',
      cost: 150,
      maintenanceDate: new Date().toISOString().substring(0, 10),
      status: 'SCHEDULED',
    },
  });

  const createMutation = useMutation({
    mutationFn: maintenanceApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['maintenanceRecords'] });
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      showNotification('success', 'Maintenance record scheduled successfully!');
      setCreateModalOpen(false);
      reset();
    },
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: MaintenanceStatus }) =>
      maintenanceApi.updateStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['maintenanceRecords'] });
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      showNotification('success', 'Maintenance status updated successfully!');
    },
  });

  const onSubmit = (data: FormValues) => {
    const formattedData: MaintenanceRecordRequest = {
      ...data,
      maintenanceDate: data.maintenanceDate, // LocalDate YYYY-MM-DD
    };
    createMutation.mutate(formattedData);
  };

  const columns: Column<MaintenanceRecordDto>[] = [
    { id: 'id', label: 'Rec #' },
    { id: 'vehicleRegistration', label: 'Vehicle Reg' },
    {
      id: 'maintenanceType',
      label: 'Type',
      render: (row) => <StatusBadge status={row.maintenanceType} />,
    },
    { id: 'description', label: 'Description' },
    { id: 'cost', label: 'Cost ($)', render: (row) => `$${row.cost.toLocaleString()}` },
    { id: 'maintenanceDate', label: 'Maintenance Date', render: (row) => row.maintenanceDate?.substring(0, 10) },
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
          {row.status === 'SCHEDULED' && (
            <Tooltip title="Start Maintenance">
              <IconButton
                size="small"
                color="info"
                onClick={() => updateStatusMutation.mutate({ id: row.id, status: 'IN_PROGRESS' })}
              >
                <PlayArrowIcon fontSize="small" />
              </IconButton>
            </Tooltip>
          )}
          {row.status === 'IN_PROGRESS' && (
            <Tooltip title="Complete Maintenance">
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
        title="Fleet Vehicle Maintenance"
        subtitle="Schedule maintenance, track service bay status, and log repair expenditures"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setCreateModalOpen(true)}>
            Schedule Maintenance
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={records}
        loading={isLoading}
        getRowId={(row) => row.id}
        searchPlaceholder="Search by vehicle reg, description, type..."
      />

      <Dialog open={createModalOpen} onClose={() => setCreateModalOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700 }}>Schedule Fleet Maintenance</DialogTitle>
        <form onSubmit={handleSubmit(onSubmit)}>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              <TextField
                select
                label="Select Vehicle"
                fullWidth
                defaultValue=""
                {...register('vehicleId', { valueAsNumber: true })}
                error={!!errors.vehicleId}
                helperText={errors.vehicleId?.message}
              >
                {vehicles.map((v) => (
                  <MenuItem key={v.id} value={v.id}>
                    {v.registrationNumber} - {v.brand} {v.model} ({v.status})
                  </MenuItem>
                ))}
              </TextField>

              <Stack direction="row" spacing={2}>
                <TextField
                  select
                  label="Maintenance Type"
                  fullWidth
                  defaultValue="ROUTINE"
                  {...register('maintenanceType')}
                >
                  <MenuItem value="ROUTINE">ROUTINE</MenuItem>
                  <MenuItem value="REPAIR">REPAIR</MenuItem>
                  <MenuItem value="INSPECTION">INSPECTION</MenuItem>
                </TextField>

                <TextField
                  label="Estimated Cost ($)"
                  type="number"
                  fullWidth
                  {...register('cost', { valueAsNumber: true })}
                  error={!!errors.cost}
                  helperText={errors.cost?.message}
                />
              </Stack>

              <TextField
                label="Maintenance Date"
                type="date"
                fullWidth
                slotProps={{ inputLabel: { shrink: true } }}
                {...register('maintenanceDate')}
                error={!!errors.maintenanceDate}
                helperText={errors.maintenanceDate?.message}
              />

              <TextField
                label="Description & Service Details"
                multiline
                rows={3}
                fullWidth
                placeholder="e.g. Engine Oil Change, Brake Inspection, Tire Rotation"
                {...register('description')}
                error={!!errors.description}
                helperText={errors.description?.message}
              />
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setCreateModalOpen(false)} color="inherit">
              Cancel
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              Schedule Service
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};
