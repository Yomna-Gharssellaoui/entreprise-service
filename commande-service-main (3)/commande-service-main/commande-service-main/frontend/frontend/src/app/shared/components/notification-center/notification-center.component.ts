import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { NgFor, NgSwitch, NgSwitchCase } from '@angular/common';
import { NotificationService, UiMessage } from '../../../core/services/notification.service';

@Component({
  selector: 'app-notification-center',
  standalone: true,
  imports: [NgFor, NgSwitch, NgSwitchCase],
  templateUrl: './notification-center.component.html',
  styleUrl: './notification-center.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NotificationCenterComponent {
  private readonly notifications = inject(NotificationService);
  readonly messages = this.notifications.messages;

  trackById(_: number, item: UiMessage) {
    return item.id;
  }

  dismiss(id: number) {
    this.notifications.dismiss(id);
  }
}
