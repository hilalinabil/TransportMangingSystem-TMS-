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
  Link as MuiLink,
  CssBaseline,
  ThemeProvider,
} from '@mui/material';
import BusinessIcon from '@mui/icons-material/Business';
import LockIcon from '@mui/icons-material/Lock';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate, Link } from 'react-router-dom';
import { authApi } from '../../services/authApi';
import { useAuthStore } from '../../store/useAuthStore';
import { useNotificationStore, useThemeStore } from '../../store/useThemeStore';
import { getAppTheme } from '../../theme/theme';

const clientSchema = z.object({
  email: z.string().email('Invalid corporate email address'),
  password: z.string().min(1, 'Password is required'),
});

type ClientForm = z.infer<typeof clientSchema>;

export const ClientLoginPage: React.FC = () => {
  const { mode } = useThemeStore();
  const theme = getAppTheme(mode);
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);
  const showNotification = useNotificationStore((state) => state.showNotification);

  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ClientForm>({
    resolver: zodResolver(clientSchema),
  });

  const onSubmit = async (data: ClientForm) => {
    try {
      setErrorMsg(null);
      const res = await authApi.loginClient(data);
      setAuth(res);
      showNotification('success', `Welcome back, ${res.name || res.username}!`);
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
                <BusinessIcon sx={{ fontSize: 36 }} />
              </Box>
              <Typography variant="h5" color="text.primary" sx={{ fontWeight: 800 }}>
                Client Portal Sign In
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center' }}>
                Access corporate transport requests, tracking & logistics analytics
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
                  label="Corporate Email Address"
                  placeholder="company@domain.com"
                  type="email"
                  fullWidth
                  {...register('email')}
                  error={!!errors.email}
                  helperText={errors.email?.message}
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
                  Sign In as Client
                </Button>

                <Box sx={{ pt: 1, textAlign: 'center' }}>
                  <Typography variant="body2" color="text.secondary">
                    New client company?{' '}
                    <MuiLink component={Link} to="/register" underline="hover" sx={{ fontWeight: 600 }}>
                      Register corporate account
                    </MuiLink>
                  </Typography>
                </Box>
              </Stack>
            </form>
          </CardContent>
        </Card>
      </Box>
    </ThemeProvider>
  );
};
