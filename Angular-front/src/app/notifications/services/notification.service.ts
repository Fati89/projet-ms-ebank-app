import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Notification,
  UnreadCountResponse,
  MarkAllReadResponse,
} from '../models/notification.model';

@Injectable({
  providedIn: 'root',
})
export class NotificationService {
  private http = inject(HttpClient);

  private readonly API_URL = 'http://localhost:8060/api/notifications';

  getMyNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.API_URL}/myNotification`);
  }

  getUnreadCount(): Observable<UnreadCountResponse> {
    return this.http.get<UnreadCountResponse>(`${this.API_URL}/unread-count`);
  }

  markAsRead(id: number): Observable<Notification> {
    return this.http.patch<Notification>(
      `${this.API_URL}/${id}/read`,
      {},
    );
  }

  markAllAsRead(): Observable<MarkAllReadResponse> {
    return this.http.patch<MarkAllReadResponse>(
      `${this.API_URL}/read-all`,
      {},
    );
  }
}
