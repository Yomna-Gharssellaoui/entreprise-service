import { Inject, Injectable, PLATFORM_ID, computed, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { Router } from '@angular/router';
import { AuthenticatedUser } from '../models/user.model';
import { Role } from '../models/role.enum';

const STORAGE_KEY = 'team-mgmt-session';
// Java UUID.fromString accepts any 8-4-4-4-12 hex pattern; don't over-validate version/variant.
const UUID_REGEX = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly state = signal<AuthenticatedUser | null>(null);
  readonly user = computed(() => this.state());
  readonly token = computed(() => this.state()?.token ?? null);

  constructor(
    private readonly router: Router,
    @Inject(PLATFORM_ID) private readonly platformId: object,
  ) {
    if (this.isBrowser()) {
      this.restoreSession();
    }
  }

  loginWithToken(rawToken: string) {
    const token = this.normalizeToken(rawToken);
    const payload = this.decodeToken(token);
    const normalizedRole = this.normalizeRole(payload.role);
    if (!normalizedRole) {
      throw new Error('JWT payload contains an invalid role.');
    }

    const session: AuthenticatedUser = {
      token,
      userId: payload.sub,
      tenantId: payload.tenantId,
      role: normalizedRole,
      email: payload.email,
      fullName: payload.fullName ?? payload.name,
    };
    this.state.set(session);
    this.persist(session);
  }

  logout() {
    this.state.set(null);
    if (this.isBrowser()) {
      localStorage.removeItem(STORAGE_KEY);
      this.router.navigate(['/auth']);
    }
  }

  isAuthenticated(): boolean {
    return !!this.state();
  }

  hasRole(...roles: Role[]): boolean {
    if (roles.length === 0) {
      return true;
    }
    const current = this.state();
    return current ? roles.includes(current.role) : false;
  }

  private restoreSession() {
    const storage = this.getStorage();
    if (!storage) {
      return;
    }
    try {
      const persisted = storage.getItem(STORAGE_KEY);
      if (!persisted) {
        return;
      }
      const data: AuthenticatedUser = JSON.parse(persisted);

      // Normalize + validate stored token still looks valid (claims + expiry).
      const normalizedToken = this.normalizeToken(data.token);
      this.decodeToken(normalizedToken);

      const normalizedRole = this.normalizeRole(data.role);
      if (!normalizedRole) {
        storage.removeItem(STORAGE_KEY);
        return;
      }
      this.state.set({ ...data, token: normalizedToken, role: normalizedRole });
    } catch (error) {
      console.warn('Unable to restore session', error);
      storage.removeItem(STORAGE_KEY);
    }
  }

  private decodeToken(token: string) {
    const segments = token.split('.');
    if (segments.length < 2) {
      throw new Error('Invalid JWT token');
    }
    const base64 = segments[1].replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    const binary = this.decodeBase64(padded);
    const jsonPayload = decodeURIComponent(
      binary
        .split('')
        .map((char) => `%${char.charCodeAt(0).toString(16).padStart(2, '0')}`)
        .join(''),
    );
    const payload = JSON.parse(jsonPayload);
    if (!payload.sub || !payload.tenantId || !payload.role) {
      throw new Error('JWT payload missing required claims (sub, tenantId, role)');
    }
    if (!UUID_REGEX.test(String(payload.sub))) {
      throw new Error('JWT subject (sub) must be a UUID.');
    }
    if (payload.exp && Date.now() >= payload.exp * 1000) {
      throw new Error('JWT token is expired.');
    }
    return payload;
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

  private decodeBase64(value: string) {
    if (typeof atob === 'function') {
      return atob(value);
    }
    throw new Error('Base64 decoding is not supported in this environment.');
  }

  private persist(session: AuthenticatedUser) {
    const storage = this.getStorage();
    if (!storage) {
      return;
    }
    storage.setItem(STORAGE_KEY, JSON.stringify(session));
  }

  private getStorage(): Storage | null {
    return this.isBrowser() ? window.localStorage : null;
  }

  private isBrowser(): boolean {
    return isPlatformBrowser(this.platformId);
  }
}
