import { Injectable, signal, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { USER_API } from './api';
import { Observable, from, of } from 'rxjs';
import { Router } from '@angular/router';
import { CartService } from './cart.service';
import Keycloak from 'keycloak-js';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private userSignal = signal<any>(null);
  user$ = this.userSignal.asReadonly();
  private cart = inject(CartService);
  
  private keycloak: Keycloak;

  constructor(private http: HttpClient, private router: Router) {
    this.keycloak = new Keycloak({
      url: 'http://localhost:8180',
      realm: 'JobBoardKeycloack',
      clientId: 'gateway'
    });
  }

  async init(): Promise<boolean> {
    const authenticated = await this.keycloak.init({
      onLoad: 'check-sso',
      checkLoginIframe: false,
      // Temporarily disable silent-check to bypass CSP/Framing issues
      // silentCheckSsoRedirectUri: window.location.origin + '/assets/silent-check-sso.html'
    });

    if (authenticated) {
      console.log('User authenticated via Keycloak');
      this.updateUserSignal();
    }
    return authenticated;
  }

  private updateUserSignal() {
    const profile = this.keycloak.tokenParsed;
    if (profile) {
      const user = {
        id: profile.sub,
        email: (profile as any).email,
        name: (profile as any).name || (profile as any).preferred_username,
        role: this.extractRole(profile),
        tenantId: (profile as any).tenantId || 'default'
      };
      this.userSignal.set(user);
      
      // Legacy storage for compatibility with older parts of the app
      localStorage.setItem('token', this.keycloak.token!);
      localStorage.setItem('user', JSON.stringify(user));
      localStorage.setItem('userId', user.id!);
      localStorage.setItem('userRole', user.role);
      localStorage.setItem('tenantId', user.tenantId);
    }
  }

  private extractRole(profile: any): string {
    const roles = profile.realm_access?.roles || [];
    if (roles.includes('ADMIN')) return 'ADMIN';
    if (roles.includes('MANAGER')) return 'MANAGER';
    if (roles.includes('EMPLOYEE')) return 'EMPLOYEE';
    return 'USER';
  }

  login(): void {
    this.keycloak.login();
  }

  logout() {
    this.keycloak.logout({
      redirectUri: window.location.origin + '/login'
    });
    localStorage.clear();
    this.userSignal.set(null);
    this.cart.clear();
  }

  getToken(): string | undefined {
    return this.keycloak.token;
  }

  isLoggedIn(): boolean {
    return !!this.keycloak.authenticated;
  }

  isAdmin(): boolean {
    return this.hasRole('ADMIN');
  }

  getRole(): string | null {
    return this.userSignal()?.role || null;
  }

  hasRole(...roles: string[]): boolean {
    const current = (this.getRole() || '').toUpperCase();
    return roles.length === 0 || roles.map(r => r.toUpperCase()).includes(current);
  }

  isStaff(): boolean {
    return this.hasRole('ADMIN', 'MANAGER', 'EMPLOYEE');
  }

  getUser() {
    return this.userSignal();
  }

  // Some components might call register/login which now redirect to Keycloak
  async register(userData?: any): Promise<void> {
    const url = await this.keycloak.createRegisterUrl();
    window.location.href = url;
  }

  async changePassword(): Promise<void> {
    const url = await this.keycloak.createAccountUrl({
      // This often redirects to account management where user can change password
    });
    window.location.href = url;
  }
}
