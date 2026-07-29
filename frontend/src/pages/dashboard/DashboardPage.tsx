import React from 'react';
import {
  Grid,
  Box,
  Typography,
  Card,
  CardContent,
  Stack,
  Button,
} from '@mui/material';
import DirectionsCarIcon from '@mui/icons-material/DirectionsCar';
import PersonIcon from '@mui/icons-material/Person';
import AssignmentIcon from '@mui/icons-material/Assignment';
import ExploreIcon from '@mui/icons-material/Explore';
import BuildIcon from '@mui/icons-material/Build';
import AddIcon from '@mui/icons-material/Add';
import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '../../services/domainApi';
import { PageHeader } from '../../components/common/PageHeader';
import { StatisticsCard } from '../../components/common/StatisticsCard';
import { useAuthStore } from '../../store/useAuthStore';
import { useNavigate } from 'react-router-dom';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip as RechartsTooltip,
  Cell,
  PieChart,
  Pie,
} from 'recharts';

export const DashboardPage: React.FC = () => {
  const { user } = useAuthStore();
  const navigate = useNavigate();

  const isClient = user?.role === 'CLIENT';
  const isDriver = user?.role === 'DRIVER';

  const { data: metrics, isLoading } = useQuery({
    queryKey: ['dashboardMetrics'],
    queryFn: dashboardApi.getMetrics,
    enabled: !isClient && !isDriver,
    refetchInterval: 30000,
  });

  const fleetChartData = [
    { name: 'Available', count: metrics?.availableVehicles || 0, color: '#10b981' },
    { name: 'In Mission', count: metrics?.vehiclesInMission || 0, color: '#3b82f6' },
    { name: 'Maintenance', count: metrics?.vehiclesUnderMaintenance || 0, color: '#f59e0b' },
  ];

  const missionChartData = [
    { name: 'Planned', value: metrics?.plannedMissions || 0, color: '#f59e0b' },
    { name: 'Active', value: metrics?.activeMissions || 0, color: '#3b82f6' },
    { name: 'Completed', value: metrics?.completedMissions || 0, color: '#10b981' },
    { name: 'Cancelled', value: metrics?.cancelledMissions || 0, color: '#ef4444' },
  ];

  return (
    <Box>
      <PageHeader
        title={`Welcome back, ${user?.name || 'User'}`}
        subtitle={`Role: ${user?.role} • Operational Overview & Real-Time Logistics Monitoring`}
        action={
          isClient ? (
            <Button
              variant="contained"
              color="primary"
              startIcon={<AddIcon />}
              onClick={() => navigate('/requests')}
            >
              New Transport Request
            </Button>
          ) : (
            <Button
              variant="contained"
              color="primary"
              startIcon={<ExploreIcon />}
              onClick={() => navigate('/missions')}
            >
              Dispatch Mission
            </Button>
          )
        }
      />

      {!isClient && !isDriver && (
        <>
          <Grid container spacing={3} sx={{ mb: 4 }}>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}>
              <StatisticsCard
                title="Available Vehicles"
                value={isLoading ? '...' : metrics?.availableVehicles ?? 0}
                subtitle={`Out of ${metrics?.totalVehicles ?? 0} total fleet`}
                icon={<DirectionsCarIcon fontSize="large" />}
                color="#10b981"
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}>
              <StatisticsCard
                title="Vehicles In Mission"
                value={isLoading ? '...' : metrics?.vehiclesInMission ?? 0}
                subtitle="Currently dispatched"
                icon={<ExploreIcon fontSize="large" />}
                color="#3b82f6"
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}>
              <StatisticsCard
                title="Under Maintenance"
                value={isLoading ? '...' : metrics?.vehiclesUnderMaintenance ?? 0}
                subtitle="In service bay"
                icon={<BuildIcon fontSize="large" />}
                color="#f59e0b"
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 3 }}>
              <StatisticsCard
                title="Available Drivers"
                value={isLoading ? '...' : metrics?.availableDrivers ?? 0}
                subtitle={`Out of ${metrics?.totalDrivers ?? 0} registered`}
                icon={<PersonIcon fontSize="large" />}
                color="#06b6d4"
              />
            </Grid>

            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <StatisticsCard
                title="Pending Requests"
                value={isLoading ? '...' : metrics?.pendingTransportRequests ?? 0}
                subtitle="Awaiting dispatch review"
                icon={<AssignmentIcon fontSize="large" />}
                color="#f59e0b"
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <StatisticsCard
                title="Active Missions"
                value={isLoading ? '...' : metrics?.activeMissions ?? 0}
                subtitle="En route to destination"
                icon={<ExploreIcon fontSize="large" />}
                color="#3b82f6"
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6, md: 4 }}>
              <StatisticsCard
                title="Completed Missions"
                value={isLoading ? '...' : metrics?.completedMissions ?? 0}
                subtitle="Successfully delivered"
                icon={<ExploreIcon fontSize="large" />}
                color="#10b981"
              />
            </Grid>
          </Grid>

          <Grid container spacing={3}>
            <Grid size={{ xs: 12, md: 7 }}>
              <Card sx={{ height: 380 }}>
                <CardContent>
                  <Typography variant="h6" sx={{ mb: 2, fontWeight: 700 }}>
                    Fleet Vehicle Utilization Status
                  </Typography>
                  <Box sx={{ width: '100%', height: 290 }}>
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={fleetChartData} margin={{ top: 20, right: 30, left: 0, bottom: 5 }}>
                        <XAxis dataKey="name" />
                        <YAxis />
                        <RechartsTooltip />
                        <Bar dataKey="count" radius={[8, 8, 0, 0]}>
                          {fleetChartData.map((entry, index) => (
                            <Cell key={`cell-${index}`} fill={entry.color} />
                          ))}
                        </Bar>
                      </BarChart>
                    </ResponsiveContainer>
                  </Box>
                </CardContent>
              </Card>
            </Grid>

            <Grid size={{ xs: 12, md: 5 }}>
              <Card sx={{ height: 380 }}>
                <CardContent>
                  <Typography variant="h6" sx={{ mb: 2, fontWeight: 700 }}>
                    Mission Status Distribution
                  </Typography>
                  <Box sx={{ width: '100%', height: 290, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie
                          data={missionChartData}
                          cx="50%"
                          cy="50%"
                          innerRadius={65}
                          outerRadius={95}
                          paddingAngle={5}
                          dataKey="value"
                        >
                          {missionChartData.map((entry, index) => (
                            <Cell key={`pie-cell-${index}`} fill={entry.color} />
                          ))}
                        </Pie>
                        <RechartsTooltip />
                      </PieChart>
                    </ResponsiveContainer>
                  </Box>
                </CardContent>
              </Card>
            </Grid>
          </Grid>
        </>
      )}

      {(isClient || isDriver) && (
        <Card sx={{ p: 4, mt: 3 }}>
          <CardContent>
            <Stack spacing={2} sx={{ alignItems: 'center', textAlign: 'center' }}>
              <ExploreIcon sx={{ fontSize: 60, color: 'primary.main' }} />
              <Typography variant="h5" sx={{ fontWeight: 700 }}>
                {isDriver ? 'Driver Portal' : 'Client Operations Hub'}
              </Typography>
              <Typography color="text.secondary" sx={{ maxWidth: 500 }}>
                {isDriver
                  ? 'Access your assigned missions, track trip details, and update transit statuses in real time.'
                  : 'Manage your corporate transport requests, view status updates, and track mission progress.'}
              </Typography>
              <Stack direction="row" spacing={2} sx={{ pt: 2 }}>
                {isDriver ? (
                  <Button variant="contained" onClick={() => navigate('/missions')}>
                    View My Missions
                  </Button>
                ) : (
                  <>
                    <Button variant="contained" onClick={() => navigate('/requests')}>
                      My Transport Requests
                    </Button>
                    <Button variant="outlined" onClick={() => navigate('/missions')}>
                      Track Active Missions
                    </Button>
                  </>
                )}
              </Stack>
            </Stack>
          </CardContent>
        </Card>
      )}
    </Box>
  );
};
