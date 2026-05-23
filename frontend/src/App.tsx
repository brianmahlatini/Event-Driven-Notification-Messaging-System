import { Navigate, Route, Routes } from 'react-router-dom';
import { ProtectedRoute } from './components/ProtectedRoute';
import { AuthPage } from './modules/auth/AuthPage';
import { AppLayout } from './modules/dashboard/AppLayout';
import { ComposerPage } from './modules/dashboard/ComposerPage';
import { HistoryPage } from './modules/dashboard/HistoryPage';

export default function App() {
  return (
    <Routes>
      <Route path="/auth" element={<AuthPage />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/app" element={<AppLayout />}>
          <Route index element={<Navigate to="/app/new" replace />} />
          <Route path="new" element={<ComposerPage />} />
          <Route path="history" element={<HistoryPage />} />
          <Route element={<ProtectedRoute role="ADMIN" />}>
            <Route path="admin" element={<HistoryPage admin />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/auth" replace />} />
    </Routes>
  );
}
