import { apiClient } from './apiClient';
import {
  VehicleDto,
  VehicleRequest,
  DriverProfileDto,
  DriverProfileRequest,
  TransportRequestDto,
  TransportRequestCreateRequest,
  TransportRequestStatus,
  MissionDto,
  MissionCreateRequest,
  MissionStatus,
  MaintenanceRecordDto,
  MaintenanceRecordRequest,
  MaintenanceStatus,
  DashboardMetricsDto,
  AuditLogDto,
} from '../types';

export const vehicleApi = {
  getAll: async (): Promise<VehicleDto[]> => {
    const response = await apiClient.get<VehicleDto[]>('/api/vehicles');
    return response.data;
  },

  getById: async (id: number): Promise<VehicleDto> => {
    const response = await apiClient.get<VehicleDto>(`/api/vehicles/${id}`);
    return response.data;
  },

  create: async (data: VehicleRequest): Promise<VehicleDto> => {
    const response = await apiClient.post<VehicleDto>('/api/vehicles', data);
    return response.data;
  },

  update: async (id: number, data: VehicleRequest): Promise<VehicleDto> => {
    const response = await apiClient.put<VehicleDto>(`/api/vehicles/${id}`, data);
    return response.data;
  },

  delete: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/vehicles/${id}`);
  },
};

export const driverApi = {
  getAll: async (): Promise<DriverProfileDto[]> => {
    const response = await apiClient.get<DriverProfileDto[]>('/api/drivers');
    return response.data;
  },

  getById: async (id: number): Promise<DriverProfileDto> => {
    const response = await apiClient.get<DriverProfileDto>(`/api/drivers/${id}`);
    return response.data;
  },

  getMyProfile: async (): Promise<DriverProfileDto> => {
    const response = await apiClient.get<DriverProfileDto>('/api/drivers/my-profile');
    return response.data;
  },

  update: async (id: number, data: DriverProfileRequest): Promise<DriverProfileDto> => {
    const response = await apiClient.put<DriverProfileDto>(`/api/drivers/${id}`, data);
    return response.data;
  },
};

export const requestApi = {
  getAll: async (): Promise<TransportRequestDto[]> => {
    const response = await apiClient.get<TransportRequestDto[]>('/api/transport-requests');
    return response.data;
  },

  getMyRequests: async (): Promise<TransportRequestDto[]> => {
    const response = await apiClient.get<TransportRequestDto[]>('/api/transport-requests/my-requests');
    return response.data;
  },

  getById: async (id: number): Promise<TransportRequestDto> => {
    const response = await apiClient.get<TransportRequestDto>(`/api/transport-requests/${id}`);
    return response.data;
  },

  create: async (data: TransportRequestCreateRequest): Promise<TransportRequestDto> => {
    const response = await apiClient.post<TransportRequestDto>('/api/transport-requests', data);
    return response.data;
  },

  updateStatus: async (id: number, status: TransportRequestStatus): Promise<TransportRequestDto> => {
    const response = await apiClient.put<TransportRequestDto>(`/api/transport-requests/${id}/status?status=${status}`);
    return response.data;
  },

  cancel: async (id: number): Promise<void> => {
    await apiClient.put(`/api/transport-requests/${id}/cancel`);
  },
};

export const missionApi = {
  getAll: async (): Promise<MissionDto[]> => {
    const response = await apiClient.get<MissionDto[]>('/api/missions');
    return response.data;
  },

  getMyMissions: async (): Promise<MissionDto[]> => {
    const response = await apiClient.get<MissionDto[]>('/api/missions/my-missions');
    return response.data;
  },

  getById: async (id: number): Promise<MissionDto> => {
    const response = await apiClient.get<MissionDto>(`/api/missions/${id}`);
    return response.data;
  },

  create: async (data: MissionCreateRequest): Promise<MissionDto> => {
    const response = await apiClient.post<MissionDto>('/api/missions', data);
    return response.data;
  },

  updateStatus: async (id: number, status: MissionStatus): Promise<MissionDto> => {
    const response = await apiClient.put<MissionDto>(`/api/missions/${id}/status?status=${status}`);
    return response.data;
  },
};

export const maintenanceApi = {
  getAll: async (): Promise<MaintenanceRecordDto[]> => {
    const response = await apiClient.get<MaintenanceRecordDto[]>('/api/maintenance');
    return response.data;
  },

  getById: async (id: number): Promise<MaintenanceRecordDto> => {
    const response = await apiClient.get<MaintenanceRecordDto>(`/api/maintenance/${id}`);
    return response.data;
  },

  create: async (data: MaintenanceRecordRequest): Promise<MaintenanceRecordDto> => {
    const response = await apiClient.post<MaintenanceRecordDto>('/api/maintenance', data);
    return response.data;
  },

  updateStatus: async (id: number, status: MaintenanceStatus): Promise<MaintenanceRecordDto> => {
    const response = await apiClient.put<MaintenanceRecordDto>(`/api/maintenance/${id}/status?status=${status}`);
    return response.data;
  },
};

export const dashboardApi = {
  getMetrics: async (): Promise<DashboardMetricsDto> => {
    const response = await apiClient.get<DashboardMetricsDto>('/api/dashboard/metrics');
    return response.data;
  },
};

export const auditLogApi = {
  getAll: async (): Promise<AuditLogDto[]> => {
    const response = await apiClient.get<AuditLogDto[]>('/api/audit-logs');
    return response.data;
  },

  getByUser: async (username: string): Promise<AuditLogDto[]> => {
    const response = await apiClient.get<AuditLogDto[]>(`/api/audit-logs/user/${encodeURIComponent(username)}`);
    return response.data;
  },
};
