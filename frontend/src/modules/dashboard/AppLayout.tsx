import { BarChart3, BellPlus, History, LogOut, ShieldCheck } from 'lucide-react';
import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/AuthProvider';

export function AppLayout() {
  const { user, logout } = useAuth();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-mark small"><BarChart3 size={20} /></div>
          <div>
            <strong>NotifyOps</strong>
            <span>{user?.role}</span>
          </div>
        </div>
        <nav>
          <NavLink to="/app/new"><BellPlus size={18} /> Compose</NavLink>
          <NavLink to="/app/history"><History size={18} /> My History</NavLink>
          {user?.role === 'ADMIN' && <NavLink to="/app/admin"><ShieldCheck size={18} /> Admin Monitor</NavLink>}
        </nav>
        <button className="ghost-action" onClick={logout} type="button"><LogOut size={18} /> Logout</button>
      </aside>
      <section className="workspace">
        <header className="topbar">
          <div>
            <span className="eyebrow">Signed in</span>
            <h2>{user?.fullName}</h2>
          </div>
          <span className="status-pill">{user?.email}</span>
        </header>
        <Outlet />
      </section>
    </div>
  );
}
