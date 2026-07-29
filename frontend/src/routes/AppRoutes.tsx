import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { ClientLoginPage } from '../pages/auth/ClientLoginPage';
import { StaffLoginPage } from '../pages/auth/StaffLoginPage';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { AppLayout } from '../components/layout/AppLayout';
import { ProtectedRoute, RoleGuard } from '../components/common/Guards';

import { DashboardPage } from '../pages/dashboard/DashboardPage';
import { VehiclesPage } from '../features/vehicles/VehiclesPage';
import { DriversPage } from '../features/drivers/DriversPage';
import { TransportRequestsPage } from '../features/requests/TransportRequestsPage';
import { MissionsPage } from '../features/missions/MissionsPage';
import { MaintenancePage } from '../features/maintenance/MaintenancePage';
import { UsersPage } from '../features/users/UsersPage';
import { AuditLogsPage } from '../features/audit/AuditLogsPage';

import { UnauthorizedPage } from '../pages/error/ErrorPages';
import { NotFoundPage } from '../pages/error/ErrorPages';

export const AppRoutes: React.FC = () => {
  return (
    <Routes>
      {/* Public Routes */}
      <Route path="/login" element={<ClientLoginPage />} />
      <Route path="/client/login" element={<ClientLoginPage />} />
      <Route path="/staff/login" element={<StaffLoginPage />} />
      <Route path="/admin/login" element={<StaffLoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/unauthorized" element={<UnauthorizedPage />} />

      {/* Protected Main Application Layout */}
      <Route
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        {/* Dashboard - Accessible by all authenticated users */}
        <Route path="/dashboard" element={<DashboardPage />} />

        {/* Vehicles Module - Accessible by Fleet & Operations Staff */}
        <Route
          path="/vehicles"
          element={
            <RoleGuard allowedRoles={['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER']}>
              <VehiclesPage />
            </RoleGuard>
          }
        />

        {/* Driver Profiles Module */}
        <Route
          path="/drivers"
          element={
            <RoleGuard allowedRoles={['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER']}>
              <DriversPage />
            </RoleGuard>
          }
        />

        {/* Transport Requests Module */}
        <Route
          path="/requests"
          element={
            <RoleGuard allowedRoles={['SUPER_ADMIN', 'ADMIN', 'OPERATIONS_MANAGER', 'CLIENT']}>
              <TransportRequestsPage />
            </RoleGuard>
          }
        />

        {/* Missions Dispatch Module */}
        <Route
          path="/missions"
          element={
            <RoleGuard allowedRoles={['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'OPERATIONS_MANAGER', 'DRIVER', 'CLIENT']}>
              <MissionsPage />
            </RoleGuard>
          }
        />

        {/* Maintenance Module */}
        <Route
          path="/maintenance"
          element={
            <RoleGuard allowedRoles={['SUPER_ADMIN', 'ADMIN', 'FLEET_MANAGER', 'MECHANIC']}>
              <MaintenancePage />
            </RoleGuard>
          }
        />

        {/* User & Staff Administration Module */}
        <Route
          path="/users"
          element={
            <RoleGuard allowedRoles={['SUPER_ADMIN', 'ADMIN']}>
              <UsersPage />
            </RoleGuard>
          }
        />

        {/* Audit Logs System Activity Module */}
        <Route
          path="/audit-logs"
          element={
            <RoleGuard allowedRoles={['SUPER_ADMIN', 'ADMIN']}>
              <AuditLogsPage />
            </RoleGuard>
          }
        />

        {/* Default Redirect */}
        <Route path="/" element={<Navigate to="/dashboard" replace />} />
      </Route>

      {/* 404 Catch-All */}
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
};
