import { Employee } from './employee.model';
import { Team } from './team.model';

export interface Assignment {
  id: string;
  tenantId: string;
  teamId: string;
  employeeId: string;
  responsibility?: string;
  allocation?: number;
  startDate?: string;
  endDate?: string;
  createdAt: string;
  updatedAt: string;
  team?: Team;
  employee?: Employee;
}

export type AssignmentPayload = Pick<
  Assignment,
  'teamId' | 'employeeId' | 'responsibility' | 'allocation' | 'startDate' | 'endDate'
>;
