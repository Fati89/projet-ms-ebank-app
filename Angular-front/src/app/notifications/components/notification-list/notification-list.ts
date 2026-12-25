import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';

import { NotificationService } from '../../services/notification.service';
import { Notification } from '../../models/notification.model';

@Component({
  selector: 'app-notification-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notification-list.html',
  styleUrl: './notification-list.css',
})
export class NotificationListComponent implements OnInit {
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  notifications: Notification[] = [];

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  unreadCount = 0;

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications(): void {
    this.loading = true;
    this.errorMessage = '';

    this.notificationService.getMyNotifications().subscribe({
      next: (data) => {
        this.notifications = data;
        this.updateUnreadCount();
        this.loading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Erreur notifications :', error);

        this.errorMessage = error.error?.message || 'Impossible de charger les notifications.';

        this.loading = false;

        this.cdr.detectChanges();
      },
    });
  }

  updateUnreadCount(): void {
    this.unreadCount = this.notifications.filter((n) => !n.read).length;
  }

  markAsRead(notification: Notification): void {
    if (notification.read || this.saving) {
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    this.notificationService.markAsRead(notification.id).subscribe({
      next: (updated) => {
        const index = this.notifications.findIndex((n) => n.id === updated.id);

        if (index !== -1) {
          this.notifications[index] = updated;
        }

        this.updateUnreadCount();
        this.saving = false;

        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Erreur lecture notification :', error);

        this.errorMessage =
          error.error?.message || 'Impossible de marquer la notification comme lue.';

        this.saving = false;

        this.cdr.detectChanges();
      },
    });
  }

  markAllAsRead(): void {
    if (this.unreadCount === 0 || this.saving) {
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    this.notificationService.markAllAsRead().subscribe({
      next: () => {
        this.notifications = this.notifications.map((notification) => ({
          ...notification,
          read: true,
          readAt: new Date().toISOString(),
        }));

        this.updateUnreadCount();

        this.successMessage = 'Toutes les notifications ont été marquées comme lues.';

        this.saving = false;

        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Erreur lecture globale :', error);

        this.errorMessage =
          error.error?.message || 'Impossible de mettre à jour les notifications.';

        this.saving = false;

        this.cdr.detectChanges();
      },
    });
  }

  getNotificationIcon(type: string): string {
    switch (type) {
      case 'ACCEPTED':
        return 'bi-check-circle-fill';

      case 'REJECTED':
        return 'bi-x-circle-fill';

      default:
        return 'bi-bell-fill';
    }
  }

  getNotificationClass(type: string): string {
    switch (type) {
      case 'ACCEPTED':
        return 'text-success';

      case 'REJECTED':
        return 'text-danger';

      default:
        return 'text-primary';
    }
  }
}
