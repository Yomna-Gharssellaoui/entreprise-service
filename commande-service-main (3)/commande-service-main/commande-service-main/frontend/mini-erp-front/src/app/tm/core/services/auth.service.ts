import { Inject, Injectable, PLATFORM_ID, computed, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { Router } from '@angular/router';
import { AuthenticatedUser } from '../models/user.model';
import { Role } from '../models/role.enum';

const STORAGE_KEY = 'team-mgmt-session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly state = signal<AuthenticatedUser | null>(null);
  readonly user = computed(() => this.state());
  readonly token = computed(() => {
    if (!this.isBrowser()) {
      return null;
    }
    return window.localStorage.getItem('token');
  });

  constructor(
    private readonly router: Router,
    @Inject(PLATFORM_ID) private readonly platformId: object,
  ) {
    if (this.isBrowser()) {
      this.restoreSession();
    }
  }

  loginWithToken(rawToken: string) {
    // TM token page removed: keep method for backward compatibility.
    // Main app token (localStorage 'token') is the source of truth now.
    const token = String(rawToken || '').trim();
    if (!token) {
      throw new Error('Token manquant');
    }
    if (this.isBrowser()) {
      window.localStorage.setItem('token', token);
    }
  }

  logout() {
    this.state.set(null);
    if (this.isBrowser()) {
      localStorage.removeItem(STORAGE_KEY);
      this.router.navigate(['/login']);
    }
  }

  isAuthenticated(): boolean {
    return !!this.token();
  }

  hasRole(...roles: Role[]): boolean {
    if (roles.length === 0) {
      return true;
    }
    const current = this.getRole();
    return current ? roles.includes(current) : false;
  }

  getRole(): Role | null {
    if (!this.isBrowser()) {
      return null;
    }
    const value = String(window.localStorage.getItem('userRole') || '').toUpperCase();
    const normalized = this.normalizeRole(value);
    return normalized;
  }

  private restoreSession() {
    // Legacy TM session support removed: TM now relies on the main ERP session.
    // Keep cleanup of old storage key.
    const storage = this.getStorage();
    if (storage) {
      storage.removeItem(STORAGE_KEY);
    }
  }

  private normalizeToken(value: string): string {
    // Keep only JWT-safe characters (base64url + dots) to avoid copy/paste artifacts.
    return String(value || '')
      .trim()
      .replace(/[^A-Za-z0-9._-]+/g, '');
  }

  private normalizeRole(role: string | Role | undefined): Role | null {
    if (!role) {
      return null;
    }
    const normalized = String(role).toUpperCase() as Role;
    return Object.values(Role).includes(normalized) ? normalized : null;
  }

  private getStorage(): Storage | null {
    return this.isBrowser() ? window.localStorage : null;
  }

  private isBrowser(): boolean {
    return isPlatformBrowser(this.platformId);
  }
}
