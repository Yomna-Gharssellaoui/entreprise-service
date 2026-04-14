import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { NgClass, NgFor, NgIf } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/role.enum';
import { NotificationCenterComponent } from '../../shared/components/notification-center/notification-center.component';
import { RoleLabelPipe } from '../../shared/pipes/role-label.pipe';

interface NavLink {
  label: string;
  path: string;
  icon: string;
  roles: Role[];
}

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    NgFor,
    NgIf,
    NgClass,
    NotificationCenterComponent,
    RoleLabelPipe,
  ],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ShellComponent {
  private readonly auth = inject(AuthService);
  readonly user = this.auth.user;

  private readonly links: NavLink[] = [
    { label: 'Tableau de bord', path: '/dashboard', icon: 'pulse', roles: [Role.ADMIN, Role.MANAGER, Role.EMPLOYEE] },
    { label: 'Employés', path: '/employees', icon: 'users', roles: [Role.ADMIN, Role.MANAGER] },
    { label: 'Équipes', path: '/teams', icon: 'target', roles: [Role.ADMIN, Role.MANAGER, Role.EMPLOYEE] },
    { label: 'Affectations', path: '/assignments', icon: 'link', roles: [Role.ADMIN, Role.MANAGER] },
  ];

  readonly navigation = computed(() =>
    this.links.filter((link) => this.auth.hasRole(...link.roles)),
  );

  logout() {
    this.auth.logout();
  }
}
