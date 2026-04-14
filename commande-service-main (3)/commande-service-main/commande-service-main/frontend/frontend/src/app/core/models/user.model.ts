import { Role } from './role.enum';

export interface AuthenticatedUser {
  userId: string;
  tenantId: string;
  role: Role;
  email?: string;
  fullName?: string;
  token: string;
}
