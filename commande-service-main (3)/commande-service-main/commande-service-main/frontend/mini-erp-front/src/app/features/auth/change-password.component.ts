import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  template: `
    <div class="auth-container d-flex align-items-center justify-content-center">
      <div class="card shadow-lg border-0 p-5 text-center" style="width: 100%; max-width: 450px;">
        <div class="mb-4">
          <h2 class="fw-bold text-primary">Sécurité</h2>
          <p class="text-muted text-center">Gérez votre mot de passe via l'interface Keycloak</p>
        </div>
        
        <div class="auth-illustration mb-4">
          <i class="bi bi-person-badge-fill text-primary" style="font-size: 4rem;"></i>
        </div>

        <button (click)="onRedirect()" class="btn btn-primary btn-lg w-100 py-3 fw-bold shadow hover-up mb-4">
          <i class="bi bi-gear-fill me-2"></i>
          Gérer mon compte & mot de passe
        </button>
        
        <div class="text-center">
          <a routerLink="/home" class="text-decoration-none small text-muted">
            <i class="bi bi-arrow-left me-1"></i>Retour
          </a>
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
export class ChangePasswordComponent {
  private auth = inject(AuthService);

  onRedirect() {
    this.auth.changePassword();
  }
}
