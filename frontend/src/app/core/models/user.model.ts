export type Role = 'ADMIN' | 'USER';

/** Keep in sync with the backend password rule. */
export const STRONG_PASSWORD_PATTERN = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/;
export const STRONG_PASSWORD_MESSAGE =
  'Password must be at least 8 characters and include an uppercase letter, a lowercase letter, a digit and a special character.';

export interface User {
  id: number;
  username: string;
  name: string;
  email: string;
  role: Role;
  active: boolean;
  createdAt: string;
}

export interface CreateUserPayload {
  username: string;
  name: string;
  email: string;
  password: string;
  role: Role;
  active: boolean;
}

export interface UpdateUserPayload {
  name: string;
  email: string;
  role: Role;
  active: boolean;
}

export interface UpdateProfilePayload {
  name: string;
  email: string;
}

export interface ChangePasswordPayload {
  currentPassword: string;
  newPassword: string;
}
