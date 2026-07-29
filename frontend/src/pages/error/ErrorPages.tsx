import React from 'react';
import { Box, Typography, Button, Container, Stack } from '@mui/material';
import LockOutlinedIcon from '@mui/icons-material/LockOutlined';
import ReportProblemIcon from '@mui/icons-material/ReportProblem';
import { useNavigate } from 'react-router-dom';

export const UnauthorizedPage: React.FC = () => {
  const navigate = useNavigate();

  return (
    <Container maxWidth="sm">
      <Box sx={{ py: 10, textAlign: 'center' }}>
        <Stack spacing={2} sx={{ alignItems: 'center' }}>
          <Box sx={{ p: 2, borderRadius: '50%', bgcolor: 'error.lighter', color: 'error.main' }}>
            <LockOutlinedIcon sx={{ fontSize: 64 }} />
          </Box>
          <Typography variant="h3" sx={{ fontWeight: 700 }}>
            403 - Access Denied
          </Typography>
          <Typography color="text.secondary">
            You do not have the required role permissions to view this module. Please contact your administrator if you believe this is an error.
          </Typography>
          <Button variant="contained" onClick={() => navigate('/dashboard')} sx={{ mt: 2 }}>
            Return to Dashboard
          </Button>
        </Stack>
      </Box>
    </Container>
  );
};

export const NotFoundPage: React.FC = () => {
  const navigate = useNavigate();

  return (
    <Container maxWidth="sm">
      <Box sx={{ py: 10, textAlign: 'center' }}>
        <Stack spacing={2} sx={{ alignItems: 'center' }}>
          <Box sx={{ p: 2, borderRadius: '50%', bgcolor: 'warning.lighter', color: 'warning.main' }}>
            <ReportProblemIcon sx={{ fontSize: 64 }} />
          </Box>
          <Typography variant="h3" sx={{ fontWeight: 700 }}>
            404 - Page Not Found
          </Typography>
          <Typography color="text.secondary">
            The resource or page you requested could not be located.
          </Typography>
          <Button variant="contained" onClick={() => navigate('/dashboard')} sx={{ mt: 2 }}>
            Return to Safety
          </Button>
        </Stack>
      </Box>
    </Container>
  );
};
