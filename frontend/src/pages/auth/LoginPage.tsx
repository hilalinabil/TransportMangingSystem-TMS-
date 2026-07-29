import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Tabs,
  Tab,
  Stack,
  Alert,
  Link as MuiLink,
  CssBaseline,
  ThemeProvider,
  Chip,
} from '@mui/material';
import LocalShippingIcon from '@mui/icons-material/LocalShipping';
import LockIcon from '@mui/icons-material/Lock';
import BadgeIcon from '@mui/icons-material/Badge';
import EmailIcon from '@mui/icons-material/Email';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate, Link } from 'react-router-dom';
import { authApi } from '../../services/authApi';
import { useAuthStore } from '../../store/useAuthStore';
import { useNotificationStore, useThemeStore } from '../../store/useThemeStore';
import { getAppTheme } from '../../theme/theme';

const staffSchema = z.object({
  matricule: z.string().min(1, 'Matricule is required'),
  password: z.string().min(1, 'Password is required'),
});

const clientSchema = z.object({
  email: z.string().email('Invalid email address'),
  password: z.string().min(1, 'Password is required'),
});

type StaffForm = z.infer<typeof staffSchema>;
type ClientForm = z.infer<typeof clientSchema>;

export const LoginPage: React.FC = () => {
  const { mode } = useThemeStore();
  const theme = getAppTheme(mode);
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);
  const showNotification = useNotificationStore((state) => state.showNotification);

  const [tabIndex, setTabIndex] = useState<number>(0);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const staffForm = useForm<StaffForm>({
    resolver: zodResolver(staffSchema),
    defaultValues: { matricule: 'SUP-00001', password: 'SuperAdminSecurePass123!' },
  });

  const clientForm = useForm<ClientForm>({
    resolver: zodResolver(clientSchema),
  });

  const onStaffSubmit = async (data: StaffForm) => {
    try {
      setErrorMsg(null);
      const res = await authApi.loginStaff(data);
      setAuth(res);
      showNotification('success', `Welcome back, ${res.name}!`);
      navigate('/dashboard');
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setErrorMsg(e.response?.data?.message || 'Invalid matricule or password');
    }
  };

  const onClientSubmit = async (data: ClientForm) => {
    try {
      setErrorMsg(null);
      const res = await authApi.loginClient(data);
      setAuth(res);
      showNotification('success', `Welcome back, ${res.name}!`);
      navigate('/dashboard');
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setErrorMsg(e.response?.data?.message || 'Invalid email or password');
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
              ? 'radial-gradient(circle at 50% 20%, #1e293b 0%, #0f172a 100%)'
              : 'radial-gradient(circle at 50% 20%, #eff6ff 0%, #e2e8f0 100%)',
        }}
      >
        <Card
          sx={{
            maxWidth: 440,
            width: '100%',
            p: { xs: 2, sm: 3 },
            borderRadius: 4,
            backdropFilter: 'blur(16px)',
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
                TMS Portal Login
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center' }}>
                Transport & Logistics Management System
              </Typography>
            </Stack>

            <Tabs
              value={tabIndex}
              onChange={(_, v) => {
                setTabIndex(v);
                setErrorMsg(null);
              }}
              variant="fullWidth"
              sx={{ mb: 3 }}
            >
              <Tab icon={<BadgeIcon fontSize="small" />} iconPosition="start" label="Staff User" />
              <Tab icon={<EmailIcon fontSize="small" />} iconPosition="start" label="Client Portal" />
            </Tabs>

            {errorMsg && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {errorMsg}
              </Alert>
            )}

            {tabIndex === 0 ? (
              <form onSubmit={staffForm.handleSubmit(onStaffSubmit)}>
                <Stack spacing={2.5}>
                  <TextField
                    label="Staff Matricule"
                    placeholder="e.g. SUP-00001 or DRV-00012"
                    fullWidth
                    {...staffForm.register('matricule')}
                    error={!!staffForm.formState.errors.matricule}
                    helperText={staffForm.formState.errors.matricule?.message}
                  />

                  <TextField
                    label="Password"
                    type="password"
                    fullWidth
                    {...staffForm.register('password')}
                    error={!!staffForm.formState.errors.password}
                    helperText={staffForm.formState.errors.password?.message}
                  />

                  <Button
                    type="submit"
                    variant="contained"
                    size="large"
                    fullWidth
                    disabled={staffForm.formState.isSubmitting}
                    startIcon={<LockIcon />}
                    sx={{ py: 1.2, fontWeight: 700 }}
                  >
                    Sign In as Staff
                  </Button>
                </Stack>
              </form>
            ) : (
              <form onSubmit={clientForm.handleSubmit(onClientSubmit)}>
                <Stack spacing={2.5}>
                  <TextField
                    label="Client Email Address"
                    placeholder="company@domain.com"
                    type="email"
                    fullWidth
                    {...clientForm.register('email')}
                    error={!!clientForm.formState.errors.email}
                    helperText={clientForm.formState.errors.email?.message}
                  />

                  <TextField
                    label="Password"
                    type="password"
                    fullWidth
                    {...clientForm.register('password')}
                    error={!!clientForm.formState.errors.password}
                    helperText={clientForm.formState.errors.password?.message}
                  />

                  <Button
                    type="submit"
                    variant="contained"
                    size="large"
                    fullWidth
                    disabled={clientForm.formState.isSubmitting}
                    startIcon={<LockIcon />}
                    sx={{ py: 1.2, fontWeight: 700 }}
                  >
                    Sign In as Client
                  </Button>

                  <Box sx={{ pt: 1, textAlign: 'center' }}>
                    <Typography variant="body2" color="text.secondary">
                      New client?{' '}
                      <MuiLink component={Link} to="/register" underline="hover" sx={{ fontWeight: 600 }}>
                        Register company account
                      </MuiLink>
                    </Typography>
                  </Box>
                </Stack>
              </form>
            )}

            <Box sx={{ mt: 3, pt: 2, borderTop: (theme) => `1px solid ${theme.palette.divider}` }}>
              <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 1 }}>
                Quick Seeded Credentials:
              </Typography>
              <Stack direction="row" spacing={1} sx={{ flexWrap: 'wrap', gap: 1 }}>
                <Chip
                  label="SuperAdmin"
                  size="small"
                  onClick={() => {
                    setTabIndex(0);
                    staffForm.setValue('matricule', 'SUP-00001');
                    staffForm.setValue('password', 'SuperAdminSecurePass123!');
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
