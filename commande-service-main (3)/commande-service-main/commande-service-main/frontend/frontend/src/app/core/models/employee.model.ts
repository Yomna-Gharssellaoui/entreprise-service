import { Role } from './role.enum';

export interface Employee {
  id: string;
  tenantId: string;
  firstName: string;
  lastName: string;
  email: string;
  role: Role;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export type EmployeePayload = Pick<
  Employee,
  'firstName' | 'lastName' | 'email' | 'role' | 'isActive'
>;

export interface EmployeeTokenResponse {
  employee: Employee;
  token: string;
  expiresAt: string | null;
}
