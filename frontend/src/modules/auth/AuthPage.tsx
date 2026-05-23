import { FormEvent, useState } from 'react';
import { BellRing, LogIn, UserPlus } from 'lucide-react';
import { Navigate } from 'react-router-dom';
import { useAuth } from './AuthProvider';
import type { Role } from '../../types';

export function AuthPage() {
  const { user, login, register } = useAuth();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [requestedRole, setRequestedRole] = useState<Role>('USER');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (user) {
    return <Navigate to="/app" replace />;
  }

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError('');
    setSubmitting(true);

    try {
      if (mode === 'login') {
        await login(email, password);
      } else {
        await register(fullName, email, password, requestedRole);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="auth-shell">
      <section className="auth-panel">
        <div className="brand-row">
          <div className="brand-mark"><BellRing size={24} /></div>
          <div>
            <h1>Notification Command Center</h1>
            <p>Email, SMS, and push delivery with queues, retries, and scheduling.</p>
          </div>
        </div>

        <div className="mode-switch" role="tablist" aria-label="Authentication mode">
          <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')} type="button">
            <LogIn size={16} /> Login
          </button>
          <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')} type="button">
            <UserPlus size={16} /> Register
          </button>
        </div>

        <form onSubmit={submit} className="auth-form">
          {mode === 'register' && (
            <label>
              Full name
              <input value={fullName} onChange={(event) => setFullName(event.target.value)} required />
            </label>
          )}
          {mode === 'register' && (
            <label>
              Register as
              <select value={requestedRole} onChange={(event) => setRequestedRole(event.target.value as Role)}>
                <option value="USER">User</option>
                <option value="ADMIN">Admin</option>
              </select>
            </label>
          )}
          <label>
            Email
            <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required />
          </label>
          <label>
            Password
            <input type="password" minLength={8} value={password} onChange={(event) => setPassword(event.target.value)} required />
          </label>
          {error && <p className="form-error">{error}</p>}
          <button className="primary-action" type="submit" disabled={submitting}>
            {submitting ? 'Working...' : mode === 'login' ? 'Sign in' : 'Create account'}
          </button>
        </form>
      </section>

      <aside className="auth-aside">
        <div>
          <span className="eyebrow">Access model</span>
          <h2>First registration becomes admin. Every next registration becomes user.</h2>
          <p>Admin accounts can inspect all delivery traffic. User accounts can create notifications and see their own history.</p>
        </div>
      </aside>
    </main>
  );
}
