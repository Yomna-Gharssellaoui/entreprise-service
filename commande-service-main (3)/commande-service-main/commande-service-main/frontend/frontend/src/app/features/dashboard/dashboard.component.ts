import { ChangeDetectionStrategy, Component, OnInit, signal } from '@angular/core';
import { NgFor, NgIf, DatePipe, DecimalPipe } from '@angular/common';
import { forkJoin, finalize, of } from 'rxjs';
import { EmployeesApiService } from '../../core/services/employees-api.service';
import { TeamsApiService } from '../../core/services/teams-api.service';
import { AssignmentsApiService } from '../../core/services/assignments-api.service';
import { Role } from '../../core/models/role.enum';
import { Assignment } from '../../core/models/assignment.model';
import { RoleLabelPipe } from '../../shared/pipes/role-label.pipe';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgFor, NgIf, DatePipe, DecimalPipe, RoleLabelPipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DashboardComponent implements OnInit {
  readonly stats = signal({
    employees: null as number | null,
    managers: null as number | null,
    teams: 0,
    assignments: 0,
  });
  readonly recentAssignments = signal<Assignment[]>([]);
  readonly loading = signal(false);

  constructor(
    private readonly employeesApi: EmployeesApiService,
    private readonly teamsApi: TeamsApiService,
    private readonly assignmentsApi: AssignmentsApiService,
    private readonly auth: AuthService,
  ) {}

  ngOnInit() {
    this.refresh();
  }

  refresh() {
    this.loading.set(true);
    const canSeeEmployees = this.auth.hasRole(Role.ADMIN, Role.MANAGER);
    const employees$ = canSeeEmployees ? this.employeesApi.list() : of(null);

    forkJoin({
      employees: employees$,
      teams: this.teamsApi.list(),
      assignments: this.assignmentsApi.list(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(({ employees, teams, assignments }) => {
        const employeeList = employees ?? null;
        this.stats.set({
          employees: employeeList ? employeeList.length : null,
          managers: employeeList ? employeeList.filter((e) => e.role === Role.MANAGER).length : null,
          teams: teams.length,
          assignments: assignments.length,
        });
        this.recentAssignments.set(assignments.slice(0, 5));
      });
  }
}
