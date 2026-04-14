import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DecimalPipe, NgFor, NgIf } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { TeamsApiService } from '../../core/services/teams-api.service';
import { EmployeesApiService } from '../../core/services/employees-api.service';
import { AssignmentsApiService } from '../../core/services/assignments-api.service';
import { NotificationService } from '../../core/services/notification.service';
import { Team, TeamPayload } from '../../core/models/team.model';
import { Employee } from '../../core/models/employee.model';
import { Assignment } from '../../core/models/assignment.model';
import { RoleLabelPipe } from '../../shared/pipes/role-label.pipe';
import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/role.enum';
import { DocumentsApiService } from '../../core/services/documents-api.service';
import { downloadFromResponse } from '../../core/utils/download-file';

@Component({
  selector: 'app-teams',
  standalone: true,
  imports: [NgFor, NgIf, ReactiveFormsModule, RoleLabelPipe, DecimalPipe],
  templateUrl: './teams.component.html',
  styleUrl: './teams.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TeamsComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly teamsApi = inject(TeamsApiService);
  private readonly employeesApi = inject(EmployeesApiService);
  private readonly assignmentsApi = inject(AssignmentsApiService);
  private readonly notifications = inject(NotificationService);
  private readonly auth = inject(AuthService);
  private readonly documentsApi = inject(DocumentsApiService);

  readonly teams = signal<Team[]>([]);
  readonly employees = signal<Employee[]>([]);
  readonly loading = signal(false);
  readonly editingId = signal<string | null>(null);
  readonly canEdit = computed(() => this.auth.hasRole(Role.ADMIN));
  readonly isEmployee = computed(() => this.auth.hasRole(Role.EMPLOYEE));
  readonly myAssignments = signal<Assignment[]>([]);

  readonly myAssignmentByTeamId = computed(() => {
    const map = new Map<string, Assignment>();
    for (const assignment of this.myAssignments()) {
      map.set(assignment.teamId, assignment);
    }
    return map;
  });

  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(120)]],
    description: [''],
    managerId: this.fb.control<string | null>(null),
  });

  ngOnInit() {
    this.loadTeams();
    if (this.canEdit()) {
      this.loadEmployees();
    }

    if (this.isEmployee()) {
      this.loadMyAssignments();
    }
  }

  private loadTeams() {
    this.loading.set(true);
    this.teamsApi
      .list()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (data) => this.teams.set(data),
        error: (error) => {
          const message =
            (error as any)?.error?.message || (error as any)?.message || 'Impossible de charger les équipes.';
          this.notifications.error(message);
        },
      });
  }

  private loadEmployees() {
    if (!this.canEdit()) {
      return;
    }
    this.employeesApi.list().subscribe({
      next: (list) => this.employees.set(list),
      error: (error) => {
        const message =
          (error as any)?.error?.message || (error as any)?.message || 'Impossible de charger les employés.';
        this.notifications.error(message);
      },
    });
  }

  private loadMyAssignments() {
    this.assignmentsApi.list().subscribe({
      next: (list) => this.myAssignments.set(list),
      error: (error) => {
        const message =
          (error as any)?.error?.message || (error as any)?.message || 'Impossible de charger vos affectations.';
        this.notifications.error(message);
      },
    });
  }

  edit(team: Team) {
    if (!this.canEdit()) {
      return;
    }
    this.editingId.set(team.id);
    this.form.patchValue({
      name: team.name,
      description: team.description ?? '',
      managerId: team.managerId ?? null,
    });
  }

  resetForm() {
    this.editingId.set(null);
    this.form.reset();
  }

  memberCount(team: Team) {
    return team.assignments?.length ?? 0;
  }

  save() {
    if (!this.form.valid || !this.canEdit()) {
      return;
    }
    const { name, description, managerId } = this.form.getRawValue();
    const payload: TeamPayload = {
      name,
      description: description || undefined,
      managerId: managerId ?? undefined,
    };
    this.loading.set(true);
    const request = this.editingId()
      ? this.teamsApi.update(this.editingId()!, payload)
      : this.teamsApi.create(payload);

    request
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => {
          this.notifications.success('Équipe enregistrée.');
          this.resetForm();
          this.loadTeams();
        },
        error: (error) => {
          const message =
            (error as any)?.error?.message || (error as any)?.message || "Impossible d'enregistrer l'équipe.";
          this.notifications.error(message);
        },
      });
  }

  remove(team: Team) {
    if (!this.canEdit()) {
      return;
    }
    if (!confirm(`Supprimer l'équipe ${team.name} ?`)) {
      return;
    }
    this.loading.set(true);
    this.teamsApi
      .remove(team.id)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(() => {
        this.notifications.success('Équipe supprimée.');
        this.loadTeams();
      });
  }

  downloadTeamSheet(team: Team) {
    this.documentsApi.downloadTeamSheet(team.id).subscribe((response) => {
      downloadFromResponse(response, `fiche-equipe-${team.name}.pdf`);
      this.notifications.success('Fiche équipe générée.');
    });
  }
}
