import { useEffect, useState } from 'react';
import { api } from '../../lib/api';
import type { NotificationItem } from '../../types';
import { NotificationTable } from './NotificationTable';

export function HistoryPage({ admin = false }: { admin?: boolean }) {
  const [items, setItems] = useState<NotificationItem[]>([]);
  const [error, setError] = useState('');

  useEffect(() => {
    const load = admin ? api.allNotifications : api.myNotifications;
    load().then(setItems).catch((err) => setError(err instanceof Error ? err.message : 'Could not load notifications'));
  }, [admin]);

  return (
    <main className="tool-panel">
      <div className="section-heading horizontal">
        <div>
          <span className="eyebrow">{admin ? 'Global traffic' : 'Personal traffic'}</span>
          <h1>{admin ? 'Admin monitor' : 'My notification history'}</h1>
        </div>
        <span className="status-pill">{items.length} records</span>
      </div>
      {error ? <p className="form-error">{error}</p> : <NotificationTable items={items} />}
    </main>
  );
}
