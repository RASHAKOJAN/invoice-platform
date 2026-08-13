import { useEffect, useState } from "react";
import { notificationApi } from "../api/client";
import type { NotificationRecord } from "../types";

export function NotificationsPage() {
  const [notifications, setNotifications] = useState<NotificationRecord[]>([]);

  useEffect(() => {
    notificationApi.list().then((list) =>
      setNotifications([...list].sort((a, b) => (a.sentAt < b.sentAt ? 1 : -1)))
    );
  }, []);

  return (
    <div>
      <h1>Notification log</h1>
      <p className="muted">
        Every row here was produced by notification-service reacting to a Kafka event — not by a direct call from
        another service.
      </p>
      {notifications.length === 0 ? (
        <p>No notifications yet.</p>
      ) : (
        <ul className="notification-list">
          {notifications.map((n) => (
            <li key={n.id}>
              <div className="notification-meta">
                <strong>{n.eventType}</strong> → {n.recipient}
                <span className="muted"> · {new Date(n.sentAt).toLocaleString()}</span>
              </div>
              <div>{n.subject}</div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
