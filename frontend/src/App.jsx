import React, { Suspense, lazy } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import AppLayout from './layouts/AppLayout';
const LoginPage = lazy(() => import('./pages/LoginPage'));
const RegisterPage = lazy(() => import('./pages/RegisterPage'));
const ForgotPasswordPage = lazy(() => import('./pages/ForgotPasswordPage'));
const ResetPasswordPage = lazy(() => import('./pages/ResetPasswordPage'));
const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const ProfilePage = lazy(() => import('./pages/ProfilePage'));
const DiscoverStartupsPage = lazy(() => import('./pages/DiscoverStartupsPage'));
const FounderMatchesPage = lazy(() => import('./pages/FounderMatchesPage'));
const FounderProfilePage = lazy(() => import('./pages/FounderProfilePage'));
const EmailGeneratorPage = lazy(() => import('./pages/EmailGeneratorPage'));
const OutreachTrackerPage = lazy(() => import('./pages/OutreachTrackerPage'));
const ManagementPage = lazy(() => import('./pages/ManagementPage'));
const SettingsPage = lazy(() => import('./pages/SettingsPage'));
function PageLoader() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-surface text-sm text-slate-500">
      Loading page...
    </div>
  );
}
function ProtectedRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-surface text-sm text-slate-500">
        Loading WRAMPATH...
      </div>
    );
  }
  return user ? children : <Navigate to="/login" replace />;
}
function PublicOnlyRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-surface text-sm text-slate-500">
        Loading WRAMPATH...
      </div>
    );
  }
  return user ? <Navigate to="/dashboard" replace /> : children;
}
export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <BrowserRouter>
          <Suspense fallback={<PageLoader />}>
            <Routes>
              <Route path="/login" element={<PublicOnlyRoute><LoginPage /></PublicOnlyRoute>} />
              <Route path="/register" element={<PublicOnlyRoute><RegisterPage /></PublicOnlyRoute>} />
              <Route path="/forgot-password" element={<ForgotPasswordPage />} />
              <Route path="/reset-password" element={<ResetPasswordPage />} />
              <Route path="/" element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
                <Route index element={<Navigate to="/dashboard" replace />} />
                <Route path="dashboard" element={<DashboardPage />} />
                <Route path="profile" element={<ProfilePage />} />
                <Route path="discover" element={<DiscoverStartupsPage />} />
                <Route path="matches" element={<FounderMatchesPage />} />
                <Route path="founders/:id" element={<FounderProfilePage />} />
                <Route path="emails" element={<EmailGeneratorPage />} />
                <Route path="outreach" element={<OutreachTrackerPage />} />
                <Route path="manage" element={<ManagementPage />} />
                <Route path="settings" element={<SettingsPage />} />
              </Route>
              <Route path="*" element={<Navigate to="/dashboard" replace />} />
            </Routes>
          </Suspense>
        </BrowserRouter>
      </ToastProvider>
    </AuthProvider>
  );
}