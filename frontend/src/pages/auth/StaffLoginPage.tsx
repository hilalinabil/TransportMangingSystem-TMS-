import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Stack,
  Alert,
  CssBaseline,
  ThemeProvider,
  Chip,
} from '@mui/material';
import LocalShippingIcon from '@mui/icons-material/LocalShipping';
import LockIcon from '@mui/icons-material/Lock';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../../services/authApi';
import { useAuthStore } from '../../store/useAuthStore';
import { useNotificationStore, useThemeStore } from '../../store/useThemeStore';
import { getAppTheme } from '../../theme/theme';

const staffSchema = z.object({
  matricule: z.string().min(1, 'Matricule or email is required'),
  password: z.string().min(1, 'Password is required'),
});

type StaffForm = z.infer<typeof staffSchema>;

export const StaffLoginPage: React.FC = () => {
  const { mode } = useThemeStore();
  const theme = getAppTheme(mode);
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);
  const showNotification = useNotificationStore((state) => state.showNotification);

  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<StaffForm>({
    resolver: zodResolver(staffSchema),
    defaultValues: { matricule: 'SUP-00001', password: 'SuperAdminSecurePass123!' },
  });

  const onSubmit = async (data: StaffForm) => {
    try {
      setErrorMsg(null);
      const res = await authApi.loginStaff(data);
      setAuth(res);
      showNotification('success', `Welcome back, ${res.name || res.username}!`);
      navigate('/dashboard');
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setErrorMsg(e.response?.data?.message || 'Invalid matricule or password');
    }
  };

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Box
        sx={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          p: 2,
          background:
            mode === 'dark'
              ? 'radial-gradient(circle at 50% 20%, #0f172a 0%, #020617 100%)'
              : 'radial-gradient(circle at 50% 20%, #e0f2fe 0%, #cbd5e1 100%)',
        }}
      >
        <Card
          sx={{
            maxWidth: 440,
            width: '100%',
            p: { xs: 2, sm: 3 },
            borderRadius: 4,
            backdropFilter: 'blur(16px)',
            borderTop: '4px solid #3b82f6',
          }}
        >
          <CardContent>
            <Stack spacing={1} sx={{ mb: 3, alignItems: 'center' }}>
              <Box
                sx={{
                  p: 1.5,
                  borderRadius: 3,
                  bgcolor: 'primary.main',
                  color: 'primary.contrastText',
                  display: 'flex',
                }}
              >
                <LocalShippingIcon sx={{ fontSize: 36 }} />
              </Box>
              <Typography variant="h5" color="text.primary" sx={{ fontWeight: 800 }}>
                Staff & Operations Portal
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center' }}>
                Restricted access for administrative staff, dispatchers & drivers
              </Typography>
            </Stack>

            {errorMsg && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {errorMsg}
              </Alert>
            )}

            <form onSubmit={handleSubmit(onSubmit)}>
              <Stack spacing={2.5}>
                <TextField
                  label="Staff Matricule or Email"
                  placeholder="e.g. SUP-00001, ADM-00001, or DRV-00001"
                  fullWidth
                  {...register('matricule')}
                  error={!!errors.matricule}
                  helperText={errors.matricule?.message}
                />

                <TextField
                  label="Password"
                  type="password"
                  fullWidth
                  {...register('password')}
                  error={!!errors.password}
                  helperText={errors.password?.message}
                />

                <Button
                  type="submit"
                  variant="contained"
                  size="large"
                  fullWidth
                  disabled={isSubmitting}
                  startIcon={<LockIcon />}
                  sx={{ py: 1.2, fontWeight: 700 }}
                >
                  Authenticate Staff
                </Button>
              </Stack>
            </form>

            <Box sx={{ mt: 3, pt: 2, borderTop: (theme) => `1px solid ${theme.palette.divider}` }}>
              <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 1 }}>
                Demo Credentials Quick Fill:
              </Typography>
              <Stack direction="row" spacing={1} sx={{ flexWrap: 'wrap', gap: 1 }}>
                <Chip
                  label="SuperAdmin"
                  size="small"
                  onClick={() => {
                    setValue('matricule', 'SUP-00001');
                    setValue('password', 'SuperAdminSecurePass123!');
                  }}
                  clickable
                />
              </Stack>
            </Box>
          </CardContent>
        </Card>
      </Box>
    </ThemeProvider>
  );
};
