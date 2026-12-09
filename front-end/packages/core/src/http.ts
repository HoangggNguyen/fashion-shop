import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios';
import { authStore, type AuthSession } from './auth-store';

export interface Envelope<T> {
  success: boolean;
  data: T;
  error: { code: string; message: string; details: string[] } | null;
}

const baseURL = (import.meta as ImportMeta & { env?: { VITE_API_URL?: string } }).env?.VITE_API_URL ?? 'http://localhost:8080/api/v1';
export const http = axios.create({ baseURL, timeout: 10000, headers: { 'Content-Type': 'application/json' } });
const bareHttp = axios.create({ baseURL, timeout: 10000 });

export async function restoreAuthSession(): Promise<void> {
  const refreshToken = authStore.refreshToken();
  const user = authStore.restoreUser();
  if (!refreshToken || !user) return;
  try {
    const response = await bareHttp.post<Envelope<AuthSession>>('/auth/refresh', { refreshToken });
    authStore.set({ ...response.data.data, user });
  } catch {
    authStore.clear();
  }
}

http.interceptors.request.use((config) => {
  const token = authStore.getSnapshot()?.accessToken;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

http.interceptors.response.use((response) => response, async (error: AxiosError<Envelope<unknown>>) => {
  const request = error.config as (InternalAxiosRequestConfig & { __retried?: boolean }) | undefined;
  const refreshToken = authStore.refreshToken();
  if (error.response?.status !== 401 || !request || request.__retried || !refreshToken) {
    return Promise.reject(error);
  }
  request.__retried = true;
  try {
    const response = await bareHttp.post<Envelope<AuthSession>>('/auth/refresh', { refreshToken });
    authStore.set(response.data.data);
    request.headers.Authorization = `Bearer ${response.data.data.accessToken}`;
    return http(request);
  } catch (refreshError) {
    authStore.clear();
    return Promise.reject(refreshError);
  }
});

export function errorMessage(error: unknown): string {
  if (axios.isAxiosError<Envelope<unknown>>(error)) {
    return error.response?.data.error?.message ?? error.message;
  }
  return error instanceof Error ? error.message : 'Đã có lỗi xảy ra.';
}

export async function apiData<T>(request: Promise<{ data: Envelope<T> }>): Promise<T> {
  const response = await request;
  return response.data.data;
}
