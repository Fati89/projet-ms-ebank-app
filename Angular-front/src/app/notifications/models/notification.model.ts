export interface Notification {
  id: number;
  eventId: string;
  reference: string;
  title: string;
  message: string;
  type: string;
  read: boolean;
  createdAt: string;
  readAt: string | null;
}

export interface UnreadCountResponse {
  unreadCount: number;
}

export interface MarkAllReadResponse {
  updatedCount: number;
}
