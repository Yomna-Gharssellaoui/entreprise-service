import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  template: `
    <div class="auth-container d-flex align-items-center justify-content-center">
      <div class="card shadow-lg border-0 p-5 text-center" style="width: 100%; max-width: 450px;">
        <div class="mb-4">
          <h2 class="fw-bold text-primary">Rejoignez-nous</h2>
          <p class="text-muted text-center">Créez votre compte via l'interface sécurisée de Keycloak</p>
        </div>
        
        <div class="auth-illustration mb-4">
          <i class="bi bi-person-plus-fill text-primary" style="font-size: 4rem;"></i>
        </div>

        <button (click)="onRegister()" class="btn btn-primary btn-lg w-100 py-3 fw-bold shadow hover-up mb-4">
          <i class="bi bi-door-open-fill me-2"></i>
          S'inscrire avec Keycloak
        </button>
        
        <div class="text-center small">
          Déjà un compte ? <a routerLink="/login" class="text-decoration-none fw-semibold">Se connecter</a>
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
export class RegisterComponent {
  private auth = inject(AuthService);

  onRegister() {
    this.auth.register();
  }
}
