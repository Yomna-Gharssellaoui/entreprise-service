import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  template: `
    <div class="auth-container d-flex align-items-center justify-content-center">
      <div class="card shadow-lg border-0 p-5 text-center" style="width: 100%; max-width: 450px;">
        <div class="mb-4">
          <h2 class="fw-bold text-primary">Bienvenue</h2>
          <p class="text-muted text-center">Accédez à votre espace Mini ERP via Keycloak</p>
        </div>
        
        <div class="auth-illustration mb-4">
          <i class="bi bi-shield-lock-fill text-primary" style="font-size: 4rem;"></i>
        </div>

        <button (click)="onLogin()" class="btn btn-primary btn-lg w-100 py-3 fw-bold shadow hover-up mb-4">
          <i class="bi bi-key-fill me-2"></i>
          Se connecter avec Keycloak
        </button>
        
        <div class="text-center text-muted small">
          Sécurisé par Keycloak Identity Management
        </div>
      </div>
    </div>
  `,
  styles: [`
    .auth-container {
      min-height: 90vh;
      background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    }
    .card {
      border-radius: 20px;
      animation: fadeIn 0.5s ease-out;
    }
    .hover-up {
      transition: transform 0.2s;
    }
    .hover-up:hover {
      transform: translateY(-3px);
    }
    @keyframes fadeIn {
      from { opacity: 0; transform: translateY(20px); }
      to { opacity: 1; transform: translateY(0); }
    }
  `]
})
export class LoginComponent {
  private auth = inject(AuthService);

  onLogin() {
    this.auth.login();
  }
}
