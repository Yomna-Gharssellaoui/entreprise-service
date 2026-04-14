import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize, map, tap } from 'rxjs';
import { EmployeesApiService } from '../../core/services/employees-api.service';
import { NotificationService } from '../../core/services/notification.service';
import { Employee, EmployeeTokenResponse } from '../../core/models/employee.model';
import { Role } from '../../core/models/role.enum';
import { RoleLabelPipe } from '../../shared/pipes/role-label.pipe';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-employees',
  standalone: true,
  imports: [NgFor, NgIf, ReactiveFormsModule, RoleLabelPipe, DatePipe],
  templateUrl: './employees.component.html',
  styleUrl: './employees.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EmployeesComponent implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly api = inject(EmployeesApiService);
  private readonly notifications = inject(NotificationService);
  private readonly auth = inject(AuthService);

  readonly roles = Object.values(Role);
  readonly employees = signal<Employee[]>([]);
  readonly loading = signal(false);
  readonly editingId = signal<string | null>(null);
  readonly canEdit = computed(() => this.auth.hasRole(Role.ADMIN));
  readonly canView = computed(() => this.auth.hasRole(Role.ADMIN, Role.MANAGER));
  readonly issuedToken = signal<{
    employeeName: string;
    token: string;
    expiresAt: string | null;
  } | null>(null);

  readonly form = this.formBuilder.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(80)]],
    lastName: ['', [Validators.required, Validators.maxLength(80)]],
    email: ['', [Validators.required, Validators.email]],
    role: [Role.EMPLOYEE, Validators.required],
    isActive: [true],
  });

  ngOnInit() {
    if (this.canView()) {
      this.loadEmployees();
    }
  }

  loadEmployees() {
    this.loading.set(true);
    this.api
      .list()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (list) => this.employees.set(list),
        error: (error) => {
          const message =
            (error as any)?.error?.message || (error as any)?.message || "Impossible de charger les employés.";
          this.notifications.error(message);
        },
      });
  }

  edit(employee: Employee) {
    if (!this.canEdit()) {
      return;
    }
    this.editingId.set(employee.id);
    this.form.patchValue({
      firstName: employee.firstName,
      lastName: employee.lastName,
      email: employee.email,
      role: employee.role,
      isActive: employee.isActive,
    });
  }

  resetForm() {
    this.editingId.set(null);
    this.form.reset({ role: Role.EMPLOYEE, isActive: true });
  }

  save() {
    if (!this.form.valid || !this.canEdit()) {
      return;
    }
    const payload = this.form.getRawValue();
    const isEdit = Boolean(this.editingId());
    this.loading.set(true);

    const request$ = isEdit
      ? this.api.update(this.editingId()!, payload)
      : this.api
          .create(payload)
          .pipe(
            tap((response) => this.captureToken(response)),
            map((response) => response.employee),
          );

    request$
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => {
          this.notifications.success('Employé enregistré.');
          this.resetForm();
          this.loadEmployees();
        },
        error: (error) => {
          const message =
            (error as any)?.error?.message || (error as any)?.message || "Impossible d'enregistrer l'employé.";
          this.notifications.error(message);
        },
      });
  }

  remove(employee: Employee) {
    if (!this.canEdit()) {
      return;
    }
    const confirmed = confirm(`Supprimer ${employee.firstName} ${employee.lastName} ?`);
    if (!confirmed) {
      return;
    }
    this.loading.set(true);
    this.api
      .remove(employee.id)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe(() => {
        this.notifications.success('Employé supprimé.');
        this.loadEmployees();
      });
  }

  generateToken(employee: Employee) {
    if (!this.canEdit()) {
      return;
    }
    this.loading.set(true);
    this.api
      .generateToken(employee.id)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe((response) => {
        this.notifications.success('Token généré.');
        this.captureToken(response);
      });
  }

  copyToken(token: string) {
    if (typeof navigator === 'undefined' || !navigator.clipboard) {
      this.notifications.warning('Copie non supportée par ce navigateur.');
      return;
    }
    navigator.clipboard.writeText(token).then(
      () => this.notifications.success('Token copié dans le presse-papiers.'),
      () => this.notifications.error('Impossible de copier le token.'),
    );
  }

  private captureToken(response: EmployeeTokenResponse) {
    this.issuedToken.set({
      employeeName: `${response.employee.firstName} ${response.employee.lastName}`.trim(),
      token: response.token,
      expiresAt: response.expiresAt,
    });
  }
}
