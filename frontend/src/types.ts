export type Role = 'ADMIN' | 'USER';
export type Channel = 'EMAIL' | 'SMS' | 'PUSH';
export type Priority = 'LOW' | 'NORMAL' | 'HIGH';
export type Status = 'SCHEDULED' | 'QUEUED' | 'PROCESSING' | 'SENT' | 'RETRY_PENDING' | 'FAILED';

export interface AppUser {
  id: string;
  fullName: string;
  email: string;
  role: Role;
}

export interface AuthResponse {
  token: string;
  user: AppUser;
}

export interface NotificationItem {
  id: string;
  channel: Channel;
  priority: Priority;
  status: Status;
  recipient: string;
  subject?: string;
  body: string;
  scheduledAt?: string;
  nextAttemptAt?: string;
  sentAt?: string;
  retryCount: number;
  maxRetries: number;
  lastError?: string;
  createdAt: string;
}
