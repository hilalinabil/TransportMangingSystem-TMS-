import axios, { AxiosError } from 'axios';
import { useAuthStore } from '../store/useAuthStore';
import { useNotificationStore } from '../store/useThemeStore';

export const apiClient = axios.create({
  baseURL: '/',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request Interceptor: Attach Bearer JWT
apiClient.interceptors.request.use(
  (config) => {
    const token = useAuthStore.getState().token;
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response Interceptor: Global Error Handling & Expiry
apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<{ message?: string; error?: string }>) => {
    const status = error.response?.status;
    const backendMessage = error.response?.data?.message || error.response?.data?.error;
    const message = backendMessage || error.message || 'An unexpected error occurred';

    if (status === 401) {
      useAuthStore.getState().logout();
      useNotificationStore.getState().showNotification('error', 'Session expired. Please log in again.', 'Unauthorized');
    } else if (status === 403) {
      useNotificationStore.getState().showNotification('warning', backendMessage || 'You do not have permission to perform this action.', 'Access Denied');
    } else if (status && status >= 500) {
      useNotificationStore.getState().showNotification('error', backendMessage || 'Server error. Please try again later.', 'System Error');
    } else if (status && status >= 400) {
      useNotificationStore.getState().showNotification('error', message, 'Request Error');
    }

    return Promise.reject(error);
  }
);
