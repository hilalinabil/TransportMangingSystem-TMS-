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
import EditIcon from '@mui/icons-material/Edit';
import VisibilityIcon from '@mui/icons-material/Visibility';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { driverApi } from '../../services/domainApi';
import { DriverProfileDto, DriverProfileRequest } from '../../types';
import { PageHeader } from '../../components/common/PageHeader';
import { DataTable, Column } from '../../components/common/StatisticsCard';
import { StatusBadge } from '../../components/common/PageHeader';
import { useNotificationStore } from '../../store/useThemeStore';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const driverSchema = z.object({
  licenseNumber: z.string().min(1, 'License number is required'),
  licenseCategory: z.string().min(1, 'Category is required'),
  licenseExpirationDate: z.string().min(1, 'Expiration date is required'),
  availabilityStatus: z.enum(['AVAILABLE', 'ASSIGNED', 'ON_MISSION', 'SUSPENDED', 'ON_LEAVE', 'INACTIVE']),
  hireDate: z.string().min(1, 'Hire date is required'),
  emergencyContact: z.string().min(1, 'Emergency contact is required'),
  notes: z.string().optional(),
});

type FormValues = z.infer<typeof driverSchema>;

export const DriversPage: React.FC = () => {
  const queryClient = useQueryClient();
  const showNotification = useNotificationStore((state) => state.showNotification);

  const [editModalOpen, setEditModalOpen] = useState(false);
  const [viewModalOpen, setViewModalOpen] = useState(false);
  const [selectedDriver, setSelectedDriver] = useState<DriverProfileDto | null>(null);

  const { data: drivers = [], isLoading } = useQuery({
    queryKey: ['drivers'],
    queryFn: driverApi.getAll,
  });

  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(driverSchema),
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: DriverProfileRequest }) => driverApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['drivers'] });
      showNotification('success', 'Driver profile updated successfully!');
      setEditModalOpen(false);
    },
  });

  const handleOpenEdit = (driver: DriverProfileDto) => {
    setSelectedDriver(driver);
    setValue('licenseNumber', driver.licenseNumber);
    setValue('licenseCategory', driver.licenseCategory);
    setValue('licenseExpirationDate', driver.licenseExpirationDate);
    setValue('availabilityStatus', driver.availabilityStatus);
    setValue('hireDate', driver.hireDate);
    setValue('emergencyContact', driver.emergencyContact);
    setValue('notes', driver.notes || '');
    setEditModalOpen(true);
  };

  const handleOpenView = (driver: DriverProfileDto) => {
    setSelectedDriver(driver);
    setViewModalOpen(true);
  };

  const onSubmit = (data: FormValues) => {
    if (selectedDriver) {
      updateMutation.mutate({ id: selectedDriver.id, data });
    }
  };

  const columns: Column<DriverProfileDto>[] = [
    { id: 'matricule', label: 'Matricule', minWidth: 120, render: (row) => row.matricule || 'N/A' },
    { id: 'fullName', label: 'Full Name', render: (row) => row.fullName || row.driverName || 'N/A' },
    { id: 'licenseNumber', label: 'License #' },
    { id: 'licenseCategory', label: 'Category' },
    { id: 'emergencyContact', label: 'Emergency Contact' },
    {
      id: 'availabilityStatus',
      label: 'Status',
      render: (row) => <StatusBadge status={row.availabilityStatus} />,
    },
    {
      id: 'actions',
      label: 'Actions',
      align: 'right',
      render: (row) => (
        <Stack direction="row" spacing={1} sx={{ justifyContent: 'flex-end' }}>
          <Tooltip title="View Driver Details">
            <IconButton size="small" onClick={() => handleOpenView(row)} color="info">
              <VisibilityIcon fontSize="small" />
            </IconButton>
          </Tooltip>
          <Tooltip title="Edit Profile">
            <IconButton size="small" onClick={() => handleOpenEdit(row)} color="primary">
              <EditIcon fontSize="small" />
            </IconButton>
          </Tooltip>
        </Stack>
      ),
    },
  ];

  return (
    <Box>
      <PageHeader
        title="Driver Management"
        subtitle="Manage logistics drivers, licenses, categories, and availability dispatch states"
      />

      <DataTable
        columns={columns}
        rows={drivers}
        loading={isLoading}
        getRowId={(row) => row.id}
        searchPlaceholder="Search by matricule, driver name, license..."
      />

      <Dialog open={editModalOpen} onClose={() => setEditModalOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700 }}>
          Edit Driver Profile ({selectedDriver?.matricule || 'N/A'} - {selectedDriver?.fullName || selectedDriver?.driverName || 'Driver'})
        </DialogTitle>
        <form onSubmit={handleSubmit(onSubmit)}>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              <Stack direction="row" spacing={2}>
                <TextField
                  label="License Number"
                  fullWidth
                  {...register('licenseNumber')}
                  error={!!errors.licenseNumber}
                  helperText={errors.licenseNumber?.message}
                />
                <TextField
                  label="License Category"
                  fullWidth
                  placeholder="e.g. Heavy Truck (CE)"
                  {...register('licenseCategory')}
                  error={!!errors.licenseCategory}
                  helperText={errors.licenseCategory?.message}
                />
              </Stack>

              <Stack direction="row" spacing={2}>
                <TextField
                  label="License Expiration Date"
                  type="date"
                  fullWidth
                  slotProps={{ inputLabel: { shrink: true } }}
                  {...register('licenseExpirationDate')}
                  error={!!errors.licenseExpirationDate}
                  helperText={errors.licenseExpirationDate?.message}
                />
                <TextField
                  select
                  label="Availability Status"
                  fullWidth
                  defaultValue="AVAILABLE"
                  {...register('availabilityStatus')}
                >
                  <MenuItem value="AVAILABLE">AVAILABLE</MenuItem>
                  <MenuItem value="ASSIGNED">ASSIGNED</MenuItem>
                  <MenuItem value="ON_MISSION">ON_MISSION</MenuItem>
                  <MenuItem value="SUSPENDED">SUSPENDED</MenuItem>
                  <MenuItem value="ON_LEAVE">ON_LEAVE</MenuItem>
                  <MenuItem value="INACTIVE">INACTIVE</MenuItem>
                </TextField>
              </Stack>

              <Stack direction="row" spacing={2}>
                <TextField
                  label="Hire Date"
                  type="date"
                  fullWidth
                  slotProps={{ inputLabel: { shrink: true } }}
                  {...register('hireDate')}
                  error={!!errors.hireDate}
                  helperText={errors.hireDate?.message}
                />
                <TextField
                  label="Emergency Contact"
                  fullWidth
                  {...register('emergencyContact')}
                  error={!!errors.emergencyContact}
                  helperText={errors.emergencyContact?.message}
                />
              </Stack>

              <TextField
                label="Notes"
                multiline
                rows={3}
                fullWidth
                {...register('notes')}
              />
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setEditModalOpen(false)} color="inherit">
              Cancel
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              Save Profile
            </Button>
          </DialogActions>
        </form>
      </Dialog>

      <Dialog open={viewModalOpen} onClose={() => setViewModalOpen(false)} maxWidth="xs" fullWidth>
        <DialogTitle sx={{ fontWeight: 700 }}>Driver Profile Details</DialogTitle>
        <DialogContent>
          {selectedDriver && (
            <Stack spacing={1.5} sx={{ mt: 1 }}>
              <Box><strong>Matricule:</strong> {selectedDriver.matricule}</Box>
              <Box><strong>Full Name:</strong> {selectedDriver.fullName}</Box>
              <Box><strong>Email:</strong> {selectedDriver.email}</Box>
              <Box><strong>License #:</strong> {selectedDriver.licenseNumber}</Box>
              <Box><strong>Category:</strong> {selectedDriver.licenseCategory}</Box>
              <Box><strong>License Expiration:</strong> {selectedDriver.licenseExpirationDate}</Box>
              <Box><strong>Status:</strong> <StatusBadge status={selectedDriver.availabilityStatus} /></Box>
              <Box><strong>Hire Date:</strong> {selectedDriver.hireDate}</Box>
              <Box><strong>Emergency Contact:</strong> {selectedDriver.emergencyContact}</Box>
              {selectedDriver.notes && <Box><strong>Notes:</strong> {selectedDriver.notes}</Box>}
            </Stack>
          )}
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2.5 }}>
          <Button onClick={() => setViewModalOpen(false)} variant="contained">
            Close
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};
