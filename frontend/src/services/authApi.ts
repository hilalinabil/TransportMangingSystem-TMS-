import { apiClient } from './apiClient';
import { AuthResponse, ClientDto, StaffUserDto, ClientUserDto } from '../types';

export interface LoginStaffRequest {
  matricule: string;
  password: string;
}

export interface LoginClientRequest {
  email: string;
  password: string;
}

export interface RegisterClientRequest {
  companyName: string;
  responsibleFirstName: string;
  responsibleLastName: string;
  email: string;
  password: string;
}

export interface CreateStaffRequest {
  matricule: string;
  email: string;
  firstName: string;
  lastName: string;
  password: string;
  role: string;
}

export interface ChangePasswordRequest {
  oldPassword: string;
  newPassword: string;
}

export const authApi = {
  loginStaff: async (data: LoginStaffRequest): Promise<AuthResponse> => {
    const response = await apiClient.post<AuthResponse>('/auth/staff/login', data);
    return response.data;
  },

  loginClient: async (data: LoginClientRequest): Promise<AuthResponse> => {
    const response = await apiClient.post<AuthResponse>('/auth/client/login', data);
    return response.data;
  },

  registerClient: async (data: RegisterClientRequest): Promise<ClientDto> => {
    const response = await apiClient.post<ClientDto>('/auth/client/register', data);
    return response.data;
  },

  createStaff: async (data: CreateStaffRequest): Promise<StaffUserDto> => {
    if (data.role === 'ADMIN') {
      const response = await apiClient.post<StaffUserDto>('/auth/admin/create', {
        email: data.email,
        firstName: data.firstName,
        lastName: data.lastName,
        password: data.password,
      });
      return response.data;
    }
    const response = await apiClient.post<StaffUserDto>('/auth/staff/create', data);
    return response.data;
  },

  getAllStaff: async (): Promise<StaffUserDto[]> => {
    const response = await apiClient.get<StaffUserDto[]>('/auth/staff/all');
    return response.data;
  },

  getAllClients: async (): Promise<ClientUserDto[]> => {
    const response = await apiClient.get<ClientUserDto[]>('/auth/clients/all');
    return response.data;
  },

  disableAccount: async (targetId: number, isClient: boolean): Promise<void> => {
    await apiClient.post(`/auth/account/disable?targetId=${targetId}&isClient=${isClient}`);
  },

  enableAccount: async (targetId: number, isClient: boolean): Promise<void> => {
    await apiClient.post(`/auth/account/enable?targetId=${targetId}&isClient=${isClient}`);
  },

  changePassword: async (data: ChangePasswordRequest): Promise<void> => {
    await apiClient.post('/auth/password/change', data);
  },
};
