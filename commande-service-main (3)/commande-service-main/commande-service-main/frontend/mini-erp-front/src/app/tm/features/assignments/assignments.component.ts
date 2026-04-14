import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { NgFor, NgIf, DatePipe, DecimalPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { AssignmentsApiService } from '../../core/services/assignments-api.service';
import { TeamsApiService } from '../../core/services/teams-api.service';
import { EmployeesApiService } from '../../core/services/employees-api.service';
import { NotificationService } from '../../core/services/notification.service';
import { Assignment } from '../../core/models/assignment.model';
import { Team } from '../../core/models/team.model';
import { Employee } from '../../core/models/employee.model';
import { RoleLabelPipe } from '../../shared/pipes/role-label.pipe';
import { DocumentsApiService } from '../../core/services/documents-api.service';
import { downloadFromResponse } from '../../core/utils/download-file';
import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/role.enum';

@Component({
  selector: 'app-assignments',
  standalone: true,
  imports: [NgFor, NgIf, ReactiveFormsModule, DatePipe, DecimalPipe, RoleLabelPipe],
  templateUrl: './assignments.component.html',
  styleUrl: './assignments.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AssignmentsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly assignmentsApi = inject(AssignmentsApiService);
  private readonly teamsApi = inject(TeamsApiService);
  private readonly employeesApi = inject(EmployeesApiService);
  private readonly notifications = inject(NotificationService);
  private readonly documentsApi = inject(DocumentsApiService);
  private readonly auth = inject(AuthService);

  readonly assignments = signal<Assignment[]>([]);
  readonly teams = signal<Team[]>([]);
  readonly employees = signal<Employee[]>([]);
  readonly loading = signal(false);
  readonly editingId = signal<string | null>(null);
  readonly canEdit = computed(() => this.auth.hasRole(Role.ADMIN, Role.MANAGER));

  readonly filters = this.fb.nonNullable.group({
    teamId: [''],
    employeeId: [''],
  });

  readonly form = this.fb.nonNullable.group({
    teamId: ['', Validators.required],
    employeeId: ['', Validators.required],
    responsibility: [''],
    allocation: [0.5, [Validators.min(0), Validators.max(1)]],
    startDate: [''],
    endDate: [''],
  });

  ngOnInit() {
    this.loadLookups();
    this.loadAssignments();
  }

  applyFilters() {
    this.loadAssignments();
  }

  resetFilters() {
    this.filters.reset({ teamId: '', employeeId: '' });
    this.loadAssignments();
  }

  edit(assignment: Assignment) {
    this.editingId.set(assignment.id);
    this.form.patchValue({
      teamId: assignment.teamId,
      employeeId: assignment.employeeId,
      responsibility: assignment.responsibility || '',
      allocation: assignment.allocation ?? 0.5,
      startDate: assignment.startDate || '',
      endDate: assignment.endDate || '',
    });
  }

  resetForm() {
    this.editingId.set(null);
    this.form.reset({ allocation: 0.5 });
  }

  save() {
    if (!this.form.valid) {
      return;
    }
    const payload = this.form.getRawValue();
    this.loading.set(true);
    const request = this.editingId()
      ? this.assignmentsApi.update(this.editingId()!, payload)
      : this.assignmentsApi.create(payload);

    request
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(() => {
        this.notifications.success('Affectation enregistrée.');
        this.resetForm();
        this.loadAssignments();
      });
  }

  remove(assignment: Assignment) {
    if (!confirm('Supprimer cette affectation ?')) {
      return;
    }
    this.loading.set(true);
    this.assignmentsApi
      .remove(assignment.id)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(() => {
        this.notifications.success('Affectation supprimée.');
        this.loadAssignments();
      });
  }

  downloadPlanning() {
    const { teamId } = this.filters.getRawValue();
    this.documentsApi.downloadPlanning(teamId || undefined).subscribe((response) => {
      downloadFromResponse(response, 'planning-affectations.pdf');
      this.notifications.success('Planning généré.');
    });
  }

  downloadWorkload() {
    this.documentsApi.downloadWorkloadReport().subscribe((response) => {
      downloadFromResponse(response, 'rapport-charge-travail.pdf');
      this.notifications.success('Rapport généré.');
    });
  }

  exportAssignments(format: 'excel' | 'csv') {
    this.documentsApi.exportAssignments(format).subscribe((response) => {
      downloadFromResponse(response, `affectations.${format === 'excel' ? 'xlsx' : 'csv'}`);
      this.notifications.success('Export terminé.');
    });
  }

  private loadAssignments() {
    this.loading.set(true);
    const { teamId, employeeId } = this.filters.getRawValue();
    this.assignmentsApi
      .list({
        teamId: teamId || undefined,
        employeeId: employeeId || undefined,
      })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (list) => this.assignments.set(list),
        error: (error) => {
          const message =
            (error as any)?.error?.message || (error as any)?.message || 'Impossible de charger les affectations.';
          this.notifications.error(message);
        },
      });
  }

  private loadLookups() {
    this.teamsApi.list().subscribe({
      next: (data) => this.teams.set(data),
      error: (error) => {
        const message = (error as any)?.error?.message || (error as any)?.message || 'Impossible de charger les équipes.';
        this.notifications.error(message);
      },
    });

    // Endpoint admin/manager-only; employees can still view their assignments without it.
    if (this.canEdit()) {
      this.employeesApi.listAssignable().subscribe({
        next: (list) => this.employees.set(list),
        error: (error) => {
          const message =
            (error as any)?.error?.message || (error as any)?.message || 'Impossible de charger les employés.';
          this.notifications.error(message);
        },
      });
    } else {
      this.employees.set([]);
    }
  }
}
