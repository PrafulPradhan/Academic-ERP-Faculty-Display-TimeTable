import { ApiErrorPayload } from '../types/erp';

export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const TOKEN_STORAGE_KEY = 'academic_erp_jwt';

export class ApiRequestError extends Error {
  status: number;
  code: string;
  fieldErrors?: Record<string, string>;

  constructor(payload: ApiErrorPayload) {
    super(payload.message || 'Request failed');
    this.status = payload.status;
    this.code = payload.code || 'UNKNOWN_ERROR';
    this.fieldErrors = payload.fieldErrors;
  }
}

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string): void {
  localStorage.setItem(TOKEN_STORAGE_KEY, token);
}

export function clearStoredToken(): void {
  localStorage.removeItem(TOKEN_STORAGE_KEY);
}

export async function apiFetch<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getStoredToken();
  const headers = new Headers(options.headers || {});
  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new ApiRequestError({
      timestamp: new Date().toISOString(),
      status: 0,
      error: 'Network Error',
      code: 'BACKEND_UNREACHABLE',
      message: `Unable to reach Academic ERP server at ${API_BASE_URL}. Please ensure the Spring Boot backend is running.`,
      path,
    });
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('content-type') || '';
  const isJson = contentType.includes('application/json');
  const data = isJson ? await response.json() : null;

  if (!response.ok) {
    if (data && typeof data === 'object' && 'code' in data) {
      throw new ApiRequestError(data as ApiErrorPayload);
    }
    throw new ApiRequestError({
      timestamp: new Date().toISOString(),
      status: response.status,
      error: response.statusText || 'Error',
      code: `HTTP_${response.status}`,
      message: `Request failed with status ${response.status}`,
      path,
    });
  }

  return data as T;
}
