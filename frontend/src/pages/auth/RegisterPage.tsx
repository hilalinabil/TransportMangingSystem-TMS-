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
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate, Link } from 'react-router-dom';
import { authApi } from '../../services/authApi';
import { useNotificationStore, useThemeStore } from '../../store/useThemeStore';
import { getAppTheme } from '../../theme/theme';

const registerSchema = z.object({
  companyName: z.string().min(2, 'Company name is required'),
  responsibleFirstName: z.string().min(1, 'First name is required'),
  responsibleLastName: z.string().min(1, 'Last name is required'),
  email: z.string().email('Invalid email address'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
});

type RegisterForm = z.infer<typeof registerSchema>;

export const RegisterPage: React.FC = () => {
  const { mode } = useThemeStore();
  const theme = getAppTheme(mode);
  const navigate = useNavigate();
  const showNotification = useNotificationStore((state) => state.showNotification);

  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
  });

  const onSubmit = async (data: RegisterForm) => {
    try {
      setErrorMsg(null);
      await authApi.registerClient(data);
      showNotification('success', 'Corporate client account registered successfully! Please sign in.');
      navigate('/login');
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setErrorMsg(e.response?.data?.message || 'Registration failed. Email may already be in use.');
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
            maxWidth: 480,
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
                Register Client Account
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center' }}>
                Join our Transport Logistics platform to submit and manage cargo dispatch requests
              </Typography>
            </Stack>

            {errorMsg && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {errorMsg}
              </Alert>
            )}

            <form onSubmit={handleSubmit(onSubmit)}>
              <Stack spacing={2}>
                <TextField
                  label="Company Name"
                  placeholder="e.g. Acme Global Logistics"
                  fullWidth
                  {...register('companyName')}
                  error={!!errors.companyName}
                  helperText={errors.companyName?.message}
                />

                <Stack direction="row" spacing={2}>
                  <TextField
                    label="Representative First Name"
                    fullWidth
                    {...register('responsibleFirstName')}
                    error={!!errors.responsibleFirstName}
                    helperText={errors.responsibleFirstName?.message}
                  />
                  <TextField
                    label="Last Name"
                    fullWidth
                    {...register('responsibleLastName')}
                    error={!!errors.responsibleLastName}
                    helperText={errors.responsibleLastName?.message}
                  />
                </Stack>

                <TextField
                  label="Corporate Email Address"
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
                  sx={{ mt: 1, py: 1.2, fontWeight: 700 }}
                >
                  Create Client Account
                </Button>

                <Box sx={{ pt: 1, textAlign: 'center' }}>
                  <Typography variant="body2" color="text.secondary">
                    Already registered?{' '}
                    <MuiLink component={Link} to="/login" underline="hover" sx={{ fontWeight: 600 }}>
                      Back to Client Sign In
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
