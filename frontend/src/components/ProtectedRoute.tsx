import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../modules/auth/AuthProvider';
import type { Role } from '../types';

export function ProtectedRoute({ role }: { role?: Role }) {
  const { user, loading } = useAuth();

  if (loading) {
    return <div className="loading-screen">Loading session...</div>;
  }

  if (!user) {
    return <Navigate to="/auth" replace />;
  }

  if (role && user.role !== role) {
    return <Navigate to="/app" replace />;
  }

  return <Outlet />;
}
