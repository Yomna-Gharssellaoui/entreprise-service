import { Injectable, signal } from '@angular/core';

type MessageLevel = 'info' | 'success' | 'warning' | 'error';

export interface UiMessage {
  id: number;
  level: MessageLevel;
  text: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly messagesSignal = signal<UiMessage[]>([]);
  readonly messages = this.messagesSignal.asReadonly();

  info(text: string) {
    this.push('info', text);
  }

  success(text: string) {
    this.push('success', text);
  }

  warning(text: string) {
    this.push('warning', text);
  }

  error(text: string) {
    this.push('error', text);
  }

  dismiss(id: number) {
    this.messagesSignal.update((current) => current.filter((msg) => msg.id !== id));
  }

  private push(level: MessageLevel, text: string) {
    const next: UiMessage = {
      id: Date.now() + Math.floor(Math.random() * 1000),
      level,
      text,
    };
    this.messagesSignal.update((current) => [...current, next]);
    setTimeout(() => this.dismiss(next.id), 4500);
  }
}
