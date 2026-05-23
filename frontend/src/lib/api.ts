import type { AuthResponse, NotificationItem, Role } from '../types';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';
const TOKEN_KEY = 'notification-platform-token';

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token: string) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY)
};

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = tokenStore.get();
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers
    }
  });

  if (!response.ok) {
    const payload = await response.json().catch(() => ({ message: 'Request failed' }));
    throw new Error(payload.message ?? 'Request failed');
  }

  return response.json();
}

export const api = {
  register: (body: { fullName: string; email: string; password: string; requestedRole: Role }) =>
    request<AuthResponse>('/api/auth/register', { method: 'POST', body: JSON.stringify(body) }),
  login: (body: { email: string; password: string }) =>
    request<AuthResponse>('/api/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  me: () => request<AuthResponse['user']>('/api/auth/me'),
  createNotification: (body: unknown) =>
    request<NotificationItem>('/api/notifications', { method: 'POST', body: JSON.stringify(body) }),
  myNotifications: () => request<NotificationItem[]>('/api/notifications'),
  allNotifications: () => request<NotificationItem[]>('/api/notifications/admin')
};
