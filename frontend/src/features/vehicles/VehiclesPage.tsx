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
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { vehicleApi } from '../../services/domainApi';
import { VehicleDto, VehicleRequest } from '../../types';
import { PageHeader } from '../../components/common/PageHeader';
import { DataTable, Column } from '../../components/common/StatisticsCard';
import { StatusBadge } from '../../components/common/PageHeader';
import { ConfirmModal } from '../../components/common/NotificationToast';
import { useNotificationStore } from '../../store/useThemeStore';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const vehicleSchema = z.object({
  registrationNumber: z.string().min(2, 'Registration is required'),
  brand: z.string().min(1, 'Brand is required'),
  model: z.string().min(1, 'Model is required'),
  payloadCapacity: z.number().min(0, 'Capacity must be >= 0'),
  currentMileage: z.number().min(0, 'Mileage must be >= 0'),
  vehicleType: z.string().min(1, 'Vehicle type is required'),
  fuelType: z.string().min(1, 'Fuel type is required'),
  manufactureYear: z.number().min(1900).max(2030),
  status: z.enum(['AVAILABLE', 'IN_MISSION', 'MAINTENANCE', 'OUT_OF_SERVICE']),
});

type FormValues = z.infer<typeof vehicleSchema>;

export const VehiclesPage: React.FC = () => {
  const queryClient = useQueryClient();
  const showNotification = useNotificationStore((state) => state.showNotification);

  const [modalOpen, setModalOpen] = useState(false);
  const [selectedVehicle, setSelectedVehicle] = useState<VehicleDto | null>(null);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const { data: vehicles = [], isLoading } = useQuery({
    queryKey: ['vehicles'],
    queryFn: vehicleApi.getAll,
  });

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(vehicleSchema),
    defaultValues: {
      payloadCapacity: 1000,
      currentMileage: 0,
      manufactureYear: 2023,
      status: 'AVAILABLE',
      fuelType: 'DIESEL',
      vehicleType: 'TRUCK',
    },
  });

  const createMutation = useMutation({
    mutationFn: vehicleApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      showNotification('success', 'Vehicle created successfully!');
      handleCloseModal();
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: VehicleRequest }) => vehicleApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      showNotification('success', 'Vehicle updated successfully!');
      handleCloseModal();
    },
  });

  const deleteMutation = useMutation({
    mutationFn: vehicleApi.delete,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      showNotification('success', 'Vehicle deleted successfully!');
      setDeleteId(null);
    },
  });

  const handleOpenModal = (vehicle?: VehicleDto) => {
    if (vehicle) {
      setSelectedVehicle(vehicle);
      setValue('registrationNumber', vehicle.registrationNumber);
      setValue('brand', vehicle.brand);
      setValue('model', vehicle.model);
      setValue('payloadCapacity', vehicle.payloadCapacity);
      setValue('currentMileage', vehicle.currentMileage);
      setValue('vehicleType', vehicle.vehicleType);
      setValue('fuelType', vehicle.fuelType);
      setValue('manufactureYear', vehicle.manufactureYear);
      setValue('status', vehicle.status);
    } else {
      setSelectedVehicle(null);
      reset({
        registrationNumber: '',
        brand: '',
        model: '',
        payloadCapacity: 2000,
        currentMileage: 15000,
        vehicleType: 'TRUCK',
        fuelType: 'DIESEL',
        manufactureYear: 2024,
        status: 'AVAILABLE',
      });
    }
    setModalOpen(true);
  };

  const handleCloseModal = () => {
    setModalOpen(false);
    setSelectedVehicle(null);
    reset();
  };

  const onSubmit = (data: FormValues) => {
    if (selectedVehicle) {
      updateMutation.mutate({ id: selectedVehicle.id, data });
    } else {
      createMutation.mutate(data);
    }
  };

  const columns: Column<VehicleDto>[] = [
    { id: 'registrationNumber', label: 'Registration', minWidth: 140 },
    { id: 'brand', label: 'Brand & Model', render: (row) => `${row.brand} ${row.model}` },
    { id: 'vehicleType', label: 'Type' },
    { id: 'payloadCapacity', label: 'Capacity (kg)', render: (row) => `${row.payloadCapacity.toLocaleString()} kg` },
    { id: 'currentMileage', label: 'Mileage (km)', render: (row) => `${row.currentMileage.toLocaleString()} km` },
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
          <Tooltip title="Edit Vehicle">
            <IconButton size="small" onClick={() => handleOpenModal(row)} color="primary">
              <EditIcon fontSize="small" />
            </IconButton>
          </Tooltip>
          <Tooltip title="Delete Vehicle">
            <IconButton size="small" onClick={() => setDeleteId(row.id)} color="error">
              <DeleteIcon fontSize="small" />
            </IconButton>
          </Tooltip>
        </Stack>
      ),
    },
  ];

  return (
    <Box>
      <PageHeader
        title="Fleet Vehicle Management"
        subtitle="Manage transport vehicles, operational status, capacity, and mileage tracking"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => handleOpenModal()}>
            Add New Vehicle
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={vehicles}
        loading={isLoading}
        getRowId={(row) => row.id}
        searchPlaceholder="Search by registration, brand, model..."
      />

      <Dialog open={modalOpen} onClose={handleCloseModal} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700 }}>
          {selectedVehicle ? 'Edit Fleet Vehicle' : 'Register New Fleet Vehicle'}
        </DialogTitle>
        <form onSubmit={handleSubmit(onSubmit)}>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              <TextField
                label="Registration Number"
                fullWidth
                {...register('registrationNumber')}
                error={!!errors.registrationNumber}
                helperText={errors.registrationNumber?.message}
              />
              <Stack direction="row" spacing={2}>
                <TextField
                  label="Brand"
                  fullWidth
                  {...register('brand')}
                  error={!!errors.brand}
                  helperText={errors.brand?.message}
                />
                <TextField
                  label="Model"
                  fullWidth
                  {...register('model')}
                  error={!!errors.model}
                  helperText={errors.model?.message}
                />
              </Stack>
              <Stack direction="row" spacing={2}>
                <TextField
                  label="Payload Capacity (kg)"
                  type="number"
                  fullWidth
                  {...register('payloadCapacity', { valueAsNumber: true })}
                  error={!!errors.payloadCapacity}
                  helperText={errors.payloadCapacity?.message}
                />
                <TextField
                  label="Current Mileage (km)"
                  type="number"
                  fullWidth
                  {...register('currentMileage', { valueAsNumber: true })}
                  error={!!errors.currentMileage}
                  helperText={errors.currentMileage?.message}
                />
              </Stack>
              <Stack direction="row" spacing={2}>
                <TextField
                  select
                  label="Vehicle Type"
                  fullWidth
                  defaultValue="TRUCK"
                  {...register('vehicleType')}
                >
                  <MenuItem value="TRUCK">TRUCK</MenuItem>
                  <MenuItem value="VAN">VAN</MenuItem>
                  <MenuItem value="TRAILER">TRAILER</MenuItem>
                  <MenuItem value="CAR">CAR</MenuItem>
                  <MenuItem value="TANKER">TANKER</MenuItem>
                </TextField>
                <TextField
                  select
                  label="Fuel Type"
                  fullWidth
                  defaultValue="DIESEL"
                  {...register('fuelType')}
                >
                  <MenuItem value="DIESEL">DIESEL</MenuItem>
                  <MenuItem value="GASOLINE">GASOLINE</MenuItem>
                  <MenuItem value="ELECTRIC">ELECTRIC</MenuItem>
                  <MenuItem value="HYBRID">HYBRID</MenuItem>
                </TextField>
              </Stack>
              <Stack direction="row" spacing={2}>
                <TextField
                  label="Manufacture Year"
                  type="number"
                  fullWidth
                  {...register('manufactureYear', { valueAsNumber: true })}
                  error={!!errors.manufactureYear}
                  helperText={errors.manufactureYear?.message}
                />
                <TextField
                  select
                  label="Status"
                  fullWidth
                  defaultValue="AVAILABLE"
                  {...register('status')}
                >
                  <MenuItem value="AVAILABLE">AVAILABLE</MenuItem>
                  <MenuItem value="IN_MISSION">IN_MISSION</MenuItem>
                  <MenuItem value="MAINTENANCE">MAINTENANCE</MenuItem>
                  <MenuItem value="OUT_OF_SERVICE">OUT_OF_SERVICE</MenuItem>
                </TextField>
              </Stack>
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={handleCloseModal} color="inherit">
              Cancel
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              {selectedVehicle ? 'Save Changes' : 'Create Vehicle'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      <ConfirmModal
        open={deleteId !== null}
        title="Delete Fleet Vehicle"
        description="Are you sure you want to delete this vehicle from the fleet? This action cannot be undone."
        confirmText="Delete Vehicle"
        confirmColor="error"
        onConfirm={() => deleteId && deleteMutation.mutate(deleteId)}
        onCancel={() => setDeleteId(null)}
      />
    </Box>
  );
};
