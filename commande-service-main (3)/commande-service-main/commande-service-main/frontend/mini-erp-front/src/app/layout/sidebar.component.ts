import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.scss']
})
export class SidebarComponent {
  private auth = inject(AuthService);

  isAdmin(): boolean {
    return this.auth.isAdmin();
  }

  canAccessTeamManagement(): boolean {
    return this.auth.isStaff();
  }

  canAccessTeamEmployees(): boolean {
    return this.auth.hasRole('ADMIN', 'MANAGER');
  }

  canAccessTeamAssignments(): boolean {
    return this.auth.hasRole('ADMIN', 'MANAGER');
  }

  logout() {
    this.auth.logout();
  }
}
