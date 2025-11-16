export interface User {
  id: number;
  email: string;
  username: string;
  role: 'ADMIN' | 'MANAGER' | 'MEMBER';
  avatar?: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  id: number;
  email: string;
  username: string;
}

