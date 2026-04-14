import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NgIf, JsonPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-tm-login',
  standalone: true,
  imports: [ReactiveFormsModule, NgIf, JsonPipe],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  readonly decodedPayload = signal<Record<string, unknown> | null>(null);

  readonly form = this.fb.nonNullable.group({
    token: ['', Validators.required],
  });

  constructor(
    private readonly auth: AuthService,
    private readonly notifications: NotificationService,
    private readonly router: Router,
  ) {}

  preview() {
    const token = this.form.controls.token.value.trim().replace(/[^A-Za-z0-9._-]+/g, '');
    try {
      const [, payload] = token.split('.');
      if (!payload) {
        this.decodedPayload.set(null);
        return;
      }
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
      const decoded = JSON.parse(atob(padded));
      this.decodedPayload.set(decoded);
    } catch (error) {
      this.decodedPayload.set(null);
    }
  }

  submit() {
    if (this.form.invalid) {
      return;
    }
    const token = this.form.controls.token.value.trim().replace(/[^A-Za-z0-9._-]+/g, '');
    try {
      this.auth.loginWithToken(token);
      this.notifications.success('Session démarrée.');
      this.router.navigate(['/team-management/teams']);
    } catch (error) {
      if (error instanceof Error && error.message === 'JWT token is expired.') {
        this.notifications.error('Token expiré. Merci de régénérer un nouveau jeton.');
        return;
      }

      const details = error instanceof Error ? error.message : null;
      this.notifications.error(details ? `Token invalide: ${details}` : 'Token invalide.');
    }
  }
}
