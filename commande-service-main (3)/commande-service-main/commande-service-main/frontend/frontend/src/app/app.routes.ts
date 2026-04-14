import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';
import { RoleGuard } from './core/guards/role.guard';
import { ShellComponent } from './features/layout/shell.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { EmployeesComponent } from './features/employees/employees.component';
import { TeamsComponent } from './features/teams/teams.component';
import { AssignmentsComponent } from './features/assignments/assignments.component';
import { Role } from './core/models/role.enum';

export const routes: Routes = [
	{
		path: 'auth',
		loadComponent: () => import('./features/auth/login.component').then((m) => m.LoginComponent),
	},
	{
		path: '',
		component: ShellComponent,
		canActivate: [AuthGuard],
		children: [
			{ path: '', pathMatch: 'full', redirectTo: 'dashboard' },
			{ path: 'dashboard', component: DashboardComponent },
			{
				path: 'employees',
				component: EmployeesComponent,
				canActivate: [RoleGuard],
				data: { roles: [Role.ADMIN, Role.MANAGER] },
			},
			{ path: 'teams', component: TeamsComponent },
			{
				path: 'assignments',
				component: AssignmentsComponent,
				canActivate: [RoleGuard],
				data: { roles: [Role.ADMIN, Role.MANAGER] },
			},
		],
	},
	{ path: '**', redirectTo: '' },
];
