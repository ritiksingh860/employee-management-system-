export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  username: string;
  role: 'ROLE_ADMIN' | 'ROLE_VIEWER';
  expiresInMs: number;
}
