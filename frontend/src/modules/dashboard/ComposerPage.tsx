import { FormEvent, useState } from 'react';
import { Send } from 'lucide-react';
import { api } from '../../lib/api';
import type { Channel, Priority } from '../../types';

export function ComposerPage() {
  const [channel, setChannel] = useState<Channel>('EMAIL');
  const [priority, setPriority] = useState<Priority>('NORMAL');
  const [recipient, setRecipient] = useState('');
  const [subject, setSubject] = useState('');
  const [body, setBody] = useState('');
  const [scheduledAt, setScheduledAt] = useState('');
  const [maxRetries, setMaxRetries] = useState(3);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  async function submit(event: FormEvent) {
    event.preventDefault();
    setMessage('');
    setError('');
    try {
      const created = await api.createNotification({
        channel,
        priority,
        recipient,
        subject: subject || null,
        body,
        scheduledAt: scheduledAt ? new Date(scheduledAt).toISOString() : null,
        maxRetries
      });
      setMessage(`Notification ${created.status.toLowerCase()} successfully.`);
      setRecipient('');
      setSubject('');
      setBody('');
      setScheduledAt('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create notification');
    }
  }

  return (
    <main className="content-grid">
      <section className="tool-panel">
        <div className="section-heading">
          <span className="eyebrow">Create message</span>
          <h1>Compose notification</h1>
        </div>
        <form className="composer-form" onSubmit={submit}>
          <div className="form-row">
            <label>
              Channel
              <select value={channel} onChange={(event) => setChannel(event.target.value as Channel)}>
                <option value="EMAIL">Email</option>
                <option value="SMS">SMS</option>
                <option value="PUSH">Push</option>
              </select>
            </label>
            <label>
              Priority
              <select value={priority} onChange={(event) => setPriority(event.target.value as Priority)}>
                <option value="LOW">Low</option>
                <option value="NORMAL">Normal</option>
                <option value="HIGH">High</option>
              </select>
            </label>
          </div>
          <label>
            Recipient
            <input value={recipient} onChange={(event) => setRecipient(event.target.value)} required />
          </label>
          <label>
            Subject
            <input value={subject} onChange={(event) => setSubject(event.target.value)} />
          </label>
          <label>
            Message
            <textarea rows={7} value={body} onChange={(event) => setBody(event.target.value)} required />
          </label>
          <div className="form-row">
            <label>
              Schedule
              <input type="datetime-local" value={scheduledAt} onChange={(event) => setScheduledAt(event.target.value)} />
            </label>
            <label>
              Retries
              <input type="number" min={0} max={10} value={maxRetries} onChange={(event) => setMaxRetries(Number(event.target.value))} />
            </label>
          </div>
          {message && <p className="form-success">{message}</p>}
          {error && <p className="form-error">{error}</p>}
          <button className="primary-action compact" type="submit"><Send size={17} /> Queue notification</button>
        </form>
      </section>
      <aside className="metrics-strip">
        <Metric label="Channels" value="3" />
        <Metric label="Retry policy" value={`${maxRetries}x`} />
        <Metric label="Mode" value={scheduledAt ? 'Scheduled' : 'Immediate'} />
      </aside>
    </main>
  );
}

function Metric({ label, value }: { label: string; value: string }) {
  return (
    <div className="metric">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}
