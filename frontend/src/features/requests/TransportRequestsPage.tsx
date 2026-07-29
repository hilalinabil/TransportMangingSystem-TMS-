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
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import CancelIcon from '@mui/icons-material/Cancel';
import BlockIcon from '@mui/icons-material/Block';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { requestApi } from '../../services/domainApi';
import { authApi } from '../../services/authApi';
import { TransportRequestDto, TransportRequestCreateRequest, TransportRequestStatus } from '../../types';
import { PageHeader } from '../../components/common/PageHeader';
import { DataTable, Column } from '../../components/common/StatisticsCard';
import { StatusBadge } from '../../components/common/PageHeader';
import { useAuthStore } from '../../store/useAuthStore';
import { useNotificationStore } from '../../store/useThemeStore';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

const requestSchema = z.object({
  clientId: z.number().optional(),
  requestType: z.string().min(1, 'Request type is required'),
  pickupLocation: z.string().min(2, 'Pickup location is required'),
  deliveryLocation: z.string().min(2, 'Delivery location is required'),
  cargoDescription: z.string().min(2, 'Cargo description is required'),
  cargoWeight: z.number().min(1, 'Weight must be > 0'),
  estimatedDistance: z.number().min(1, 'Distance must be > 0'),
  requestedDate: z.string().min(1, 'Requested date is required'),
});

type FormValues = z.infer<typeof requestSchema>;

