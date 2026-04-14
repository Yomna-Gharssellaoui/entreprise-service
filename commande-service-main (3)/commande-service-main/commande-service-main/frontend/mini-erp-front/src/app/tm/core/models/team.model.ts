import { Employee } from './employee.model';
import type { Assignment } from './assignment.model';

export interface Team {
  id: string;
  tenantId: string;
  entrepriseId?: number;
  name: string;
  description?: string;
  managerId?: string;
  manager?: Employee;
  assignments?: Assignment[];
  createdAt: string;
  updatedAt: string;
}

export type TeamPayload = Pick<Team, 'name' | 'description' | 'managerId' | 'entrepriseId'>;
