import { create } from 'zustand';
import { User, Role, AuthResponse } from '../types';

interface AuthState {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  setAuth: (response: AuthResponse) => void;
  logout: () => void;
  hasRole: (roles: Role | Role[]) => boolean;
}

const STORAGE_KEY = 'tms_auth_user';
const TOKEN_KEY = 'tms_jwt_token';

const getInitialState = (): { user: User | null; token: string | null } => {
  try {
    const token = localStorage.getItem(TOKEN_KEY);
    const userStr = localStorage.getItem(STORAGE_KEY);
    if (token && userStr) {
      const user = JSON.parse(userStr);
      return { user, token };
    }
  } catch (e) {
    console.error('Failed to read auth state from localStorage:', e);
  }
  return { user: null, token: null };
};

const initialState = getInitialState();

export const useAuthStore = create<AuthState>((set, get) => ({
  user: initialState.user,
  token: initialState.token,
  isAuthenticated: !!initialState.token,

  setAuth: (response: AuthResponse) => {
    const user: User = {
      id: response.id,
      username: response.username,
      email: response.email,
      name: response.name,
      role: response.role,
    };
    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
    set({ user, token: response.token, isAuthenticated: true });
  },

  logout: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(STORAGE_KEY);
    set({ user: null, token: null, isAuthenticated: false });
  },

  hasRole: (roles: Role | Role[]) => {
    const currentUser = get().user;
    if (!currentUser) return false;
    if (Array.isArray(roles)) {
      return roles.includes(currentUser.role);
    }
    return currentUser.role === roles;
  },
}));