export const TransportRequestsPage: React.FC = () => {
  const { user } = useAuthStore();
  const queryClient = useQueryClient();
  const showNotification = useNotificationStore((state) => state.showNotification);

  const isClient = user?.role === 'CLIENT';

  const [createModalOpen, setCreateModalOpen] = useState(false);

  const { data: requests = [], isLoading } = useQuery({
    queryKey: ['transportRequests', isClient],
    queryFn: isClient ? requestApi.getMyRequests : requestApi.getAll,
  });

  const { data: clientList = [] } = useQuery({
    queryKey: ['client-list'],
    queryFn: authApi.getAllClients,
    enabled: !isClient,
  });

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(requestSchema),
    defaultValues: {
      requestType: 'STANDARD',
      cargoWeight: 500,
      estimatedDistance: 150,
      requestedDate: new Date().toISOString().substring(0, 10),
    },
  });

  const createMutation = useMutation({
    mutationFn: requestApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transportRequests'] });
      showNotification('success', 'Transport request submitted successfully!');
      setCreateModalOpen(false);
      reset();
    },
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: TransportRequestStatus }) =>
      requestApi.updateStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transportRequests'] });
      showNotification('success', 'Request status updated!');
    },
  });

  const cancelMutation = useMutation({
    mutationFn: requestApi.cancel,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transportRequests'] });
      showNotification('success', 'Request cancelled successfully.');
    },
  });

  const onSubmit = (data: FormValues) => {
    const formattedData: TransportRequestCreateRequest = {
      ...data,
      requestedDate: data.requestedDate,
    };
    createMutation.mutate(formattedData);
  };

  const columns: Column<TransportRequestDto>[] = [
    { id: 'id', label: 'Req #' },
    { id: 'clientName', label: 'Client Company' },
    { id: 'requestType', label: 'Type' },
    { id: 'cargoDescription', label: 'Cargo' },
    { id: 'cargoWeight', label: 'Weight', render: (row) => row.cargoWeight ? `${row.cargoWeight.toLocaleString()} kg` : '-' },
    { id: 'pickupLocation', label: 'Pickup' },
    { id: 'deliveryLocation', label: 'Destination' },
    { id: 'estimatedDistance', label: 'Distance', render: (row) => row.estimatedDistance ? `${row.estimatedDistance} km` : '-' },
    { id: 'requestedDate', label: 'Target Date', render: (row) => row.requestedDate?.substring(0, 10) },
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
          {!isClient && row.status === 'PENDING' && (
            <>
              <Tooltip title="Approve Request">
                <IconButton
                  size="small"
                  color="success"
                  onClick={() => updateStatusMutation.mutate({ id: row.id, status: 'APPROVED' })}
                >
                  <CheckCircleIcon fontSize="small" />
                </IconButton>
              </Tooltip>
              <Tooltip title="Reject Request">
                <IconButton
                  size="small"
                  color="error"
                  onClick={() => updateStatusMutation.mutate({ id: row.id, status: 'REJECTED' })}
                >
                  <CancelIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            </>
          )}

          {isClient && (row.status === 'PENDING' || row.status === 'APPROVED') && (
            <Tooltip title="Cancel Request">
              <IconButton
                size="small"
                color="error"
                onClick={() => cancelMutation.mutate(row.id)}
              >
                <BlockIcon fontSize="small" />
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
        title="Transport Requests"
        subtitle={isClient ? 'Submit and track your corporate freight transport orders' : 'Review, approve, or reject client shipment requests'}
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setCreateModalOpen(true)}>
            New Request
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={requests}
        loading={isLoading}
        getRowId={(row) => row.id}
        searchPlaceholder="Search by cargo, location, client name..."
      />

      <Dialog open={createModalOpen} onClose={() => setCreateModalOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700 }}>Submit Transport Request</DialogTitle>
        <form onSubmit={handleSubmit(onSubmit)}>
          <DialogContent>
            <Stack spacing={2.5} sx={{ mt: 1 }}>
              {!isClient && (
                <TextField
                  select
                  label="Select Client Company"
                  fullWidth
                  defaultValue=""
                  {...register('clientId', { valueAsNumber: true })}
                  error={!!errors.clientId}
                  helperText={errors.clientId?.message || 'Select the client requesting transport'}
                >
                  {clientList.map((c) => (
                    <MenuItem key={c.id} value={c.id}>
                      {c.companyName} ({c.responsibleFirstName} {c.responsibleLastName})
                    </MenuItem>
                  ))}
                </TextField>
              )}

              <Stack direction="row" spacing={2}>
                <TextField
                  select
                  label="Request Type"
                  fullWidth
                  defaultValue="STANDARD"
                  {...register('requestType')}
                  error={!!errors.requestType}
                  helperText={errors.requestType?.message}
                >
                  <MenuItem value="STANDARD">STANDARD</MenuItem>
                  <MenuItem value="EXPRESS">EXPRESS</MenuItem>
                  <MenuItem value="HAZMAT">HAZMAT</MenuItem>
                  <MenuItem value="REFRIGERATED">REFRIGERATED</MenuItem>
                </TextField>

                <TextField
                  label="Cargo Description"
                  fullWidth
                  placeholder="e.g. Industrial Machinery, 10 Pallets"
                  {...register('cargoDescription')}
                  error={!!errors.cargoDescription}
                  helperText={errors.cargoDescription?.message}
                />
              </Stack>

              <Stack direction="row" spacing={2}>
                <TextField
                  label="Cargo Weight (kg)"
                  type="number"
                  fullWidth
                  {...register('cargoWeight', { valueAsNumber: true })}
                  error={!!errors.cargoWeight}
                  helperText={errors.cargoWeight?.message}
                />

                <TextField
                  label="Est. Distance (km)"
                  type="number"
                  fullWidth
                  {...register('estimatedDistance', { valueAsNumber: true })}
                  error={!!errors.estimatedDistance}
                  helperText={errors.estimatedDistance?.message}
                />

                <TextField
                  label="Requested Date"
                  type="date"
                  fullWidth
                  slotProps={{ inputLabel: { shrink: true } }}
                  {...register('requestedDate')}
                  error={!!errors.requestedDate}
                  helperText={errors.requestedDate?.message}
                />
              </Stack>

              <TextField
                label="Pickup Location"
                fullWidth
                placeholder="e.g. Port Authority Hub, Gate 4"
                {...register('pickupLocation')}
                error={!!errors.pickupLocation}
                helperText={errors.pickupLocation?.message}
              />

              <TextField
                label="Delivery Destination"
                fullWidth
                placeholder="e.g. Central Warehouse, Zone B"
                {...register('deliveryLocation')}
                error={!!errors.deliveryLocation}
                helperText={errors.deliveryLocation?.message}
              />
            </Stack>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2.5 }}>
            <Button onClick={() => setCreateModalOpen(false)} color="inherit">
              Cancel
            </Button>
            <Button type="submit" variant="contained" disabled={isSubmitting}>
              Submit Request
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </Box>
  );
};
