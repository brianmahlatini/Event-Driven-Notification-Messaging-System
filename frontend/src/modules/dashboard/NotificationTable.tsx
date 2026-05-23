import type { NotificationItem } from '../../types';

export function NotificationTable({ items }: { items: NotificationItem[] }) {
  if (!items.length) {
    return <div className="empty-state">No notifications yet.</div>;
  }

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Channel</th>
            <th>Recipient</th>
            <th>Status</th>
            <th>Retries</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr key={item.id}>
              <td>{item.channel}</td>
              <td>
                <strong>{item.recipient}</strong>
                <span>{item.subject || item.body.slice(0, 48)}</span>
              </td>
              <td><span className={`delivery-status ${item.status.toLowerCase()}`}>{item.status.replace('_', ' ')}</span></td>
              <td>{item.retryCount}/{item.maxRetries}</td>
              <td>{new Date(item.createdAt).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
